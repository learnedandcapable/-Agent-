package com.company.agent.agent.service;

import com.company.agent.agent.vo.WorkflowDebugRequest;
import com.company.agent.agent.vo.WorkflowDebugTraceVO;
import com.company.agent.agent.vo.WorkflowSaveRequest;

import java.util.List;

/**
 * Agent 工作流服务接口
 * 提供工作流保存、查询与调试能力
 */
public interface AgentWorkflowService {

    /**
     * 保存工作流（存在则更新，不存在则新建）
     */
    void saveWorkflow(WorkflowSaveRequest request);

    /**
     * 查询指定 Agent 的工作流配置
     */
    WorkflowSaveRequest getWorkflow(String agentId);

    /**
     * 调试工作流，返回模拟执行轨迹
     */
    List<WorkflowDebugTraceVO> debugWorkflow(WorkflowDebugRequest request);
}
