package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public enum CartItemErrorCode implements ErrorCode {
    CART_ITEM_NOT_FOUND("NOT_FOUND","Sản phẩm trong giỏ hàng không tồn tại",HttpStatus.NOT_FOUND);
    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    CartItemErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
