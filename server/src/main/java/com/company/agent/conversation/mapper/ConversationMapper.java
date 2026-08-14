package com.company.agent.conversation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.conversation.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会话 Mapper
 */
@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {
}
