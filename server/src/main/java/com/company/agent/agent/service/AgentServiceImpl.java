package com.company.agent.agent.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.agent.entity.AgentAbilityConfig;
import com.company.agent.agent.entity.AgentInfo;
import com.company.agent.agent.entity.AgentParamConfig;
import com.company.agent.agent.entity.AgentRoleConfig;
import com.company.agent.agent.entity.AgentTemplate;
import com.company.agent.agent.entity.AgentVersion;
import com.company.agent.agent.mapper.AgentAbilityConfigMapper;
import com.company.agent.agent.mapper.AgentInfoMapper;
import com.company.agent.agent.mapper.AgentParamConfigMapper;
import com.company.agent.agent.mapper.AgentRoleConfigMapper;
import com.company.agent.agent.mapper.AgentTemplateMapper;
import com.company.agent.agent.mapper.AgentVersionMapper;
import com.company.agent.agent.vo.AgentPageQuery;
import com.company.agent.agent.vo.AgentRequest;
import com.company.agent.agent.vo.AgentTemplateVO;
import com.company.agent.agent.vo.AgentVersionCompareVO;
import com.company.agent.agent.vo.AgentVersionRollbackRequest;
import com.company.agent.agent.vo.AgentVersionSaveRequest;
import com.company.agent.agent.vo.AgentVersionVO;
import com.company.agent.agent.vo.AgentVO;
import com.company.agent.agent.vo.VersionChangeVO;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.common.util.DataScopeHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Agent 服务实现
 */
@Slf4j
@Service
public class AgentServiceImpl implements AgentService {

    @Resource
    private AgentInfoMapper agentInfoMapper;

    @Resource
    private AgentRoleConfigMapper agentRoleConfigMapper;

    @Resource
    private AgentAbilityConfigMapper agentAbilityConfigMapper;

    @Resource
    private AgentParamConfigMapper agentParamConfigMapper;

    @Resource
    private AgentVersionMapper agentVersionMapper;

    @Resource
    private AgentTemplateMapper agentTemplateMapper;

    @Resource
    private DataScopeHelper dataScopeHelper;

    @Override
    public List<AgentTemplateVO> listTemplates() {
        LambdaQueryWrapper<AgentTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(AgentTemplate::getSort);
        List<AgentTemplate> templates = agentTemplateMapper.selectList(wrapper);
        return templates.stream().map(this::toTemplateVO).collect(Collectors.toList());
    }

    private AgentTemplateVO toTemplateVO(AgentTemplate template) {
        AgentTemplateVO vo = new AgentTemplateVO();
        vo.setCode(template.getCode());
        vo.setName(template.getName());
        vo.setDescription(template.getDescription());
        vo.setScene(template.getScene());
        vo.setTags(parseStrList(template.getTags()));
        vo.setRolePrompt(template.getRolePrompt());
        vo.setPersonality(template.getPersonality());
        vo.setRules(parseStrList(template.getRules()));
        vo.setForbidden(template.getForbidden());
        vo.setMemoryRounds(template.getMemoryRounds());
        vo.setTemperature(template.getTemperature());
        vo.setMaxReply(template.getMaxReply());
        return vo;
    }

    @Override
    public PageResult<AgentVO> pageAgents(AgentPageQuery query) {
        log.info("分页查询 Agent 列表 | query={}", query);
        Page<AgentInfo> page = new Page<>(query.getPage(), query.getPageSize());
        LambdaQueryWrapper<AgentInfo> wrapper = new LambdaQueryWrapper<>();
        String keyword = query.getKeyword();
        wrapper.and(StrUtil.isNotBlank(keyword), w -> w
                .like(AgentInfo::getName, keyword)
                .or()
                .like(AgentInfo::getDescription, keyword));
        // status 为空或 "all" 时不筛选
        String status = query.getStatus();
        wrapper.eq(StrUtil.isNotBlank(status) && !"all".equalsIgnoreCase(status),
                AgentInfo::getStatus, status);
        // 数据权限：非 all 范围仅查看本团队 Agent
        Long teamFilter = dataScopeHelper.resolveTeamFilter();
        if (teamFilter != null) {
            wrapper.eq(AgentInfo::getTeamId, teamFilter);
        }
        wrapper.orderByDesc(AgentInfo::getCreateTime);

        Page<AgentInfo> resultPage = agentInfoMapper.selectPage(page, wrapper);
        List<AgentVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        log.info("分页查询 Agent 列表完成 | total={}", resultPage.getTotal());
        return new PageResult<>(voList, resultPage.getTotal(), query.getPage(), query.getPageSize());
    }

