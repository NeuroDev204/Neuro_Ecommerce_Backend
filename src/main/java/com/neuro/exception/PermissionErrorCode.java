package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum PermissionErrorCode implements ErrorCode{
    FORBIDDEN("FORBIDDEN","bạn không có quyền truy cập", HttpStatus.FORBIDDEN),
    ;

    PermissionErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
