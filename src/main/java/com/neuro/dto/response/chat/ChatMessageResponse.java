package com.neuro.dto.response.chat;


import com.neuro.entity.Conversation;
import com.neuro.enums.ChatMessageStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageResponse {

    String messageId;
    String senderId;
    String senderName;
    String message;
    Long timestamp;
    Boolean isAssistant;
    ChatMessageStatus status;
    LocalDateTime createdAt;
    String conversationId;

}
