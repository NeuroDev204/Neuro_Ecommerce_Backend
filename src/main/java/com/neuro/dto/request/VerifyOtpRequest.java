package com.neuro.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyOtpRequest {

    @NotBlank(message = "NOT_BLANK")
    private String email;

    @NotBlank(message = "NOT_BLANK")
    private String otp;
}