package com.company.agent.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Agent 记忆实体（短期会话记忆 / 长期归档记忆）
 */
@Data
@TableName("agent_memory")
public class AgentMemory implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** Agent ID */
    private Long agentId;

    /** 用户 ID */
    private Long userId;

    /** 记忆类型：short 短期 / long 长期 */
    private String type;

    /** 记忆内容 */
    private String content;

    /** 关键词（JSON 数组字符串） */
    private String keywords;

    /** 记忆摘要 */
    private String summary;

    /** 重要程度（1-5） */
    private Integer importance;

    /** 过期时间（长期记忆归档后到期自动清理） */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 删除标志（逻辑删除） */
    private Integer deleteFlag;
}
