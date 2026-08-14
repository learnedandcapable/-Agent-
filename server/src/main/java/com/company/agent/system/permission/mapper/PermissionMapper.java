package com.company.agent.system.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.system.permission.entity.Permission;
import org.apache.ibatis.annotations.Mapper;

/**
 * 权限 Mapper
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {
}
