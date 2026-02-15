package com.neuro.controller;


import com.neuro.dto.request.GoogleAuthRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.GoogleAuthResponse;
import com.neuro.entity.User;
import com.neuro.service.GoogleAuthService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/google-auth")
@RequiredArgsConstructor // autowire
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GoogleAuthController {

    GoogleAuthService googleAuthService;

    @PostMapping()
    public ApiResponse<GoogleAuthResponse> googleAuth (@RequestBody @Valid GoogleAuthRequest googleAuthRequest) {
        return ApiResponse.<GoogleAuthResponse>builder()
                .result(googleAuthService.googleAuth(googleAuthRequest))
                .build();
    }


}
