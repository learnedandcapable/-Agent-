package com.company.agent.openapi.filter;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.openapi.entity.OpenApiKey;
import com.company.agent.openapi.mapper.OpenApiKeyMapper;
import com.company.agent.system.config.service.SystemConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 开放 API 鉴权过滤器（/open-api/*）
 * 通过 X-API-Key 请求头（或 apiKey 查询参数）校验第三方调用。
 * 校验 Key 有效性 + 状态 + 过期时间，并落地 QPS / 每日调用限制（含系统配置的全局限流）。
 */
@Slf4j
@Component
public class OpenApiAuthFilter implements Filter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String HEADER_API_KEY = "X-API-Key";

    private static final String API_KEY_ATTR = "openApiKeyId";

    /** 全局 QPS 窗口（跨 Key 共享，来自系统配置 api.qpsLimit） */
    private static final Deque<Long> GLOBAL_QPS_WINDOW = new ArrayDeque<>();

    /** 配置分类：接口 */
    private static final String CONFIG_CATEGORY_API = "api";

    /** 全局限流配置键 */
    private static final String CONFIG_KEY_QPS_LIMIT = "qpsLimit";

    /** 默认全局限流 */
    private static final int DEFAULT_GLOBAL_QPS = 100;

    /** 各 Key 限流器缓存：keyId -> 限流器 */
    private final Map<Long, KeyRateLimiter> limiters = new ConcurrentHashMap<>();

    @Resource
    private OpenApiKeyMapper openApiKeyMapper;

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String uri = req.getRequestURI();
        if (!uri.startsWith("/open-api/")) {
            chain.doFilter(request, response);
            return;
        }
        // 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        // 获取 API Key：优先请求头，其次查询参数
        String apiKey = req.getHeader(HEADER_API_KEY);
        if (StrUtil.isBlank(apiKey)) {
            apiKey = req.getParameter("apiKey");
        }
        if (StrUtil.isBlank(apiKey)) {
            writeError(resp, 401, "缺少 API Key，请在请求头 X-API-Key 中携带");
            return;
        }
        // 按哈希匹配
        OpenApiKey key = openApiKeyMapper.selectOne(new LambdaQueryWrapper<OpenApiKey>()
                .eq(OpenApiKey::getApiKey, DigestUtil.sha256Hex(apiKey))
                .eq(OpenApiKey::getDeleteFlag, 0));
        if (key == null) {
            writeError(resp, 401, "API Key 无效");
            return;
        }
        if (!"enabled".equals(key.getStatus())) {
            writeError(resp, 403, "API Key 已被禁用");
            return;
        }
        if (key.getExpireTime() != null && key.getExpireTime().isBefore(LocalDateTime.now())) {
            writeError(resp, 403, "API Key 已过期");
            return;
        }
        // 限流：Key 自身 QPS/日限额 + 系统配置全局 QPS
        int globalQps = systemConfigService.getConfigInt(CONFIG_CATEGORY_API, CONFIG_KEY_QPS_LIMIT, DEFAULT_GLOBAL_QPS);
        KeyRateLimiter limiter = getLimiter(key.getId(), key.getQpsLimit(), key.getDailyLimit());
        if (!limiter.tryAcquire(globalQps)) {
            log.warn("开放 API 触发限流 | keyId={} | globalQps={}", key.getId(), globalQps);
            writeError(resp, 429, "调用过于频繁，触发限流");
            return;
        }
        req.setAttribute(API_KEY_ATTR, key.getId());
        chain.doFilter(request, response);
    }

    /**
     * 获取（或按最新限流配置重建）Key 限流器
     */
    private KeyRateLimiter getLimiter(Long keyId, Integer qpsLimit, Integer dailyLimit) {
        int qps = qpsLimit == null ? 0 : qpsLimit;
        int daily = dailyLimit == null ? 0 : dailyLimit;
        KeyRateLimiter limiter = limiters.get(keyId);
        if (limiter != null && limiter.qpsLimit == qps && limiter.dailyLimit == daily) {
            return limiter;
        }
        KeyRateLimiter fresh = new KeyRateLimiter(qps, daily);
        limiters.put(keyId, fresh);
        return fresh;
    }

    /**
     * 输出 JSON 错误响应
     */
    private void writeError(HttpServletResponse resp, int code, String msg) throws IOException {
        resp.setStatus(code);
        resp.setContentType("application/json;charset=UTF-8");
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("code", code);
        body.put("data", null);
        body.put("msg", msg);
        resp.getWriter().write(MAPPER.writeValueAsString(body));
    }

    /**
     * Key 级限流器：QPS 滑动窗口 + 每日调用上限；同时共享全局 QPS 窗口。
     */
    private static class KeyRateLimiter {
        private final int qpsLimit;
        private final int dailyLimit;
        private final Deque<Long> qpsWindow = new ArrayDeque<>();
        private LocalDate today;
        private int todayCount;

        KeyRateLimiter(int qpsLimit, int dailyLimit) {
            this.qpsLimit = qpsLimit;
            this.dailyLimit = dailyLimit;
            this.today = LocalDate.now();
            this.todayCount = 0;
        }

        synchronized boolean tryAcquire(int globalQps) {
            long now = System.currentTimeMillis();
            if (!today.equals(LocalDate.now())) {
                today = LocalDate.now();
                todayCount = 0;
            }
            if (dailyLimit > 0 && todayCount >= dailyLimit) {
                return false;
            }
            if (qpsLimit > 0) {
                prune(qpsWindow, now);
                if (qpsWindow.size() >= qpsLimit) {
                    return false;
                }
                qpsWindow.addLast(now);
            }
            if (globalQps > 0) {
                synchronized (GLOBAL_QPS_WINDOW) {
                    prune(GLOBAL_QPS_WINDOW, now);
                    if (GLOBAL_QPS_WINDOW.size() >= globalQps) {
                        return false;
                    }
                    GLOBAL_QPS_WINDOW.addLast(now);
                }
            }
            todayCount++;
            return true;
        }

        private void prune(Deque<Long> window, long now) {
            while (!window.isEmpty() && now - window.peekFirst() > 1000) {
                window.pollFirst();
            }
        }
    }
}
