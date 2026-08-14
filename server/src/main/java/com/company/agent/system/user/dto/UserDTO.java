package com.company.agent.system.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 用户新建/编辑入参
 */
@Data
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID（编辑时必填） */
    private Long id;

    /** 用户名 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 密码（新建时必填） */
    private String password;

    /** 昵称 */
    @NotBlank(message = "昵称不能为空")
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 团队ID */
    private Long teamId;

    /** 状态 enabled/disabled */
    private String status;

    /** 角色ID */
    @NotNull(message = "角色不能为空")
    private Long roleId;
}
