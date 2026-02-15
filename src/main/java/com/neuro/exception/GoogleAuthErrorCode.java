package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum GoogleAuthErrorCode implements ErrorCode{
    ACCOUNT_LOCKED  ("ACCOUNT_LOCKED", "tài khoản đã bị khóa", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED_GOOGLE ("UNAUTHENTICATED", "lỗi đăng nhập google", HttpStatus.BAD_REQUEST),
    SAVE_USER_FAIL("SAVE_USER_FAIL", "lưu thông tin thất bại", HttpStatus.BAD_REQUEST),
    ;

    GoogleAuthErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
