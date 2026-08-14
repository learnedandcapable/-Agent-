package com.company.agent.system.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_info")
public class UserInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 用户名 */
    private String username;

    /** 密码（BCrypt 加密） */
    private String password;

    /** 昵称 */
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

    /** 最近登录时间 */
    private LocalDateTime lastLoginTime;

    /** 最近登录IP */
    private String lastLoginIp;
}
