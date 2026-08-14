package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 版本配置差异项
 */
@Data
public class VersionChangeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 变更类型：added 新增 / removed 删除 / modified 修改 */
    private String changeType;

    /** 配置字段路径（如 roleConfig.rolePrompt） */
    private String field;

    /** 基准值（旧版本） */
    private String baseValue;

    /** 目标值（新版本） */
    private String targetValue;
}
