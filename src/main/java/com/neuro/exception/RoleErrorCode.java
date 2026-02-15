package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum RoleErrorCode implements ErrorCode {
    ROLE_NOT_FOUND("ROLE_NOT_FOUND", "không tìm thấy quyền", HttpStatus.NOT_FOUND),
    ROLE_NOT_PERMIT("ROLE_NOT_PERMIT", "không tìm DUOC QUYEN", HttpStatus.NOT_FOUND),;

    RoleErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
