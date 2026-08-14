package com.company.agent.system.config.service;

import com.company.agent.system.config.vo.SystemConfigCategoryVO;

import java.util.List;

/**
 * 系统配置服务接口
 */
public interface SystemConfigService {

    /**
     * 查询指定分类下的所有配置
     * 若 category 为空则返回全部（按分类分组）
     */
    List<SystemConfigCategoryVO> getConfig(String category);

    /**
     * 查询所有配置（按分类分组）
     */
    List<SystemConfigCategoryVO> getAllConfig();

    /**
     * 批量更新配置
     */
    void updateConfig(String category, java.util.Map<String, String> configs);

    /**
     * 获取指定配置项的值（不存在或为空时返回默认值）
     *
     * @param category     配置分类
     * @param configKey    配置键
     * @param defaultValue 默认值
     */
    String getConfigValue(String category, String configKey, String defaultValue);

    /**
     * 获取指定配置项的整数值（解析失败或不存在时返回默认值）
     *
     * @param category     配置分类
     * @param configKey    配置键
     * @param defaultValue 默认值
     */
    int getConfigInt(String category, String configKey, int defaultValue);
}
