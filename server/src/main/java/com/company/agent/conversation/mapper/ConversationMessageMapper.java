package com.company.agent.conversation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.agent.conversation.entity.ConversationMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会话消息 Mapper
 */
@Mapper
public interface ConversationMessageMapper extends BaseMapper<ConversationMessage> {
}
