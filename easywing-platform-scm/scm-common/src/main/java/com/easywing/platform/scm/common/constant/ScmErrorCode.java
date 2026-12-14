package com.easywing.platform.scm.common.constant;

/**
 * SCM 业务状态码常量
 * <p>
 * 与 SCM REST API 文档 §1.4 错误码规范保持一致，作为 {@code Result.code} 取值。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
public final class ScmErrorCode {

    private ScmErrorCode() {
    }

    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;
    public static final int UNPROCESSABLE = 422;
    public static final int SERVER_ERROR = 500;

    /** 下游服务降级（Feign fallback 触发，区别于 500 本服务系统错） */
    public static final int SERVICE_UNAVAILABLE = 503;
}
