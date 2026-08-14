package com.company.agent.system.role.service;

import com.company.agent.system.role.dto.RoleDTO;
import com.company.agent.system.role.dto.RolePermissionDTO;
import com.company.agent.system.role.vo.RoleVO;

import java.util.List;

/**
 * 角色服务
 */
public interface RoleService {

    /**
     * 查询所有角色（含 userCount）
     */
    List<RoleVO> listAll();

    /**
     * 新建角色
     */
    Long create(RoleDTO dto);

    /**
     * 编辑角色
     */
    void update(RoleDTO dto);

    /**
     * 删除角色
     */
    void delete(Long id);

    /**
     * 配置角色权限
     */
    void assignPermissions(RolePermissionDTO dto);

    /**
     * 查询角色权限ID列表
     */
    List<Long> listPermissionIds(Long roleId);
}
