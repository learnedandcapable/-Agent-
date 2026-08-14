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
 * Agent 角色配置实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("agent_role_config")
public class AgentRoleConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Agent ID */
    private Long agentId;

    /** 角色提示词 */
    private String rolePrompt;

    /** 人设 */
    private String personality;

    /** 规则 */
    private String rules;

    /** 禁忌 */
    private String forbidden;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
