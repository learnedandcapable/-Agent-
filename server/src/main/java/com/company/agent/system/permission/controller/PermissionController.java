package com.company.agent.system.permission.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.system.permission.service.PermissionService;
import com.company.agent.system.permission.vo.PermissionNodeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 权限控制器
 */
@Slf4j
@RestController
@RequestMapping("/api")
public class PermissionController {

    @Resource
    private PermissionService permissionService;

    /**
     * 权限树
     */
    @GetMapping("/permission-tree")
    public ApiResult<List<PermissionNodeVO>> tree() {
        List<PermissionNodeVO> tree = permissionService.tree();
        return ApiResult.success(tree);
    }
}
