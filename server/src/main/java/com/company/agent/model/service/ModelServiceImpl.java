package com.company.agent.model.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.model.entity.ModelCallLog;
import com.company.agent.model.entity.ModelGroup;
import com.company.agent.model.entity.ModelInfo;
import com.company.agent.model.mapper.ModelCallLogMapper;
import com.company.agent.model.mapper.ModelGroupMapper;
import com.company.agent.model.mapper.ModelInfoMapper;
import com.company.agent.model.vo.ModelRequest;
import com.company.agent.model.vo.ModelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模型服务实现
 */
@Slf4j
@Service
public class ModelServiceImpl implements ModelService {

    @Resource
    private ModelInfoMapper modelInfoMapper;

    @Resource
    private ModelGroupMapper modelGroupMapper;

    @Resource
    private ModelCallLogMapper modelCallLogMapper;

    @Override
    public PageResult<ModelVO> pageModels(PageQuery query) {
        log.info("分页查询模型列表 | query={}", query);
        Page<ModelInfo> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<ModelInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getKeyword()), ModelInfo::getName, query.getKeyword());
        wrapper.orderByDesc(ModelInfo::getCreateTime);

        Page<ModelInfo> resultPage = modelInfoMapper.selectPage(page, wrapper);
        // 批量查询分组，组装 groupName（避免联表）
        List<ModelInfo> records = resultPage.getRecords();
        Map<Long, String> groupNameMap = buildGroupNameMap(records);
        List<ModelVO> voList = records.stream()
                .map(m -> convertToVO(m, groupNameMap))
                .collect(Collectors.toList());
        log.info("分页查询模型列表完成 | total={}", resultPage.getTotal());
        return new PageResult<>(voList, resultPage.getTotal(), query.getPage(), query.getPageSize());
    }

    @Override
    public List<ModelGroup> listGroups() {
        log.info("查询模型分组列表");
        LambdaQueryWrapper<ModelGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ModelGroup::getCreateTime);
        List<ModelGroup> groups = modelGroupMapper.selectList(wrapper);
        log.info("查询模型分组列表完成 | size={}", groups.size());
        return groups;
    }

    @Override
    public String createModel(ModelRequest request) {
        log.info("新建模型 | request={}", request);
        if (StrUtil.isBlank(request.getName())) {
            throw new ServiceException(400, "模型名称不能为空");
        }
        ModelInfo model = new ModelInfo();
        model.setName(request.getName());
        model.setModelId(request.getModelId());
        model.setProvider(request.getProvider());
        model.setGroupId(parseLong(request.getGroupId()));
        model.setApiKey(request.getApiKey());
        model.setApiUrl(request.getApiUrl());
        model.setTemperature(request.getTemperature());
        model.setMaxTokens(request.getMaxTokens());
        model.setTimeoutSec(request.getTimeoutSec());
        model.setQpsLimit(request.getQpsLimit());
        model.setDailyLimit(request.getDailyLimit());
        model.setStatus(StrUtil.isBlank(request.getStatus()) ? "enabled" : request.getStatus());
        // creatorId 从 Sa-Token 获取，避免前端不传导致 NOT NULL 约束异常
        model.setCreatorId(StpUtil.getLoginIdAsLong());
        model.setCallCount(0L);
        model.setSuccessRate(java.math.BigDecimal.ZERO);
        model.setAvgLatency(0);
        modelInfoMapper.insert(model);
        log.info("新建模型完成 | id={}", model.getId());
        return String.valueOf(model.getId());
    }

    @Override
    public void updateModel(ModelRequest request) {
        log.info("编辑模型 | request={}", request);
        if (StrUtil.isBlank(request.getId())) {
            throw new ServiceException(400, "模型 ID 不能为空");
        }
        ModelInfo model = getModelById(request.getId());
        model.setName(StrUtil.isBlank(request.getName()) ? model.getName() : request.getName());
        model.setProvider(request.getProvider());
        model.setGroupId(parseLong(request.getGroupId()));
        model.setApiKey(request.getApiKey());
        model.setApiUrl(request.getApiUrl());
        model.setTemperature(request.getTemperature());
        model.setMaxTokens(request.getMaxTokens());
        model.setTimeoutSec(request.getTimeoutSec());
        model.setQpsLimit(request.getQpsLimit());
        model.setDailyLimit(request.getDailyLimit());
        if (StrUtil.isNotBlank(request.getStatus())) {
            model.setStatus(request.getStatus());
        }
        modelInfoMapper.updateById(model);
        log.info("编辑模型完成 | id={}", request.getId());
    }

    @Override
    public void deleteModel(String id) {
        log.info("删除模型 | id={}", id);
        ModelInfo model = getModelById(id);
        modelInfoMapper.deleteById(model.getId());
        log.info("删除模型完成 | id={}", id);
    }

    @Override
    public void toggleStatus(String id) {
        log.info("切换模型状态 | id={}", id);
        ModelInfo model = getModelById(id);
        String current = model.getStatus();
        model.setStatus("enabled".equals(current) ? "disabled" : "enabled");
        modelInfoMapper.updateById(model);
        log.info("切换模型状态完成 | id={} | newStatus={}", id, model.getStatus());
    }

    @Override
    public PageResult<ModelCallLog> pageCallLogs(String modelId, Integer page, Integer pageSize) {
        log.info("分页查询模型调用日志 | modelId={} | page={} | pageSize={}", modelId, page, pageSize);
        if (StrUtil.isBlank(modelId)) {
            return PageResult.empty(page, pageSize);
        }
        Long longModelId = parseLong(modelId);
        Page<ModelCallLog> pageObj = new Page<>(page == null ? 1 : page, pageSize == null ? 10 : pageSize);
        LambdaQueryWrapper<ModelCallLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ModelCallLog::getModelId, longModelId);
        wrapper.orderByDesc(ModelCallLog::getCreateTime);
        Page<ModelCallLog> resultPage = modelCallLogMapper.selectPage(pageObj, wrapper);
        log.info("分页查询模型调用日志完成 | total={}", resultPage.getTotal());
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal(),
                (int) pageObj.getCurrent(), (int) pageObj.getSize());
    }

    // ==================== 内部方法 ====================

    private ModelInfo getModelById(String id) {
        Long longId = parseLong(id);
        ModelInfo model = modelInfoMapper.selectById(longId);
        if (model == null) {
            throw new ServiceException(404, "模型不存在");
        }
        return model;
    }

    /**
     * 批量查询分组名称，构建 groupId -> groupName 映射
     */
    private Map<Long, String> buildGroupNameMap(List<ModelInfo> models) {
        List<Long> groupIds = models.stream()
                .map(ModelInfo::getGroupId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (groupIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        LambdaQueryWrapper<ModelGroup> groupWrapper = new LambdaQueryWrapper<>();
        groupWrapper.in(ModelGroup::getId, groupIds);
        List<ModelGroup> groups = modelGroupMapper.selectList(groupWrapper);
        return groups.stream().collect(Collectors.toMap(ModelGroup::getId, ModelGroup::getName));
    }

    private ModelVO convertToVO(ModelInfo model, Map<Long, String> groupNameMap) {
        ModelVO vo = new ModelVO();
        vo.setId(String.valueOf(model.getId()));
        vo.setName(model.getName());
        vo.setProvider(model.getProvider());
        vo.setGroupId(model.getGroupId() == null ? null : String.valueOf(model.getGroupId()));
        vo.setGroupName(model.getGroupId() == null ? null : groupNameMap.get(model.getGroupId()));
        vo.setApiKey(model.getApiKey());
        vo.setApiUrl(model.getApiUrl());
        vo.setTemperature(model.getTemperature());
        vo.setMaxTokens(model.getMaxTokens());
        vo.setTimeoutSec(model.getTimeoutSec());
        vo.setQpsLimit(model.getQpsLimit());
        vo.setDailyLimit(model.getDailyLimit());
        vo.setCallCount(model.getCallCount());
        vo.setSuccessRate(model.getSuccessRate());
        vo.setAvgLatency(model.getAvgLatency());
        vo.setStatus(model.getStatus());
        vo.setCreatorId(model.getCreatorId() == null ? null : String.valueOf(model.getCreatorId()));
        vo.setCreateTime(model.getCreateTime());
        vo.setUpdateTime(model.getUpdateTime());
        return vo;
    }

    private Long parseLong(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "ID 格式错误: " + str);
        }
    }
}
