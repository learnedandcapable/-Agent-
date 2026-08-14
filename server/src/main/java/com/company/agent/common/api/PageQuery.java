package com.company.agent.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询基础参数
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    private Integer page = 1;

    /** 每页大小 */
    private Integer pageSize = 10;

    /** 关键词 */
    private String keyword;
}
