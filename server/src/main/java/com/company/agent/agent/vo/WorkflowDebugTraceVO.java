package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作流调试执行轨迹视图对象
 * 描述工作流中单个节点的模拟执行结果
 */
@Data
public class WorkflowDebugTraceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 节点 ID */
    private String nodeId;

    /** 节点类型：start/knowledge/llm/tool/condition/loop/variable/text/end */
    private String nodeType;

    /** 节点标签 */
    private String nodeLabel;

    /** 节点输入（JSON 字符串） */
    private String input;

    /** 节点输出（JSON 字符串） */
    private String output;

    /** 执行状态：success/fail */
    private String status;

    /** 执行耗时（毫秒） */
    private Integer latency;
}
