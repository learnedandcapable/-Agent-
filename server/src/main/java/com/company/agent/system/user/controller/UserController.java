package com.company.agent.system.user.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.util.OperationLogHelper;
import com.company.agent.system.user.dto.AssignRoleDTO;
import com.company.agent.system.user.dto.ResetPasswordDTO;
import com.company.agent.system.user.dto.UserDTO;
import com.company.agent.system.user.service.UserInfoService;
import com.company.agent.system.user.vo.UserVO;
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

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class UserController {

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private OperationLogHelper operationLogHelper;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/user-list")
    public ApiResult<PageResult<UserVO>> page(PageQuery query) {
        PageResult<UserVO> result = userInfoService.page(query);
        return ApiResult.success(result);
    }

    /**
     * 用户详情
     */
    @GetMapping("/user/{id}")
    public ApiResult<UserVO> detail(@PathVariable Long id) {
        UserVO vo = userInfoService.detail(id);
        return ApiResult.success(vo);
    }

    /**
     * 新建用户
     */
    @PostMapping("/user")
    public ApiResult<Long> create(@Valid @RequestBody UserDTO dto) {
        Long id = userInfoService.create(dto);
        operationLogHelper.log("用户管理", "新建", dto.getUsername());
        return ApiResult.success(id);
    }

    /**
     * 编辑用户
     */
    @PutMapping("/user")
    public ApiResult<Void> update(@Valid @RequestBody UserDTO dto) {
        userInfoService.update(dto);
        operationLogHelper.log("用户管理", "编辑", dto.getUsername());
        return ApiResult.success();
    }

    /**
     * 重置密码
     */
    @PostMapping("/user/reset-password/{id}")
    public ApiResult<Void> resetPassword(@PathVariable Long id,
                                         @Valid @RequestBody ResetPasswordDTO dto) {
        userInfoService.resetPassword(id, dto.getNewPassword());
        operationLogHelper.log("用户管理", "重置密码", String.valueOf(id));
        return ApiResult.success();
    }

    /**
     * 切换用户状态
     */
    @PostMapping("/user/toggle-status/{id}")
    public ApiResult<Void> toggleStatus(@PathVariable Long id) {
        userInfoService.toggleStatus(id);
        operationLogHelper.log("用户管理", "切换状态", String.valueOf(id));
        return ApiResult.success();
    }

    /**
     * 分配角色
     */
    @PostMapping("/user/assign-role")
    public ApiResult<Void> assignRole(@Valid @RequestBody AssignRoleDTO dto) {
        userInfoService.assignRole(dto);
        operationLogHelper.log("用户管理", "分配角色", String.valueOf(dto.getUserId()));
        return ApiResult.success();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    public ApiResult<Void> delete(@PathVariable Long id) {
        userInfoService.delete(id);
        operationLogHelper.log("用户管理", "删除", String.valueOf(id));
        return ApiResult.success();
    }
}
