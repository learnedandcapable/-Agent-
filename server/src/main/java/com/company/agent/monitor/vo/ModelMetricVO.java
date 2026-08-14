package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 模型维度指标视图对象
 */
@Data
public class ModelMetricVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称 */
    private String name;

    /** 提供商 */
    private String provider;

    /** 调用次数 */
    private Long callCount;

    /** 成功率 */
    private BigDecimal successRate;

    /** 平均耗时（ms） */
    private Integer avgLatency;

    /** Token 使用量 */
    private Long tokenUsage;

    /** 错误数 */
    private Long errorCount;
}
