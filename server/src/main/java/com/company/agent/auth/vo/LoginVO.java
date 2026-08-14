package com.company.agent.auth.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登录返回
 */
@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Token */
    private String token;

    /** 用户信息 */
    private UserInfoVO userInfo;

    /** 权限标识列表 */
    private List<String> permissions;
}
