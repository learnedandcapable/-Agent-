package com.company.agent.agent.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Agent 版本对比结果
 */
@Data
public class AgentVersionCompareVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 基准版本号（被对比的旧版本） */
    private String baseVersion;

    /** 目标版本号（当前版本） */
    private String targetVersion;

    /** 差异明细 */
    private List<VersionChangeVO> changes = new ArrayList<>();
}
