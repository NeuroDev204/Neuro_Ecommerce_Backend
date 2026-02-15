package com.neuro.exception;


import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum BlogErrorCode implements ErrorCode {
    BLOG_NOT_FOUND("BLOG_NOT_FOUND","Không THE TIM THAY BLOG", HttpStatus.NOT_FOUND),
    CATEGORY_BLOG_NOT_FOUND("CATEGORY_BLOG_NOT_FOUND","Không THE TIM THAY CATEGORY BLOG", HttpStatus.NOT_FOUND),
    CATEGORY_IS_EXIST("CATEGORY_BLOG_IS_EXIST", "Category đã tồn tại", HttpStatus.CONFLICT);
    ;

    BlogErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}


