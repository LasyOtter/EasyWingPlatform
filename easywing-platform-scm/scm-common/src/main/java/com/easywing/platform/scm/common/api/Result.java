package com.easywing.platform.scm.common.api;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一响应包装
 * <p>
 * 与 SCM REST API 文档约定的 <code>{code,message,data}</code> 结构保持一致，
 * code 为 HTTP 风格状态码（200 成功，400 参数错误，404 不存在等）。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Data
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final int SUCCESS = 200;
    public static final String SUCCESS_MESSAGE = "success";

    /**
     * 状态码（HTTP 风格）
     */
    private Integer code;

    /**
     * 提示消息
     */
    private String message;

    /**
     * 业务数据
     */
    private T data;

    public Result() {
    }

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(SUCCESS, SUCCESS_MESSAGE, data);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public boolean isSuccess() {
        return code != null && code == SUCCESS;
    }
}
