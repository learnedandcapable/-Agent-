package com.company.agent.plugin.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.plugin.entity.PluginInfo;
import com.company.agent.plugin.entity.PluginLog;
import com.company.agent.plugin.mapper.PluginInfoMapper;
import com.company.agent.plugin.mapper.PluginLogMapper;
import com.company.agent.plugin.vo.PluginInvokeRequest;
import com.company.agent.plugin.vo.PluginInvokeResult;
import com.company.agent.plugin.vo.PluginPageQuery;
import com.company.agent.plugin.vo.PluginRequest;
import com.company.agent.plugin.vo.PluginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 插件服务实现
 */
@Slf4j
@Service
public class PluginServiceImpl implements PluginService {

    @Resource
    private PluginInfoMapper pluginInfoMapper;

    @Resource
    private PluginLogMapper pluginLogMapper;

    @Override
    public PageResult<PluginVO> pagePlugins(PluginPageQuery query) {
        log.info("分页查询插件列表 | query={}", query);
        Page<PluginInfo> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<PluginInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getKeyword()), PluginInfo::getName, query.getKeyword());
        // type 为空或 "all" 时不筛选
        String type = query.getType();
        wrapper.eq(StrUtil.isNotBlank(type) && !"all".equalsIgnoreCase(type),
                PluginInfo::getType, type);
        wrapper.orderByDesc(PluginInfo::getCreateTime);

        Page<PluginInfo> resultPage = pluginInfoMapper.selectPage(page, wrapper);
        List<PluginVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        log.info("分页查询插件列表完成 | total={}", resultPage.getTotal());
        return new PageResult<>(voList, resultPage.getTotal(), query.getPage(), query.getPageSize());
    }

    @Override
    public PluginVO getPluginDetail(String id) {
        log.info("查询插件详情 | id={}", id);
        PluginInfo plugin = getPluginById(id);
        PluginVO vo = convertToVO(plugin);
        log.info("查询插件详情完成 | id={}", id);
        return vo;
    }

    @Override
    public String createPlugin(PluginRequest request) {
        log.info("新建插件 | request={}", request);
        if (StrUtil.isBlank(request.getName())) {
            throw new ServiceException(400, "插件名称不能为空");
        }
        PluginInfo plugin = new PluginInfo();
        plugin.setName(request.getName());
        plugin.setDescription(request.getDescription());
        plugin.setType(request.getType());
        plugin.setIcon(request.getIcon());
        plugin.setCategory(request.getCategory());
        plugin.setMethod(request.getMethod());
        plugin.setUrl(request.getUrl());
        plugin.setHeaders(request.getHeaders());
        plugin.setInputParams(request.getInputParams());
        plugin.setOutputParams(request.getOutputParams());
        plugin.setTimeoutSec(request.getTimeoutSec());
        plugin.setStatus(StrUtil.isBlank(request.getStatus()) ? "enabled" : request.getStatus());
        plugin.setCreatorId(StpUtil.getLoginIdAsLong());
        plugin.setAgentCount(0);
        plugin.setCallCount(0L);
        plugin.setFailCount(0L);
        plugin.setAvgLatency(0);
        pluginInfoMapper.insert(plugin);
        log.info("新建插件完成 | id={}", plugin.getId());
        return String.valueOf(plugin.getId());
    }

    @Override
    public void updatePlugin(PluginRequest request) {
        log.info("编辑插件 | request={}", request);
        if (StrUtil.isBlank(request.getId())) {
            throw new ServiceException(400, "插件 ID 不能为空");
        }
        PluginInfo plugin = getPluginById(request.getId());
        plugin.setName(StrUtil.isBlank(request.getName()) ? plugin.getName() : request.getName());
        plugin.setDescription(request.getDescription());
        plugin.setType(request.getType());
        plugin.setIcon(request.getIcon());
        plugin.setCategory(request.getCategory());
        plugin.setMethod(request.getMethod());
        plugin.setUrl(request.getUrl());
        plugin.setHeaders(request.getHeaders());
        plugin.setInputParams(request.getInputParams());
        plugin.setOutputParams(request.getOutputParams());
        plugin.setTimeoutSec(request.getTimeoutSec());
        if (StrUtil.isNotBlank(request.getStatus())) {
            plugin.setStatus(request.getStatus());
        }
        pluginInfoMapper.updateById(plugin);
        log.info("编辑插件完成 | id={}", request.getId());
    }

    @Override
    public void deletePlugin(String id) {
        log.info("删除插件 | id={}", id);
        PluginInfo plugin = getPluginById(id);
        pluginInfoMapper.deleteById(plugin.getId());
        log.info("删除插件完成 | id={}", id);
    }

    @Override
    public void toggleStatus(String id) {
        log.info("切换插件状态 | id={}", id);
        PluginInfo plugin = getPluginById(id);
        String current = plugin.getStatus();
        plugin.setStatus("enabled".equals(current) ? "disabled" : "enabled");
        pluginInfoMapper.updateById(plugin);
        log.info("切换插件状态完成 | id={} | newStatus={}", id, plugin.getStatus());
    }

    @Override
    public PageResult<PluginLog> pagePluginLogs(String pluginId, Integer page, Integer pageSize) {
        log.info("分页查询插件调用日志 | pluginId={} | page={} | pageSize={}", pluginId, page, pageSize);
        if (StrUtil.isBlank(pluginId)) {
            return PageResult.empty(page, pageSize);
        }
        Long longPluginId = parseLong(pluginId);
        Page<PluginLog> pageObj = new Page<>(page == null ? 1 : page, pageSize == null ? 10 : pageSize);
        LambdaQueryWrapper<PluginLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PluginLog::getPluginId, longPluginId);
        wrapper.orderByDesc(PluginLog::getCreateTime);

        Page<PluginLog> resultPage = pluginLogMapper.selectPage(pageObj, wrapper);
        log.info("分页查询插件调用日志完成 | total={}", resultPage.getTotal());
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal(),
                (int) pageObj.getCurrent(), (int) pageObj.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PluginInvokeResult invokePlugin(PluginInvokeRequest request) {
        log.info("执行插件调用 | pluginId={} | agentId={} | params={}",
                request.getPluginId(), request.getAgentId(), request.getParams());
        PluginInfo plugin = getPluginById(request.getPluginId());
        if (!"enabled".equals(plugin.getStatus())) {
            throw new ServiceException(400, "插件已禁用，无法调用");
        }
        validateParams(plugin, request.getParams());
        long start = System.currentTimeMillis();
        PluginInvokeResult result = doInvoke(plugin, request.getParams());
        result.setLatency((int) (System.currentTimeMillis() - start));

        // 写入调用日志
        savePluginLog(plugin, request, result);
        // 更新插件统计
        updatePluginStats(plugin, result);
        log.info("执行插件调用完成 | pluginId={} | status={} | latency={}",
                request.getPluginId(), result.getStatus(), result.getLatency());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PluginInvokeResult debugPlugin(PluginInvokeRequest request) {
        log.info("在线调试插件 | pluginId={} | params={}", request.getPluginId(), request.getParams());
        PluginInfo plugin = getPluginById(request.getPluginId());
        validateParams(plugin, request.getParams());
        long start = System.currentTimeMillis();
        PluginInvokeResult result = doInvoke(plugin, request.getParams());
        result.setLatency((int) (System.currentTimeMillis() - start));

        // 调试调用写入日志但不计入插件统计
        PluginInvokeRequest debugRequest = new PluginInvokeRequest();
        debugRequest.setPluginId(request.getPluginId());
        debugRequest.setParams(request.getParams());
        debugRequest.setAgentName("在线调试");
        savePluginLog(plugin, debugRequest, result);
        log.info("在线调试插件完成 | pluginId={} | status={} | latency={}",
                request.getPluginId(), result.getStatus(), result.getLatency());
        return result;
    }

    // ==================== 内部方法 ====================

    /**
     * 校验入参合法性（必填校验）
     */
    private void validateParams(PluginInfo plugin, Map<String, Object> params) {
        String inputParamsJson = plugin.getInputParams();
        if (StrUtil.isBlank(inputParamsJson)) {
            return;
        }
        List<JSONObject> defs = JSONUtil.toList(inputParamsJson, JSONObject.class);
        for (JSONObject def : defs) {
            boolean required = def.getBool("required", false);
            String name = def.getStr("name");
            if (!required) {
                continue;
            }
            Object value = params == null ? null : params.get(name);
            boolean missing = value == null || StrUtil.isBlank(String.valueOf(value));
            if (missing) {
                String label = StrUtil.blankToDefault(def.getStr("label"), name);
                throw new ServiceException(400, "缺少必填参数：" + label);
            }
        }
    }

    /**
     * 执行插件 HTTP 调用
     */
    private PluginInvokeResult doInvoke(PluginInfo plugin, Map<String, Object> params) {
        Map<String, Object> safeParams = params == null ? new HashMap<>() : params;
        String url = plugin.getUrl();
        for (Map.Entry<String, Object> entry : safeParams.entrySet()) {
            if (entry.getValue() != null) {
                url = url.replace("{" + entry.getKey() + "}", String.valueOf(entry.getValue()));
            }
        }
        if (StrUtil.isBlank(url)) {
            return buildFailResult("插件请求地址未配置");
        }
        Map<String, String> headers = new HashMap<>();
        if (StrUtil.isNotBlank(plugin.getHeaders())) {
            JSONObject headerObj = JSONUtil.parseObj(plugin.getHeaders());
            headerObj.forEach((k, v) -> headers.put(k, String.valueOf(v)));
        }
        String method = StrUtil.blankToDefault(plugin.getMethod(), "POST").toUpperCase();
        int timeoutMs = (plugin.getTimeoutSec() == null ? 10 : plugin.getTimeoutSec()) * 1000;

        try {
            HttpResponse resp;
            if ("GET".equals(method)) {
                resp = HttpRequest.get(url).addHeaders(headers).form(safeParams).timeout(timeoutMs).execute();
            } else {
                resp = HttpRequest.post(url).addHeaders(headers).body(JSONUtil.toJsonStr(safeParams))
                        .timeout(timeoutMs).execute();
            }
            int statusCode = resp.getStatus();
            String respBody = StrUtil.blankToDefault(resp.body(), "");
            resp.close();
            if (statusCode >= 200 && statusCode < 300) {
                PluginInvokeResult result = new PluginInvokeResult();
                result.setSuccess(true);
                result.setStatus("success");
                result.setOutput(StrUtil.maxLength(respBody, 20000));
                return result;
            }
            String errMsg = "HTTP " + statusCode
                    + (StrUtil.isNotBlank(respBody) ? ": " + StrUtil.maxLength(respBody, 500) : "");
            return buildFailResult(errMsg);
        } catch (Exception e) {
            log.error("插件调用异常 | pluginId={} | url={} | error={}", plugin.getId(), url, e.getMessage());
            return buildFailResult("调用异常：" + e.getMessage());
        }
    }

    /**
     * 写入插件调用日志
     */
    private void savePluginLog(PluginInfo plugin, PluginInvokeRequest request, PluginInvokeResult result) {
        PluginLog pluginLog = new PluginLog();
        pluginLog.setPluginId(plugin.getId());
        pluginLog.setPluginName(plugin.getName());
        pluginLog.setAgentId(request.getAgentId());
        pluginLog.setAgentName(request.getAgentName());
        pluginLog.setInput(JSONUtil.toJsonStr(request.getParams()));
        pluginLog.setOutput(result.getOutput());
        pluginLog.setStatus(result.getStatus());
        pluginLog.setLatency(result.getLatency());
        pluginLog.setErrorMsg(result.getErrorMsg());
        pluginLogMapper.insert(pluginLog);
    }

    /**
     * 更新插件调用统计（调用次数、失败次数、平均耗时）
     */
    private void updatePluginStats(PluginInfo plugin, PluginInvokeResult result) {
        long oldCallCount = plugin.getCallCount() == null ? 0 : plugin.getCallCount();
        long newCallCount = oldCallCount + 1;
        long oldFailCount = plugin.getFailCount() == null ? 0 : plugin.getFailCount();
        int oldAvg = plugin.getAvgLatency() == null ? 0 : plugin.getAvgLatency();
        int newAvg = (int) ((oldAvg * oldCallCount + result.getLatency()) / newCallCount);
        PluginInfo update = new PluginInfo();
        update.setId(plugin.getId());
        update.setCallCount(newCallCount);
        update.setFailCount(Boolean.TRUE.equals(result.getSuccess()) ? oldFailCount : oldFailCount + 1);
        update.setAvgLatency(newAvg);
        pluginInfoMapper.updateById(update);
    }

    private PluginInvokeResult buildFailResult(String errorMsg) {
        PluginInvokeResult result = new PluginInvokeResult();
        result.setSuccess(false);
        result.setStatus("fail");
        result.setErrorMsg(StrUtil.maxLength(errorMsg, 1000));
        return result;
    }

    private PluginInfo getPluginById(String id) {
        Long longId = parseLong(id);
        PluginInfo plugin = pluginInfoMapper.selectById(longId);
        if (plugin == null) {
            throw new ServiceException(404, "插件不存在");
        }
        return plugin;
    }

    private PluginVO convertToVO(PluginInfo plugin) {
        PluginVO vo = new PluginVO();
        vo.setId(String.valueOf(plugin.getId()));
        vo.setName(plugin.getName());
        vo.setDescription(plugin.getDescription());
        vo.setType(plugin.getType());
        vo.setIcon(plugin.getIcon());
        vo.setCategory(plugin.getCategory());
        vo.setMethod(plugin.getMethod());
        vo.setUrl(plugin.getUrl());
        vo.setHeaders(plugin.getHeaders());
        vo.setInputParams(plugin.getInputParams());
        vo.setOutputParams(plugin.getOutputParams());
        vo.setTimeoutSec(plugin.getTimeoutSec());
        vo.setAgentCount(plugin.getAgentCount());
        vo.setCallCount(plugin.getCallCount());
        vo.setFailCount(plugin.getFailCount());
        vo.setAvgLatency(plugin.getAvgLatency());
        vo.setStatus(plugin.getStatus());
        vo.setCreatorId(plugin.getCreatorId() == null ? null : String.valueOf(plugin.getCreatorId()));
        vo.setCreateTime(plugin.getCreateTime());
        vo.setUpdateTime(plugin.getUpdateTime());
        return vo;
    }

    private Long parseLong(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "ID 格式错误: " + str);
        }
    }
}
