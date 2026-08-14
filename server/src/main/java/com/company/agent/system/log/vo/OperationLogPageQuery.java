package com.company.agent.system.log.vo;

import com.company.agent.common.api.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogPageQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 模块（可选） */
    private String module;

    /** 状态：success/fail（可选） */
    private String status;
}
