package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum InValidErrorCode implements ErrorCode {
    JSON_INVALID ("JSON_INVALID", "lỗi định dạng", HttpStatus.BAD_REQUEST),
    NOT_BLANK ("NOT_BLANK", "không được để trống", HttpStatus.BAD_REQUEST),
    NOT_NULL ("NOT_NULL", "không được null", HttpStatus.BAD_REQUEST),
    VALIDATION_PHONE("VALIDATION_PHONE", "số điện thoại không hợp lệ", HttpStatus.BAD_REQUEST),
    MAX_LONG ("MAX_LONG","Chiều dài quá mức", HttpStatus.BAD_REQUEST ),
    SEX_INVALID("SEX_INVALID", "giới tính phải là một trong ba MALE, FEMALE, OTHER", HttpStatus.BAD_REQUEST),
    PASSWORD_INVALID("PASSWORD_INVALID", "mật khẩu có ít nhất 1 chữ hoa, số, ký tự đặc biệt, từ 8 đến 20 ký tự ", HttpStatus.BAD_REQUEST),
    USER_STATUS("USER_STATUS", "trạng thái của tài khoản phải là một trong ACTIVE, LOCK", HttpStatus.BAD_REQUEST),
    NOT_FOUND ("NOT_FOUND", " không tìm thấy", HttpStatus.NOT_FOUND),
    ;

    InValidErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
