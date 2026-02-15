package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum BrandErrorCode implements ErrorCode {
    BrandNotFound("NOT_FOUND", "Brand not found", HttpStatus.NOT_FOUND),
    ;
    BrandErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
