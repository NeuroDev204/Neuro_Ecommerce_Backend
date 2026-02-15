package com.neuro.controller;

import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.PaymentResponse;
import com.neuro.service.VNPayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VNPayController {

    VNPayService vnPayService;

    @GetMapping("/vn-pay")
    public ApiResponse<PaymentResponse.VNPayResponse> pay(HttpServletRequest request) {
        return ApiResponse.<PaymentResponse.VNPayResponse>builder()
                .result(vnPayService.createVnPayPayment(request))
                .build();
    }
    @GetMapping("/vn-pay-callback")
    public ApiResponse<PaymentResponse.VNPayResponse> payCallbackHandler(HttpServletRequest request) {
        String responseCode = request.getParameter("vnp_ResponseCode");
        boolean success = "00".equals(responseCode);
        return ApiResponse.<PaymentResponse.VNPayResponse>builder()
                .result(PaymentResponse.VNPayResponse.builder()
                        .code(success ? "00" : responseCode)
                        .message(success ? "Success" : "Failure")
                        .paymentUrl("")
                        .build())
                .build();
    }
}
