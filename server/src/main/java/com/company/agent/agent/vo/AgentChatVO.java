package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agent 对话调试返回对象
 * 包含回复内容、工具调用、知识引用及执行轨迹
 */
@Data
public class AgentChatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Agent 回复内容 */
    private String reply;

    /** 工具调用列表 */
    private List<ToolCall> toolCalls;

    /** 知识引用列表 */
    private List<KnowledgeRef> knowledgeRefs;

    /** 执行轨迹（复用工作流调试轨迹 VO） */
    private List<WorkflowDebugTraceVO> trace;

    /**
     * 工具调用信息
     */
    @Data
    public static class ToolCall implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 工具调用 ID */
        private String id;

        /** 插件名称 */
        private String pluginName;

        /** 调用状态：success/fail */
        private String status;

        /** 调用耗时（毫秒） */
        private Integer latency;
    }

    /**
     * 知识库引用信息
     */
    @Data
    public static class KnowledgeRef implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 引用 ID */
        private String id;

        /** 来源文件名 */
        private String source;

        /** 相似度得分 */
        private BigDecimal score;
    }
}
