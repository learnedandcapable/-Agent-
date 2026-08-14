package com.company.agent.system.log.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志视图对象
 */
@Data
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 用户 ID */
    private String userId;

    /** 用户名 */
    private String userName;

    /** 模块 */
    private String module;

    /** 操作 */
    private String action;

    /** 操作对象 */
    private String target;

    /** IP */
    private String ip;

    /** 状态：success/fail */
    private String status;

    /** 详情 */
    private String detail;

    /** 创建时间 */
    private LocalDateTime createTime;
}
