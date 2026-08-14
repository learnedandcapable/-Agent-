package com.company.agent.openapi.service;

import com.company.agent.openapi.vo.OpenApiKeyCreateVO;
import com.company.agent.openapi.vo.OpenApiKeyRequest;
import com.company.agent.openapi.vo.OpenApiKeyVO;

import java.util.List;

/**
 * 开放 API Key 服务接口（第三方系统集成鉴权）
 */
public interface OpenApiKeyService {

    /**
     * 查询全部 API Key（脱敏展示）
     */
    List<OpenApiKeyVO> listKeys();

    /**
     * 创建 API Key，返回明文 Key（仅此一次）
     */
    OpenApiKeyCreateVO createKey(OpenApiKeyRequest request);

    /**
     * 编辑 API Key（名称、应用 ID、限流配置、过期时间）
     */
    void updateKey(OpenApiKeyRequest request);

    /**
     * 删除 API Key（逻辑删除）
     */
    void deleteKey(String id);

    /**
     * 启用/禁用 API Key
     */
    void toggleStatus(String id);

    /**
     * 重置 API Key，返回新明文 Key（仅此一次），旧 Key 立即失效
     */
    OpenApiKeyCreateVO regenerateKey(String id);
}
