package com.company.agent.agent.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agent 新建/更新请求对象
 */
@Data
public class AgentRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID（更新时必填） */
    private String id;

    /** 名称 */
    private String name;

    /** 头像 */
    private String avatar;

    /** 场景 */
    private String scene;

    /** 模板编码（从模板创建时传入，用于预置角色/能力/参数配置） */
    private String template;

    /** 描述（前端字段名为 desc） */
    @JsonProperty("desc")
    private String description;

    /** 标签列表 */
    private List<String> tags;

    /** 状态 */
    private String status;

    /** 模型 ID */
    private String modelId;

    /** 团队 ID */
    private String teamId;

    /** 创建人 ID */
    private String creatorId;

    /** 知识库 ID 列表 */
    private List<String> knowledgeIds;

    /** 插件 ID 列表 */
    private List<String> pluginIds;

    /** 角色提示词 */
    private String rolePrompt;

    /** 人设 */
    private String personality;

    /** 工作准则列表 */
    private List<String> rules;

    /** 禁忌（逗号分隔） */
    private String forbidden;

    /** 记忆轮数 */
    private Integer memoryRounds;

    /** 敏感词过滤 */
    private Boolean sensitiveFilter;

    /** 业务范围 */
    private String bizScope;

    /** 温度 */
    private BigDecimal temperature;

    /** 回复上限 */
    private Integer maxReply;

    /** 超时时间（秒） */
    private Integer timeoutSec;
}
