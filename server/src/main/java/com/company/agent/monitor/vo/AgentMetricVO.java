package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agent 维度指标视图对象
 */
@Data
public class AgentMetricVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称 */
    private String name;

    /** 头像 */
    private String avatar;

    /** 访问量 */
    private Long visits;

    /** 使用占比 */
    private BigDecimal usageRate;

    /** 成功率 */
    private BigDecimal successRate;

    /** 满意度 */
    private BigDecimal satisfaction;

    /** 错误率 */
    private BigDecimal errorRate;

    /** 平均耗时（ms） */
    private Integer avgLatency;

    /** 趋势 */
    private List<TrendPoint> trend;
}
