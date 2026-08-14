package com.company.agent.plugin.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 插件调用日志实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("plugin_log")
public class PluginLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 插件 ID */
    private Long pluginId;

    /** 插件名称 */
    private String pluginName;

    /** Agent ID */
    private Long agentId;

    /** Agent 名称 */
    private String agentName;

    /** 入参（JSON） */
    private String input;

    /** 出参（JSON） */
    private String output;

    /** 状态 */
    private String status;

    /** 耗时（ms） */
    private Integer latency;

    /** 错误信息 */
    private String errorMsg;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
