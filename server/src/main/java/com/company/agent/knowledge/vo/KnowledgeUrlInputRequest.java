package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 录入网页链接请求
 */
@Data
public class KnowledgeUrlInputRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 知识库 ID */
    private String kbId;

    /** 文件名称 */
    private String name;

    /** 网页链接 */
    private String url;
}
