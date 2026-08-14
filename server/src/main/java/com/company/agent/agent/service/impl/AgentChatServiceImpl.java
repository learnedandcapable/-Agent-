package com.company.agent.agent.service.impl;

import cn.hutool.core.util.StrUtil;
import com.company.agent.agent.entity.AgentInfo;
import com.company.agent.agent.mapper.AgentInfoMapper;
import com.company.agent.agent.service.AgentChatService;
import com.company.agent.agent.vo.AgentChatRequest;
import com.company.agent.agent.vo.AgentChatVO;
import com.company.agent.agent.vo.WorkflowDebugTraceVO;
import com.company.agent.common.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Agent 对话调试服务实现
 * 生成模拟的回复内容、工具调用、知识引用及执行轨迹
 */
@Slf4j
@Service
public class AgentChatServiceImpl implements AgentChatService {

    /** 可选插件名称池 */
    private static final List<String> PLUGIN_POOL = Arrays.asList("文档解析", "网页搜索", "数据计算", "图片生成");

    /** 可选知识库来源池 */
    private static final List<String> KNOWLEDGE_SOURCE_POOL = Arrays.asList(
            "办公制度.docx", "产品手册.pdf", "FAQ.md", "操作指南.txt");

    @Resource
    private AgentInfoMapper agentInfoMapper;

    @Override
    public AgentChatVO chat(AgentChatRequest request) {
        log.info("Agent 对话调试 | request={}", request);
        if (request == null || StrUtil.isBlank(request.getAgentId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        if (StrUtil.isBlank(request.getMessage())) {
            throw new ServiceException(400, "消息内容不能为空");
        }
        // 查询 Agent 信息，不存在则抛 404
        Long agentId = parseLong(request.getAgentId());
        AgentInfo agent = agentInfoMapper.selectById(agentId);
        if (agent == null) {
            throw new ServiceException(404, "Agent 不存在");
        }
        String message = request.getMessage();
        // 根据场景生成模拟回复
        String reply = buildReplyByScene(agent.getScene(), message);
        // 生成 1-2 个模拟工具调用
        List<AgentChatVO.ToolCall> toolCalls = buildMockToolCalls();
        // 生成 2-3 个模拟知识引用
        List<AgentChatVO.KnowledgeRef> knowledgeRefs = buildMockKnowledgeRefs();
        // 生成执行轨迹（start→knowledge→llm→end 四步）
        List<WorkflowDebugTraceVO> trace = buildChatTrace(message, reply);

        AgentChatVO vo = new AgentChatVO();
        vo.setReply(reply);
        vo.setToolCalls(toolCalls);
        vo.setKnowledgeRefs(knowledgeRefs);
        vo.setTrace(trace);
        log.info("Agent 对话调试完成 | agentId={} | replyLen={}", agentId, reply.length());
        return vo;
    }

    // ==================== 内部方法 ====================

    /**
     * 根据 Agent 场景生成模拟回复
     */
    private String buildReplyByScene(String scene, String message) {
        if (StrUtil.isBlank(scene)) {
            return "已收到您的消息：" + message + "。正在为您处理...";
        }
        switch (scene) {
            case "office":
                return "已为您处理办公事务：" + message + "。相关文档已整理归档。";
            case "customer-service":
                return "感谢您的咨询：" + message + "。正在为您查询相关信息...";
            case "data-query":
                return "已查询到相关数据：" + message + "。报表已生成。";
            case "content":
                return "已根据您的需求创作内容：" + message + "。";
            case "ops":
                return "运维巡检完成：" + message + "。系统状态正常。";
            case "approval":
                return "审批流程已处理：" + message + "。";
            default:
                return "已收到您的消息：" + message + "。正在为您处理...";
        }
    }

    /**
     * 生成 1-2 个模拟工具调用
     */
    private List<AgentChatVO.ToolCall> buildMockToolCalls() {
        int count = randomInt(1, 2);
        List<AgentChatVO.ToolCall> calls = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            AgentChatVO.ToolCall call = new AgentChatVO.ToolCall();
            call.setId(String.valueOf(System.currentTimeMillis() + i));
            call.setPluginName(randomFrom(PLUGIN_POOL));
            call.setStatus("success");
            call.setLatency(randomInt(100, 800));
            calls.add(call);
        }
        return calls;
    }

    /**
     * 生成 2-3 个模拟知识引用，score 在 0.75~0.95 之间
     */
    private List<AgentChatVO.KnowledgeRef> buildMockKnowledgeRefs() {
        int count = randomInt(2, 3);
        List<AgentChatVO.KnowledgeRef> refs = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            AgentChatVO.KnowledgeRef ref = new AgentChatVO.KnowledgeRef();
            ref.setId(String.valueOf(System.currentTimeMillis() + i));
            ref.setSource(randomFrom(KNOWLEDGE_SOURCE_POOL));
            ref.setScore(randomScore(0.75, 0.95));
            refs.add(ref);
        }
        return refs;
    }

    /**
     * 构建对话执行轨迹（start→knowledge→llm→end 四步）
     */
    private List<WorkflowDebugTraceVO> buildChatTrace(String message, String reply) {
        List<WorkflowDebugTraceVO> trace = new ArrayList<>(4);
        // start 节点
        WorkflowDebugTraceVO start = new WorkflowDebugTraceVO();
        start.setNodeId("node_start");
        start.setNodeType("start");
        start.setNodeLabel("开始");
        start.setInput("{\"input\":\"" + message + "\"}");
        start.setOutput("{\"output\":\"" + message + "\"}");
        start.setStatus("success");
        start.setLatency(randomInt(1, 5));
        trace.add(start);
        // knowledge 节点
        WorkflowDebugTraceVO knowledge = new WorkflowDebugTraceVO();
        knowledge.setNodeId("node_knowledge");
        knowledge.setNodeType("knowledge");
        knowledge.setNodeLabel("知识检索");
        knowledge.setInput("{\"query\":\"" + message + "\"}");
        knowledge.setOutput("{\"results\":[\"文档1\",\"文档2\"]}");
        knowledge.setStatus("success");
        knowledge.setLatency(randomInt(200, 500));
        trace.add(knowledge);
        // llm 节点
        WorkflowDebugTraceVO llm = new WorkflowDebugTraceVO();
        llm.setNodeId("node_llm");
        llm.setNodeType("llm");
        llm.setNodeLabel("大模型");
        llm.setInput("{\"context\":[\"文档1\",\"文档2\"]}");
        llm.setOutput(reply);
        llm.setStatus("success");
        llm.setLatency(randomInt(1500, 2500));
        trace.add(llm);
        // end 节点
        WorkflowDebugTraceVO end = new WorkflowDebugTraceVO();
        end.setNodeId("node_end");
        end.setNodeType("end");
        end.setNodeLabel("结束");
        end.setInput("{}");
        end.setOutput(reply);
        end.setStatus("success");
        end.setLatency(randomInt(1, 2));
        trace.add(end);
        return trace;
    }

    /**
     * 从列表中随机选取一个元素
     */
    private String randomFrom(List<String> pool) {
        return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
    }

    /**
     * 生成 [min, max] 区间内的随机整数
     */
    private int randomInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    /**
     * 生成 [min, max] 区间内的随机分数，保留两位小数
     */
    private BigDecimal randomScore(double min, double max) {
        double value = ThreadLocalRandom.current().nextDouble(min, max);
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 字符串转 Long，失败抛 ServiceException(400, "ID 格式错误")
     */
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
