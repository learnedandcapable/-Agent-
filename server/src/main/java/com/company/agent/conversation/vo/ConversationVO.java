package com.company.agent.conversation.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会话视图对象
 * 前端约定 ID 统一为 String 类型，避免 JS 精度问题
 */
@Data
public class ConversationVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** Agent ID */
    private String agentId;

    /** Agent 名称 */
    private String agentName;

    /** Agent 头像 */
    private String agentAvatar;

    /** 用户 ID */
    private String userId;

    /** 用户名 */
    private String userName;

    /** 消息数 */
    private Integer messageCount;

    /** 状态：active/archived */
    private String status;

    /** 是否标注 */
    private Boolean marked;

    /** 标注类型：invalid(无效回复)/wrong(错误回复)/other(其他) */
    private String markType;

    /** 标注原因 */
    private String markReason;

    /** 满意度 */
    private BigDecimal satisfaction;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 最后消息时间（update_time） */
    private LocalDateTime lastTime;
}
