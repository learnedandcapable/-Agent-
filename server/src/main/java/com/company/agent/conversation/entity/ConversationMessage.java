package com.company.agent.conversation.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会话消息实体（无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("conversation_message")
public class ConversationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 会话 ID */
    private Long conversationId;

    /** 角色：user/assistant/system/tool */
    private String role;

    /** 消息内容 */
    private String content;

    /** 工具调用记录（JSON 字符串） */
    private String toolCalls;

    /** 知识库引用（JSON 字符串） */
    private String knowledgeRefs;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
