package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent 记忆视图对象
 */
@Data
public class AgentMemoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    private String id;

    /** Agent ID */
    private String agentId;

    /** 记忆类型：short 短期 / long 长期 */
    private String type;

    /** 记忆内容 */
    private String content;

    /** 关键词列表 */
    private List<String> keywords;

    /** 记忆摘要 */
    private String summary;

    /** 重要程度（1-5） */
    private Integer importance;

    /** 过期时间 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
