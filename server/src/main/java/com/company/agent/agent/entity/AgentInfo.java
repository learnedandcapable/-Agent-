package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * Agent 信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("agent_info")
public class AgentInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;

    /** 头像 */
    private String avatar;

    /** 场景 */
    private String scene;

    /** 描述 */
    private String description;

    /** 标签（JSON 数组字符串） */
    private String tags;

    /** 状态：draft/testing/published/offline */
    private String status;

    /** 模型 ID */
    private Long modelId;

    /** 调用次数 */
    private Long callCount;

    /** 成功率 */
    private BigDecimal successRate;

    /** 平均耗时（ms） */
    private Integer avgLatency;

    /** 团队 ID */
    private Long teamId;

    /** 创建人 ID */
    private Long creatorId;
}
