package com.company.agent.system.user.service;

import com.company.agent.common.api.PageQuery;
import com.company.agent.common.api.PageResult;
import com.company.agent.system.user.dto.AssignRoleDTO;
import com.company.agent.system.user.dto.UserDTO;
import com.company.agent.system.user.vo.UserVO;

import java.util.List;

/**
 * 用户服务
 */
public interface UserInfoService {

    /**
     * 分页查询用户列表
     */
    PageResult<UserVO> page(PageQuery query);

    /**
     * 按 ID 查询用户详情
     */
    UserVO detail(Long id);

    /**
     * 新建用户
     */
    Long create(UserDTO dto);

    /**
     * 编辑用户（不更新密码）
     */
    void update(UserDTO dto);

    /**
     * 切换用户状态
     */
    void toggleStatus(Long id);

    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 分配角色（先删后插）
     */
    void assignRole(AssignRoleDTO dto);

    /**
     * 删除用户（逻辑删除）
     */
    void delete(Long id);

    /**
     * 按 ID 查询用户权限 key 列表
     */
    List<String> listPermissionKeys(Long userId);
}
