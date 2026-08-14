package com.company.agent.auth.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 当前登录用户信息
 */
@Data
public class UserInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 头像URL */
    private String avatar;

    /** 角色编码 */
    private String roleCode;

    /** 角色名称 */
    private String roleName;

    /** 团队ID */
    private Long teamId;

    /** 团队名称 */
    private String teamName;
}
