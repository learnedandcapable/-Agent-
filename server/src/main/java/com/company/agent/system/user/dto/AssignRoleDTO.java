package com.company.agent.system.user.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 分配角色入参
 */
@Data
public class AssignRoleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /** 角色ID列表 */
    @NotEmpty(message = "角色不能为空")
    private List<Long> roleIds;
}
