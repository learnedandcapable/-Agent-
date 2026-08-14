package com.company.agent.knowledge.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 知识库切片实体（该表无 delete_flag，不继承 BaseEntity）
 */
@Data
@TableName("knowledge_slice")
public class KnowledgeSlice implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 知识库 ID */
    private Long kbId;

    /** 文件 ID */
    private Long fileId;

    /** 切片内容 */
    private String content;

    /** token 数 */
    private Integer tokens;

    /** 向量化状态：pending/done/error */
    private String vectorStatus;

    /** 向量 ID */
    private String vectorId;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
