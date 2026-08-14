package com.company.agent.conversation.service;

import com.company.agent.common.api.PageResult;
import com.company.agent.conversation.vo.ConversationMarkRequest;
import com.company.agent.conversation.vo.ConversationMessageVO;
import com.company.agent.conversation.vo.ConversationPageQuery;
import com.company.agent.conversation.vo.ConversationTraceVO;
import com.company.agent.conversation.vo.ConversationVO;

import java.util.List;

/**
 * 会话服务接口
 */
public interface ConversationService {

    /**
     * 分页查询会话列表
     * 支持 keyword 搜 userName/agentName、agentId 筛选、status 筛选
     */
    PageResult<ConversationVO> pageConversations(ConversationPageQuery query);

    /**
     * 查询会话消息列表（按 create_time 升序）
     * 每条消息会聚合其执行轨迹
     */
    List<ConversationMessageVO> listMessages(String conversationId);

    /**
     * 归档会话（status 改为 archived）
     */
    void archiveConversation(String id);

    /**
     * 删除会话（逻辑删除）
     */
    void deleteConversation(String id);

    /**
     * 批量删除会话（逻辑删除）
     */
    void batchDeleteConversations(List<String> ids);

    /**
     * 标注会话（marked=1, markType, markReason）
     */
    void markConversation(ConversationMarkRequest request);

    /**
     * 查询会话执行轨迹（按 messageId 查询 conversation_trace）
     */
    List<ConversationTraceVO> listTracesByMessageId(String messageId);
}
