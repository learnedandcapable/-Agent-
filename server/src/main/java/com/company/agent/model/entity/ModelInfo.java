package com.company.agent.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 模型信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_info")
public class ModelInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称（展示用） */
    private String name;

    /** 模型标识（调用 API 时传的 model 参数，如 kimi-k2-0905-preview） */
    private String modelId;

    /** 供应商 */
    private String provider;

    /** 分组 ID */
    private Long groupId;

    /** API Key */
    private String apiKey;

    /** API URL */
    private String apiUrl;

    /** 温度 */
    private BigDecimal temperature;

    /** 最大 token 数 */
    private Integer maxTokens;

    /** 超时时间（秒） */
    private Integer timeoutSec;

    /** QPS 限制 */
    private Integer qpsLimit;

    /** 日调用上限 */
    private Integer dailyLimit;

    /** 调用次数 */
    private Long callCount;

    /** 成功率 */
    private BigDecimal successRate;

    /** 平均耗时（ms） */
    private Integer avgLatency;

    /** 状态：enabled/disabled */
    private String status;

    /** 创建人 ID */
    private Long creatorId;
}
