package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * Agent 对话调试请求对象
 */
@Data
public class AgentChatRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 关联 Agent ID */
    private String agentId;

    /** 用户消息内容 */
    private String message;

    /** 历史对话列表 */
    private List<ChatMessage> history;

    /**
     * 历史对话消息
     */
    @Data
    public static class ChatMessage implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 角色：user/assistant */
        private String role;

        /** 消息内容 */
        private String content;
    }
}
