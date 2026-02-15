package com.neuro.service;

import com.neuro.configuration.VNPayConfig;
import com.neuro.dto.response.PaymentResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class VNPayService {

    VNPayConfig vnPayConfig;


    public PaymentResponse.VNPayResponse createVnPayPayment(HttpServletRequest request) {
        long amount = Integer.parseInt(request.getParameter("amount")) * 100L;
        String bankCode = request.getParameter("bankCode");
        Map<String, String> vnpParamsMap = vnPayConfig.getVNPayConfig();
        vnpParamsMap.put("vnp_Amount",String.valueOf(amount));
        if(bankCode != null && !bankCode.isEmpty()){
            vnpParamsMap.put("vnp_BankCode",bankCode);
        }
        vnpParamsMap.put("vnp_IpAddr", VNPAYUtil.getIpAddress(request));

        String queryUrl = VNPAYUtil.getPaymentUrl(vnpParamsMap,true);
        String hashData = VNPAYUtil.getPaymentUrl(vnpParamsMap,false);

        String vpnSecureHash = VNPAYUtil.hmacSHA512(vnPayConfig.getSecretKey(), hashData);

        queryUrl += "&vnp_SecureHash=" + vpnSecureHash;
        String paymentUrl = vnPayConfig.getVnp_PayUrl() + "?"+queryUrl;

        return PaymentResponse.VNPayResponse.builder()
                .code("ok")
                .message("success")
                .paymentUrl(paymentUrl)
                .build();

    }
}
