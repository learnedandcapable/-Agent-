package com.company.agent.monitor.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 趋势数据点
 */
@Data
public class TrendPoint implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 日期（M/d 格式） */
    private String date;

    /** 值 */
    private Long value;

    public TrendPoint() {
    }

    public TrendPoint(String date, Long value) {
        this.date = date;
        this.value = value;
    }
}
