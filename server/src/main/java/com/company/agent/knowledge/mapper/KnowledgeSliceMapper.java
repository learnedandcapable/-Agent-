package com.company.agent.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.knowledge.entity.KnowledgeSlice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识库切片 Mapper
 */
@Mapper
public interface KnowledgeSliceMapper extends BaseMapper<KnowledgeSlice> {
}
