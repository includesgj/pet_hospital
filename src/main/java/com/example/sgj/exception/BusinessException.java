package com.example.sgj.exception;

/*
 * 自定义业务异常
 *   继承 RuntimeException,可在 Service 层抛出,由 GlobalExceptionHandler 统一处理
 *   为什么不继承 Exception? RuntimeException 不需要 throws,代码更简洁
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() { return code; }
}
