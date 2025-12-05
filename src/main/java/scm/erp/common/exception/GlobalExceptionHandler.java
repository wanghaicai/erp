package scm.erp.common.exception;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import scm.erp.common.response.Result;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 用户名不存在/禁用
    @ExceptionHandler(UsernameNotFoundException.class)
    public Result<?> handleUsernameNotFound(UsernameNotFoundException e) {
        return Result.unauthorized(e.getMessage());
    }

    // 密码错误
    @ExceptionHandler(BadCredentialsException.class)
    public Result<?> handleBadCredentials(BadCredentialsException e) {
        return Result.badRequest("用户名或密码错误");
    }

    // 权限不足
    @ExceptionHandler(AccessDeniedException.class)
    public Result<?> handleAccessDenied(AccessDeniedException e) {
        return Result.forbidden(e.getMessage());
    }

    // 业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    // 系统异常
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        e.printStackTrace(); // 生产环境替换为日志
        return Result.serverError("系统异常：" + e.getMessage());
    }
}