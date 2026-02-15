package com.neuro.exception;


import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.ErrorResponse;
import jakarta.validation.UnexpectedTypeException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;

// Class nay de tap trung loi va convert loi ve 1 dinh dang
@ControllerAdvice
public class GlobalExceptionHandler {


    //    handle app exception, dua cac app exception ve dung 1 dinh dang
    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse<?>> handlingAppException (AppException appException){

        ErrorCode errorCode = appException.getErrorCode();

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(ApiResponse.builder()
                        .status(errorCode.getHttpStatus().value())
                        .message(errorCode.getHttpStatus().getReasonPhrase())
                        .errors(
                                List.of(
                                        ErrorResponse.builder()
                                                .code(errorCode.getCode())
                                                .message(errorCode.getMessage())
                                                .build()
                                )
                        )
                        .build()
                );
    }

    //   handle loi truyen du lieu sai dinh dang
    @ExceptionHandler({HttpMessageNotReadableException.class,  UnexpectedTypeException.class})
    ResponseEntity<ApiResponse<?>> handlingHttpMessage(Exception exception){

        return  ResponseEntity.badRequest().body(ApiResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .errors(
                        List.of(
                                ErrorResponse.builder()
                                        .code(InValidErrorCode.JSON_INVALID.getCode())
                                        .message(exception.getMessage())
                                        .build()
                        )
                )
                .build()
        );
    }


//    DefaultHandlerExceptionResolver , xu ly loi validate
//    DefaultHandlerExceptionResolver , xu ly loi validate
@ExceptionHandler(value = MethodArgumentNotValidException.class)
ResponseEntity<ApiResponse<?>> handlingValidation(MethodArgumentNotValidException exception) {

    List<ErrorResponse> errorResponses = new ArrayList<>();
    exception.getBindingResult().getFieldErrors().forEach(exp -> {
        ErrorResponse.ErrorResponseBuilder builder = ErrorResponse.builder()
                .filed(exp.getField());

        try {
            // Nếu message trùng với tên enum InValidErrorCode
            ErrorCode errorCode = InValidErrorCode.valueOf(exp.getDefaultMessage());
            builder.code(errorCode.getCode())
                    .message(exp.getField() + " " + errorCode.getMessage());
        } catch (IllegalArgumentException e) {
            // Nếu là custom message từ @ValidPhoneNumber thì trả nguyên văn
            builder.code("VALIDATION_ERROR")
                    .message(exp.getDefaultMessage());
        }

        errorResponses.add(builder.build());
    });

    return ResponseEntity.badRequest().body(ApiResponse.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .message(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .errors(errorResponses)
            .build()
    );
}


    // xu ly loi khi khong co quyen
    @ExceptionHandler(value = AccessDeniedException.class)
    ResponseEntity<ApiResponse<?>> handlingAccessDeniedException(AccessDeniedException exception){
        List<ErrorResponse> apiResponseList = new ArrayList<>();
        apiResponseList.add(ErrorResponse.builder()
                .code(PermissionErrorCode.FORBIDDEN.getCode())
                .message(PermissionErrorCode.FORBIDDEN.getMessage())
                .build());

        return  ResponseEntity.badRequest().body(ApiResponse.builder()
                .status(HttpStatus.FORBIDDEN.value())
                .message(HttpStatus.FORBIDDEN.getReasonPhrase())
                .errors(apiResponseList)
                .build()
        );
    }






}
