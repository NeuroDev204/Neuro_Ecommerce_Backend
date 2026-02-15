package com.neuro.dto.response;

import lombok.Builder;

public class PaymentResponse {
    @Builder
    public static class VNPayResponse {
        public String code;
        public String message;
        public String paymentUrl;
    }
}
