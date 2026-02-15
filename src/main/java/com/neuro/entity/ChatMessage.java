package com.neuro.entity;

import com.neuro.enums.ChatMessageStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String messageId;
    @ManyToOne(cascade = {
            CascadeType.PERSIST,
            CascadeType.MERGE,
            CascadeType.REFRESH,
            CascadeType.DETACH,
    }
    )
    @JoinColumn(name = "conversation_id", nullable = false)
    @JsonBackReference(value = "conversation-messages")

    Conversation conversation;


//    @Column(name = "sender_id", nullable = false)
//    String senderId;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false, referencedColumnName = "user_id")
    @JsonBackReference
    User sender;




    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    String message;
    @Column(name = "timestamp", nullable = false)
    Long timestamp;
    @Column(name = "is_assistant", nullable = false, columnDefinition = "boolean default false")
    Boolean isAssistant;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    ChatMessageStatus status;

    @Column(name = "created_at", nullable = false)
    LocalDateTime createdAt;

}
