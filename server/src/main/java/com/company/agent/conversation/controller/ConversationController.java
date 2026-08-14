package com.company.agent.conversation.controller;

import com.company.agent.common.api.ApiResult;
import com.company.agent.common.api.PageResult;
import com.company.agent.conversation.service.ConversationService;
import com.company.agent.conversation.vo.ConversationMarkRequest;
import com.company.agent.conversation.vo.ConversationMessageVO;
import com.company.agent.conversation.vo.ConversationPageQuery;
import com.company.agent.conversation.vo.ConversationTraceVO;
import com.company.agent.conversation.vo.ConversationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 会话管理接口
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    /**
     * 分页查询会话列表
     * 独立路径 /api/conversation-list（与前端约定）
     */
    @GetMapping("/api/conversation-list")
    public ApiResult<PageResult<ConversationVO>> page(@Valid ConversationPageQuery query) {
        return ApiResult.success(conversationService.pageConversations(query));
    }

    /**
     * 查询会话消息列表
     */
    @GetMapping("/api/conversation/messages")
    public ApiResult<List<ConversationMessageVO>> messages(@RequestParam("id") String id) {
        return ApiResult.success(conversationService.listMessages(id));
    }

    /**
     * 查询会话执行轨迹（按 messageId 查询）
     */
    @GetMapping("/api/conversation/trace")
    public ApiResult<List<ConversationTraceVO>> trace(@RequestParam("messageId") String messageId) {
        return ApiResult.success(conversationService.listTracesByMessageId(messageId));
    }

    /**
     * 归档会话
     */
    @PostMapping("/api/conversation/archive/{id}")
    public ApiResult<Void> archive(@PathVariable("id") String id) {
        conversationService.archiveConversation(id);
        return ApiResult.success();
    }

    /**
     * 删除会话（逻辑删除）
     */
    @DeleteMapping("/api/conversation/{id}")
    public ApiResult<Void> delete(@PathVariable("id") String id) {
        conversationService.deleteConversation(id);
        return ApiResult.success();
    }

    /**
     * 批量删除会话（逻辑删除）
     */
    @PostMapping("/api/conversation/batch-delete")
    public ApiResult<Void> batchDelete(@RequestBody List<String> ids) {
        conversationService.batchDeleteConversations(ids);
        return ApiResult.success();
    }

    /**
     * 标注会话
     */
    @PostMapping("/api/conversation/mark")
    public ApiResult<Void> mark(@Valid @RequestBody ConversationMarkRequest request) {
        conversationService.markConversation(request);
        return ApiResult.success();
    }
}
