package com.company.agent.openapi.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 开放 API Agent 对话请求
 */
@Data
public class OpenApiChatRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Agent ID */
    @NotBlank(message = "agentId 不能为空")
    private String agentId;

    /** 用户消息内容 */
    @NotBlank(message = "message 不能为空")
    private String message;
}
