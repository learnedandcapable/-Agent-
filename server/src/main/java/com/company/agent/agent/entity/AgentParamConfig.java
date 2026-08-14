package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Agent 参数配置实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("agent_param_config")
public class AgentParamConfig implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Agent ID */
    private Long agentId;

    /** 模型 ID */
    private Long modelId;

    /** 最大回复轮数 */
    private Integer maxReply;

    /** 超时时间（秒） */
    private Integer timeoutSec;

    /** 记忆轮数 */
    private Integer memoryRounds;

    /** 温度 */
    private BigDecimal temperature;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
