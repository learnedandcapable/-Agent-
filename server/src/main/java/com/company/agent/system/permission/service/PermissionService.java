package com.company.agent.system.permission.service;

import com.company.agent.system.permission.vo.PermissionNodeVO;

import java.util.List;

/**
 * 权限服务
 */
public interface PermissionService {

    /**
     * 查询权限树
     */
    List<PermissionNodeVO> tree();
}
