package com.company.agent.conversation.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 会话标注请求
 */
@Data
public class ConversationMarkRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 会话 ID */
    @NotBlank(message = "会话 ID 不能为空")
    private String id;

    /** 标注类型：invalid(无效回复)/wrong(错误回复)/other(其他) */
    private String markType;

    /** 标注原因 */
    private String markReason;
}
