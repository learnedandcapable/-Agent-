package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作流调试请求对象
 */
@Data
public class WorkflowDebugRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关联 Agent ID */
    private String agentId;

    /** 用户输入内容 */
    private String input;

    /** 节点 JSON 字符串 */
    private String nodes;

    /** 边 JSON 字符串 */
    private String edges;
}
