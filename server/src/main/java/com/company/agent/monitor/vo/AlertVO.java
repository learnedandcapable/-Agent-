package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 告警视图对象
 */
@Data
public class AlertVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID */
    private String id;

    /** 级别：info/warning/danger */
    private String level;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 来源 */
    private String source;

    /** 状态：pending/resolved/ignored */
    private String status;

    /** 创建时间 */
    private LocalDateTime createTime;
}
