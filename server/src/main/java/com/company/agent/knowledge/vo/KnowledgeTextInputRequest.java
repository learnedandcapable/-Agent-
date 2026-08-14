package com.company.agent.knowledge.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 手动录入文本请求
 */
@Data
public class KnowledgeTextInputRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 知识库 ID */
    private String kbId;

    /** 文件名称 */
    private String name;

    /** 文本内容 */
    private String content;
}
