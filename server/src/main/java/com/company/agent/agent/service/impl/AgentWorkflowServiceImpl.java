package com.company.agent.agent.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.agent.entity.AgentWorkflow;
import com.company.agent.agent.mapper.AgentWorkflowMapper;
import com.company.agent.agent.service.AgentWorkflowService;
import com.company.agent.agent.vo.WorkflowDebugRequest;
import com.company.agent.agent.vo.WorkflowDebugTraceVO;
import com.company.agent.agent.vo.WorkflowSaveRequest;
import com.company.agent.common.client.LlmClient;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.knowledge.service.KnowledgeService;
import com.company.agent.knowledge.vo.KnowledgeRetrievalItem;
import com.company.agent.knowledge.vo.KnowledgeRetrievalRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Agent 工作流服务实现
 * 负责工作流的持久化保存、查询以及模拟调试执行
 */
@Slf4j
@Service
public class AgentWorkflowServiceImpl implements AgentWorkflowService {

    /** JSON 解析器（Spring Boot 自带，线程安全） */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Resource
    private AgentWorkflowMapper agentWorkflowMapper;

    @Resource
    private KnowledgeService knowledgeService;

    @Resource
    private LlmClient llmClient;

    @Resource
    private com.company.agent.agent.mapper.AgentInfoMapper agentInfoMapper;

    @Resource
    private com.company.agent.model.mapper.ModelInfoMapper modelInfoMapper;

    @Override
    public void saveWorkflow(WorkflowSaveRequest request) {
        log.info("保存工作流 | request={}", request);
        if (request == null || StrUtil.isBlank(request.getAgentId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        Long agentId = parseLong(request.getAgentId());
        // 根据 agentId 查询已有工作流
        LambdaQueryWrapper<AgentWorkflow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentWorkflow::getAgentId, agentId);
        AgentWorkflow exist = agentWorkflowMapper.selectOne(wrapper);
        Long currentUserId = StpUtil.getLoginIdAsLong();
        if (exist != null) {
            // 存在则更新 nodes/edges/name
            exist.setName(request.getName());
            exist.setNodes(request.getNodes());
            exist.setEdges(request.getEdges());
            agentWorkflowMapper.updateById(exist);
            log.info("更新工作流完成 | agentId={} | id={}", agentId, exist.getId());
        } else {
            // 不存在则新建，ID 由 MyBatis-Plus 雪花算法自动生成
            AgentWorkflow workflow = new AgentWorkflow();
            workflow.setAgentId(agentId);
            workflow.setName(request.getName());
            workflow.setNodes(request.getNodes());
            workflow.setEdges(request.getEdges());
            workflow.setCreatorId(currentUserId);
            agentWorkflowMapper.insert(workflow);
            log.info("新建工作流完成 | agentId={} | id={}", agentId, workflow.getId());
        }
    }

    @Override
    public WorkflowSaveRequest getWorkflow(String agentId) {
        log.info("查询工作流 | agentId={}", agentId);
        if (StrUtil.isBlank(agentId)) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        Long longAgentId = parseLong(agentId);
        LambdaQueryWrapper<AgentWorkflow> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AgentWorkflow::getAgentId, longAgentId);
        AgentWorkflow workflow = agentWorkflowMapper.selectOne(wrapper);
        WorkflowSaveRequest vo = new WorkflowSaveRequest();
        if (workflow != null) {
            vo.setAgentId(String.valueOf(workflow.getAgentId()));
            vo.setName(workflow.getName());
            vo.setNodes(workflow.getNodes());
            vo.setEdges(workflow.getEdges());
        }
        log.info("查询工作流完成 | agentId={} | found={}", agentId, workflow != null);
        return vo;
    }

