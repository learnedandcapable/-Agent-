package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 平台总览视图对象
 */
@Data
public class PlatformOverviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总访问量 */
    private Long totalVisits;

    /** 总会话数 */
    private Long totalSessions;

    /** 有效会话数 */
    private Long validSessions;

    /** 工具调用次数 */
    private Long toolCalls;

    /** 知识库调用次数 */
    private Long knowledgeCalls;

    /** 活跃 Agent 数 */
    private Integer activeAgents;

    /** 总用户数 */
    private Integer totalUsers;

    /** 访问趋势 */
    private List<TrendPoint> visitsTrend;

    /** 会话趋势 */
    private List<TrendPoint> sessionsTrend;
}
