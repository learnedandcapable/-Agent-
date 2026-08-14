package com.company.agent.conversation.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会话实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("conversation")
public class Conversation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** Agent ID */
    private Long agentId;

    /** Agent 名称（冗余字段，列表展示用） */
    private String agentName;

    /** 用户 ID */
    private Long userId;

    /** 用户名 */
    private String userName;

    /** 消息数 */
    private Integer messageCount;

    /** 状态：active/archived */
    private String status;

    /** 是否标注：0 未标注 / 1 已标注 */
    private Integer marked;

    /** 标注类型：invalid(无效回复)/wrong(错误回复)/other(其他) */
    private String markType;

    /** 标注原因 */
    private String markReason;

    /** 满意度（1-5 分） */
    private BigDecimal satisfaction;
}
