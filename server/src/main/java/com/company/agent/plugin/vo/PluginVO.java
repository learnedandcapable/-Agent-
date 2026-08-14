package com.company.agent.plugin.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 插件视图对象
 * ID 统一为 String 类型，避免 JS 精度问题
 * headers/inputParams/outputParams 保持 String 类型，前端直接展示 JSON
 */
@Data
public class PluginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 类型 */
    private String type;

    /** 图标 */
    private String icon;

    /** 分类 */
    private String category;

    /** 请求方法 */
    private String method;

    /** 请求 URL */
    private String url;

    /** 请求头（JSON） */
    private String headers;

    /** 入参定义（JSON） */
    private String inputParams;

    /** 出参定义（JSON） */
    private String outputParams;

    /** 超时时间（秒） */
    private Integer timeoutSec;

    /** 关联 Agent 数 */
    private Integer agentCount;

    /** 调用次数 */
    private Long callCount;

    /** 失败次数 */
    private Long failCount;

    /** 平均耗时（ms） */
    private Integer avgLatency;

    /** 状态 */
    private String status;

    /** 创建人 ID */
    private String creatorId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
