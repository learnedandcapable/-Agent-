package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 知识库检索测试请求
 */
@Data
public class KnowledgeRetrievalRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 知识库 ID */
    private String kbId;

    /** 查询文本 */
    private String query;
}
