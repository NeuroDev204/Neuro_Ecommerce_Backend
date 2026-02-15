package com.neuro.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ConversationErrorCode implements ErrorCode {
    CONVERSATION_EXIST("CONVERSATION_EXIST", "Client này đã trong 1 cuộc hội thoại", HttpStatus.BAD_REQUEST),
    CONVERSATION_NOT_EXIST("CONVERSATION_NOT_EXIST", "Hội thoại không tồn tại", HttpStatus.BAD_REQUEST)

    ;


    ConversationErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private String code;
    private String message;
    private HttpStatus httpStatus;
}
