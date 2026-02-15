package com.neuro.controller;

import com.neuro.dto.request.email.EmailRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.service.AdminService;
import com.neuro.service.EmailService;
import jakarta.mail.MessagingException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.cglib.core.Local;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AdminController {
    AdminService adminService;
    private final EmailService emailService;

    @GetMapping("/revenue/day")
    public ResponseEntity<InputStreamResource> exportRevenueReportByDay() throws IOException{
        ByteArrayInputStream in = adminService.exportRevenueReportByDay();
        String filename = "BaoCaoDoanhThu_Ngay_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(in));
    }
    @GetMapping("/revenue/month")
    public ResponseEntity<InputStreamResource> exportRevenueReportByMonth() throws IOException{
        ByteArrayInputStream in = adminService.exportRevenueReportByMonth();
        String fileName = "BaoCaoDoanhThu_Thang_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM_HHmm")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=" + fileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spredsheetml.sheet"))
                .body(new InputStreamResource(in));
    }
    @GetMapping("/revenue/year")
    public ResponseEntity<InputStreamResource> exportRevenueReportByYear() throws IOException{
        ByteArrayInputStream in = adminService.exportRevenueReportByYear();
        String fileName = "BaoCaoDoanhThu_Nam_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=" +fileName)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spredsheetml.sheet"))
                .body(new InputStreamResource(in));
    }
    @GetMapping("/export/products")
    public ResponseEntity<byte[]> exportProducts() throws IOException {
        ByteArrayInputStream stream = adminService.exportProductReport();
        String filename = "products_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .body(stream.readAllBytes());
    }
    @PostMapping("/send-notification-to-one")
    public ApiResponse<Map<String, Object>> sendNotification(@RequestBody EmailRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }

            if (request.getSubject() == null || request.getSubject().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Tiêu đề không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }

            if (request.getContent() == null || request.getContent().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nội dung không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }
            emailService.sendMailToOne(
                    request.getEmail(),
                    request.getSubject(),
                    request.getContent()
            );

            response.put("success", true);
            response.put("message", "Đã gửi email thông báo đến: " + request.getEmail());
            return  ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();

        } catch (MessagingException e) {
            response.put("success", false);
            response.put("message", "Lỗi khi gửi email: " + e.getMessage());
            return ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();
        }
    }
    @PostMapping("/send-notification-to-all")
    public ApiResponse<Map<String, Object>> sendNotificationToAll(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        try{
            String subject = request.get("subject");
            String content = request.get("content");
            if (subject == null || subject.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Tiêu đề không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nội dung không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }

            emailService.sendEmailToAll( subject, content);

            response.put("success", true);
            response.put("message", "Đã gửi email thông báo đến tất cả mọi người");
            return ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();

        } catch (MessagingException e) {
            response.put("success", false);
            response.put("message", "Lỗi khi gửi email: " + e.getMessage());
            return ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();
        }
        }

    @PostMapping("/send-notification-to-group")
    public ApiResponse<Map<String, Object>> sendNotificationToGroup(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<String> emails = (List<String>) request.get("emails");
            String subject = (String) request.get("subject");
            String content = (String) request.get("content");

            if (emails == null || emails.isEmpty()) {
                response.put("success", false);
                response.put("message", "Email không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }
            if (subject == null || subject.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Tiêu đề không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }
            if (content == null || content.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Nội dung không được để trống");
                return ApiResponse.<Map<String, Object>>builder()
                        .result(response)
                        .build();
            }

            emailService.sendEmailToGroup(emails, subject, content);

            response.put("success", true);
            response.put("message", "Đã gửi email thông báo đến: " + emails);
            return ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();

        } catch (MessagingException e) {
            response.put("success", false);
            response.put("message", "Lỗi khi gửi email: " + e.getMessage());
            return ApiResponse.<Map<String, Object>>builder()
                    .result(response)
                    .build();
        }
    }

}
