package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Agent 模板实体（模板预置）
 */
@Data
@TableName("agent_template")
public class AgentTemplate implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 模板编码（office/customer-service 等） */
    private String code;

    /** 模板名称 */
    private String name;

    /** 模板描述 */
    private String description;

    /** 场景 */
    private String scene;

    /** 标签（JSON 数组字符串） */
    private String tags;

    /** 角色提示词 */
    private String rolePrompt;

    /** 人设 */
    private String personality;

    /** 工作准则（JSON 数组字符串） */
    private String rules;

    /** 禁忌 */
    private String forbidden;

    /** 记忆轮数 */
    private Integer memoryRounds;

    /** 温度 */
    private BigDecimal temperature;

    /** 回复上限 */
    private Integer maxReply;

    /** 排序 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createTime;
}
