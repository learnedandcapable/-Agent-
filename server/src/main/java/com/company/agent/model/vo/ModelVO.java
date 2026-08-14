package com.company.agent.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 模型视图对象
 * ID 统一为 String 类型，避免 JS 精度问题
 */
@Data
public class ModelVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称（展示用） */
    private String name;

    /** 模型标识（调用 API 时的 model 参数） */
    private String modelId;

    /** 供应商 */
    private String provider;

    /** 分组 ID */
    private String groupId;

    /** 分组名称 */
    private String groupName;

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

    /** 状态 */
    private String status;

    /** 创建人 ID */
    private String creatorId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
