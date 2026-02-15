package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum TokenErrorCode implements ErrorCode{
    TOKEN_NOT_EXISTED("TOKEN_NOT_EXISTED", "Token không tồn tại", HttpStatus.BAD_REQUEST),
    TOKEN_INVALIDATED("TOKEN_INVALIDATED", "Token đã bị thu hồi", HttpStatus.BAD_REQUEST),
    INVALID_SIGNATURE("INVALID_SIGNATURE","chữ ký không hợp lệ", HttpStatus.BAD_REQUEST),
    ;
    TokenErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
