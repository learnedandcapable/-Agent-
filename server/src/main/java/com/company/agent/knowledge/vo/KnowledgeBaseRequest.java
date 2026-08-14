package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 知识库新建/编辑请求对象
 */
@Data
public class KnowledgeBaseRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID（编辑时必填） */
    private String id;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 切片大小 */
    private Integer chunkSize;

    /** 重叠字符数 */
    private Integer overlap;

    /** Top K */
    private Integer topK;

    /** 相似度阈值 */
    private BigDecimal similarityThreshold;

    /** 向量化模型 ID */
    private String embeddingModelId;

    /** 团队 ID */
    private String teamId;

    /** 创建人 ID */
    private String creatorId;
}
