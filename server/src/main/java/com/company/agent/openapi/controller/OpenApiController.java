package com.company.agent.openapi.controller;

import com.company.agent.agent.service.AgentChatService;
import com.company.agent.agent.service.AgentService;
import com.company.agent.agent.vo.AgentChatRequest;
import com.company.agent.agent.vo.AgentChatVO;
import com.company.agent.agent.vo.AgentVO;
import com.company.agent.common.api.ApiResult;
import com.company.agent.openapi.vo.OpenApiChatRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 开放 API 接口（/open-api/*，供第三方系统集成）
 * 统一鉴权由 OpenApiAuthFilter 完成，请求头携带 X-API-Key。
 */
@Slf4j
@RestController
@RequestMapping("/open-api")
public class OpenApiController {

    @Resource
    private AgentChatService agentChatService;

    @Resource
    private AgentService agentService;

    /**
     * Agent 对话
     */
    @PostMapping("/agent/chat")
    public ApiResult<AgentChatVO> chat(@Valid @RequestBody OpenApiChatRequest request) {
        log.info("开放 API Agent 对话 | agentId={} | apiKeyId={}",
                request.getAgentId(), currentApiKeyId());
        AgentChatRequest chatRequest = new AgentChatRequest();
        chatRequest.setAgentId(request.getAgentId());
        chatRequest.setMessage(request.getMessage());
        return ApiResult.success(agentChatService.chat(chatRequest));
    }

    /**
     * Agent 状态查询（含基础信息与运行指标）
     */
    @GetMapping("/agent/status")
    public ApiResult<AgentVO> status(@RequestParam("agentId") String agentId) {
        log.info("开放 API Agent 状态查询 | agentId={} | apiKeyId={}", agentId, currentApiKeyId());
        return ApiResult.success(agentService.getAgentDetail(agentId));
    }

    /**
     * 读取过滤器写入的 Key ID（无则返回空）
     */
    private Object currentApiKeyId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        return attributes.getRequest().getAttribute("openApiKeyId");
    }
}
