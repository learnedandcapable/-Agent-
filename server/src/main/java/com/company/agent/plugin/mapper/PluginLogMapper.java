package com.company.agent.plugin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.plugin.entity.PluginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 插件调用日志 Mapper
 */
@Mapper
public interface PluginLogMapper extends BaseMapper<PluginLog> {
}
