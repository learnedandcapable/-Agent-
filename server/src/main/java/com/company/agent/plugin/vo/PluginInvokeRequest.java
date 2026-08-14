package com.company.agent.plugin.vo;

import lombok.Data;

import java.util.Map;

/**
 * 插件调用请求
 */
@Data
public class PluginInvokeRequest {

    /** 插件 ID */
    private String pluginId;

    /** 调用入参（参数名 -> 值） */
    private Map<String, Object> params;

    /** 关联 Agent ID（流程/对话调用时传入） */
    private Long agentId;

    /** 关联 Agent 名称（流程/对话调用时传入） */
    private String agentName;
}
