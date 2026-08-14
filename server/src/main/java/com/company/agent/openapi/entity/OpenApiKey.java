package com.company.agent.openapi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 开放 API Key 实体（第三方系统集成鉴权）
 */
@Data
@TableName("open_api_key")
public class OpenApiKey implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Key 名称 */
    private String name;

    /** API Key（明文仅创建时返回一次，库中存储哈希） */
    private String apiKey;

    /** 应用 ID */
    private String appId;

    /** QPS 限制 */
    private Integer qpsLimit;

    /** 每日调用上限（0 表示不限） */
    private Integer dailyLimit;

    /** 状态：enabled / disabled */
    private String status;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 创建人 ID */
    private Long creatorId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 删除标志（逻辑删除） */
    private Integer deleteFlag;
}
