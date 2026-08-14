package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agent 模板视图对象
 */
@Data
public class AgentTemplateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 模板编码 */
    private String code;

    /** 模板名称 */
    private String name;

    /** 模板描述 */
    private String description;

    /** 场景 */
    private String scene;

    /** 标签 */
    private List<String> tags;

    /** 角色提示词 */
    private String rolePrompt;

    /** 人设 */
    private String personality;

    /** 工作准则 */
    private List<String> rules;

    /** 禁忌 */
    private String forbidden;

    /** 记忆轮数 */
    private Integer memoryRounds;

    /** 温度 */
    private BigDecimal temperature;

    /** 回复上限 */
    private Integer maxReply;
}
