package com.company.agent.system.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 重置密码入参
 */
@Data
public class ResetPasswordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 新密码 */
    @NotBlank(message = "新密码不能为空")
    private String newPassword;
}
