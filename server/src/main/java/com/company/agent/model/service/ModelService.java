package com.company.agent.model.service;

import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.model.entity.ModelCallLog;
import com.company.agent.model.entity.ModelGroup;
import com.company.agent.model.vo.ModelRequest;
import com.company.agent.model.vo.ModelVO;

import java.util.List;

/**
 * 模型服务接口
 */
public interface ModelService {

    /**
     * 分页查询模型列表
     */
    PageResult<ModelVO> pageModels(PageQuery query);

    /**
     * 查询模型分组列表
     */
    List<ModelGroup> listGroups();

    /**
     * 新建模型
     */
    String createModel(ModelRequest request);

    /**
     * 编辑模型
     */
    void updateModel(ModelRequest request);

    /**
     * 删除模型
     */
    void deleteModel(String id);

    /**
     * 切换状态
     */
    void toggleStatus(String id);

    /**
     * 分页查询模型调用日志
     */
    PageResult<ModelCallLog> pageCallLogs(String modelId, Integer page, Integer pageSize);
}
