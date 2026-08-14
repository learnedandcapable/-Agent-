package com.company.agent.agent.service;

import com.company.agent.agent.vo.AgentMemoryRequest;
import com.company.agent.agent.vo.AgentMemoryVO;

import java.util.List;

/**
 * Agent 记忆服务接口
 */
public interface AgentMemoryService {

    /**
     * 保存记忆（新增或更新）
     */
    String saveMemory(AgentMemoryRequest request);

    /**
     * 查询 Agent 记忆列表
     *
     * @param agentId Agent ID
     * @param type    记忆类型，不传或 all 表示全部
     */
    List<AgentMemoryVO> listMemories(String agentId, String type);

    /**
     * 删除记忆（逻辑删除）
     */
    void deleteMemory(String id);

    /**
     * 批量删除记忆
     */
    void batchDeleteMemories(List<String> ids);

    /**
     * 清理过期记忆（定时任务调用）
     *
     * @return 清理条数
     */
    int cleanExpiredMemories();
}
