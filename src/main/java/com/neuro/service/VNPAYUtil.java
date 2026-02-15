package com.neuro.service;

import jakarta.servlet.http.HttpServletRequest;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

public class VNPAYUtil {
    public static String hmacSHA512(final String key, final String data){
        try{
            final Mac hmac512 = Mac.getInstance("HmacSHA512");
            byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
            final SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "HmacSHA512");
            hmac512.init(secretKeySpec);
            byte[] result = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(2 * result.length);
            for(byte b : result){
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        }catch(Exception e){
            return "";
        }
    }

    public static String getIpAddress(HttpServletRequest request){
        String ipAddress = request.getHeader("X-FORWARDED-FOR");
        if (ipAddress == null) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }

    public static String getRandomNumber(int len){
        Random random = new Random();
        String chars = "0123456789";
        StringBuilder sb = new StringBuilder(len);
        for(int i = 0; i < len; i++){
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    public static String getPaymentUrl(Map<String, String> paramsMap, boolean encodeKey){
        return paramsMap.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .sorted(Map.Entry.comparingByKey())
                .map(e ->
                        (encodeKey
                                ? URLEncoder.encode(e.getKey(), StandardCharsets.US_ASCII)
                                : e.getKey())
                                + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII)
                )
                .collect(Collectors.joining("&"));
    }
}
