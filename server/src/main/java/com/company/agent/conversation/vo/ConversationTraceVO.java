package com.company.agent.conversation.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会话执行轨迹视图对象
 */
@Data
public class ConversationTraceVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 会话 ID */
    private String conversationId;

    /** 消息 ID */
    private String messageId;

    /** 节点 ID */
    private String nodeId;

    /** 节点类型 */
    private String nodeType;

    /** 节点标签 */
    private String nodeLabel;

    /** 输入 */
    private String input;

    /** 输出 */
    private String output;

    /** 状态 */
    private String status;

    /** 耗时（ms） */
    private Integer latency;

    /** 时间戳 */
    private LocalDateTime timestamp;
}
