package com.company.agent.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.model.entity.ModelCallLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 模型调用日志 Mapper
 */
@Mapper
public interface ModelCallLogMapper extends BaseMapper<ModelCallLog> {
}
