package com.company.agent.conversation.vo;

import com.company.agent.common.api.PageQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会话分页查询参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ConversationPageQuery extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** Agent ID（可选） */
    private String agentId;

    /** 状态：active/archived（可选） */
    private String status;

    /** 开始日期（yyyy-MM-dd，按创建时间过滤） */
    private String startDate;

    /** 结束日期（yyyy-MM-dd，按创建时间过滤） */
    private String endDate;
}
