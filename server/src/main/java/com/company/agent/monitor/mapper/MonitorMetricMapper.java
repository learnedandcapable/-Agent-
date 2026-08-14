package com.company.agent.monitor.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.monitor.entity.MonitorMetric;
import org.apache.ibatis.annotations.Mapper;

/**
 * 监控指标 Mapper
 */
@Mapper
public interface MonitorMetricMapper extends BaseMapper<MonitorMetric> {
}
