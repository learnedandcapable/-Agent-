package com.company.agent.openapi.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 开放 API Key 创建/重置结果（仅此场景返回一次明文 Key）
 */
@Data
public class OpenApiKeyCreateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    private String id;

    /** 明文 API Key（请立即保存，仅显示一次） */
    private String key;
}
