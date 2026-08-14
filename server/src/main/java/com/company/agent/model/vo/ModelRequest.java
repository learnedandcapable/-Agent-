package com.company.agent.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 模型新建/编辑请求对象
 */
@Data
public class ModelRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID（编辑时必填） */
    private String id;

    /** 名称（展示用） */
    private String name;

    /** 模型标识（调用 API 时的 model 参数） */
    private String modelId;

    /** 供应商 */
    private String provider;

    /** 分组 ID */
    private String groupId;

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

    /** 状态 */
    private String status;

    /** 创建人 ID */
    private String creatorId;
}
