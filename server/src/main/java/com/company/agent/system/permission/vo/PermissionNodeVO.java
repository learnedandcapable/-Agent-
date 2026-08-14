package com.company.agent.system.permission.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 权限树节点
 */
@Data
public class PermissionNodeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 权限ID */
    private Long id;

    /** 权限标识 */
    private String key;

    /** 显示名称 */
    private String label;

    /** 类型 menu/button */
    private String type;

    /** 子节点 */
    private List<PermissionNodeVO> children;
}
