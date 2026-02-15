package com.neuro.exception;

import org.springframework.http.HttpStatus;

// Tao inteface cho loi de dung chung
public interface ErrorCode {

    public String getCode();

    public String getMessage();

    public HttpStatus getHttpStatus();
}
