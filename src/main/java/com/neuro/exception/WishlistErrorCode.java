package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public enum WishlistErrorCode implements ErrorCode {

    PRODUCT_EXISTED_IN_WISHLIST ("PRODUCT_EXISTED_IN_WISHLIST", "Sản phẩm đã có trong danh sách đã thích", HttpStatus.BAD_REQUEST),
    PRODUCT_NOT_EXISTED_IN_WISHLIST ("PRODUCT_NOT_EXISTED_IN_WISHLIST", "Sản phẩm không tồn tại trong danh sách đã thích", HttpStatus.BAD_REQUEST),
    PRODUCT_EXISTED_IN_CART("PRODUCT_EXISTED_IN_CART","Sản phẩm đã có trong giỏ hàng", HttpStatus.BAD_REQUEST),
    ;


    WishlistErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    };


    private String code;
    private String message;
    private HttpStatus httpStatus;
}
