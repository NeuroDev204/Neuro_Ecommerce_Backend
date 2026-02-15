package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ProductErrorCode implements ErrorCode {
    PRODUCT_NOT_FOUND("NOT_FOUND","Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),
    PRODUCT_EXISTED("PRODUCT_EXISTED","Sản phẩm đã tồn tại", HttpStatus.CONFLICT),
    CATEGORY_NOT_FOUND("NOT_FOUND","Không tìm thấy danh mục", HttpStatus.NOT_FOUND),
    BRAND_NOT_FOUND("NOT_FOUND","Không tìm thấy nhãn hàng", HttpStatus.NOT_FOUND),
    INSUFFICIENT_STOCK("INSUFFICIENT_STOCK", "Hết Hàng",HttpStatus.CONFLICT),
    PARENT_PRODUCT_NOT_FOUND("NOT_FOUND", "Parent product not found", HttpStatus.NOT_FOUND),
    INVALID_PARENT_PRODUCT("NOT_FOUND", "Invalid parent product: parent product cannot have a parent itself", HttpStatus.NOT_FOUND),
    INVALID_PARENT_PRODUCT_LEVEL("Invalid parent product", "Invalid parent product: parent product cannot have a parent itself",  HttpStatus.NOT_FOUND),
    INVALID_PARENT_PRODUCT_SELF("Invalid parent product", "A product cannot be its own parent" , HttpStatus.NOT_FOUND),
    CIRCULAR_PARENT_REFERENCE("Invalid parent product", "Circular parent reference detected",  HttpStatus.NOT_FOUND),
    ;

    ProductErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
