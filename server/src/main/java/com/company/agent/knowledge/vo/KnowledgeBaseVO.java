package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 知识库视图对象
 * ID 统一为 String 类型，避免 JS 精度问题
 */
@Data
public class KnowledgeBaseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 文件数 */
    private Integer fileCount;

    /** 切片数 */
    private Integer sliceCount;

    /** 状态 */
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
    private String embeddingModelId;

    /** 团队 ID */
    private String teamId;

    /** 创建人 ID */
    private String creatorId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
