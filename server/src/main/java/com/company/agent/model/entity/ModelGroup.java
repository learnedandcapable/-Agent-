package com.company.agent.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 模型分组实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("model_group")
public class ModelGroup extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;
}
