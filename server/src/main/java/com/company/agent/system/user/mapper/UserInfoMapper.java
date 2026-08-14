package com.company.agent.system.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.system.user.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户信息 Mapper
 */
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {
}
