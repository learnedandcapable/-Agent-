package com.company.agent.model.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.model.entity.ModelCallLog;
import com.company.agent.model.entity.ModelGroup;
import com.company.agent.model.service.ModelService;
import com.company.agent.model.vo.ModelRequest;
import com.company.agent.model.vo.ModelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 模型控制器
 */
@Slf4j
@RestController
public class ModelController {

    @Resource
    private ModelService modelService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 分页查询模型列表
     */
    @GetMapping("/api/model-list")
    public ApiResult<PageResult<ModelVO>> list(PageQuery query) {
        return ApiResult.success(modelService.pageModels(query));
    }

    /**
     * 查询模型分组列表
     */
    @GetMapping("/api/model/group-list")
    public ApiResult<List<ModelGroup>> groupList() {
        return ApiResult.success(modelService.listGroups());
    }

    /**
     * 新建模型
     */
    @PostMapping("/api/model")
    public ApiResult<String> create(@RequestBody ModelRequest request) {
        String id = modelService.createModel(request);
        operationLogHelper.log("模型管理", "新建", request.getName());
        return ApiResult.success(id);
    }

    /**
     * 编辑模型
     */
    @PutMapping("/api/model")
    public ApiResult<Void> update(@RequestBody ModelRequest request) {
        modelService.updateModel(request);
        operationLogHelper.log("模型管理", "编辑", request.getName());
        return ApiResult.success();
    }

    /**
     * 删除模型
     */
    @DeleteMapping("/api/model/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        modelService.deleteModel(id);
        operationLogHelper.log("模型管理", "删除", id);
        return ApiResult.success();
    }

    /**
     * 切换状态
     */
    @PostMapping("/api/model/toggle-status/{id}")
    public ApiResult<Void> toggleStatus(@PathVariable("id") String id) {
        modelService.toggleStatus(id);
        operationLogHelper.log("模型管理", "切换状态", id);
        return ApiResult.success();
    }

    /**
     * 模型调用日志分页
     */
    @GetMapping("/api/model/call-log-list")
    public ApiResult<PageResult<ModelCallLog>> callLogList(@RequestParam("modelId") String modelId,
                                                           @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                           @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.success(modelService.pageCallLogs(modelId, page, pageSize));
    }
}
