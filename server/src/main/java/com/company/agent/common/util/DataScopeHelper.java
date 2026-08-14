package com.company.agent.common.util;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.system.role.entity.Role;
import com.company.agent.system.role.entity.UserRole;
import com.company.agent.system.role.mapper.RoleMapper;
import com.company.agent.system.role.mapper.UserRoleMapper;
import com.company.agent.system.user.entity.UserInfo;
import com.company.agent.system.user.mapper.UserInfoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据权限工具：根据当前登录用户角色数据范围（data_scope）解析团队过滤条件。
 * <p>
 * 角色 data_scope：all 查看全部 / team 仅本团队 / self 仅本人所属团队数据。
 * 返回 null 表示无需按团队过滤（超级管理员或未登录）。
 *
 * @see Role#getDataScope()
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataScopeHelper {

    private final UserInfoMapper userInfoMapper;
    private final UserRoleMapper userRoleMapper;
    private final RoleMapper roleMapper;

    /**
     * 解析当前登录用户可查看数据的团队过滤条件；null 表示查看全部团队数据。
     */
    public Long resolveTeamFilter() {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            UserInfo user = userInfoMapper.selectById(userId);
            if (user == null) {
                return null;
            }
            LambdaQueryWrapper<UserRole> urWrapper = new LambdaQueryWrapper<>();
            urWrapper.eq(UserRole::getUserId, userId);
            List<UserRole> userRoles = userRoleMapper.selectList(urWrapper);
            if (userRoles.isEmpty()) {
                return null;
            }
            Role role = roleMapper.selectById(userRoles.get(0).getRoleId());
            if (role != null && "all".equalsIgnoreCase(role.getDataScope())) {
                return null;
            }
            // 非 all 范围：仅返回本团队；用户无团队时返回 null（不做团队过滤）
            return user.getTeamId();
        } catch (Exception e) {
            log.warn("解析数据权限失败，放行全部数据 | error={}", e.getMessage());
            return null;
        }
    }
}
