package com.company.agent.system.role.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 角色权限配置入参
 */
@Data
public class RolePermissionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色ID */
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    /** 权限ID列表 */
    @NotEmpty(message = "权限不能为空")
    private List<Long> permissionIds;
}
