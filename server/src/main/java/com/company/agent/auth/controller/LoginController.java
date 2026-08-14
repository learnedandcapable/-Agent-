package com.company.agent.auth.controller;

import com.company.agent.auth.dto.LoginDTO;
import com.company.agent.auth.service.AuthService;
import com.company.agent.auth.vo.LoginVO;
import com.company.agent.auth.vo.UserInfoVO;
import com.company.agent.common.api.ApiResult;
import com.company.agent.common.util.OperationLogHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 登录/认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class LoginController {

    @Resource
    private AuthService authService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 登录
     */
    @PostMapping("/login")
    public ApiResult<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        String ip = getClientIp(request);
        LoginVO vo = authService.login(dto, ip);
        operationLogHelper.log("认证管理", "登录", dto.getUsername());
        return ApiResult.success(vo);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public ApiResult<Void> logout() {
        operationLogHelper.log("认证管理", "退出登录", "logout");
        authService.logout();
        return ApiResult.success();
    }

    /**
     * 当前用户信息
     */
    @GetMapping("/user/info")
    public ApiResult<UserInfoVO> currentUserInfo() {
        UserInfoVO vo = authService.currentUserInfo();
        return ApiResult.success(vo);
    }

    /**
     * 当前用户权限列表
     */
    @GetMapping("/user/permissions")
    public ApiResult<List<String>> currentPermissions() {
        List<String> permissions = authService.currentPermissions();
        return ApiResult.success(permissions);
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
