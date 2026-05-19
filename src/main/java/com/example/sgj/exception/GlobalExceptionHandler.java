package com.example.sgj.exception;

import com.example.sgj.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/*
 * @RestControllerAdvice
 *   组合注解 = @ControllerAdvice + @ResponseBody
 *   全局异常处理,拦截所有 @Controller/@RestController 抛出的异常
 *   返回结果自动序列化为 JSON
 *
 *   可以指定扫描范围:
 *     @RestControllerAdvice("com.example.sgj.controller")
 *     @RestControllerAdvice(annotations = RestController.class)
 *
 * @ExceptionHandler
 *   指定该方法处理哪种异常
 *   方法参数: 被捕获的异常对象
 *   返回值: 会转为 HTTP 响应体
 *
 *   一个类中可定义多个 @ExceptionHandler,精确匹配优先
 *
 * @ResponseStatus
 *   指定返回的 HTTP 状态码
 *   不加此注解默认 200
 *   常用: BAD_REQUEST(400), NOT_FOUND(404), INTERNAL_SERVER_ERROR(500)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 处理自定义业务异常
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("Business error: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }

    // 处理参数校验失败
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        return Result.fail(400, msg);
    }

    // 兜底处理: 未预期的异常
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("Unexpected error", e);
        return Result.fail(500, "Internal server error");
    }
}
