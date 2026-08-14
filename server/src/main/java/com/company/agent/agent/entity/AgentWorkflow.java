package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Agent 工作流实体
 * 存储工作流编排的节点和边信息（JSON 字符串）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("agent_workflow")
public class AgentWorkflow extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 关联 Agent ID */
    private Long agentId;

    /** 工作流名称 */
    private String name;

    /** 节点 JSON（TEXT 类型，存储节点数组） */
    private String nodes;

    /** 边 JSON（TEXT 类型，存储边数组） */
    private String edges;

    /** 创建人 ID */
    private Long creatorId;
}
