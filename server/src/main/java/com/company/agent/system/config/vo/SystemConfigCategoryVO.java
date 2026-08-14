package com.company.agent.system.config.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 系统配置分类视图对象
 */
@Data
public class SystemConfigCategoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类 */
    private String category;

    /** 配置项（key -> value） */
    private Map<String, String> configs;
}
