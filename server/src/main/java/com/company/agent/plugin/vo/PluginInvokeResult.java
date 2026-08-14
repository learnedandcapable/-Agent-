package com.company.agent.plugin.vo;

import lombok.Data;

/**
 * 插件调用结果
 */
@Data
public class PluginInvokeResult {

    /** 是否成功 */
    private Boolean success;

    /** 状态：success/fail */
    private String status;

    /** 出参（JSON 字符串） */
    private String output;

    /** 耗时（ms） */
    private Integer latency;

    /** 错误信息 */
    private String errorMsg;
}
