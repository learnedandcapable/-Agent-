package com.company.agent.monitor.service;

import com.company.agent.monitor.vo.AgentMetricVO;
import com.company.agent.monitor.vo.AlertVO;
import com.company.agent.monitor.vo.ModelMetricVO;
import com.company.agent.monitor.vo.PlatformOverviewVO;
import com.company.agent.monitor.vo.ToolMetricVO;

import java.util.List;

/**
 * 监控服务接口
 */
public interface MonitorService {

    /**
     * 平台总览
     * 优先从 monitor_metric 表聚合 platform 维度的最新数据；若无则返回模拟数据
     */
    PlatformOverviewVO getPlatformOverview();

    /**
     * Agent 维度指标
     */
    List<AgentMetricVO> getAgentMetrics();

    /**
     * 模型维度指标
     */
    List<ModelMetricVO> getModelMetrics();

    /**
     * 工具维度指标
     */
    List<ToolMetricVO> getToolMetrics();

    /**
     * 告警列表
     */
    List<AlertVO> getAlertList();

    /**
     * 处理告警（status 改为 resolved）
     */
    void resolveAlert(String id);

    /**
     * 忽略告警（status 改为 ignored）
     */
    void ignoreAlert(String id);

    /**
     * 导出统计报表 Excel（type: overview/agent/model/tool/alert）
     *
     * @param type 报表类型
     * @return Excel 文件字节
     */
    byte[] exportExcel(String type);

    /**
     * 自动扫描调用日志产生异常告警（定时任务调用）
     */
    void autoGenerateAlerts();
}
