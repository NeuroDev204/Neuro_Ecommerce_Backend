package com.neuro.dto.request.notification;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendNotificationToUserRequest {
    String recipientId;
    String title;
    String message;
    String imageUrl;
}


