package com.taskmanager.common;

import lombok.Getter;

/**
 * 业务异常
 * Service 层抛出此异常，由 GlobalExceptionHandler 统一捕获并返回 Result
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}

