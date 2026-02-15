package com.neuro.dto.request.notification;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SendNotificationRequest {
    private List<String> recipientIds;
    private String title;
    private String message;
    private String imageUrl;
}