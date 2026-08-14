package com.company.agent.system.role.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.system.role.dto.RoleDTO;
import com.company.agent.system.role.dto.RolePermissionDTO;
import com.company.agent.system.role.service.RoleService;
import com.company.agent.system.role.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 角色控制器
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class RoleController {

    @Resource
    private RoleService roleService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 角色列表（含 userCount）
     */
    @GetMapping("/role-list")
    public ApiResult<List<RoleVO>> list() {
        List<RoleVO> list = roleService.listAll();
        return ApiResult.success(list);
    }

    /**
     * 新建角色
     */
    @PostMapping("/role")
    public ApiResult<Long> create(@Valid @RequestBody RoleDTO dto) {
        Long id = roleService.create(dto);
        operationLogHelper.log("角色管理", "新建", dto.getName());
        return ApiResult.success(id);
    }

    /**
     * 编辑角色
     */
    @PutMapping("/role")
    public ApiResult<Void> update(@Valid @RequestBody RoleDTO dto) {
        roleService.update(dto);
        operationLogHelper.log("角色管理", "编辑", dto.getName());
        return ApiResult.success();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/role/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        operationLogHelper.log("角色管理", "删除", String.valueOf(id));
        return ApiResult.success();
    }

    /**
     * 配置角色权限
     */
    @PostMapping("/role/permissions")
    public ApiResult<Void> assignPermissions(@Valid @RequestBody RolePermissionDTO dto) {
        roleService.assignPermissions(dto);
        operationLogHelper.log("角色管理", "配置权限", String.valueOf(dto.getRoleId()));
        return ApiResult.success();
    }

    /**
     * 查询角色权限ID列表
     */
    @GetMapping("/role/permissions/{roleId}")
    public ApiResult<List<Long>> listPermissionIds(@PathVariable Long roleId) {
        List<Long> ids = roleService.listPermissionIds(roleId);
        return ApiResult.success(ids);
    }
}
