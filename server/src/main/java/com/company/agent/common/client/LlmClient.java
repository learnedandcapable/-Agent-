package com.company.agent.common.client;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.company.agent.model.entity.ModelCallLog;
import com.company.agent.model.entity.ModelInfo;
import com.company.agent.model.mapper.ModelCallLogMapper;
import com.company.agent.model.mapper.ModelInfoMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM 客户端：通过 OpenAI 兼容接口调用大模型。
 * 默认使用 application.yml 中的 llm.* 配置；如传入 modelInfo 则优先用其 modelId/apiKey/apiUrl。
 * 调用成功后自动回写 model_info 表的调用统计（call_count、avg_latency、success_rate）。
 */
@Slf4j
@Component
public class LlmClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Value("${llm.model:qwen-plus}")
    private String defaultModel;

    @Value("${llm.temperature:0.7}")
    private double defaultTemperature;

    @Value("${llm.api-key:}")
    private String defaultApiKey;

    @Value("${llm.base-url:}")
    private String defaultBaseUrl;

    @Resource
    private ModelInfoMapper modelInfoMapper;

    @Resource
    private ModelCallLogMapper modelCallLogMapper;

    /** 模型限流器缓存：modelInfoId -> 限流器 */
    private final Map<Long, ModelRateLimiter> rateLimiters = new ConcurrentHashMap<>();

    /**
     * 调用 Chat Completions 接口，返回纯文本回复。
     * 传入完整 ModelInfo 时会自动回写调用统计。
     *
     * @param prompt    用户提示词（已渲染模板后的最终文本）
     * @param modelInfo 模型信息实体；为空时使用 application.yml 默认配置
     * @return 模型回复文本；调用失败返回 null
     */
    public String chat(String prompt, ModelInfo modelInfo) {
        if (modelInfo == null) {
            return chat(prompt, null, null, null, null);
        }
        return chat(prompt, modelInfo.getId(), modelInfo.getModelId(), modelInfo.getApiKey(), modelInfo.getApiUrl());
    }

    /**
     * 调用 Chat Completions 接口，返回纯文本回复。
     *
     * @param prompt        用户提示词（已渲染模板后的最终文本）
     * @param modelOverride 模型名称覆盖，为空则用默认配置
     * @param apiKeyOverride API Key 覆盖，为空则用默认配置
     * @param baseUrlOverride 基础 URL 覆盖，为空则用默认配置
     * @return 模型回复文本；调用失败返回 null
     */
    public String chat(String prompt, String modelOverride, String apiKeyOverride, String baseUrlOverride) {
        return chat(prompt, null, modelOverride, apiKeyOverride, baseUrlOverride);
    }

    /**
     * 通用调用入口。
     *
     * @param prompt        用户提示词
     * @param modelInfoId   模型表主键，用于调用成功后回写统计；可为 null
     * @param modelOverride 模型标识覆盖
     * @param apiKeyOverride API Key 覆盖
     * @param baseUrlOverride 基础 URL 覆盖
     * @return 模型回复文本；调用失败返回 null
     */
    private String chat(String prompt, Long modelInfoId, String modelOverride, String apiKeyOverride, String baseUrlOverride) {
        String model = StrUtil.isNotBlank(modelOverride) ? modelOverride : defaultModel;
        String apiKey = StrUtil.isNotBlank(apiKeyOverride) ? apiKeyOverride : defaultApiKey;
        String baseUrl = StrUtil.isNotBlank(baseUrlOverride) ? baseUrlOverride : defaultBaseUrl;

        if (StrUtil.isBlank(apiKey) || StrUtil.isBlank(baseUrl)) {
            log.warn("LLM 调用跳过：未配置 apiKey 或 baseUrl");
            return null;
        }
        if (StrUtil.isBlank(prompt)) {
            log.warn("LLM 调用跳过：prompt 为空");
            return null;
        }

        long start = System.currentTimeMillis();

        // 限流：仅对数据库中的模型生效（读取 qps_limit / daily_limit）
        ModelInfo modelInfo = modelInfoId == null ? null : modelInfoMapper.selectById(modelInfoId);
        if (modelInfo != null) {
            int qpsLimit = modelInfo.getQpsLimit() == null ? 0 : modelInfo.getQpsLimit();
            int dailyLimit = modelInfo.getDailyLimit() == null ? 0 : modelInfo.getDailyLimit();
            ModelRateLimiter limiter = getRateLimiter(modelInfoId, qpsLimit, dailyLimit);
            if (!limiter.tryAcquire()) {
                long latency = System.currentTimeMillis() - start;
                log.warn("模型调用被限流 | modelId={} | qpsLimit={} | dailyLimit={} | latency={}ms",
                        modelInfoId, qpsLimit, dailyLimit, latency);
                saveCallLog(modelInfoId, null, null, (int) latency, "limited", "触发调用限流");
                return null;
            }
        }

        String url = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";
        try {
            ObjectNode body = MAPPER.createObjectNode();
            body.put("model", model);
            // Kimi K2 系列仅允许 temperature=1
            double temp = model.startsWith("kimi-k2") ? 1.0 : defaultTemperature;
            body.put("temperature", temp);
            ArrayNode messages = body.putArray("messages");
            ObjectNode userMsg = messages.addObject();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);

            String reqJson = MAPPER.writeValueAsString(body);
            log.debug("LLM 调用 | url={} | model={} | promptLen={}", url, model, prompt.length());

            try (HttpResponse response = HttpRequest.post(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .body(reqJson)
                    .timeout(60000)
                    .execute()) {
                long latency = System.currentTimeMillis() - start;
                String respBody = response.body();
                if (!response.isOk()) {
                    String errMsg = "HTTP " + response.getStatus() + ": " + truncate(respBody, 500);
                    log.error("LLM 调用失败 | status={} | body={} | latency={}ms",
                            response.getStatus(), truncate(respBody, 500), latency);
                    saveCallLog(modelInfoId, null, null, (int) latency, "fail", errMsg);
                    updateModelStats(modelInfoId, latency, false);
                    return null;
                }
                String reply = extractReply(respBody);
                boolean success = StrUtil.isNotBlank(reply);
                log.info("LLM 调用成功 | model={} | replyLen={} | latency={}ms",
                        model, reply == null ? 0 : reply.length(), latency);
                saveCallLog(modelInfoId, null, null, (int) latency, "success", null);
                updateModelStats(modelInfoId, latency, success);
                return reply;
            }
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            log.error("LLM 调用异常 | url={} | model={} | error={}", url, model, e.getMessage(), e);
            saveCallLog(modelInfoId, null, null, (int) latency, "fail", truncate(e.getMessage(), 500));
            updateModelStats(modelInfoId, latency, false);
            return null;
        }
    }

    /**
     * 从 OpenAI 兼容响应中解析回复文本。
     * 结构：{"choices":[{"message":{"content":"..."}}], ...}
     */
    private String extractReply(String respBody) {
        try {
            JsonNode root = MAPPER.readTree(respBody);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode content = choices.get(0).path("message").path("content");
                if (!content.isMissingNode() && !content.isNull()) {
                    return content.asText();
                }
            }
            log.warn("LLM 响应无 content 字段 | body={}", truncate(respBody, 500));
            return null;
        } catch (Exception e) {
            log.error("LLM 响应解析失败 | body={} | error={}", truncate(respBody, 500), e.getMessage());
            return null;
        }
    }

    /**
     * 回写模型调用统计。
     * 更新 call_count、avg_latency、success_rate。
     */
    private void updateModelStats(Long modelInfoId, long latency, boolean success) {
        if (modelInfoId == null || modelInfoMapper == null) {
            return;
        }
        try {
            ModelInfo model = modelInfoMapper.selectById(modelInfoId);
            if (model == null) {
                return;
            }
            ModelInfo update = new ModelInfo();
            update.setId(modelInfoId);

            long oldCount = model.getCallCount() == null ? 0L : model.getCallCount();
            long newCount = oldCount + 1;
            update.setCallCount(newCount);

            int oldAvgLatency = model.getAvgLatency() == null ? 0 : model.getAvgLatency();
            int newAvgLatency = (int) ((oldAvgLatency * oldCount + latency) / newCount);
            update.setAvgLatency(newAvgLatency);

            BigDecimal oldSuccessRate = model.getSuccessRate() == null ? BigDecimal.ZERO : model.getSuccessRate();
            // 成功率以小数形式存储（0-1），前端展示时会再乘以 100
            BigDecimal successIncrement = success ? BigDecimal.ONE : BigDecimal.ZERO;
            BigDecimal newSuccessRate = oldSuccessRate.multiply(BigDecimal.valueOf(oldCount))
                    .add(successIncrement)
                    .divide(BigDecimal.valueOf(newCount), 4, RoundingMode.HALF_UP);
            update.setSuccessRate(newSuccessRate);

            update.setUpdateTime(LocalDateTime.now());
            modelInfoMapper.updateById(update);
            log.debug("模型统计更新 | modelId={} | callCount={} | avgLatency={}ms | successRate={}%",
                    modelInfoId, newCount, newAvgLatency, newSuccessRate);
        } catch (Exception e) {
            log.warn("模型统计回写失败 | modelId={} | error={}", modelInfoId, e.getMessage());
        }
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }

    /**
     * 获取（或按最新限流配置重建）模型限流器。
     */
    private ModelRateLimiter getRateLimiter(Long modelInfoId, int qpsLimit, int dailyLimit) {
        ModelRateLimiter limiter = rateLimiters.get(modelInfoId);
        if (limiter != null && limiter.qpsLimit == qpsLimit && limiter.dailyLimit == dailyLimit) {
            return limiter;
        }
        ModelRateLimiter fresh = new ModelRateLimiter(qpsLimit, dailyLimit);
        rateLimiters.put(modelInfoId, fresh);
        return fresh;
    }

    /**
     * 写入模型调用日志。
     */
    private void saveCallLog(Long modelInfoId, Long agentId, Long conversationId, int latency,
                             String status, String errorMsg) {
        if (modelInfoId == null || modelCallLogMapper == null) {
            return;
        }
        try {
            ModelCallLog log = new ModelCallLog();
            log.setModelId(modelInfoId);
            log.setAgentId(agentId);
            log.setConversationId(conversationId);
            log.setLatency(latency);
            log.setStatus(status);
            log.setErrorMsg(errorMsg);
            modelCallLogMapper.insert(log);
        } catch (Exception e) {
            log.warn("模型调用日志写入失败 | modelId={} | error={}", modelInfoId, e.getMessage());
        }
    }

    /**
     * 模型限流器：QPS（滑动窗口 1s）+ 每日调用上限。
     */
    private static class ModelRateLimiter {
        private final int qpsLimit;
        private final int dailyLimit;
        private final Deque<Long> qpsTimestamps = new ArrayDeque<>();
        private LocalDate today;
        private int todayCount;

        ModelRateLimiter(int qpsLimit, int dailyLimit) {
            this.qpsLimit = qpsLimit;
            this.dailyLimit = dailyLimit;
            this.today = LocalDate.now();
            this.todayCount = 0;
        }

        /**
         * 尝试获取一次调用额度；成功返回 true 并计数。
         */
        synchronized boolean tryAcquire() {
            long now = System.currentTimeMillis();
            if (!today.equals(LocalDate.now())) {
                today = LocalDate.now();
                todayCount = 0;
            }
            if (dailyLimit > 0 && todayCount >= dailyLimit) {
                return false;
            }
            if (qpsLimit > 0) {
                while (!qpsTimestamps.isEmpty() && now - qpsTimestamps.peekFirst() > 1000) {
                    qpsTimestamps.pollFirst();
                }
                if (qpsTimestamps.size() >= qpsLimit) {
                    return false;
                }
                qpsTimestamps.addLast(now);
            }
            todayCount++;
            return true;
        }
    }
}
