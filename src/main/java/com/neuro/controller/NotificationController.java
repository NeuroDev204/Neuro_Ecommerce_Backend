package com.neuro.controller;

import com.neuro.dto.request.notification.NotificationRequest;
import com.neuro.dto.request.notification.SendNotificationRequest;
import com.neuro.dto.request.notification.SendNotificationToUserRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.notification.NotificationResponse;
import com.neuro.service.NotificationService;
import com.neuro.service.NotificationViewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Tag(name = "Notification", description = "Quản lý thông báo & realtime notification")
public class NotificationController {

    NotificationService notificationService;
    NotificationViewService notificationViewService;

    @Operation(summary = "Lấy danh sách thông báo của user")
    @GetMapping("")
    public ApiResponse<List<NotificationResponse>> getMyNotifications() {
        return ApiResponse.<List<NotificationResponse>>builder()
                .result(notificationService.getUserNotifications())
                .build();
    }

    @Operation(summary = "Đánh dấu đã đọc")
    @PatchMapping("/{id}/mark-as-read")
    public ApiResponse<String> markAsRead(@PathVariable Integer id) {
        notificationViewService.markAsRead(id);
        return ApiResponse.<String>builder().result("Marked as read").build();
    }

    @Operation(summary = "Xoá thông báo")
    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Integer id) {
        notificationViewService.delete(id);
        return ApiResponse.<String>builder().result("Deleted successfully").build();
    }

    @Operation(summary = "Gửi thông báo cho 1 user")
    @PostMapping("/send-to-user")
    public ApiResponse<NotificationResponse> sendToUser(@RequestBody SendNotificationToUserRequest rq) {
        return ApiResponse.<NotificationResponse>builder()
                .result(notificationService.sendToUser(rq.getRecipientId(), rq.getTitle(), rq.getMessage(), rq.getImageUrl()))
                .build();
    }

    @Operation(summary = "Gửi thông báo cho nhiều user")
    @PostMapping("/send-to-users")
    public ApiResponse<List<NotificationResponse>> sendToUsers(
            @RequestBody SendNotificationRequest request
    ) {
        return ApiResponse.<List<NotificationResponse>>builder()
                .result(notificationService.sendToUsers(
                        request.getRecipientIds(),
                        request.getTitle(),
                        request.getMessage(),
                        request.getImageUrl()
                ))
                .build();
    }

    @Operation(summary = "Gửi thông báo cho tất cả user (broadcast)")
    @PostMapping("/send-to-all")
    public ApiResponse<NotificationResponse> sendToAll(@RequestBody NotificationRequest req) {
        return ApiResponse.<NotificationResponse>builder()
                .result(notificationService.sendToAll(req.getTitle(), req.getMessage(), req.getImageUrl()))
                .build();
    }
}
