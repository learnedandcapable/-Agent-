package com.company.agent.system.config.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.system.config.entity.SystemConfig;
import com.company.agent.system.config.mapper.SystemConfigMapper;
import com.company.agent.system.config.vo.SystemConfigCategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigMapper systemConfigMapper;

    @Override
    public List<SystemConfigCategoryVO> getConfig(String category) {
        if (StringUtils.hasText(category)) {
            log.info("查询系统配置 | category={}", category);
            LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SystemConfig::getCategory, category)
                    .orderByAsc(SystemConfig::getId);
            List<SystemConfig> list = systemConfigMapper.selectList(wrapper);
            if (CollectionUtils.isEmpty(list)) {
                return Collections.emptyList();
            }
            Map<String, String> map = list.stream()
                    .collect(Collectors.toMap(SystemConfig::getConfigKey,
                            c -> c.getConfigValue() == null ? "" : c.getConfigValue(),
                            (a, b) -> a, LinkedHashMap::new));
            SystemConfigCategoryVO vo = new SystemConfigCategoryVO();
            vo.setCategory(category);
            vo.setConfigs(map);
            return Collections.singletonList(vo);
        }
        return getAllConfig();
    }

    @Override
    public List<SystemConfigCategoryVO> getAllConfig() {
        log.info("查询全部系统配置");
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SystemConfig::getCategory, SystemConfig::getId);
        List<SystemConfig> list = systemConfigMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }
        Map<String, List<SystemConfig>> grouped = list.stream()
                .collect(Collectors.groupingBy(SystemConfig::getCategory, LinkedHashMap::new, Collectors.toList()));
        List<SystemConfigCategoryVO> result = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<SystemConfig>> entry : grouped.entrySet()) {
            Map<String, String> map = entry.getValue().stream()
                    .collect(Collectors.toMap(SystemConfig::getConfigKey,
                            c -> c.getConfigValue() == null ? "" : c.getConfigValue(),
                            (a, b) -> a, LinkedHashMap::new));
            SystemConfigCategoryVO vo = new SystemConfigCategoryVO();
            vo.setCategory(entry.getKey());
            vo.setConfigs(map);
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfig(String category, Map<String, String> configs) {
        log.info("更新系统配置 | category={} | keys={}", category,
                configs == null ? "[]" : configs.keySet());
        if (!StringUtils.hasText(category)) {
            throw new ServiceException(400, "分类不能为空");
        }
        if (configs == null || configs.isEmpty()) {
            throw new ServiceException(400, "配置项不能为空");
        }
        LocalDateTime now = LocalDateTime.now();
        for (Map.Entry<String, String> entry : configs.entrySet()) {
            LambdaUpdateWrapper<SystemConfig> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(SystemConfig::getCategory, category)
                    .eq(SystemConfig::getConfigKey, entry.getKey());
            SystemConfig existing = systemConfigMapper.selectOne(wrapper);
            if (existing == null) {
                // 不存在则插入
                SystemConfig config = new SystemConfig();
                config.setCategory(category);
                config.setConfigKey(entry.getKey());
                config.setConfigValue(entry.getValue());
                systemConfigMapper.insert(config);
            } else {
                // 存在则更新
                LambdaUpdateWrapper<SystemConfig> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(SystemConfig::getCategory, category)
                        .eq(SystemConfig::getConfigKey, entry.getKey())
                        .set(SystemConfig::getConfigValue, entry.getValue())
                        .set(SystemConfig::getUpdateTime, now);
                systemConfigMapper.update(null, updateWrapper);
            }
        }
        log.info("更新系统配置完成 | category={}", category);
    }

    @Override
    public String getConfigValue(String category, String configKey, String defaultValue) {
        if (!StringUtils.hasText(category) || !StringUtils.hasText(configKey)) {
            return defaultValue;
        }
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getCategory, category)
                .eq(SystemConfig::getConfigKey, configKey);
        SystemConfig config = systemConfigMapper.selectOne(wrapper);
        if (config == null || !StringUtils.hasText(config.getConfigValue())) {
            return defaultValue;
        }
        return config.getConfigValue();
    }

    @Override
    public int getConfigInt(String category, String configKey, int defaultValue) {
        String value = getConfigValue(category, configKey, null);
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            log.warn("系统配置整数解析失败，使用默认值 | category={} | key={} | value={}",
                    category, configKey, value);
            return defaultValue;
        }
    }
}