    @Override
    public List<WorkflowDebugTraceVO> debugWorkflow(WorkflowDebugRequest request) {
        log.info("调试工作流 | request={}", request);
        if (request == null || StrUtil.isBlank(request.getAgentId())) {
            throw new ServiceException(400, "Agent ID 不能为空");
        }
        String userInput = StrUtil.isBlank(request.getInput()) ? "" : request.getInput();
        // 解析节点和边 JSON
        List<Map<String, Object>> nodes = parseJsonArray(request.getNodes());
        List<Map<String, Object>> edges = parseJsonArray(request.getEdges());
        if (nodes.isEmpty()) {
            throw new ServiceException(400, "工作流节点不能为空");
        }
        // 按拓扑顺序（从 start 节点 BFS）排列节点
        List<Map<String, Object>> orderedNodes = topologicalSort(nodes, edges);
        // 逐节点执行并生成轨迹
        List<WorkflowDebugTraceVO> traceList = new ArrayList<>(orderedNodes.size());
        WorkflowContext context = new WorkflowContext(userInput);
        // 加载 Agent 关联的模型配置，供 LLM 节点调用真实模型
        loadAgentModel(context, request.getAgentId());
        for (Map<String, Object> node : orderedNodes) {
            WorkflowDebugTraceVO trace = executeNode(node, context);
            traceList.add(trace);
            if (!"end".equals(trace.getNodeType())) {
                context.setLastOutput(trace.getOutput());
            }
        }
        log.info("调试工作流完成 | agentId={} | traceSize={}", request.getAgentId(), traceList.size());
        return traceList;
    }

    // ==================== 内部方法 ====================

    /**
     * 解析 JSON 数组字符串为 List<Map>
     * 解析失败抛 ServiceException(400, "工作流数据格式错误")
     */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseJsonArray(String json) {
        if (StrUtil.isBlank(json)) {
            return new ArrayList<>();
        }
        try {
            List<Map<String, Object>> result = OBJECT_MAPPER.readValue(json, List.class);
            if (result == null) {
                return new ArrayList<>();
            }
            return result;
        } catch (Exception e) {
            log.error("解析工作流 JSON 失败 | json={}", json, e);
            throw new ServiceException(400, "工作流数据格式错误");
        }
    }

