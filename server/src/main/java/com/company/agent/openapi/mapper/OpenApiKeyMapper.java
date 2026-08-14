package com.company.agent.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.openapi.entity.OpenApiKey;
import org.apache.ibatis.annotations.Mapper;

/**
 * 开放 API Key Mapper
 */
@Mapper
public interface OpenApiKeyMapper extends BaseMapper<OpenApiKey> {
}
