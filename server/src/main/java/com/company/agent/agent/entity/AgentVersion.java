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
 * Agent 版本实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("agent_version")
public class AgentVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Agent ID */
    private Long agentId;

    /** 版本号 */
    private String version;

    /** 备注 */
    private String remark;

    /** 状态：current/history */
    private String status;

    /** 配置快照（JSON） */
    private String snapshot;

    /** 操作人 ID */
    private Long operatorId;

    /** 操作人姓名 */
    private String operator;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
