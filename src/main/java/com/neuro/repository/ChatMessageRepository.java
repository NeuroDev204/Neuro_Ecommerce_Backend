package com.neuro.repository;

import com.neuro.entity.ChatMessage;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    List<ChatMessage> findByConversation_ConversationIdAndCreatedAtBeforeOrderByCreatedAtDesc(
            String conversationId,
            LocalDateTime startTime,
            Pageable pageable
    );

    default List<ChatMessage> findMessagesNative(
            String conversationId,
            LocalDateTime startTime,
            int limit
    ) {
        LocalDateTime cursor = startTime == null ? LocalDateTime.now() : startTime;
        int safeLimit = limit > 0 ? limit : 20;
        return findByConversation_ConversationIdAndCreatedAtBeforeOrderByCreatedAtDesc(
                conversationId,
                cursor,
                PageRequest.of(0, safeLimit)
        );
    }

}
