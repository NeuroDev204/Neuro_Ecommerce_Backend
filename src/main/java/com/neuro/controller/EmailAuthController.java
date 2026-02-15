package com.neuro.controller;


import com.neuro.dto.request.EmailRegisterRequest;
import com.neuro.dto.request.VerifyOtpRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.EmailRegisterResponse;
import com.neuro.entity.User;
import com.neuro.service.EmailAuthService;
import com.neuro.service.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/email-auth")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)


public class EmailAuthController {


    private final EmailAuthService emailAuthService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/register-email")
    public ApiResponse<EmailRegisterResponse> registerByEmail( @RequestBody @Valid EmailRegisterRequest request) {
        return ApiResponse.<EmailRegisterResponse>builder()
                    .result(emailAuthService.registerByEmail(request))
                    .message("Phone Email registered successfully")
                    .status(200)
                    .build();
        }
    @PostMapping("/resend-otp")
    public ApiResponse<String> resendOtp(@RequestBody String email) {
        emailAuthService.resendOtp(email);
        return ApiResponse.<String>builder()
                .result("OTP mới đã được gửi đến email " + email)
                .message("Resend OTP thành công")
                .status(HttpStatus.OK.value())
                .build();
    }



    @PostMapping("/verify-otp")
    public ApiResponse<Boolean> verifyOtp(@RequestBody @Valid VerifyOtpRequest request) {
        boolean verified = emailAuthService.verifyOtp(request.getEmail(), request.getOtp());

        if (verified) {
            return ApiResponse.<Boolean>builder()
                    .result(true)
                    .message("Xác minh email thành công, tài khoản đã kích hoạt")
                    .status(HttpStatus.OK.value())
                    .build();
        } else
            {
            return ApiResponse.<Boolean>builder()
                    .result(false)
                    .message("Mã OTP không hợp lệ hoặc đã hết hạn")
                    .status(HttpStatus.BAD_REQUEST.value())
                    .build();
        }
    }

    @GetMapping("/test")
    public String test ()
    {
        return "Test";
    }



}
