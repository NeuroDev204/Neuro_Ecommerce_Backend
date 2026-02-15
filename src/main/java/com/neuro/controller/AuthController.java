package com.neuro.controller;

import com.neuro.dto.request.IntrospectRequest;
import com.neuro.dto.request.RefreshRequest;
import com.neuro.dto.request.user.LoginRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.AuthResponse;
import com.neuro.dto.response.IntrospectResponse;
import com.neuro.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.ParseException;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthController {

    AuthenticationService authenticationService;

    @PostMapping("/introspect")
    public ApiResponse<IntrospectResponse> introspect(@Valid @RequestBody IntrospectRequest introspectRequest) throws ParseException, JOSEException {
        var result = authenticationService.introspect(introspectRequest);
        return ApiResponse.<IntrospectResponse>builder()
                .result(result)
                .message("Introspection successful")
                .status(200)
                .build();
    }
    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refeshToken(@Valid @RequestBody RefreshRequest request) throws ParseException, JOSEException {
        var result = authenticationService.refreshToken(request);
        return ApiResponse.<AuthResponse>builder()
                .result(result)
                .message("Token refreshed successfully")
                .status(200)
                .build();
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        var result = authenticationService.login(request.getUsername(), request.getPassword());
        return ApiResponse.<AuthResponse>builder()
                .result(result)
                .message("Login successful")
                .status(200)
                .build();
    }





}
