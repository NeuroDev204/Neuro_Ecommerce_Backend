package com.neuro.controller;

import com.neuro.dto.request.PhoneLoginRequest;
import com.neuro.dto.request.PhoneRegisterRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.AuthResponse;
import com.neuro.dto.response.UserResponse;
import com.neuro.entity.User;
import com.neuro.service.PhoneAuthenticationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/phone-authentication")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)

public class PhoneAuthenticationController {
    PhoneAuthenticationService phoneAuthenticationService;
    @PostMapping("/register")
    public ApiResponse<UserResponse> registerPhoneNumber(@Valid @RequestBody PhoneRegisterRequest phoneNumber){
        return ApiResponse.<UserResponse>builder()
                .result(phoneAuthenticationService.registerWithPhoneNumber(phoneNumber))
                .message("Phone number registered successfully")
                .status(200)
                .build();
    }
    @PostMapping("/login")
    public  ApiResponse<AuthResponse> login(@Valid @RequestBody PhoneLoginRequest phoneNumber){
        AuthResponse response = phoneAuthenticationService.loginWithPhoneNumber(phoneNumber);
        return ApiResponse.<AuthResponse>builder()
                .result(response)
                .message("Login successful")
                .status(200)
                .build();
    }

}
