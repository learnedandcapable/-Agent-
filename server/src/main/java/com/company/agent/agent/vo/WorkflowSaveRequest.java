package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作流保存请求对象
 */
@Data
public class WorkflowSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关联 Agent ID */
    private String agentId;

    /** 工作流名称 */
    private String name;

    /** 节点 JSON 字符串 */
    private String nodes;

    /** 边 JSON 字符串 */
    private String edges;
}
