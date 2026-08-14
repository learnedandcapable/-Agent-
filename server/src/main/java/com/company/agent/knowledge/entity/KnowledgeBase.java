package com.company.agent.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 知识库实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_base")
public class KnowledgeBase extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 文件数 */
    private Integer fileCount;

    /** 切片数 */
    private Integer sliceCount;

    /** 状态：idle/indexing/ready/error */
    private String status;

    /** 切片大小 */
    private Integer chunkSize;

    /** 重叠字符数 */
    private Integer overlap;

    /** Top K */
    private Integer topK;

    /** 相似度阈值 */
    private BigDecimal similarityThreshold;

    /** 向量化模型 ID */
    private Long embeddingModelId;

    /** 团队 ID */
    private Long teamId;

    /** 创建人 ID */
    private Long creatorId;
}
