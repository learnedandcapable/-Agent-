package com.company.agent.system.role.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 角色新建/编辑入参
 */
@Data
public class RoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色ID（编辑时必填） */
    private Long id;

    /** 角色编码 */
    @NotBlank(message = "角色编码不能为空")
    private String code;

    /** 角色名称 */
    @NotBlank(message = "角色名称不能为空")
    private String name;

    /** 描述 */
    private String description;

    /** 数据范围 all/team/self */
    private String dataScope;
}
