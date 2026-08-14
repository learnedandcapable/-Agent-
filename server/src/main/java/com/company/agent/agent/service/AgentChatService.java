package com.company.agent.agent.service;

import com.company.agent.agent.vo.AgentChatRequest;
import com.company.agent.agent.vo.AgentChatVO;

/**
 * Agent 对话调试服务接口
 * 提供模拟的 Agent 对话调试能力
 */
public interface AgentChatService {

    /**
     * Agent 对话调试，返回模拟回复、工具调用、知识引用及执行轨迹
     */
    AgentChatVO chat(AgentChatRequest request);
}
