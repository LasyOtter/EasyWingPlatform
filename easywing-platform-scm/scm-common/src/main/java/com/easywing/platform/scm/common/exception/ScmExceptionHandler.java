package com.easywing.platform.scm.common.exception;

import com.easywing.platform.core.exception.BizException;
import com.easywing.platform.scm.common.api.Result;
import com.easywing.platform.scm.common.constant.ScmErrorCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * SCM 全局异常处理器
 * <p>
 * 将各类异常统一转换为 {@link Result}（<code>{code,message,data}</code>）结构，
 * 以 {@link Order#HIGHEST_PRECEDENCE} 覆盖平台默认的 RFC 9457 {@code GlobalExceptionHandler}。
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ScmExceptionHandler {

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException ex) {
        log.warn("业务异常: {} - {}", ex.getErrorCode(), ex.getDetail());
        return Result.fail(ex.getStatus(), ex.getDetail());
    }

    /**
     * 处理 {@code @Valid} 参数校验异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        String message = firstFieldError(ex.getBindingResult().getFieldErrors());
        log.warn("参数校验失败: {}", message);
        return Result.fail(ScmErrorCode.BAD_REQUEST, message);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        String message = firstFieldError(ex.getBindingResult().getFieldErrors());
        log.warn("参数绑定失败: {}", message);
        return Result.fail(ScmErrorCode.BAD_REQUEST, message);
    }

    /**
     * 处理约束违反异常
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException ex) {
        log.warn("参数约束违反: {}", ex.getMessage());
        return Result.fail(ScmErrorCode.BAD_REQUEST, ex.getMessage());
    }

    /**
     * 处理其他未预期异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return Result.fail(ScmErrorCode.SERVER_ERROR, "系统内部错误，请稍后重试");
    }

    private String firstFieldError(java.util.List<FieldError> fieldErrors) {
        if (fieldErrors == null || fieldErrors.isEmpty()) {
            return "请求参数校验失败";
        }
        FieldError error = fieldErrors.get(0);
        return error.getDefaultMessage() != null ? error.getDefaultMessage() : error.getField();
    }
}
