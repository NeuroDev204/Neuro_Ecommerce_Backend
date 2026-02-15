package com.neuro.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "conversations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class Conversation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    String conversationId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "asisstant_id", nullable = true)

    User assistant;
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "conversation-messages")
    Set<ChatMessage> messages = new HashSet<>();
    LocalDateTime createdAt;

    @Column(name = "last_message_at", nullable = true)
    LocalDateTime 	lastMessageAt;

    @Column(name = "assistant_unread", nullable = true)
    int assistantUnread;

    @Column(name = "user_unread", nullable = true)
    int userUnread;
}
