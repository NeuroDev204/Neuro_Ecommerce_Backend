package com.neuro.dto.response.user;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderUserResponse {
    String userId;
    String name;
    String email;
    String phoneNumber;
    String avatarUrl;
}
