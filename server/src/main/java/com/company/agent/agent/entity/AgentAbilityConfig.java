package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Agent 能力配置实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("agent_ability_config")
public class AgentAbilityConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Agent ID */
    private Long agentId;

    /** 知识库 ID 列表（JSON 数组字符串） */
    private String knowledgeIds;

    /** 插件 ID 列表（JSON 数组字符串） */
    private String pluginIds;

    /** 是否开启记忆：0 否 1 是 */
    private Integer memoryEnabled;

    /** 记忆时长（天） */
    private Integer memoryDuration;

    /** 敏感词过滤：0 否 1 是 */
    private Integer sensitiveFilter;

    /** 业务范围 */
    private String bizScope;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
