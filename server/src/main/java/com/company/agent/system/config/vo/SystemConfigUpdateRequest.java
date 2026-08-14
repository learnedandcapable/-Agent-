package com.company.agent.system.config.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.Map;

/**
 * 系统配置更新请求
 */
@Data
public class SystemConfigUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类 */
    @NotBlank(message = "分类不能为空")
    private String category;

    /** 配置项（key -> value） */
    private Map<String, String> configs;
}
