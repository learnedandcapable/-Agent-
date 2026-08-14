package com.company.agent.system.permission.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.system.permission.entity.Permission;
import com.company.agent.system.permission.mapper.PermissionMapper;
import com.company.agent.system.permission.service.PermissionService;
import com.company.agent.system.permission.vo.PermissionNodeVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Slf4j
@Service
public class PermissionServiceImpl implements PermissionService {

    @Resource
    private PermissionMapper permissionMapper;

    @Override
    public List<PermissionNodeVO> tree() {
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Permission::getSort);
        List<Permission> all = permissionMapper.selectList(wrapper);
        log.info("查询权限列表 | size={}", all.size());

        Map<Long, PermissionNodeVO> nodeMap = all.stream()
                .collect(Collectors.toMap(Permission::getId, this::toNode));

        List<PermissionNodeVO> roots = new ArrayList<>();
        for (Permission p : all) {
            PermissionNodeVO node = nodeMap.get(p.getId());
            Long parentId = p.getParentId();
            if (parentId == null || parentId == 0L) {
                roots.add(node);
            } else {
                PermissionNodeVO parent = nodeMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    private PermissionNodeVO toNode(Permission p) {
        PermissionNodeVO node = new PermissionNodeVO();
        node.setId(p.getId());
        node.setKey(p.getPermissionKey());
        node.setLabel(p.getName());
        node.setType(p.getType());
        node.setChildren(new ArrayList<>());
        return node;
    }
}
