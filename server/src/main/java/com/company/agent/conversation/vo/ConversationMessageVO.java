package com.company.agent.conversation.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话消息视图对象
 * toolCalls/knowledgeRefs 保持 String 类型（前端直接展示 JSON）
 */
@Data
public class ConversationMessageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 会话 ID */
    private String conversationId;

    /** 角色：user/assistant/system/tool */
    private String role;

    /** 消息内容 */
    private String content;

    /** 工具调用记录（JSON 字符串，前端直接展示） */
    private String toolCalls;

    /** 知识库引用（JSON 字符串，前端直接展示） */
    private String knowledgeRefs;

    /** 时间戳（create_time） */
    private LocalDateTime timestamp;

    /** 该消息关联的执行轨迹（按 messageId 聚合） */
    private List<ConversationTraceVO> trace;
}
