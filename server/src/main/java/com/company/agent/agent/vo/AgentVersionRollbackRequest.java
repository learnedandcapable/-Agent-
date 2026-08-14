package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * Agent 版本回滚请求
 */
@Data
public class AgentVersionRollbackRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Agent ID */
    private String agentId;

    /** 版本 ID */
    private String versionId;
}
