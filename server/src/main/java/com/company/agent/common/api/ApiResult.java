package com.company.agent.common.api;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一接口返回结构
 */
@Data
public class ApiResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 状态码 200 成功 / 4xx 业务 / 5xx 服务 */
    private Integer code;

    /** 数据 */
    private T data;

    /** 提示信息 */
    private String msg;

    public ApiResult() {
    }

    public ApiResult(Integer code, T data, String msg) {
        this.code = code;
        this.data = data;
        this.msg = msg;
    }

    public static <T> ApiResult<T> success() {
        return new ApiResult<>(200, null, "success");
    }

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(200, data, "success");
    }

    public static <T> ApiResult<T> success(T data, String msg) {
        return new ApiResult<>(200, data, msg);
    }

    public static <T> ApiResult<T> fail(String msg) {
        return new ApiResult<>(500, null, msg);
    }

    public static <T> ApiResult<T> fail(Integer code, String msg) {
        return new ApiResult<>(code, null, msg);
    }
}
