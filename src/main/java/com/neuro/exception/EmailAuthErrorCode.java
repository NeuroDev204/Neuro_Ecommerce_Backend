package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum EmailAuthErrorCode implements ErrorCode {
    USER_NOT_FOUND("USER_NOT_FOUND", "Khong tim thay user", HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_VERIFIED("EMAIL_ALREADY_VERIFIED", "Email da duoc verfied", HttpStatus.BAD_REQUEST),

    EMAIL_EXISTS("EMAIL_EXISTS", "Email đã tồn tại", HttpStatus.BAD_REQUEST),
    OTP_INVALID("OTP_INVALID", "Mã OTP không hợp lệ", HttpStatus.BAD_REQUEST),
    OTP_EXPIRED("OTP_EXPIRED", "Mã OTP đã hết hạn", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    EmailAuthErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}

