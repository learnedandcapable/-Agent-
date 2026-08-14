package com.company.agent.common.util;

import cn.dev33.satoken.stp.StpUtil;
import com.company.agent.system.log.entity.OperationLog;
import com.company.agent.system.log.service.OperationLogService;
import com.company.agent.system.user.service.UserInfoService;
import com.company.agent.system.user.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 操作日志记录工具
 * 供 Controller 直接调用，记录真实操作日志
 */
@Slf4j
@Component
public class OperationLogHelper {

    @Resource
    private OperationLogService operationLogService;

    @Resource
    private UserInfoService userInfoService;

    /**
     * 记录操作日志（异步）
     *
     * @param module 模块名称
     * @param action 操作类型
     * @param target 操作对象
     */
    public void log(String module, String action, String target) {
        OperationLog logEntity = new OperationLog();
        logEntity.setModule(module);
        logEntity.setAction(action);
        logEntity.setTarget(target);

        try {
            long userId = StpUtil.getLoginIdAsLong();
            logEntity.setUserId(userId);
            // 通过用户服务获取真实用户名
            try {
                UserVO userVO = userInfoService.detail(userId);
                if (userVO != null) {
                    logEntity.setUserName(userVO.getNickname() != null
                            ? userVO.getNickname()
                            : userVO.getUsername());
                }
            } catch (Exception ex) {
                logEntity.setUserName("用户" + userId);
            }
        } catch (Exception e) {
            // 未登录场景
            logEntity.setUserName("匿名");
        }

        HttpServletRequest request = getRequest();
        if (request != null) {
            logEntity.setIp(IpUtil.getClientIp(request));
        }

        logEntity.setStatus("success");
        operationLogService.recordLog(logEntity);
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }
}
