package com.company.agent.system.team.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 团队请求对象
 */
@Data
public class TeamRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 团队ID（编辑时必传） */
    private Long id;

    /** 团队名称 */
    private String name;

    /** 描述 */
    private String description;
}
