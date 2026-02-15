package com.neuro.exception;





import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum NotificationErrorCode implements ErrorCode {
    NOTIFICATION_NOT_FOUND("NOTIFICATION_NOT_FOUND","Không THE TIM THAY NOTIFICATION", HttpStatus.NOT_FOUND),
    NOTIFICATION_ERROR_CODE("NOTIFICATION_ERROR_CODE"," NOTIFICATION_ERROR_CODE", HttpStatus.NOT_FOUND),
    ;
    NotificationErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}


