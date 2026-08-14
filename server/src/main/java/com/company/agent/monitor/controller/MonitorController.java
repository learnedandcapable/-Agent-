package com.company.agent.monitor.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.monitor.service.MonitorService;
import com.company.agent.monitor.vo.AgentMetricVO;
import com.company.agent.monitor.vo.AlertVO;
import com.company.agent.monitor.vo.ModelMetricVO;
import com.company.agent.monitor.vo.PlatformOverviewVO;
import com.company.agent.monitor.vo.ToolMetricVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * 监控看板接口
 */
@Slf4j
@RestController
@RequestMapping("/api/monitor")
@RequiredArgsConstructor
public class MonitorController {

    private final MonitorService monitorService;

    /**
     * 平台总览
     */
    @GetMapping("/overview")
    public ApiResult<PlatformOverviewVO> overview() {
        return ApiResult.success(monitorService.getPlatformOverview());
    }

    /**
     * Agent 维度指标
     */
    @GetMapping("/agent-metrics")
    public ApiResult<List<AgentMetricVO>> agentMetrics() {
        return ApiResult.success(monitorService.getAgentMetrics());
    }

    /**
     * 模型维度指标
     */
    @GetMapping("/model-metrics")
    public ApiResult<List<ModelMetricVO>> modelMetrics() {
        return ApiResult.success(monitorService.getModelMetrics());
    }

    /**
     * 工具维度指标
     */
    @GetMapping("/tool-metrics")
    public ApiResult<List<ToolMetricVO>> toolMetrics() {
        return ApiResult.success(monitorService.getToolMetrics());
    }

    /**
     * 告警列表
     */
    @GetMapping("/alert-list")
    public ApiResult<List<AlertVO>> alertList() {
        return ApiResult.success(monitorService.getAlertList());
    }

    /**
     * 处理告警
     */
    @PostMapping("/alert/resolve/{id}")
    public ApiResult<Void> resolveAlert(@PathVariable("id") String id) {
        monitorService.resolveAlert(id);
        return ApiResult.success();
    }

    /**
     * 忽略告警
     */
    @PostMapping("/alert/ignore/{id}")
    public ApiResult<Void> ignoreAlert(@PathVariable("id") String id) {
        monitorService.ignoreAlert(id);
        return ApiResult.success();
    }

    /**
     * 导出统计报表 Excel（type: overview/agent/model/tool/alert）
     */
    @GetMapping("/export")
    public void export(@RequestParam(defaultValue = "overview") String type, HttpServletResponse response)
            throws IOException {
        byte[] data = monitorService.exportExcel(type);
        String fileName = "monitor_" + type + "_" + LocalDate.now() + ".xlsx";
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()));
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }
}
