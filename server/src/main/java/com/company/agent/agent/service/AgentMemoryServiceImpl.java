package com.company.agent.agent.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.company.agent.agent.entity.AgentMemory;
import com.company.agent.agent.mapper.AgentMemoryMapper;
import com.company.agent.agent.vo.AgentMemoryRequest;
import com.company.agent.agent.vo.AgentMemoryVO;
import com.company.agent.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Agent 记忆服务实现
 */
@Slf4j
@Service
public class AgentMemoryServiceImpl implements AgentMemoryService {

    /** 记忆类型：短期 */
    private static final String TYPE_SHORT = "short";

    /** 记忆类型：长期归档 */
    private static final String TYPE_LONG = "long";

    /** 默认重要程度 */
    private static final int DEFAULT_IMPORTANCE = 3;

    @Resource
    private AgentMemoryMapper agentMemoryMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveMemory(AgentMemoryRequest request) {
        log.info("保存 Agent 记忆 | request={}", request);
        if (request == null || StrUtil.isBlank(request.getAgentId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        if (StrUtil.isBlank(request.getContent())) {
            throw new ServiceException(400, "记忆内容不能为空");
        }
        String type = StrUtil.isBlank(request.getType()) ? TYPE_SHORT : request.getType();
        if (!TYPE_SHORT.equals(type) && !TYPE_LONG.equals(type)) {
            throw new ServiceException(400, "记忆类型不合法，仅支持 short/long");
        }
        // 更新已有记忆
        if (StrUtil.isNotBlank(request.getId())) {
            AgentMemory memory = agentMemoryMapper.selectById(parseLong(request.getId()));
            if (memory == null || !request.getAgentId().equals(String.valueOf(memory.getAgentId()))) {
                throw new ServiceException(404, "记忆不存在或不属于该 Agent");
            }
            memory.setType(type);
            memory.setContent(request.getContent());
            memory.setKeywords(toJsonStr(request.getKeywords()));
            memory.setSummary(request.getSummary());
            if (request.getImportance() != null) {
                memory.setImportance(request.getImportance());
            }
            // 长期记忆支持更新保存时长（重算过期时间）
            if (TYPE_LONG.equals(type) && request.getDurationDays() != null && request.getDurationDays() > 0) {
                memory.setExpireTime(LocalDateTime.now().plusDays(request.getDurationDays()));
            }
            memory.setUpdateTime(LocalDateTime.now());
            agentMemoryMapper.updateById(memory);
            log.info("更新 Agent 记忆完成 | id={}", memory.getId());
            return String.valueOf(memory.getId());
        }
        // 新增记忆
        AgentMemory memory = new AgentMemory();
        memory.setAgentId(parseLong(request.getAgentId()));
        memory.setUserId(StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null);
        memory.setType(type);
        memory.setContent(request.getContent());
        memory.setKeywords(toJsonStr(request.getKeywords()));
        memory.setSummary(request.getSummary());
        memory.setImportance(request.getImportance() == null ? DEFAULT_IMPORTANCE : request.getImportance());
        memory.setDeleteFlag(0);
        // 长期记忆归档时按保存时长设置过期时间
        if (TYPE_LONG.equals(type) && request.getDurationDays() != null && request.getDurationDays() > 0) {
            memory.setExpireTime(LocalDateTime.now().plusDays(request.getDurationDays()));
        }
        agentMemoryMapper.insert(memory);
        log.info("保存 Agent 记忆完成 | id={} | type={}", memory.getId(), type);
        return String.valueOf(memory.getId());
    }

    @Override
    public List<AgentMemoryVO> listMemories(String agentId, String type) {
        log.info("查询 Agent 记忆列表 | agentId={} | type={}", agentId, type);
        if (StrUtil.isBlank(agentId)) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        LambdaQueryWrapper<AgentMemory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentMemory::getAgentId, parseLong(agentId));
        wrapper.eq(StrUtil.isNotBlank(type) && !"all".equalsIgnoreCase(type),
                AgentMemory::getType, type);
        wrapper.eq(AgentMemory::getDeleteFlag, 0);
        wrapper.orderByDesc(AgentMemory::getCreateTime);
        List<AgentMemory> list = agentMemoryMapper.selectList(wrapper);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void deleteMemory(String id) {
        log.info("删除 Agent 记忆 | id={}", id);
        AgentMemory memory = agentMemoryMapper.selectById(parseLong(id));
        if (memory == null) {
            throw new ServiceException(404, "记忆不存在");
        }
        memory.setDeleteFlag(1);
        memory.setUpdateTime(LocalDateTime.now());
        agentMemoryMapper.updateById(memory);
        log.info("删除 Agent 记忆完成 | id={}", id);
    }

    @Override
    public void batchDeleteMemories(List<String> ids) {
        log.info("批量删除 Agent 记忆 | ids={}", ids);
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException(400, "记忆 ID 列表不能为空");
        }
        for (String id : ids) {
            deleteMemory(id);
        }
        log.info("批量删除 Agent 记忆完成 | size={}", ids.size());
    }

    @Override
    public int cleanExpiredMemories() {
        LambdaUpdateWrapper<AgentMemory> wrapper = new LambdaUpdateWrapper<>();
        wrapper.lt(AgentMemory::getExpireTime, LocalDateTime.now())
                .eq(AgentMemory::getDeleteFlag, 0)
                .set(AgentMemory::getDeleteFlag, 1)
                .set(AgentMemory::getUpdateTime, LocalDateTime.now());
        int count = agentMemoryMapper.update(null, wrapper);
        if (count > 0) {
            log.info("清理过期记忆完成 | count={}", count);
        }
        return count;
    }

    /**
     * 每日凌晨自动清理过期记忆（定时任务）
     */
    @org.springframework.scheduling.annotation.Scheduled(cron = "0 0 2 * * ?")
    public void autoCleanExpiredMemories() {
        cleanExpiredMemories();
    }

    // ==================== 内部方法 ====================

    private AgentMemoryVO toVO(AgentMemory memory) {
        AgentMemoryVO vo = new AgentMemoryVO();
        vo.setId(String.valueOf(memory.getId()));
        vo.setAgentId(String.valueOf(memory.getAgentId()));
        vo.setType(memory.getType());
        vo.setContent(memory.getContent());
        vo.setKeywords(parseStrList(memory.getKeywords()));
        vo.setSummary(memory.getSummary());
        vo.setImportance(memory.getImportance());
        vo.setExpireTime(memory.getExpireTime());
        vo.setCreateTime(memory.getCreateTime());
        return vo;
    }

    private List<String> parseStrList(String json) {
        if (StrUtil.isBlank(json)) {
            return Collections.emptyList();
        }
        try {
            return JSONUtil.toList(json, String.class);
        } catch (Exception e) {
            log.warn("解析 JSON 字符串列表失败 | json={}", json, e);
            return Collections.emptyList();
        }
    }

    private String toJsonStr(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "[]";
        }
        return JSONUtil.toJsonStr(list);
    }

    private Long parseLong(String str) {
        if (StrUtil.isBlank(str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            throw new ServiceException(400, "ID 格式错误: " + str);
        }
    }
}
