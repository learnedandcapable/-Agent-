package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Agent 版本视图对象
 */
@Data
public class AgentVersionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** Agent ID */
    private String agentId;

    /** 版本号 */
    private String version;

    /** 备注 */
    private String remark;

    /** 状态 */
    private String status;

    /** 配置快照（JSON） */
    private String snapshot;

    /** 操作人 ID */
    private String operatorId;

    /** 操作人姓名 */
    private String operator;

    /** 创建时间 */
    private LocalDateTime createTime;
}
