package com.company.agent.plugin.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 插件新建/编辑请求对象
 */
@Data
public class PluginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID（编辑时必填） */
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

    /** 状态 */
    private String status;

    /** 创建人 ID */
    private String creatorId;
}
