package com.company.agent.system.team.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 团队视图对象
 */
@Data
public class TeamVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 团队ID */
    private Long id;

    /** 团队名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 成员数量 */
    private Long memberCount;

    /** 创建时间 */
    private LocalDateTime createTime;
}
