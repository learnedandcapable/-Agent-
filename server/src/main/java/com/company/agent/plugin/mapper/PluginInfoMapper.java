package com.company.agent.plugin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.plugin.entity.PluginInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 插件信息 Mapper
 */
@Mapper
public interface PluginInfoMapper extends BaseMapper<PluginInfo> {
}
