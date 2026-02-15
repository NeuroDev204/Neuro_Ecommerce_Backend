package com.neuro.dto.response.chat;

import com.neuro.entity.ChatMessage;
import com.neuro.entity.User;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConversationResponse {

    String conversationId;

    String userId;
    String userName;

    String assistantId;
    String assistantName;
    String avatar;
    LocalDateTime lastMessageAt;
    Integer assistantUnread;
    Integer userUnread;
    LocalDateTime createdAt;
    List<ChatMessageResponse> chatMessageResponses;
}
