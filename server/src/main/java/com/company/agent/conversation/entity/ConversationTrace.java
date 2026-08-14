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
 * 会话执行轨迹实体（无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("conversation_trace")
public class ConversationTrace implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 会话 ID */
    private Long conversationId;

    /** 消息 ID */
    private Long messageId;

    /** 节点 ID */
    private String nodeId;

    /** 节点类型：start/knowledge/llm/tool/end */
    private String nodeType;

    /** 节点标签 */
    private String nodeLabel;

    /** 输入（JSON 字符串） */
    private String input;

    /** 输出（JSON 字符串） */
    private String output;

    /** 状态：success/fail/skipped */
    private String status;

    /** 耗时（ms） */
    private Integer latency;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
