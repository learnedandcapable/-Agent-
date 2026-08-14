package com.company.agent.plugin.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.plugin.entity.PluginLog;
import com.company.agent.plugin.service.PluginService;
import com.company.agent.plugin.vo.PluginInvokeRequest;
import com.company.agent.plugin.vo.PluginInvokeResult;
import com.company.agent.plugin.vo.PluginPageQuery;
import com.company.agent.plugin.vo.PluginRequest;
import com.company.agent.plugin.vo.PluginVO;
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

/**
 * 插件控制器
 */
@Slf4j
@RestController
public class PluginController {

    @Resource
    private PluginService pluginService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 分页查询插件列表
     */
    @GetMapping("/api/plugin-list")
    public ApiResult<PageResult<PluginVO>> list(PluginPageQuery query) {
        return ApiResult.success(pluginService.pagePlugins(query));
    }

    /**
     * 查询插件详情
     */
    @GetMapping("/api/plugin/{id}")
    public ApiResult<PluginVO> detail(@PathVariable("id") String id) {
        return ApiResult.success(pluginService.getPluginDetail(id));
    }

    /**
     * 新建插件
     */
    @PostMapping("/api/plugin")
    public ApiResult<String> create(@RequestBody PluginRequest request) {
        String id = pluginService.createPlugin(request);
        operationLogHelper.log("插件工具", "新建", request.getName());
        return ApiResult.success(id);
    }

    /**
     * 编辑插件
     */
    @PutMapping("/api/plugin")
    public ApiResult<Void> update(@RequestBody PluginRequest request) {
        pluginService.updatePlugin(request);
        operationLogHelper.log("插件工具", "编辑", request.getName());
        return ApiResult.success();
    }

    /**
     * 删除插件
     */
    @DeleteMapping("/api/plugin/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        pluginService.deletePlugin(id);
        operationLogHelper.log("插件工具", "删除", id);
        return ApiResult.success();
    }

    /**
     * 切换状态
     */
    @PostMapping("/api/plugin/toggle-status/{id}")
    public ApiResult<Void> toggleStatus(@PathVariable("id") String id) {
        pluginService.toggleStatus(id);
        operationLogHelper.log("插件工具", "切换状态", id);
        return ApiResult.success();
    }

    /**
     * 插件调用日志分页
     */
    @GetMapping("/api/plugin/log-list")
    public ApiResult<PageResult<PluginLog>> logList(@RequestParam("pluginId") String pluginId,
                                                    @RequestParam(value = "page", defaultValue = "1") Integer page,
                                                    @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return ApiResult.success(pluginService.pagePluginLogs(pluginId, page, pageSize));
    }

    /**
     * 执行插件调用（写入日志并更新统计）
     */
    @PostMapping("/api/plugin/invoke")
    public ApiResult<PluginInvokeResult> invoke(@RequestBody PluginInvokeRequest request) {
        return ApiResult.success(pluginService.invokePlugin(request));
    }

    /**
     * 在线调试插件（校验入参并返回调用结果）
     */
    @PostMapping("/api/plugin/debug")
    public ApiResult<PluginInvokeResult> debug(@RequestBody PluginInvokeRequest request) {
        return ApiResult.success(pluginService.debugPlugin(request));
    }
}
