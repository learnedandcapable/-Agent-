package com.company.agent.system.user.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.system.permission.entity.Permission;
import com.company.agent.system.permission.mapper.PermissionMapper;
import com.company.agent.system.role.entity.Role;
import com.company.agent.system.role.entity.RolePermission;
import com.company.agent.system.role.entity.UserRole;
import com.company.agent.system.role.mapper.RoleMapper;
import com.company.agent.system.role.mapper.RolePermissionMapper;
import com.company.agent.system.role.mapper.UserRoleMapper;
import com.company.agent.system.team.entity.Team;
import com.company.agent.system.team.mapper.TeamMapper;
import com.company.agent.system.user.dto.AssignRoleDTO;
import com.company.agent.system.user.dto.UserDTO;
import com.company.agent.system.user.entity.UserInfo;
import com.company.agent.system.user.mapper.UserInfoMapper;
import com.company.agent.system.user.service.UserInfoService;
import com.company.agent.system.user.vo.UserVO;
import com.company.agent.system.config.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserInfoServiceImpl implements UserInfoService {

    /** 安全配置分类 */
    private static final String CONFIG_CATEGORY_SECURITY = "security";

    /** 最小密码长度配置键 */
    private static final String CONFIG_KEY_MIN_PASSWORD_LENGTH = "minPasswordLength";

    /** 默认最小密码长度 */
    private static final int DEFAULT_MIN_PASSWORD_LENGTH = 8;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Resource
    private PermissionMapper permissionMapper;

    @Resource
    private TeamMapper teamMapper;

    @Resource
    private SystemConfigService systemConfigService;

    /**
     * 校验密码长度（读取系统安全配置的最小密码长度）
     */
    private void validatePasswordLength(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new ServiceException(400, "密码不能为空");
        }
        int minLength = systemConfigService.getConfigInt(
                CONFIG_CATEGORY_SECURITY, CONFIG_KEY_MIN_PASSWORD_LENGTH, DEFAULT_MIN_PASSWORD_LENGTH);
        if (password.length() < minLength) {
            throw new ServiceException(400, "密码长度不能小于 " + minLength + " 位");
        }
    }

    @Override
    public PageResult<UserVO> page(PageQuery query) {
        log.info("分页查询用户列表 | page={} | pageSize={} | keyword={}",
                query.getPage(), query.getPageSize(), query.getKeyword());

        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        String keyword = query.getKeyword();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(UserInfo::getUsername, kw)
                    .or().like(UserInfo::getNickname, kw));
        }
        wrapper.orderByAsc(UserInfo::getId);

        Page<UserInfo> page = new Page<>(query.getPage(), query.getPageSize());
        Page<UserInfo> result = userInfoMapper.selectPage(page, wrapper);
        log.info("分页查询用户列表 | total={}", result.getTotal());

        List<UserVO> list = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        return new PageResult<>(list, result.getTotal(), query.getPage(), query.getPageSize());
    }

    @Override
    public UserVO detail(Long id) {
        log.info("查询用户详情 | id={}", id);
        UserInfo user = userInfoMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        return toVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(UserDTO dto) {
        log.info("新建用户 | username={}", dto.getUsername());
        // 用户名唯一性校验
        LambdaQueryWrapper<UserInfo> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(UserInfo::getUsername, dto.getUsername());
        Long existCount = userInfoMapper.selectCount(existWrapper);
        if (existCount > 0) {
            throw new ServiceException(400, "用户名已存在");
        }
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new ServiceException(400, "密码不能为空");
        }
        // 按系统安全配置校验密码长度
        validatePasswordLength(dto.getPassword());

        UserInfo user = new UserInfo();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus("enabled");
        }
        userInfoMapper.insert(user);

        // 分配角色
        if (dto.getRoleId() != null) {
            UserRole ur = new UserRole();
            ur.setUserId(user.getId());
            ur.setRoleId(dto.getRoleId());
            userRoleMapper.insert(ur);
        }
        log.info("新建用户成功 | id={}", user.getId());
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserDTO dto) {
        log.info("编辑用户 | id={}", dto.getId());
        if (dto.getId() == null) {
            throw new ServiceException(400, "用户ID不能为空");
        }
        UserInfo user = userInfoMapper.selectById(dto.getId());
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        // 用户名唯一性校验（排除自身）
        LambdaQueryWrapper<UserInfo> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(UserInfo::getUsername, dto.getUsername()).ne(UserInfo::getId, dto.getId());
        Long existCount = userInfoMapper.selectCount(existWrapper);
        if (existCount > 0) {
            throw new ServiceException(400, "用户名已存在");
        }

        // 仅更新变更字段（不更新密码）
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setAvatar(dto.getAvatar());
        user.setTeamId(dto.getTeamId());
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        userInfoMapper.updateById(user);

        // 重新分配角色（先删后插）
        if (dto.getRoleId() != null) {
            reassignUserRole(user.getId(), dto.getRoleId());
        }
        log.info("编辑用户成功 | id={}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(Long id) {
        log.info("切换用户状态 | id={}", id);
        UserInfo user = userInfoMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        String newStatus = "enabled".equals(user.getStatus()) ? "disabled" : "enabled";
        user.setStatus(newStatus);
        userInfoMapper.updateById(user);
        log.info("切换用户状态成功 | id={} | newStatus={}", id, newStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword) {
        log.info("重置密码 | id={}", id);
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new ServiceException(400, "新密码不能为空");
        }
        // 按系统安全配置校验密码长度
        validatePasswordLength(newPassword);
        UserInfo user = userInfoMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        user.setPassword(BCrypt.hashpw(newPassword));
        userInfoMapper.updateById(user);
        log.info("重置密码成功 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRole(AssignRoleDTO dto) {
        log.info("分配角色 | userId={} | roleIds={}", dto.getUserId(), dto.getRoleIds());
        UserInfo user = userInfoMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        // 先删后插
        LambdaQueryWrapper<UserRole> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(UserRole::getUserId, dto.getUserId());
        userRoleMapper.delete(delWrapper);

        for (Long roleId : dto.getRoleIds()) {
            UserRole ur = new UserRole();
            ur.setUserId(dto.getUserId());
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
        log.info("分配角色成功 | userId={} | size={}", dto.getUserId(), dto.getRoleIds().size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除用户 | id={}", id);
        UserInfo user = userInfoMapper.selectById(id);
        if (user == null) {
            throw new ServiceException(404, "用户不存在");
        }
        if ("admin".equals(user.getUsername())) {
            throw new ServiceException(400, "超级管理员用户不允许删除");
        }
        userInfoMapper.deleteById(id);
        // 清理用户角色关联
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, id);
        userRoleMapper.delete(urWrapper);
        log.info("删除用户成功 | id={}", id);
    }

    @Override
    public List<String> listPermissionKeys(Long userId) {
        log.info("查询用户权限 | userId={}", userId);
        // 1. 查询用户的所有角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, userId);
        List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);
        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> roleIds = userRoles.stream().map(UserRole::getRoleId).collect(Collectors.toSet());

        // 2. 查询角色对应的权限ID
        LambdaQueryWrapper<RolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.in(RolePermission::getRoleId, roleIds);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(rpWrapper);
        if (rolePermissions.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> permissionIds = rolePermissions.stream()
                .map(RolePermission::getPermissionId).collect(Collectors.toSet());

        // 3. 查询权限 key
        LambdaQueryWrapper<Permission> pWrapper = new LambdaQueryWrapper<>();
        pWrapper.in(Permission::getId, permissionIds);
        List<Permission> permissions = permissionMapper.selectList(pWrapper);
        return permissions.stream().map(Permission::getPermissionKey).collect(Collectors.toList());
    }

    /**
     * 实体转 VO（组装 roleName、teamName、roleId、roleCode）
     */
    private UserVO toVO(UserInfo user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);

        // 角色
        LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRole::getUserId, user.getId());
        List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);
        if (!userRoles.isEmpty()) {
            Long roleId = userRoles.get(0).getRoleId();
            Role role = roleMapper.selectById(roleId);
            if (role != null) {
                vo.setRoleId(role.getId());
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

    /**
     * 重新分配用户的单一角色（先删后插）
     */
    private void reassignUserRole(Long userId, Long roleId) {
        LambdaQueryWrapper<UserRole> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(UserRole::getUserId, userId);
        userRoleMapper.delete(delWrapper);

        UserRole ur = new UserRole();
        ur.setUserId(userId);
        ur.setRoleId(roleId);
        userRoleMapper.insert(ur);
    }
}
