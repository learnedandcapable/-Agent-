package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * Agent 记忆保存请求
 */
@Data
public class AgentMemoryRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID（更新时必填） */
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

    /** 记忆保存时长（天），长期记忆归档时用于计算过期时间 */
    private Integer durationDays;
}
