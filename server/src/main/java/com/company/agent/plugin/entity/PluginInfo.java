package com.company.agent.plugin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.company.agent.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 插件信息实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("plugin_info")
public class PluginInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 类型：builtin/custom */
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

    /** 状态：enabled/disabled */
    private String status;

    /** 创建人 ID */
    private Long creatorId;
}
