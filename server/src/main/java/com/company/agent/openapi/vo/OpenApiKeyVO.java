package com.company.agent.openapi.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 开放 API Key 视图对象（脱敏展示，不返回明文 Key）
 */
@Data
public class OpenApiKeyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    private String id;

    /** Key 名称 */
    private String name;

    /** 应用 ID */
    private String appId;

    /** 脱敏 Key（如 sk-****abcd） */
    private String apiKeyMask;

    /** QPS 限制 */
    private Integer qpsLimit;

    /** 每日调用上限（0 表示不限） */
    private Integer dailyLimit;

    /** 状态：enabled / disabled */
    private String status;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 创建人 */
    private String creatorName;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
