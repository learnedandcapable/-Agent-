package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * Agent 版本保存请求
 */
@Data
public class AgentVersionSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Agent ID */
    private String agentId;

    /** 版本号 */
    private String version;

    /** 备注 */
    private String remark;

    /** 操作人 ID */
    private String operatorId;

    /** 操作人姓名 */
    private String operator;
}
