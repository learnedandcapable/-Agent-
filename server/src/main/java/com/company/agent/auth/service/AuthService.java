package com.company.agent.auth.service;

import com.company.agent.auth.dto.LoginDTO;
import com.company.agent.auth.vo.LoginVO;
import com.company.agent.auth.vo.UserInfoVO;

import java.util.List;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 登录
     */
    LoginVO login(LoginDTO dto, String loginIp);

    /**
     * 退出登录
     */
    void logout();

    /**
     * 获取当前登录用户信息
     */
    UserInfoVO currentUserInfo();

    /**
     * 获取当前登录用户权限列表
     */
    List<String> currentPermissions();
}
