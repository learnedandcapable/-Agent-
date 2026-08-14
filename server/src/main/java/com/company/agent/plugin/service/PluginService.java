package com.company.agent.plugin.service;

import com.company.agent.common.api.PageResult;
import com.company.agent.plugin.entity.PluginLog;
import com.company.agent.plugin.vo.PluginInvokeRequest;
import com.company.agent.plugin.vo.PluginInvokeResult;
import com.company.agent.plugin.vo.PluginPageQuery;
import com.company.agent.plugin.vo.PluginRequest;
import com.company.agent.plugin.vo.PluginVO;

/**
 * 插件服务接口
 */
public interface PluginService {

    /**
     * 分页查询插件列表
     */
    PageResult<PluginVO> pagePlugins(PluginPageQuery query);

    /**
     * 查询插件详情
     */
    PluginVO getPluginDetail(String id);

    /**
     * 新建插件
     */
    String createPlugin(PluginRequest request);

    /**
     * 编辑插件
     */
    void updatePlugin(PluginRequest request);

    /**
     * 删除插件
     */
    void deletePlugin(String id);

    /**
     * 切换状态
     */
    void toggleStatus(String id);

    /**
     * 查询插件调用日志（分页）
     */
    PageResult<PluginLog> pagePluginLogs(String pluginId, Integer page, Integer pageSize);

    /**
     * 执行插件调用（写入调用日志并更新插件统计）
     */
    PluginInvokeResult invokePlugin(PluginInvokeRequest request);

    /**
     * 在线调试插件（校验参数合法性并返回调用结果）
     */
    PluginInvokeResult debugPlugin(PluginInvokeRequest request);
}
