package com.company.agent.system.team.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 团队实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("team")
public class Team extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 团队名称 */
    private String name;

    /** 描述 */
    private String description;
}
