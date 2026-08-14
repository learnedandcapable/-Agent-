package com.company.agent.system.role.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.system.role.dto.RoleDTO;
import com.company.agent.system.role.dto.RolePermissionDTO;
import com.company.agent.system.role.entity.Role;
import com.company.agent.system.role.entity.RolePermission;
import com.company.agent.system.role.entity.UserRole;
import com.company.agent.system.role.mapper.RoleMapper;
import com.company.agent.system.role.mapper.RolePermissionMapper;
import com.company.agent.system.role.mapper.UserRoleMapper;
import com.company.agent.system.role.service.RoleService;
import com.company.agent.system.role.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Slf4j
@Service
public class RoleServiceImpl implements RoleService {

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private UserRoleMapper userRoleMapper;

    @Resource
    private RolePermissionMapper rolePermissionMapper;

    @Override
    public List<RoleVO> listAll() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Role::getId);
        List<Role> roles = roleMapper.selectList(wrapper);
        log.info("查询角色列表 | size={}", roles.size());

        List<RoleVO> list = new ArrayList<>(roles.size());
        for (Role role : roles) {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            vo.setUserCount(countUsersByRole(role.getId()));
            list.add(vo);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoleDTO dto) {
        log.info("新建角色 | code={} | name={}", dto.getCode(), dto.getName());
        // 编码唯一性校验
        LambdaQueryWrapper<Role> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Role::getCode, dto.getCode());
        Long existCount = roleMapper.selectCount(existWrapper);
        if (existCount > 0) {
            throw new ServiceException(400, "角色编码已存在");
        }

        Role role = new Role();
        BeanUtils.copyProperties(dto, role);
        roleMapper.insert(role);
        log.info("新建角色成功 | id={}", role.getId());
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RoleDTO dto) {
        log.info("编辑角色 | id={} | name={}", dto.getId(), dto.getName());
        if (dto.getId() == null) {
            throw new ServiceException(400, "角色ID不能为空");
        }
        Role role = roleMapper.selectById(dto.getId());
        if (role == null) {
            throw new ServiceException(404, "角色不存在");
        }
        // 编码不重复校验（排除自身）
        LambdaQueryWrapper<Role> existWrapper = new LambdaQueryWrapper<>();
        existWrapper.eq(Role::getCode, dto.getCode()).ne(Role::getId, dto.getId());
        Long existCount = roleMapper.selectCount(existWrapper);
        if (existCount > 0) {
            throw new ServiceException(400, "角色编码已存在");
        }

        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
        role.setDataScope(dto.getDataScope());
        roleMapper.updateById(role);
        log.info("编辑角色成功 | id={}", dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        log.info("删除角色 | id={}", id);
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException(404, "角色不存在");
        }
        if ("super_admin".equals(role.getCode())) {
            throw new ServiceException(400, "超级管理员角色不允许删除");
        }
        // 校验是否存在关联用户
        Integer userCount = countUsersByRole(id);
        if (userCount > 0) {
            throw new ServiceException(400, "角色存在关联用户，无法删除");
        }
        roleMapper.deleteById(id);
        // 清理角色权限关联
        LambdaQueryWrapper<RolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(RolePermission::getRoleId, id);
        rolePermissionMapper.delete(rpWrapper);
        log.info("删除角色成功 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(RolePermissionDTO dto) {
        log.info("配置角色权限 | roleId={} | permissionIds={}", dto.getRoleId(), dto.getPermissionIds());
        Long roleId = dto.getRoleId();
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new ServiceException(404, "角色不存在");
        }
        // 先删后插
        LambdaQueryWrapper<RolePermission> delWrapper = new LambdaQueryWrapper<>();
        delWrapper.eq(RolePermission::getRoleId, roleId);
        rolePermissionMapper.delete(delWrapper);

        for (Long permissionId : dto.getPermissionIds()) {
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permissionId);
            rolePermissionMapper.insert(rp);
        }
        log.info("配置角色权限成功 | roleId={} | size={}", roleId, dto.getPermissionIds().size());
    }

    @Override
    public List<Long> listPermissionIds(Long roleId) {
        LambdaQueryWrapper<RolePermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RolePermission::getRoleId, roleId);
        List<RolePermission> list = rolePermissionMapper.selectList(wrapper);
        return list.stream().map(RolePermission::getPermissionId).collect(Collectors.toList());
    }

    /**
     * 统计角色关联用户数
     */
    private Integer countUsersByRole(Long roleId) {
        LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserRole::getRoleId, roleId);
        return Math.toIntExact(userRoleMapper.selectCount(wrapper));
    }
}
