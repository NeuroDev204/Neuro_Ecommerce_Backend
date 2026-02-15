package com.neuro.dto.response.notification;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    Integer notificationId;
    String title;
    String message;
    String imageUrl;
    LocalDateTime createdAt;
    String senderId;
    String recipientId;
    boolean viewed;
}
