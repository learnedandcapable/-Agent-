package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 工具维度指标视图对象
 */
@Data
public class ToolMetricVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称 */
    private String name;

    /** 调用次数 */
    private Long callCount;

    /** 失败次数 */
    private Long failCount;

    /** 失败率 */
    private BigDecimal failRate;

    /** 平均耗时（ms） */
    private Integer avgLatency;
}
