package com.company.agent.agent.vo;

import com.company.agent.common.api.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Agent 分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AgentPageQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 状态筛选 */
    private String status;
}
