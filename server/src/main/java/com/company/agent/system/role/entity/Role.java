package com.company.agent.system.role.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("role")
public class Role extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 角色编码 */
    private String code;

    /** 角色名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 数据范围 all/team/self */
    private String dataScope;
}
