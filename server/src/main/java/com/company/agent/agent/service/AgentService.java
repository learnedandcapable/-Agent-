package com.company.agent.agent.service;

import com.company.agent.agent.vo.AgentPageQuery;
import com.company.agent.agent.vo.AgentRequest;
import com.company.agent.agent.vo.AgentTemplateVO;
import com.company.agent.agent.vo.AgentVersionCompareVO;
import com.company.agent.agent.vo.AgentVersionRollbackRequest;
import com.company.agent.agent.vo.AgentVersionSaveRequest;
import com.company.agent.agent.vo.AgentVersionVO;
import com.company.agent.agent.vo.AgentVO;
import com.company.agent.common.api.PageResult;

import java.util.List;

/**
 * Agent 服务接口
 */
public interface AgentService {

    /**
     * 分页查询 Agent 列表
     */
    PageResult<AgentVO> pageAgents(AgentPageQuery query);

    /**
     * 查询模板列表（模板预置）
     */
    List<AgentTemplateVO> listTemplates();

    /**
     * 查询 Agent 详情（聚合角色配置、能力配置、参数配置）
     */
    AgentVO getAgentDetail(String id);

    /**
     * 新建 Agent（同时初始化三张配置表）
     */
    String createAgent(AgentRequest request);

    /**
     * 更新 Agent 基础信息
     */
    void updateAgent(AgentRequest request);

    /**
     * 删除 Agent（逻辑删除）
     */
    void deleteAgent(String id);

    /**
     * 发布 Agent
     */
    void publishAgent(String id);

    /**
     * 下线 Agent
     */
    void offlineAgent(String id);

    /**
     * 进入测试状态（测试中）
     */
    void testAgent(String id);

    /**
     * 查询 Agent 版本列表
     */
    List<AgentVersionVO> listVersions(String agentId);

    /**
     * 保存版本（snapshot 存当前配置 JSON）
     */
    void saveVersion(AgentVersionSaveRequest request);

    /**
     * 回滚版本
     */
    void rollbackVersion(AgentVersionRollbackRequest request);

    /**
     * 对比两个版本的配置差异
     *
     * @param baseVersionId 基准版本 ID（旧版本）
     * @param targetVersionId 目标版本 ID（新版本，一般为当前版本）
     */
    AgentVersionCompareVO compareVersions(String baseVersionId, String targetVersionId);
}