    @Override
    public AgentVO getAgentDetail(String id) {
        log.info("查询 Agent 详情 | id={}", id);
        AgentInfo agent = getAgentById(id);
        AgentVO vo = convertToVO(agent);
        // 聚合能力配置
        AgentAbilityConfig abilityConfig = getAbilityConfigByAgentId(agent.getId());
        vo.setKnowledgeIds(parseIdList(abilityConfig.getKnowledgeIds()));
        vo.setPluginIds(parseIdList(abilityConfig.getPluginIds()));
        vo.setMemoryRounds(abilityConfig.getMemoryDuration());
        vo.setSensitiveFilter(abilityConfig.getSensitiveFilter() != null && abilityConfig.getSensitiveFilter() == 1);
        vo.setBizScope(abilityConfig.getBizScope());
        // 聚合角色配置
        AgentRoleConfig roleConfig = getRoleConfigByAgentId(agent.getId());
        vo.setRolePrompt(roleConfig.getRolePrompt());
        vo.setPersonality(roleConfig.getPersonality());
        vo.setRules(parseStrList(roleConfig.getRules()));
        vo.setForbidden(roleConfig.getForbidden());
        // 聚合参数配置
        AgentParamConfig paramConfig = getParamConfigByAgentId(agent.getId());
        vo.setTemperature(paramConfig.getTemperature());
        vo.setMaxReply(paramConfig.getMaxReply());
        vo.setTimeoutSec(paramConfig.getTimeoutSec());
        if (paramConfig.getMemoryRounds() != null) {
            vo.setMemoryRounds(paramConfig.getMemoryRounds());
        }
        log.info("查询 Agent 详情完成 | id={}", id);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createAgent(AgentRequest request) {
        log.info("新建 Agent | request={}", request);
        if (StrUtil.isBlank(request.getName())) {
            throw new ServiceException(400, "Agent 名称不能为空");
        }
        // 模板预置：从模板加载预设的角色/能力/参数配置
        AgentTemplate template = null;
        if (StrUtil.isNotBlank(request.getTemplate())) {
            LambdaQueryWrapper<AgentTemplate> tplWrapper = new LambdaQueryWrapper<>();
            tplWrapper.eq(AgentTemplate::getCode, request.getTemplate());
            template = agentTemplateMapper.selectOne(tplWrapper);
            if (template == null) {
                throw new ServiceException(400, "模板不存在：" + request.getTemplate());
            }
        }
        AgentInfo agent = new AgentInfo();
        agent.setName(request.getName());
        agent.setAvatar(request.getAvatar());
        // 场景：优先用模板场景，其次用请求场景
        agent.setScene(template != null && StrUtil.isNotBlank(template.getScene())
                ? template.getScene() : request.getScene());
        agent.setDescription(StrUtil.isBlank(request.getDescription()) && template != null
                ? template.getDescription() : request.getDescription());
        agent.setTags(toJsonStr(request.getTags()));
        agent.setStatus(StrUtil.isBlank(request.getStatus()) ? "draft" : request.getStatus());
        agent.setModelId(parseLong(request.getModelId()));
        agent.setTeamId(parseLong(request.getTeamId()));
        // creatorId 从 Sa-Token 获取，避免前端不传导致 NOT NULL 约束异常
        agent.setCreatorId(StpUtil.getLoginIdAsLong());
        agent.setCallCount(0L);
        agent.setSuccessRate(BigDecimal.ZERO);
        agent.setAvgLatency(0);
        agentInfoMapper.insert(agent);

        Long agentId = agent.getId();
        // 初始化角色配置（模板预置角色提示词/人设/准则/禁忌）
        AgentRoleConfig roleConfig = new AgentRoleConfig();
        roleConfig.setAgentId(agentId);
        if (template != null) {
            roleConfig.setRolePrompt(template.getRolePrompt());
            roleConfig.setPersonality(template.getPersonality());
            roleConfig.setRules(template.getRules());
            roleConfig.setForbidden(template.getForbidden());
        }
        agentRoleConfigMapper.insert(roleConfig);
        // 初始化能力配置
        AgentAbilityConfig abilityConfig = new AgentAbilityConfig();
        abilityConfig.setAgentId(agentId);
        abilityConfig.setKnowledgeIds(toJsonStr(request.getKnowledgeIds()));
        abilityConfig.setPluginIds(toJsonStr(request.getPluginIds()));
        abilityConfig.setMemoryEnabled(1);
        abilityConfig.setMemoryDuration(template != null && template.getMemoryRounds() != null
                ? template.getMemoryRounds() : 30);
        abilityConfig.setSensitiveFilter(1);
        agentAbilityConfigMapper.insert(abilityConfig);
        // 初始化参数配置（模板预置温度/回复上限）
        AgentParamConfig paramConfig = new AgentParamConfig();
        paramConfig.setAgentId(agentId);
        paramConfig.setModelId(parseLong(request.getModelId()));
        paramConfig.setMaxReply(template != null && template.getMaxReply() != null
                ? template.getMaxReply() : 10);
        paramConfig.setTimeoutSec(60);
        paramConfig.setMemoryRounds(template != null && template.getMemoryRounds() != null
                ? template.getMemoryRounds() : 5);
        paramConfig.setTemperature(template != null && template.getTemperature() != null
                ? template.getTemperature() : new BigDecimal("0.70"));
        agentParamConfigMapper.insert(paramConfig);

        log.info("新建 Agent 完成 | id={} | template={}", agentId, request.getTemplate());
        return String.valueOf(agentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAgent(AgentRequest request) {
        log.info("更新 Agent | request={}", request);
        if (StrUtil.isBlank(request.getId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        AgentInfo agent = getAgentById(request.getId());
        agent.setName(StrUtil.isBlank(request.getName()) ? agent.getName() : request.getName());
        agent.setAvatar(request.getAvatar());
        agent.setScene(request.getScene());
        agent.setDescription(request.getDescription());
        if (request.getTags() != null) {
            agent.setTags(toJsonStr(request.getTags()));
        }
        if (StrUtil.isNotBlank(request.getStatus())) {
            agent.setStatus(request.getStatus());
        }
        if (StrUtil.isNotBlank(request.getModelId())) {
            agent.setModelId(parseLong(request.getModelId()));
        }
        if (StrUtil.isNotBlank(request.getTeamId())) {
            agent.setTeamId(parseLong(request.getTeamId()));
        }
        agentInfoMapper.updateById(agent);

        // 同步更新能力配置
        AgentAbilityConfig abilityConfig = getAbilityConfigByAgentId(agent.getId());
        if (request.getKnowledgeIds() != null) {
            abilityConfig.setKnowledgeIds(toJsonStr(request.getKnowledgeIds()));
        }
        if (request.getPluginIds() != null) {
            abilityConfig.setPluginIds(toJsonStr(request.getPluginIds()));
        }
        if (request.getMemoryRounds() != null) {
            abilityConfig.setMemoryDuration(request.getMemoryRounds());
        }
        if (request.getSensitiveFilter() != null) {
            abilityConfig.setSensitiveFilter(request.getSensitiveFilter() ? 1 : 0);
        }
        if (request.getBizScope() != null) {
            abilityConfig.setBizScope(request.getBizScope());
        }
        agentAbilityConfigMapper.updateById(abilityConfig);
        // 同步更新角色配置
        AgentRoleConfig roleConfig = getRoleConfigByAgentId(agent.getId());
        if (request.getRolePrompt() != null) {
            roleConfig.setRolePrompt(request.getRolePrompt());
        }
        if (request.getPersonality() != null) {
            roleConfig.setPersonality(request.getPersonality());
        }
        if (request.getRules() != null) {
            roleConfig.setRules(toJsonStr(request.getRules()));
        }
        if (request.getForbidden() != null) {
            roleConfig.setForbidden(request.getForbidden());
        }
        agentRoleConfigMapper.updateById(roleConfig);
        // 同步更新参数配置
        AgentParamConfig paramConfig = getParamConfigByAgentId(agent.getId());
        if (request.getTemperature() != null) {
            paramConfig.setTemperature(request.getTemperature());
        }
        if (request.getMaxReply() != null) {
            paramConfig.setMaxReply(request.getMaxReply());
        }
        if (request.getTimeoutSec() != null) {
            paramConfig.setTimeoutSec(request.getTimeoutSec());
        }
        if (request.getMemoryRounds() != null) {
            paramConfig.setMemoryRounds(request.getMemoryRounds());
        }
        agentParamConfigMapper.updateById(paramConfig);
        log.info("更新 Agent 完成 | id={}", request.getId());
    }

    @Override
    public void deleteAgent(String id) {
        log.info("删除 Agent | id={}", id);
        AgentInfo agent = getAgentById(id);
        agentInfoMapper.deleteById(agent.getId());
        log.info("删除 Agent 完成 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishAgent(String id) {
        log.info("发布 Agent | id={}", id);
        updateStatus(id, "published");
        // 发布时自动生成版本快照，版本号按日期 + 序号生成
        Long agentId = parseLong(id);
        String versionNo = generateVersionNo(agentId);
        // 将原 current 版本置为 history
        LambdaQueryWrapper<AgentVersion> currentWrapper = new LambdaQueryWrapper<>();
        currentWrapper.eq(AgentVersion::getAgentId, agentId);
        currentWrapper.eq(AgentVersion::getStatus, "current");
        List<AgentVersion> currentList = agentVersionMapper.selectList(currentWrapper);
        for (AgentVersion current : currentList) {
            current.setStatus("history");
            agentVersionMapper.updateById(current);
        }
        AgentVersion version = new AgentVersion();
        version.setAgentId(agentId);
        version.setVersion(versionNo);
        version.setRemark("发布上线自动生成");
        version.setStatus("current");
        version.setSnapshot(buildSnapshot(agentId));
        Long operatorId = StpUtil.getLoginIdAsLong();
        version.setOperatorId(operatorId);
        version.setOperator("用户" + operatorId);
        agentVersionMapper.insert(version);
        log.info("发布 Agent 完成 | id={} | version={}", id, versionNo);
    }

    @Override
    public void offlineAgent(String id) {
        log.info("下线 Agent | id={}", id);
        updateStatus(id, "offline");
        log.info("下线 Agent 完成 | id={}", id);
    }

    @Override
    public void testAgent(String id) {
        log.info("进入测试 Agent | id={}", id);
        AgentInfo agent = getAgentById(id);
        // 仅草稿与已下线状态可进入测试
        if (!"draft".equals(agent.getStatus()) && !"offline".equals(agent.getStatus())) {
            throw new ServiceException(400, "仅草稿或已下线状态的 Agent 可进入测试");
        }
        updateStatus(id, "testing");
        log.info("进入测试 Agent 完成 | id={}", id);
    }

    @Override
    public List<AgentVersionVO> listVersions(String agentId) {
        log.info("查询 Agent 版本列表 | agentId={}", agentId);
        Long longAgentId = parseLong(agentId);
        LambdaQueryWrapper<AgentVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentVersion::getAgentId, longAgentId);
        wrapper.orderByDesc(AgentVersion::getCreateTime);
        List<AgentVersion> versions = agentVersionMapper.selectList(wrapper);
        List<AgentVersionVO> voList = versions.stream().map(this::convertToVersionVO).collect(Collectors.toList());
        log.info("查询 Agent 版本列表完成 | agentId={} | size={}", agentId, voList.size());
        return voList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveVersion(AgentVersionSaveRequest request) {
        log.info("保存 Agent 版本 | request={}", request);
        if (StrUtil.isBlank(request.getAgentId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        if (StrUtil.isBlank(request.getVersion())) {
            throw new ServiceException(400, "版本号不能为空");
        }
        Long agentId = parseLong(request.getAgentId());
        // 校验版本号唯一
        LambdaQueryWrapper<AgentVersion> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(AgentVersion::getAgentId, agentId);
        existWrapper.eq(AgentVersion::getVersion, request.getVersion());
        Long existCount = agentVersionMapper.selectCount(existWrapper);
        if (existCount != null && existCount > 0) {
            throw new ServiceException(400, "版本号已存在");
        }
        // 将原 current 版本置为 history
        LambdaQueryWrapper<AgentVersion> currentWrapper = new LambdaQueryWrapper<>();
        currentWrapper.eq(AgentVersion::getAgentId, agentId);
        currentWrapper.eq(AgentVersion::getStatus, "current");
        List<AgentVersion> currentList = agentVersionMapper.selectList(currentWrapper);
        for (AgentVersion current : currentList) {
            current.setStatus("history");
            agentVersionMapper.updateById(current);
        }
        // 生成快照
        String snapshot = buildSnapshot(agentId);
        AgentVersion version = new AgentVersion();
        version.setAgentId(agentId);
        version.setVersion(request.getVersion());
        version.setRemark(request.getRemark());
        version.setStatus("current");
        version.setSnapshot(snapshot);
        // 操作人优先用前端传入，未传则从 Sa-Token 获取当前登录用户
        Long operatorId = StrUtil.isNotBlank(request.getOperatorId())
                ? parseLong(request.getOperatorId()) : StpUtil.getLoginIdAsLong();
        version.setOperatorId(operatorId);
        version.setOperator(StrUtil.isNotBlank(request.getOperator())
                ? request.getOperator() : "用户" + operatorId);
        agentVersionMapper.insert(version);
        log.info("保存 Agent 版本完成 | agentId={} | version={}", agentId, request.getVersion());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackVersion(AgentVersionRollbackRequest request) {
        log.info("回滚 Agent 版本 | request={}", request);
        if (StrUtil.isBlank(request.getAgentId()) || StrUtil.isBlank(request.getVersionId())) {
            throw new ServiceException(400, "Agent ID 与版本 ID 不能为空");
        }
        Long agentId = parseLong(request.getAgentId());
        Long versionId = parseLong(request.getVersionId());
        AgentVersion target = agentVersionMapper.selectById(versionId);
        if (target == null || !agentId.equals(target.getAgentId())) {
            throw new ServiceException(400, "版本不存在或不属于该 Agent");
        }
        // 将原 current 版本置为 history
        LambdaQueryWrapper<AgentVersion> currentWrapper = new LambdaQueryWrapper<>();
        currentWrapper.eq(AgentVersion::getAgentId, agentId);
        currentWrapper.eq(AgentVersion::getStatus, "current");
        List<AgentVersion> currentList = agentVersionMapper.selectList(currentWrapper);
        for (AgentVersion current : currentList) {
            current.setStatus("history");
            agentVersionMapper.updateById(current);
        }
        // 目标版本置为 current
        target.setStatus("current");
        agentVersionMapper.updateById(target);
        // 将 snapshot 中的配置覆盖回各配置表
        applySnapshot(agentId, target.getSnapshot());
        log.info("回滚 Agent 版本完成 | agentId={} | versionId={}", agentId, versionId);
    }

    @Override
    public AgentVersionCompareVO compareVersions(String baseVersionId, String targetVersionId) {
        log.info("对比 Agent 版本 | baseVersionId={} | targetVersionId={}", baseVersionId, targetVersionId);
        if (StrUtil.isBlank(baseVersionId) || StrUtil.isBlank(targetVersionId)) {
            throw new ServiceException(400, "基准版本与目标版本 ID 不能为空");
        }
        AgentVersion base = agentVersionMapper.selectById(parseLong(baseVersionId));
        AgentVersion target = agentVersionMapper.selectById(parseLong(targetVersionId));
        if (base == null || target == null) {
            throw new ServiceException(404, "版本不存在");
        }
        if (!base.getAgentId().equals(target.getAgentId())) {
            throw new ServiceException(400, "两个版本不属于同一个 Agent");
        }
        AgentVersionCompareVO vo = new AgentVersionCompareVO();
        vo.setBaseVersion(base.getVersion());
        vo.setTargetVersion(target.getVersion());
        Map<String, Object> baseJson = StrUtil.isBlank(base.getSnapshot()) ? new LinkedHashMap<>()
                : JSONUtil.parseObj(base.getSnapshot());
        Map<String, Object> targetJson = StrUtil.isBlank(target.getSnapshot()) ? new LinkedHashMap<>()
                : JSONUtil.parseObj(target.getSnapshot());
        List<VersionChangeVO> changes = new ArrayList<>();
        diffJson("", baseJson, targetJson, changes);
        vo.setChanges(changes);
        log.info("对比 Agent 版本完成 | 差异数={}", changes.size());
        return vo;
    }

    /**
     * 递归对比两个 JSON Map，收集字段级差异（added/removed/modified）。
     *
     * @param prefix  当前字段路径前缀
     * @param base    基准配置
     * @param target  目标配置
     * @param changes 差异收集器
     */
    private void diffJson(String prefix, Map<String, Object> base, Map<String, Object> target,
                          List<VersionChangeVO> changes) {
        // 目标中新增的字段
        for (Map.Entry<String, Object> entry : target.entrySet()) {
            String key = entry.getKey();
            String field = prefix.isEmpty() ? key : prefix + "." + key;
            if (!base.containsKey(key)) {
                changes.add(buildChange("added", field, null, stringify(entry.getValue())));
                continue;
            }
            Object baseVal = base.get(key);
            Object targetVal = entry.getValue();
            if (baseVal instanceof Map && targetVal instanceof Map) {
                diffJson(field, castMap(baseVal), castMap(targetVal), changes);
            } else if (!java.util.Objects.equals(baseVal, targetVal)) {
                changes.add(buildChange("modified", field, stringify(baseVal), stringify(targetVal)));
            }
        }
        // 基准中已删除的字段
        for (String key : base.keySet()) {
            if (target.containsKey(key)) {
                continue;
            }
            String field = prefix.isEmpty() ? key : prefix + "." + key;
            changes.add(buildChange("removed", field, stringify(base.get(key)), null));
        }
    }

    private VersionChangeVO buildChange(String changeType, String field, String baseValue, String targetValue) {
        VersionChangeVO change = new VersionChangeVO();
        change.setChangeType(changeType);
        change.setField(field);
        change.setBaseValue(baseValue);
        change.setTargetValue(targetValue);
        return change;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object value) {
        return (Map<String, Object>) value;
    }

    private String stringify(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        return JSONUtil.toJsonStr(value);
    }

    // ==================== 内部方法 ====================

    private AgentInfo getAgentById(String id) {
        Long longId = parseLong(id);
        AgentInfo agent = agentInfoMapper.selectById(longId);
        if (agent == null) {
            throw new ServiceException(404, "Agent 不存在");
        }
        return agent;
    }

    private void updateStatus(String id, String status) {
        AgentInfo agent = getAgentById(id);
        agent.setStatus(status);
        agentInfoMapper.updateById(agent);
    }

    /**
     * 生成版本号：vyyyyMMdd-序号（序号按当日已有版本数 +1）
     */
    private String generateVersionNo(Long agentId) {
        String datePart = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
        LambdaQueryWrapper<AgentVersion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentVersion::getAgentId, agentId);
        wrapper.likeRight(AgentVersion::getVersion, "v" + datePart);
        Long count = agentVersionMapper.selectCount(wrapper);
        int seq = count == null ? 1 : count.intValue() + 1;
        return "v" + datePart + "-" + seq;
    }

    private AgentAbilityConfig getAbilityConfigByAgentId(Long agentId) {
        LambdaQueryWrapper<AgentAbilityConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentAbilityConfig::getAgentId, agentId);
        AgentAbilityConfig config = agentAbilityConfigMapper.selectOne(wrapper);
        if (config == null) {
            config = new AgentAbilityConfig();
            config.setKnowledgeIds("[]");
            config.setPluginIds("[]");
        }
        return config;
    }

    private AgentRoleConfig getRoleConfigByAgentId(Long agentId) {
        LambdaQueryWrapper<AgentRoleConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentRoleConfig::getAgentId, agentId);
        AgentRoleConfig config = agentRoleConfigMapper.selectOne(wrapper);
        if (config == null) {
            config = new AgentRoleConfig();
        }
        return config;
    }

    private AgentParamConfig getParamConfigByAgentId(Long agentId) {
        LambdaQueryWrapper<AgentParamConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentParamConfig::getAgentId, agentId);
        AgentParamConfig config = agentParamConfigMapper.selectOne(wrapper);
        if (config == null) {
            config = new AgentParamConfig();
        }
        return config;
    }

    private String buildSnapshot(Long agentId) {
        java.util.Map<String, Object> snapshot = new java.util.HashMap<>();
        AgentRoleConfig roleConfig;
        LambdaQueryWrapper<AgentRoleConfig> roleWrapper = new LambdaQueryWrapper<>();
        roleWrapper.eq(AgentRoleConfig::getAgentId, agentId);
        roleConfig = agentRoleConfigMapper.selectOne(roleWrapper);
        snapshot.put("roleConfig", roleConfig);
        snapshot.put("abilityConfig", getAbilityConfigByAgentId(agentId));
        LambdaQueryWrapper<AgentParamConfig> paramWrapper = new LambdaQueryWrapper<>();
        paramWrapper.eq(AgentParamConfig::getAgentId, agentId);
        AgentParamConfig paramConfig = agentParamConfigMapper.selectOne(paramWrapper);
        snapshot.put("paramConfig", paramConfig);
        return JSONUtil.toJsonStr(snapshot);
    }

    /**
     * 将快照中的配置覆盖回各配置表，实现真正的版本回滚。
     * snapshot 结构：{"roleConfig":{...}, "abilityConfig":{...}, "paramConfig":{...}}
     */
    private void applySnapshot(Long agentId, String snapshot) {
        if (StrUtil.isBlank(snapshot)) {
            log.warn("快照为空，跳过配置回滚 | agentId={}", agentId);
            return;
        }
        try {
            cn.hutool.json.JSONObject json = JSONUtil.parseObj(snapshot);
            // 回滚角色配置
            AgentRoleConfig roleConfig = getRoleConfigByAgentId(agentId);
            cn.hutool.json.JSONObject roleJson = json.getJSONObject("roleConfig");
            if (roleJson != null) {
                if (roleJson.getStr("rolePrompt") != null) {
                    roleConfig.setRolePrompt(roleJson.getStr("rolePrompt"));
                }
                if (roleJson.getStr("personality") != null) {
                    roleConfig.setPersonality(roleJson.getStr("personality"));
                }
                if (roleJson.getStr("rules") != null) {
                    roleConfig.setRules(roleJson.getStr("rules"));
                }
                if (roleJson.getStr("forbidden") != null) {
                    roleConfig.setForbidden(roleJson.getStr("forbidden"));
                }
                agentRoleConfigMapper.updateById(roleConfig);
            }
            // 回滚能力配置
            AgentAbilityConfig abilityConfig = getAbilityConfigByAgentId(agentId);
            cn.hutool.json.JSONObject abilityJson = json.getJSONObject("abilityConfig");
            if (abilityJson != null) {
                if (abilityJson.getStr("knowledgeIds") != null) {
                    abilityConfig.setKnowledgeIds(abilityJson.getStr("knowledgeIds"));
                }
                if (abilityJson.getStr("pluginIds") != null) {
                    abilityConfig.setPluginIds(abilityJson.getStr("pluginIds"));
                }
                if (abilityJson.getInt("memoryEnabled") != null) {
                    abilityConfig.setMemoryEnabled(abilityJson.getInt("memoryEnabled"));
                }
                if (abilityJson.getInt("memoryDuration") != null) {
                    abilityConfig.setMemoryDuration(abilityJson.getInt("memoryDuration"));
                }
                if (abilityJson.getInt("sensitiveFilter") != null) {
                    abilityConfig.setSensitiveFilter(abilityJson.getInt("sensitiveFilter"));
                }
                if (abilityJson.getStr("bizScope") != null) {
                    abilityConfig.setBizScope(abilityJson.getStr("bizScope"));
                }
                agentAbilityConfigMapper.updateById(abilityConfig);
            }
            // 回滚参数配置
            AgentParamConfig paramConfig = getParamConfigByAgentId(agentId);
            cn.hutool.json.JSONObject paramJson = json.getJSONObject("paramConfig");
            if (paramJson != null) {
                if (paramJson.getLong("modelId") != null) {
                    paramConfig.setModelId(paramJson.getLong("modelId"));
                }
                if (paramJson.getInt("maxReply") != null) {
                    paramConfig.setMaxReply(paramJson.getInt("maxReply"));
                }
                if (paramJson.getInt("timeoutSec") != null) {
                    paramConfig.setTimeoutSec(paramJson.getInt("timeoutSec"));
                }
                if (paramJson.getInt("memoryRounds") != null) {
                    paramConfig.setMemoryRounds(paramJson.getInt("memoryRounds"));
                }
                if (paramJson.getBigDecimal("temperature") != null) {
                    paramConfig.setTemperature(paramJson.getBigDecimal("temperature"));
                }
                agentParamConfigMapper.updateById(paramConfig);
            }
            log.info("快照配置回滚完成 | agentId={}", agentId);
        } catch (Exception e) {
            log.error("快照配置回滚失败 | agentId={} | error={}", agentId, e.getMessage(), e);
            throw new ServiceException(500, "版本回滚失败：快照解析异常");
        }
    }

    private AgentVO convertToVO(AgentInfo agent) {
        AgentVO vo = new AgentVO();
        vo.setId(String.valueOf(agent.getId()));
        vo.setName(agent.getName());
        vo.setAvatar(agent.getAvatar());
        vo.setScene(agent.getScene());
        vo.setDescription(agent.getDescription());
        vo.setTags(parseStrList(agent.getTags()));
        vo.setStatus(agent.getStatus());
        vo.setModelId(agent.getModelId() == null ? null : String.valueOf(agent.getModelId()));
        vo.setCallCount(agent.getCallCount());
        vo.setSuccessRate(agent.getSuccessRate());
        vo.setAvgLatency(agent.getAvgLatency());
        vo.setTeamId(agent.getTeamId() == null ? null : String.valueOf(agent.getTeamId()));
        vo.setCreatorId(agent.getCreatorId() == null ? null : String.valueOf(agent.getCreatorId()));
        vo.setCreateTime(agent.getCreateTime());
        vo.setUpdateTime(agent.getUpdateTime());
        vo.setKnowledgeIds(Collections.emptyList());
        vo.setPluginIds(Collections.emptyList());
        return vo;
    }

    private AgentVersionVO convertToVersionVO(AgentVersion version) {
        AgentVersionVO vo = new AgentVersionVO();
        vo.setId(String.valueOf(version.getId()));
        vo.setAgentId(String.valueOf(version.getAgentId()));
        vo.setVersion(version.getVersion());
        vo.setRemark(version.getRemark());
        vo.setStatus(version.getStatus());
        vo.setSnapshot(version.getSnapshot());
        vo.setOperatorId(version.getOperatorId() == null ? null : String.valueOf(version.getOperatorId()));
        vo.setOperator(version.getOperator());
        vo.setCreateTime(version.getCreateTime());
        return vo;
    }

    /**
     * JSON 字符串转 String 列表（如 tags: ["办公","文档"]）
     */
    private List<String> parseStrList(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.toList(json, String.class);
        } catch (Exception e) {
            log.warn("解析 JSON 字符串列表失败 | json={}", json, e);
            return Collections.emptyList();
        }
    }

    /**
     * JSON 字符串转 ID 列表（Long -> String）
     */
    private List<String> parseIdList(String json) {
        if (StrUtil.isBlank(json)) {
            return new ArrayList<>();
        }
        try {
            List<Long> longList = JSONUtil.toList(json, Long.class);
            return longList.stream().map(String::valueOf).collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("解析 JSON ID 列表失败 | json={}", json, e);
            return new ArrayList<>();
        }
    }

    private String toJsonStr(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        return JSONUtil.toJsonStr(list);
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
