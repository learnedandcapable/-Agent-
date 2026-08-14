package com.company.agent.openapi.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.agent.common.exception.ServiceException;
import com.company.agent.openapi.entity.OpenApiKey;
import com.company.agent.openapi.mapper.OpenApiKeyMapper;
import com.company.agent.openapi.service.OpenApiKeyService;
import com.company.agent.openapi.vo.OpenApiKeyCreateVO;
import com.company.agent.openapi.vo.OpenApiKeyRequest;
import com.company.agent.openapi.vo.OpenApiKeyVO;
import com.company.agent.system.user.service.UserInfoService;
import com.company.agent.system.user.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 开放 API Key 服务实现
 * Key 明文仅创建/重置时返回一次，库中仅存储 SHA-256 哈希。
 */
@Slf4j
@Service
public class OpenApiKeyServiceImpl implements OpenApiKeyService {

    /** Key 前缀 */
    private static final String KEY_PREFIX = "sk-";

    /** 状态：启用 */
    private static final String STATUS_ENABLED = "enabled";

    @Resource
    private OpenApiKeyMapper openApiKeyMapper;

    @Resource
    private UserInfoService userInfoService;

    @Override
    public List<OpenApiKeyVO> listKeys() {
        log.info("查询开放 API Key 列表");
        LambdaQueryWrapper<OpenApiKey> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(OpenApiKey::getCreateTime);
        List<OpenApiKey> keys = openApiKeyMapper.selectList(wrapper);
        return keys.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpenApiKeyCreateVO createKey(OpenApiKeyRequest request) {
        log.info("创建开放 API Key | name={}", request.getName());
        String plainKey = generateKey();
        OpenApiKey entity = new OpenApiKey();
        entity.setName(request.getName());
        entity.setAppId(request.getAppId());
        entity.setApiKey(hashKey(plainKey));
        entity.setQpsLimit(normalizeLimit(request.getQpsLimit(), 100));
        entity.setDailyLimit(normalizeLimit(request.getDailyLimit(), 0));
        entity.setStatus(STATUS_ENABLED);
        entity.setExpireTime(calcExpireTime(request.getExpireDays()));
        entity.setCreatorId(currentUserId());
        entity.setDeleteFlag(0);
        openApiKeyMapper.insert(entity);
        log.info("创建开放 API Key 成功 | id={}", entity.getId());
        OpenApiKeyCreateVO vo = new OpenApiKeyCreateVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setKey(plainKey);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateKey(OpenApiKeyRequest request) {
        log.info("编辑开放 API Key | id={}", request.getId());
        OpenApiKey entity = requireKey(request.getId());
        OpenApiKey update = new OpenApiKey();
        update.setId(entity.getId());
        update.setName(request.getName());
        update.setAppId(request.getAppId());
        update.setQpsLimit(normalizeLimit(request.getQpsLimit(), entity.getQpsLimit()));
        update.setDailyLimit(normalizeLimit(request.getDailyLimit(), entity.getDailyLimit()));
        update.setExpireTime(calcExpireTime(request.getExpireDays()));
        update.setUpdateTime(LocalDateTime.now());
        openApiKeyMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteKey(String id) {
        log.info("删除开放 API Key | id={}", id);
        OpenApiKey entity = requireKey(id);
        OpenApiKey update = new OpenApiKey();
        update.setId(entity.getId());
        update.setDeleteFlag(1);
        update.setUpdateTime(LocalDateTime.now());
        openApiKeyMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleStatus(String id) {
        OpenApiKey entity = requireKey(id);
        String newStatus = STATUS_ENABLED.equals(entity.getStatus()) ? "disabled" : STATUS_ENABLED;
        log.info("切换开放 API Key 状态 | id={} | status={}", id, newStatus);
        OpenApiKey update = new OpenApiKey();
        update.setId(entity.getId());
        update.setStatus(newStatus);
        update.setUpdateTime(LocalDateTime.now());
        openApiKeyMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OpenApiKeyCreateVO regenerateKey(String id) {
        log.info("重置开放 API Key | id={}", id);
        OpenApiKey entity = requireKey(id);
        String plainKey = generateKey();
        OpenApiKey update = new OpenApiKey();
        update.setId(entity.getId());
        update.setApiKey(hashKey(plainKey));
        update.setUpdateTime(LocalDateTime.now());
        openApiKeyMapper.updateById(update);
        OpenApiKeyCreateVO vo = new OpenApiKeyCreateVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setKey(plainKey);
        return vo;
    }

    // ==================== 内部方法 ====================

    /**
     * 生成明文 Key：sk- + 32 位随机串
     */
    private String generateKey() {
        return KEY_PREFIX + RandomUtil.randomString(32);
    }

    /**
     * 计算 Key 哈希（SHA-256）
     */
    private String hashKey(String plainKey) {
        return DigestUtil.sha256Hex(plainKey);
    }

    /**
     * 根据过期天数计算过期时间，<=0 返回 null（永不过期）
     */
    private LocalDateTime calcExpireTime(Integer expireDays) {
        if (expireDays == null || expireDays <= 0) {
            return null;
        }
        return LocalDateTime.now().plusDays(expireDays);
    }

    /**
     * 规范化限制值：null 或 <=0 时使用默认值
     */
    private Integer normalizeLimit(Integer value, Integer defaultValue) {
        if (value == null || value <= 0) {
            return defaultValue;
        }
        return value;
    }

    /**
     * 获取当前登录用户 ID（未登录返回 null）
     */
    private Long currentUserId() {
        try {
            return StpUtil.getLoginIdAsLong();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 查询 Key，不存在抛 404
     */
    private OpenApiKey requireKey(String id) {
        if (StrUtil.isBlank(id)) {
            throw new ServiceException(400, "ID 不能为空");
        }
        OpenApiKey entity = openApiKeyMapper.selectById(Long.valueOf(id));
        if (entity == null || entity.getDeleteFlag() == null || entity.getDeleteFlag() != 0) {
            throw new ServiceException(404, "API Key 不存在");
        }
        return entity;
    }

    /**
     * 实体转 VO（Key 脱敏，仅展示末 6 位）
     */
    private OpenApiKeyVO toVO(OpenApiKey entity) {
        OpenApiKeyVO vo = new OpenApiKeyVO();
        vo.setId(String.valueOf(entity.getId()));
        vo.setName(entity.getName());
        vo.setAppId(entity.getAppId());
        String hash = entity.getApiKey();
        if (StrUtil.isNotBlank(hash) && hash.length() >= 6) {
            vo.setApiKeyMask(KEY_PREFIX + "****" + hash.substring(hash.length() - 6));
        } else {
            vo.setApiKeyMask(KEY_PREFIX + "****");
        }
        vo.setQpsLimit(entity.getQpsLimit());
        vo.setDailyLimit(entity.getDailyLimit());
        vo.setStatus(entity.getStatus());
        vo.setExpireTime(entity.getExpireTime());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        // 创建人名称
        if (entity.getCreatorId() != null) {
            try {
                UserVO userVO = userInfoService.detail(entity.getCreatorId());
                if (userVO != null) {
                    vo.setCreatorName(StrUtil.isNotBlank(userVO.getNickname())
                            ? userVO.getNickname() : userVO.getUsername());
                }
            } catch (Exception e) {
                vo.setCreatorName("用户" + entity.getCreatorId());
            }
        }
        return vo;
    }
}
