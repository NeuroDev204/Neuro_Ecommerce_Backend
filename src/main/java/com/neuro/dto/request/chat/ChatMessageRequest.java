package com.neuro.dto.request.chat;


import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageRequest {
    @NotBlank(message = "NOT_BLANK")
    String conversationId;

    @NotBlank(message = "NOT_BLANK")
    String message;
}
