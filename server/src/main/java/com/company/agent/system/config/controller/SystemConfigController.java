package com.company.agent.system.config.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.system.config.service.SystemConfigService;
import com.company.agent.system.config.vo.SystemConfigCategoryVO;
import com.company.agent.system.config.vo.SystemConfigUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 系统配置接口
 */
@Slf4j
@RestController
@RequestMapping("/api/system-config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    /**
     * 查询配置
     * query 参数 category 可选，不传则返回全部（按分类分组）
     */
    @GetMapping
    public ApiResult<List<SystemConfigCategoryVO>> get(@RequestParam(value = "category", required = false) String category) {
        return ApiResult.success(systemConfigService.getConfig(category));
    }

    /**
     * 更新配置
     */
    @PutMapping
    public ApiResult<Void> update(@Valid @RequestBody SystemConfigUpdateRequest request) {
        systemConfigService.updateConfig(request.getCategory(), request.getConfigs());
        return ApiResult.success();
    }
}
