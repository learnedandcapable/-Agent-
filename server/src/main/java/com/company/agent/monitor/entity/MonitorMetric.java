package com.company.agent.monitor.entity;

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
 * 监控指标实体（无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("monitor_metric")
public class MonitorMetric implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 指标日期（yyyy-MM-dd） */
    private String metricDate;

    /** 维度：platform/agent/model/tool */
    private String dimension;

    /** 目标 ID（platform 维度为空） */
    private String targetId;

    /** 目标名称 */
    private String targetName;

    /** 指标键 */
    private String metricKey;

    /** 指标值 */
    private BigDecimal metricValue;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
