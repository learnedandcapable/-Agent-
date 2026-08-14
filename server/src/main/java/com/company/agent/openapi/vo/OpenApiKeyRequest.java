package com.company.agent.openapi.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 开放 API Key 新增/编辑请求
 */
@Data
public class OpenApiKeyRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID（编辑时必填） */
    private String id;

    /** Key 名称 */
    @NotBlank(message = "Key 名称不能为空")
    private String name;

    /** 应用 ID */
    private String appId;

    /** QPS 限制（<=0 表示不限制） */
    private Integer qpsLimit;

    /** 每日调用上限（0 表示不限） */
    private Integer dailyLimit;

    /** 过期天数（<=0 表示永不过期） */
    private Integer expireDays;
}
