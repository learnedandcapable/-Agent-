package com.company.agent.openapi.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.openapi.service.OpenApiKeyService;
import com.company.agent.openapi.vo.OpenApiKeyCreateVO;
import com.company.agent.openapi.vo.OpenApiKeyRequest;
import com.company.agent.openapi.vo.OpenApiKeyVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 开放 API Key 管理接口（系统管理 → 开放集成）
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class OpenApiKeyController {

    private final OpenApiKeyService openApiKeyService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 查询全部 API Key（脱敏）
     */
    @GetMapping("/api/open-api-key-list")
    public ApiResult<List<OpenApiKeyVO>> list() {
        return ApiResult.success(openApiKeyService.listKeys());
    }

    /**
     * 创建 API Key（返回明文，仅此一次）
     */
    @PostMapping("/api/open-api-key")
    public ApiResult<OpenApiKeyCreateVO> create(@Valid @RequestBody OpenApiKeyRequest request) {
        OpenApiKeyCreateVO vo = openApiKeyService.createKey(request);
        operationLogHelper.log("开放集成", "创建 API Key", request.getName());
        return ApiResult.success(vo);
    }

    /**
     * 编辑 API Key
     */
    @PutMapping("/api/open-api-key")
    public ApiResult<Void> update(@Valid @RequestBody OpenApiKeyRequest request) {
        openApiKeyService.updateKey(request);
        operationLogHelper.log("开放集成", "编辑 API Key", request.getName());
        return ApiResult.success();
    }

    /**
     * 删除 API Key
     */
    @DeleteMapping("/api/open-api-key/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        openApiKeyService.deleteKey(id);
        operationLogHelper.log("开放集成", "删除 API Key", id);
        return ApiResult.success();
    }

    /**
     * 启用/禁用 API Key
     */
    @PostMapping("/api/open-api-key/toggle-status/{id}")
    public ApiResult<Void> toggleStatus(@PathVariable("id") String id) {
        openApiKeyService.toggleStatus(id);
        operationLogHelper.log("开放集成", "切换 API Key 状态", id);
        return ApiResult.success();
    }

    /**
     * 重置 API Key（返回新明文，旧 Key 立即失效）
     */
    @PostMapping("/api/open-api-key/regenerate/{id}")
    public ApiResult<OpenApiKeyCreateVO> regenerate(@PathVariable("id") String id) {
        OpenApiKeyCreateVO vo = openApiKeyService.regenerateKey(id);
        operationLogHelper.log("开放集成", "重置 API Key", id);
        return ApiResult.success(vo);
    }
}
