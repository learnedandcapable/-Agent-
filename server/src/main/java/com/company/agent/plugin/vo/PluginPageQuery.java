package com.company.agent.plugin.vo;

import com.company.agent.common.api.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 插件分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PluginPageQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 类型筛选：builtin/custom */
    private String type;
}
