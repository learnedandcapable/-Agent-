package com.company.agent.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.monitor.entity.AlertInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 告警 Mapper
 */
@Mapper
public interface AlertInfoMapper extends BaseMapper<AlertInfo> {
}
