package com.company.agent.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.knowledge.entity.KnowledgeFile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识库文件 Mapper
 */
@Mapper
public interface KnowledgeFileMapper extends BaseMapper<KnowledgeFile> {
}