    /**
     * 根据边关系对节点进行拓扑排序
     * 从 type=start 的节点开始 BFS 遍历
     */
    private List<Map<String, Object>> topologicalSort(List<Map<String, Object>> nodes,
                                                      List<Map<String, Object>> edges) {
        // 构建 nodeId -> node 映射
        Map<String, Map<String, Object>> nodeMap = new LinkedHashMap<>();
        for (Map<String, Object> node : nodes) {
            String id = String.valueOf(node.get("id"));
            nodeMap.put(id, node);
        }
        // 构建邻接表 source -> [target...]
        Map<String, List<String>> adjacency = new HashMap<>();
        for (Map<String, Object> edge : edges) {
            String source = String.valueOf(edge.get("source"));
            String target = String.valueOf(edge.get("target"));
            adjacency.computeIfAbsent(source, k -> new ArrayList<>()).add(target);
        }
        // 找到起始节点（type=start），找不到则用第一个节点
        String startId = null;
        for (Map<String, Object> node : nodes) {
            if ("start".equals(getNodeType(node))) {
                startId = String.valueOf(node.get("id"));
                break;
            }
        }
        if (startId == null) {
            startId = String.valueOf(nodes.get(0).get("id"));
        }
        // BFS 遍历
        List<Map<String, Object>> ordered = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Deque<String> queue = new LinkedList<>();
        queue.offer(startId);
        visited.add(startId);
        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            Map<String, Object> current = nodeMap.get(currentId);
            if (current != null) {
                ordered.add(current);
            }
            List<String> neighbors = adjacency.getOrDefault(currentId, new ArrayList<>());
            for (String neighbor : neighbors) {
                if (visited.add(neighbor)) {
                    queue.offer(neighbor);
                }
            }
        }
        // 补充未在 BFS 中访问到的孤立节点
        for (Map<String, Object> node : nodes) {
            String id = String.valueOf(node.get("id"));
            if (!visited.contains(id)) {
                ordered.add(node);
                visited.add(id);
            }
        }
        return ordered;
    }

    /**
     * 工作流执行上下文，用于节点间传递数据与变量
     */
    private static class WorkflowContext {
        private final String userInput;
        private String lastOutput;
        private final Map<String, Object> variables = new HashMap<>();
        /** 当前 Agent 关联的模型信息，供 LLM 节点调用真实模型 */
        private com.company.agent.model.entity.ModelInfo modelInfo;

        WorkflowContext(String userInput) {
            this.userInput = userInput;
            this.lastOutput = userInput;
        }

        public com.company.agent.model.entity.ModelInfo getModelInfo() {
            return modelInfo;
        }

        public void setModelInfo(com.company.agent.model.entity.ModelInfo modelInfo) {
            this.modelInfo = modelInfo;
        }

        public String getUserInput() {
            return userInput;
        }

        public String getLastOutput() {
            return lastOutput;
        }

        public void setLastOutput(String lastOutput) {
            this.lastOutput = lastOutput;
        }

        public Map<String, Object> getVariables() {
            return variables;
        }

        public void setVariable(String key, Object value) {
            variables.put(key, value);
        }
    }

    /**
     * 执行单个节点，返回执行轨迹
     */
    @SuppressWarnings("unchecked")
    private WorkflowDebugTraceVO executeNode(Map<String, Object> node, WorkflowContext context) {
        long start = System.currentTimeMillis();
        WorkflowDebugTraceVO trace = new WorkflowDebugTraceVO();
        trace.setNodeId(String.valueOf(node.get("id")));
        String nodeType = getNodeType(node);
        trace.setNodeType(nodeType);
        trace.setNodeLabel(getNodeLabel(node, nodeType));
        trace.setStatus("success");

        Map<String, Object> params = getNodeParams(node);
        String userInput = context.getUserInput();
        String lastOutput = context.getLastOutput();
        Map<String, Object> inputMap = new LinkedHashMap<>();
        inputMap.put("userInput", userInput);
        inputMap.put("lastOutput", lastOutput);
        inputMap.put("params", params);

        try {
            switch (nodeType) {
                case "start":
                    trace.setInput(toJson(singletonMap("input", userInput)));
                    trace.setOutput(userInput);
                    break;
                case "knowledge":
                    String kbId = getParamString(params, "kbId");
                    int topK = getParamInt(params, "topK", 3);
                    trace.setInput(toJson(singletonMap("query", lastOutput)));
                    if (StrUtil.isBlank(kbId)) {
                        trace.setOutput("未配置知识库，请在右侧属性面板选择知识库后重试");
                        trace.setStatus("fail");
                    } else if (!kbId.matches("\\d+")) {
                        trace.setOutput("知识库 ID 格式不正确：" + kbId + "，请重新选择知识库（旧数据需清除后重选）");
                        trace.setStatus("fail");
                    } else {
                        List<KnowledgeRetrievalItem> results = knowledgeService.retrievalTest(
                                newKnowledgeRequest(kbId, lastOutput));
                        trace.setOutput(formatRetrievalResults(results, topK));
                    }
                    break;
                case "llm":
                    String modelId = getParamString(params, "modelId");
                    String promptTemplate = getParamString(params, "prompt");
                    String prompt = renderTemplate(StrUtil.isBlank(promptTemplate)
                            ? "请根据以下上下文回答用户问题：\n{{input}}" : promptTemplate, context);
                    inputMap.put("modelId", modelId);
                    inputMap.put("prompt", prompt);
                    trace.setInput(toJson(inputMap));
                    // 基于上下文生成模板化回复（当前未接入真实 LLM）
                    trace.setOutput(buildLlmReply(context, prompt));
                    break;
                case "tool":
                    String pluginId = getParamString(params, "pluginId");
                    inputMap.put("pluginId", pluginId);
                    trace.setInput(toJson(inputMap));
                    // 当前未接入真实插件执行，返回参数模拟结果
                    trace.setOutput("插件调用参数已接收，插件 ID=" + pluginId);
                    break;
                case "condition":
                    String expression = getParamString(params, "expression");
                    trace.setInput(toJson(singletonMap("expression", expression)));
                    trace.setOutput(Boolean.toString(ThreadLocalRandom.current().nextBoolean()));
                    break;
                case "loop":
                    String iterVar = getParamString(params, "iterVar");
                    trace.setInput(toJson(singletonMap("iterVar", iterVar)));
                    trace.setOutput(String.valueOf(randomInt(1, 10)));
                    break;
                case "variable":
                    String varKey = getParamString(params, "varKey");
                    String varValueTemplate = getParamString(params, "varValue");
                    String varValue = renderTemplate(varValueTemplate, context);
                    context.setVariable(varKey, varValue);
                    trace.setInput(toJson(singletonMap("varKey", varKey)));
                    trace.setOutput(toJson(singletonMap("varValue", varValue)));
                    break;
                case "text":
                    String template = getParamString(params, "template");
                    String rendered = renderTemplate(template, context);
                    trace.setInput(toJson(singletonMap("template", template)));
                    trace.setOutput(toJson(singletonMap("rendered", rendered)));
                    break;
                case "end":
                    trace.setInput("{}");
                    trace.setOutput(lastOutput);
                    break;
                default:
                    trace.setInput("{}");
                    trace.setOutput(lastOutput);
                    break;
            }
        } catch (Exception e) {
            log.error("节点执行失败 | nodeId={} | type={}", trace.getNodeId(), nodeType, e);
            trace.setStatus("fail");
            trace.setOutput(toJson(singletonMap("error", e.getMessage())));
        }
        trace.setLatency((int) (System.currentTimeMillis() - start));
        return trace;
    }

    /**
     * 获取节点参数，兼容 params 直接存放或放在 data.params 中
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> getNodeParams(Map<String, Object> node) {
        Object params = node.get("params");
        if (params == null) {
            Object data = node.get("data");
            if (data instanceof Map) {
                params = ((Map<String, Object>) data).get("params");
            }
        }
        return params instanceof Map ? (Map<String, Object>) params : Collections.emptyMap();
    }

    private String getParamString(Map<String, Object> params, String key) {
        Object value = params.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private int getParamInt(Map<String, Object> params, String key, int defaultValue) {
        Object value = params.get(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private KnowledgeRetrievalRequest newKnowledgeRequest(String kbId, String query) {
        KnowledgeRetrievalRequest request = new KnowledgeRetrievalRequest();
        request.setKbId(kbId);
        request.setQuery(query);
        return request;
    }

    private String renderTemplate(String template, WorkflowContext context) {
        if (StrUtil.isBlank(template)) {
            return "";
        }
        String result = template;
        result = result.replace("{{input}}", context.getUserInput());
        result = result.replace("{{lastOutput}}", context.getLastOutput());
        for (Map.Entry<String, Object> entry : context.getVariables().entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        }
        return result;
    }

    /**
     * 调用真实 LLM 生成回复。
     * 优先使用 Agent 关联的模型（modelId/apiKey/apiUrl）；若未配置则回退到默认模型。
     * 若 LLM 调用失败（网络/配置/超时），回退到模板化回复，保证工作流可用。
     */
    private String buildLlmReply(WorkflowContext context, String prompt) {
        String userInput = context.getUserInput();
        String lastOutput = context.getLastOutput();
        // 构造最终 prompt：若模板未包含上下文，则把检索结果作为系统上下文附加
        String finalPrompt = buildFinalPrompt(prompt, userInput, lastOutput);
        // 从 Agent 关联模型读取调用参数；未关联则用默认配置
        com.company.agent.model.entity.ModelInfo mi = context.getModelInfo();
        try {
            String reply = llmClient.chat(finalPrompt, mi);
            if (StrUtil.isNotBlank(reply)) {
                return reply;
            }
        } catch (Exception e) {
            log.warn("LLM 调用异常，使用回退回复 | model={} | error={}",
                    mi == null ? null : mi.getModelId(), e.getMessage());
        }
        // 回退回复：保持可读性，标注未调用真实模型
        if (StrUtil.isNotBlank(lastOutput) && !lastOutput.equals(userInput)) {
            return "根据知识库检索结果，为您总结如下：\n" + lastOutput
                    + "\n\n（LLM 调用失败，已使用回退回复）";
        }
        return "根据您的问题：" + userInput + "，这是回退回复（LLM 调用失败）。";
    }

    /**
     * 加载 Agent 关联的模型配置到工作流上下文。
     * 若 Agent 未关联模型或模型已删除，则上下文不设置 modelInfo，LLM 节点回退到默认模型。
     */
    private void loadAgentModel(WorkflowContext context, String agentId) {
        try {
            Long longAgentId = Long.valueOf(agentId);
            com.company.agent.agent.entity.AgentInfo agent = agentInfoMapper.selectById(longAgentId);
            if (agent == null || agent.getModelId() == null) {
                return;
            }
            com.company.agent.model.entity.ModelInfo model = modelInfoMapper.selectById(agent.getModelId());
            if (model != null && "enabled".equals(model.getStatus())) {
                context.setModelInfo(model);
                log.info("工作流加载模型 | agentId={} | modelId={} | modelKey={}",
                        agentId, model.getId(), model.getModelId());
            }
        } catch (Exception e) {
            log.warn("加载 Agent 模型失败 | agentId={} | error={}", agentId, e.getMessage());
        }
    }

    /**
     * 构造最终发给 LLM 的提示词。
     * 若用户配置的模板已包含上下文（含 {{lastOutput}} 或 {{input}}），直接使用模板渲染结果；
     * 否则将检索结果作为上下文段落附加到用户问题后。
     */
    private String buildFinalPrompt(String promptTemplate, String userInput, String lastOutput) {
        // 若模板已引用变量，渲染时已替换，直接返回
        if (promptTemplate.contains("{{input}}") || promptTemplate.contains("{{lastOutput}}")) {
            return promptTemplate;
        }
        // 否则组装：用户问题 + 检索上下文
        StringBuilder sb = new StringBuilder();
        if (StrUtil.isNotBlank(lastOutput) && !lastOutput.equals(userInput)) {
            sb.append("以下是相关参考资料：\n").append(lastOutput).append("\n\n");
        }
        sb.append(StrUtil.isBlank(promptTemplate) ? userInput : promptTemplate);
        if (!promptTemplate.contains(userInput)) {
            sb.append("\n\n用户问题：").append(userInput);
        }
        return sb.toString();
    }

    private String formatRetrievalResults(List<KnowledgeRetrievalItem> results, int topK) {
        if (results == null || results.isEmpty()) {
            return "知识库中未检索到相关内容";
        }
        StringBuilder sb = new StringBuilder();
        int limit = Math.min(results.size(), topK);
        for (int i = 0; i < limit; i++) {
            KnowledgeRetrievalItem item = results.get(i);
            sb.append("[").append(i + 1).append("] ")
                    .append(item.getContent() == null ? "" : item.getContent().trim())
                    .append("\n");
        }
        return sb.toString().trim();
    }

    /**
     * 获取节点业务类型。
     * vue-flow 节点外层 type 是渲染类型（固定为 "custom"），业务类型存放在 data.type 中，
     * 因此优先读取 data.type，找不到时回退到外层 type。
     */
    @SuppressWarnings("unchecked")
    private String getNodeType(Map<String, Object> node) {
        Object data = node.get("data");
        if (data instanceof Map) {
            Object dataType = ((Map<String, Object>) data).get("type");
            if (dataType != null) {
                return String.valueOf(dataType);
            }
        }
        Object type = node.get("type");
        return type == null ? "unknown" : String.valueOf(type);
    }

    /**
     * 获取节点标签，优先 data.label，回退到外层 label，最后用 nodeType 兜底
     */
    @SuppressWarnings("unchecked")
    private String getNodeLabel(Map<String, Object> node, String nodeType) {
        Object data = node.get("data");
        if (data instanceof Map) {
            Object dataLabel = ((Map<String, Object>) data).get("label");
            if (dataLabel != null) {
                return String.valueOf(dataLabel);
            }
        }
        Object label = node.get("label");
        return label == null ? nodeType : String.valueOf(label);
    }

    /**
     * 将对象序列化为 JSON 字符串，失败时返回对象 toString
     */
    private String toJson(Object obj) {
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (Exception e) {
            log.warn("序列化 JSON 失败 | obj={}", obj, e);
            return String.valueOf(obj);
        }
    }

    /**
     * 生成 [min, max] 区间内的随机整数
     */
    private int randomInt(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    /**
     * 构建单键值 Map（Java 8 兼容，替代 Map.of）
     */
    private Map<String, Object> singletonMap(String key, Object value) {
        return Collections.singletonMap(key, value);
    }

    /**
     * 构建不可变 List（Java 8 兼容，替代 List.of）
     */
    private List<String> buildList(String... items) {
        return Arrays.asList(items);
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
