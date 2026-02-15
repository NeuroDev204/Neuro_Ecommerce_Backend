package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum RatingErrorCode implements ErrorCode {
    RATING_NOT_FOUND("RATING_NOT_FOUND","Không the ratting", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND("USER_NOT_FOUND","Không TIM THAY USER DE RATING", HttpStatus.NOT_FOUND),
    PRODUCT_NOT_FOUND("PRODUCT_NOT_FOUND","Không TIM THAY PRODUCT DE RATING", HttpStatus.NOT_FOUND),

    ;

    RatingErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}


