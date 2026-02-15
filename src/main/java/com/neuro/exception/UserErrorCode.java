package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
@Getter
public enum UserErrorCode implements ErrorCode {
    USER_EXISTS("USER_EXISTS", "người dùng đã tồn tại", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND("USER_NOT_FOUND", "người dùng KHONG TIM THAY ", HttpStatus.BAD_REQUEST),

    PHONE_NUMBER_ALREADY_EXISTS("PHONE_NUMBER_ALREADY_EXISTS", "số điện thoại đã tồn tại", HttpStatus.BAD_REQUEST),
    PASSWORD_INCORRECT("PASSWORD_INCORRECT", "Mật khẩu không đúng", HttpStatus.BAD_REQUEST),
    TOKEN_EXPIRED("TOKEN_EXPIRED", "token hết hạn", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED("UNAUTHENTICATED", "không xác thực", HttpStatus.UNAUTHORIZED),
    USER_NOT_EXISTED("USER_NOT_EXISTED", "người dùng không tồn tại", HttpStatus.BAD_REQUEST),
    UPDATE_USER_FAIL("UPDATE_USER_FAIL", "cập nhật thong tin user thất bại", HttpStatus.BAD_REQUEST),
    PASSWORD_ERROR("PASSWORD_ERROR", "không đúng mật khẩu", HttpStatus.BAD_REQUEST),
    NO_PERMIT("NO_PERMIT", "KHONG CO QUYEN HAN", HttpStatus.BAD_REQUEST),
    PASSWORD_DONT_MATCH ("PASSWORD_DONT_MATCH", "mật khẩu không khớp", HttpStatus.BAD_REQUEST),
    ACCOUNT_LOGGED_OUT ("ACCOUNT_LOGGED_OUT", "tài khoản đã logout", HttpStatus.BAD_REQUEST),
    OTP_NOT_VERIFY ("OTP_NOT_VERIFY", "Otp chưa được xác thực", HttpStatus.BAD_REQUEST),
    OTP_IS_USED ("OTP_IS_USED", "Otp đã được dùng", HttpStatus.BAD_REQUEST),
    OTP_NOT_CORRECT ("OTP_NOT_CORRECT", "Otp sai", HttpStatus.BAD_REQUEST),
    USER_NOT_ADDRESS("USER_NOT_ADDRESS", "User không có địa chỉ", HttpStatus.BAD_REQUEST),
    USER_CART_EMPTY("USER_CART_EMPTY"," giỏ hàng trống ",HttpStatus.BAD_REQUEST)
            ;
    UserErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
