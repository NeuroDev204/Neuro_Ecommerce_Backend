package com.neuro.dto.request.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetConversationMessageRequest {

    @NotBlank(message = "NOT_BLANK")
    String conversationId;

    LocalDateTime time;

    int limit;

}
