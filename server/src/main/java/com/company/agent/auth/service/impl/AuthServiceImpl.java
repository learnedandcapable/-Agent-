package com.company.agent.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.auth.dto.LoginDTO;
import com.company.agent.auth.service.AuthService;
import com.company.agent.auth.vo.LoginVO;
import com.company.agent.auth.vo.UserInfoVO;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.system.role.entity.Role;
import com.company.agent.system.role.entity.UserRole;
import com.company.agent.system.role.mapper.RoleMapper;
import com.company.agent.system.role.mapper.UserRoleMapper;
import com.company.agent.system.team.entity.Team;
import com.company.agent.system.team.mapper.TeamMapper;
import com.company.agent.system.user.entity.UserInfo;
import com.company.agent.system.user.mapper.UserInfoMapper;
import com.company.agent.system.user.service.UserInfoService;
import com.company.agent.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 认证服务实现
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private static final String STATUS_DISABLED = "disabled";

    /** 安全配置分类 */
    private static final String CONFIG_CATEGORY_SECURITY = "security";

    /** 会话超时配置键（单位：分钟） */
    private static final String CONFIG_KEY_SESSION_TIMEOUT = "sessionTimeout";

    /** 默认会话超时（分钟），对应 Sa-Token 静态配置 30 天的上限控制 */
    private static final int DEFAULT_SESSION_TIMEOUT_MINUTES = 120;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private TeamMapper teamMapper;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private SystemConfigService systemConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO login(LoginDTO dto, String loginIp) {
        log.info("用户登录 | username={}", dto.getUsername());
        // 根据用户名查询（已自动过滤 delete_flag）
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getUsername, dto.getUsername());
        UserInfo user = userInfoMapper.selectOne(wrapper);
        if (user == null) {
            log.warn("用户登录失败，用户不存在 | username={}", dto.getUsername());
            throw new ServiceException(401, "用户名或密码错误");
        }
        // 校验密码（支持 BCrypt 与明文两种模式，明文仅用于联调阶段）
        String storedPwd = user.getPassword();
        boolean pwdOk = BCrypt.checkpw(dto.getPassword(), storedPwd)
                || dto.getPassword().equals(storedPwd);
        if (!pwdOk) {
            log.warn("用户登录失败，密码错误 | username={}", dto.getUsername());
            throw new ServiceException(401, "用户名或密码错误");
        }
        // 校验状态
        if (STATUS_DISABLED.equals(user.getStatus())) {
            log.warn("用户登录失败，账号已被禁用 | username={}", dto.getUsername());
            throw new ServiceException(403, "账号已被禁用");
        }

        // 更新最近登录时间/IP
        UserInfo update = new UserInfo();
        update.setId(user.getId());
        update.setLastLoginTime(LocalDateTime.now());
        update.setLastLoginIp(loginIp);
        userInfoMapper.updateById(update);

        // Sa-Token 签发（会话超时读取系统安全配置，单位分钟转秒）
        int timeoutMinutes = systemConfigService.getConfigInt(
                CONFIG_CATEGORY_SECURITY, CONFIG_KEY_SESSION_TIMEOUT, DEFAULT_SESSION_TIMEOUT_MINUTES);
        int timeoutSeconds = Math.max(timeoutMinutes, 1) * 60;
        StpUtil.login(user.getId(), timeoutSeconds);
        String token = StpUtil.getTokenValue();
        log.info("用户登录成功 | userId={} | token={} | sessionTimeout={}min", user.getId(), token, timeoutMinutes);

        // 组装 userInfo
        UserInfoVO userInfoVO = buildUserInfoVO(user);

        // 组装 permissions
        List<String> permissions = userInfoService.listPermissionKeys(user.getId());

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserInfo(userInfoVO);
        vo.setPermissions(permissions);
        return vo;
    }

    @Override
    public void logout() {
        Object loginId = StpUtil.getLoginIdDefaultNull();
        log.info("用户退出登录 | userId={}", loginId);
        StpUtil.logout();
    }

    @Override
    public UserInfoVO currentUserInfo() {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("查询当前用户信息 | userId={}", userId);
        UserInfo user = userInfoMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        return buildUserInfoVO(user);
    }

    @Override
    public List<String> currentPermissions() {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("查询当前用户权限 | userId={}", userId);
        return userInfoService.listPermissionKeys(userId);
    }

    /**
     * 组装 UserInfoVO（包含 roleName、teamName、roleCode）
     */
    private UserInfoVO buildUserInfoVO(UserInfo user) {
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTeamId(user.getTeamId());

        // 角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, user.getId());
        List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);
        if (!userRoles.isEmpty()) {
            Role role = roleMapper.selectById(userRoles.get(0).getRoleId());
            if (role != null) {
                vo.setRoleCode(role.getCode());
                vo.setRoleName(role.getName());
            }
        }

        // 团队
        if (user.getTeamId() != null) {
            Team team = teamMapper.selectById(user.getTeamId());
            if (team != null) {
                vo.setTeamName(team.getName());
            }
        }
        return vo;
    }
}
