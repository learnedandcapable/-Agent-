package com.company.agent.conversation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.conversation.entity.ConversationTrace;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会话执行轨迹 Mapper
 */
@Mapper
public interface ConversationTraceMapper extends BaseMapper<ConversationTrace> {
}
