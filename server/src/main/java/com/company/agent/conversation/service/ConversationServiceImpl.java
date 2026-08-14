package com.company.agent.conversation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.company.agent.common.api.PageResult;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.conversation.entity.Conversation;
import com.company.agent.conversation.entity.ConversationMessage;
import com.company.agent.conversation.entity.ConversationTrace;
import com.company.agent.conversation.mapper.ConversationMapper;
import com.company.agent.conversation.mapper.ConversationMessageMapper;
import com.company.agent.conversation.mapper.ConversationTraceMapper;
import com.company.agent.conversation.vo.ConversationMarkRequest;
import com.company.agent.conversation.vo.ConversationMessageVO;
import com.company.agent.conversation.vo.ConversationPageQuery;
import com.company.agent.conversation.vo.ConversationTraceVO;
import com.company.agent.conversation.vo.ConversationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会话服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationMapper conversationMapper;
    private final ConversationMessageMapper conversationMessageMapper;
    private final ConversationTraceMapper conversationTraceMapper;

    /** 会话自动归档阈值（天） */
    private static final int ARCHIVE_DAYS = 90;

    @Override
    public PageResult<ConversationVO> pageConversations(ConversationPageQuery query) {
        log.info("分页查询会话列表 | query={}", query);
        int page = query.getPage() == null ? 1 : query.getPage();
        int pageSize = query.getPageSize() == null ? 10 : query.getPageSize();

        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword();
            wrapper.and(w -> w.like(Conversation::getUserName, kw)
                    .or().like(Conversation::getAgentName, kw));
        }
        if (StringUtils.hasText(query.getAgentId()) && !"all".equalsIgnoreCase(query.getAgentId())) {
            // 兼容前端传 "agent_002" 这类带前缀的 ID，取数字部分
            Long agentId = tryParseId(query.getAgentId());
            if (agentId != null) {
                wrapper.eq(Conversation::getAgentId, agentId);
            }
        }
        if (StringUtils.hasText(query.getStatus()) && !"all".equalsIgnoreCase(query.getStatus())) {
            wrapper.eq(Conversation::getStatus, query.getStatus());
        }
        // 按创建时间筛选
        LocalDate start = parseDate(query.getStartDate());
        if (start != null) {
            wrapper.ge(Conversation::getCreateTime, start.atStartOfDay());
        }
        LocalDate end = parseDate(query.getEndDate());
        if (end != null) {
            wrapper.lt(Conversation::getCreateTime, end.plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc(Conversation::getUpdateTime);

        Page<Conversation> pageResult = conversationMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<ConversationVO> voList = pageResult.getRecords().stream()
                .map(this::toConversationVO)
                .collect(Collectors.toList());
        log.info("分页查询会话列表完成 | total={}", pageResult.getTotal());
        return new PageResult<>(voList, pageResult.getTotal(), page, pageSize);
    }

    @Override
    public List<ConversationMessageVO> listMessages(String conversationId) {
        log.info("查询会话消息列表 | conversationId={}", conversationId);
        Long convId = parseId(conversationId);

        LambdaQueryWrapper<ConversationMessage> msgWrapper = new LambdaQueryWrapper<>();
        msgWrapper.eq(ConversationMessage::getConversationId, convId)
                .orderByAsc(ConversationMessage::getCreateTime);
        List<ConversationMessage> messages = conversationMessageMapper.selectList(msgWrapper);

        if (CollectionUtils.isEmpty(messages)) {
            return Collections.emptyList();
        }

        // 一次性查询所有消息对应的轨迹，避免循环 DB
        List<Long> messageIds = messages.stream()
                .map(ConversationMessage::getId)
                .collect(Collectors.toList());
        LambdaQueryWrapper<ConversationTrace> traceWrapper = new LambdaQueryWrapper<>();
        traceWrapper.in(ConversationTrace::getMessageId, messageIds)
                .orderByAsc(ConversationTrace::getCreateTime);
        List<ConversationTrace> traces = conversationTraceMapper.selectList(traceWrapper);

        Map<Long, List<ConversationTraceVO>> traceMap = traces.stream()
                .collect(Collectors.groupingBy(ConversationTrace::getMessageId,
                        Collectors.mapping(this::toTraceVO, Collectors.toList())));

        return messages.stream().map(m -> {
            ConversationMessageVO vo = toMessageVO(m);
            vo.setTrace(traceMap.getOrDefault(m.getId(), new ArrayList<>()));
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archiveConversation(String id) {
        log.info("归档会话 | id={}", id);
        Long convId = parseId(id);
        Conversation exists = conversationMapper.selectById(convId);
        if (exists == null) {
            throw new ServiceException(404, "会话不存在");
        }
        Conversation update = new Conversation();
        update.setId(convId);
        update.setStatus("archived");
        conversationMapper.updateById(update);
        log.info("归档会话完成 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConversation(String id) {
        log.info("删除会话 | id={}", id);
        Long convId = parseId(id);
        Conversation exists = conversationMapper.selectById(convId);
        if (exists == null) {
            throw new ServiceException(404, "会话不存在");
        }
        conversationMapper.deleteById(convId);
        log.info("删除会话完成 | id={}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteConversations(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new ServiceException(400, "请选择要删除的会话");
        }
        List<Long> convIds = ids.stream()
                .map(this::parseId)
                .collect(Collectors.toList());
        int deleted = conversationMapper.deleteBatchIds(convIds);
        log.info("批量删除会话 | count={} | deleted={}", convIds.size(), deleted);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markConversation(ConversationMarkRequest request) {
        log.info("标注会话 | id={} | markType={} | markReason={}",
                request.getId(), request.getMarkType(), request.getMarkReason());
        Long convId = parseId(request.getId());
        Conversation exists = conversationMapper.selectById(convId);
        if (exists == null) {
            throw new ServiceException(404, "会话不存在");
        }
        Conversation update = new Conversation();
        update.setId(convId);
        update.setMarked(1);
        update.setMarkType(StringUtils.hasText(request.getMarkType()) ? request.getMarkType() : "other");
        update.setMarkReason(request.getMarkReason());
        conversationMapper.updateById(update);
        log.info("标注会话完成 | id={}", request.getId());
    }

    /**
     * 自动归档过期会话（每日凌晨执行）。
     * 将超过归档阈值（默认 90 天）且处于 active 的会话自动归档。
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void autoArchiveExpiredConversations() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(ARCHIVE_DAYS);
        LambdaQueryWrapper<Conversation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Conversation::getStatus, "active")
                .lt(Conversation::getUpdateTime, threshold);
        List<Conversation> expired = conversationMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(expired)) {
            return;
        }
        for (Conversation conv : expired) {
            Conversation update = new Conversation();
            update.setId(conv.getId());
            update.setStatus("archived");
            conversationMapper.updateById(update);
        }
        log.info("自动归档过期会话完成 | count={} | 阈值={} 天", expired.size(), ARCHIVE_DAYS);
    }

    @Override
    public List<ConversationTraceVO> listTracesByMessageId(String messageId) {
        log.info("查询会话执行轨迹 | messageId={}", messageId);
        Long msgId = parseId(messageId);

        LambdaQueryWrapper<ConversationTrace> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConversationTrace::getMessageId, msgId)
                .orderByAsc(ConversationTrace::getCreateTime);
        List<ConversationTrace> traces = conversationTraceMapper.selectList(wrapper);
        return traces.stream().map(this::toTraceVO).collect(Collectors.toList());
    }

    /**
     * 实体转 VO
     */
    private ConversationVO toConversationVO(Conversation entity) {
        ConversationVO vo = new ConversationVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setAgentId(String.valueOf(entity.getAgentId()));
        vo.setAgentName(entity.getAgentName());
        vo.setAgentAvatar("");
        vo.setUserId(String.valueOf(entity.getUserId()));
        vo.setUserName(entity.getUserName());
        vo.setMessageCount(entity.getMessageCount());
        vo.setStatus(entity.getStatus());
        vo.setMarked(entity.getMarked() != null && entity.getMarked() == 1);
        vo.setMarkType(entity.getMarkType());
        vo.setMarkReason(entity.getMarkReason());
        vo.setSatisfaction(entity.getSatisfaction());
        vo.setCreateTime(entity.getCreateTime());
        vo.setLastTime(entity.getUpdateTime());
        return vo;
    }

    /**
     * 消息实体转 VO
     */
    private ConversationMessageVO toMessageVO(ConversationMessage entity) {
        ConversationMessageVO vo = new ConversationMessageVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setConversationId(String.valueOf(entity.getConversationId()));
        vo.setRole(entity.getRole());
        vo.setContent(entity.getContent());
        vo.setToolCalls(entity.getToolCalls());
        vo.setKnowledgeRefs(entity.getKnowledgeRefs());
        vo.setTimestamp(entity.getCreateTime());
        return vo;
    }

    /**
     * 轨迹实体转 VO
     */
    private ConversationTraceVO toTraceVO(ConversationTrace entity) {
        ConversationTraceVO vo = new ConversationTraceVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setConversationId(String.valueOf(entity.getConversationId()));
        vo.setMessageId(entity.getMessageId() == null ? null : String.valueOf(entity.getMessageId()));
        vo.setNodeId(entity.getNodeId());
        vo.setNodeType(entity.getNodeType());
        vo.setNodeLabel(entity.getNodeLabel());
        vo.setInput(entity.getInput());
        vo.setOutput(entity.getOutput());
        vo.setStatus(entity.getStatus());
        vo.setLatency(entity.getLatency());
        vo.setTimestamp(entity.getCreateTime());
        return vo;
    }

    /**
     * 解析 yyyy-MM-dd 日期字符串，失败返回 null
     */
    private LocalDate parseDate(String date) {
        if (!StringUtils.hasText(date)) {
            return null;
        }
        try {
            return LocalDate.parse(date.trim().substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 字符串 ID 转 Long
     */
    private Long parseId(String id) {
        if (!StringUtils.hasText(id)) {
            throw new ServiceException(400, "ID 不能为空");
        }
        Long parsed = tryParseId(id);
        if (parsed == null) {
            throw new ServiceException(400, "ID 格式错误");
        }
        return parsed;
    }

    /**
     * 尝试解析 ID，兼容 "agent_002"、"3002" 等格式
     * 解析失败返回 null
     */
    private Long tryParseId(String id) {
        if (!StringUtils.hasText(id)) {
            return null;
        }
        String trimmed = id.trim();
        // 兼容带非数字前缀的 ID（如 agent_002、plugin_006），取末尾数字部分
        int start = trimmed.length() - 1;
        while (start >= 0 && Character.isDigit(trimmed.charAt(start))) {
            start--;
        }
        String numPart = trimmed.substring(start + 1);
        if (numPart.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(numPart);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
