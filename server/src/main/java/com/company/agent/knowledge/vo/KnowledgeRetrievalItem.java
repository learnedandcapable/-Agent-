package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 知识库检索测试结果项
 */
@Data
public class KnowledgeRetrievalItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 切片 ID */
    private String sliceId;

    /** 内容 */
    private String content;

    /** 相似度得分 */
    private BigDecimal score;
}
