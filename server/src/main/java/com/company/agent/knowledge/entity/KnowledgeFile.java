package com.company.agent.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库文件实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_file")
public class KnowledgeFile extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 知识库 ID */
    private Long kbId;

    /** 文件名 */
    private String name;

    /** 文件类型 */
    private String type;

    /** 文件大小（字节） */
    private Long size;

    /** 文件原始内容（文本） */
    private String content;

    /** 存储地址 */
    private String storageUrl;

    /** 切片数 */
    private Integer sliceCount;

    /** 状态：pending/parsing/ready/error */
    private String status;

    /** 错误信息 */
    private String errorMsg;
}
