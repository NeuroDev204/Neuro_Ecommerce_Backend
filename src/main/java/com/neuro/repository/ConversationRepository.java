package com.neuro.repository;

import com.neuro.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, String> {

    Optional<Conversation> findByUser_UserId(String userId);

    Page<Conversation> findByAssistant_UserId(String assistantId, Pageable pageable);

    List<Conversation> findByAssistantIsNullAndLastMessageAtBeforeOrderByLastMessageAtDesc(
            LocalDateTime startTime,
            Pageable pageable
    );

    default List<Conversation> findConversationsBefore(LocalDateTime startTime, int limit) {
        LocalDateTime cursor = startTime == null ? LocalDateTime.now() : startTime;
        int safeLimit = limit > 0 ? limit : 20;
        return findByAssistantIsNullAndLastMessageAtBeforeOrderByLastMessageAtDesc(
                cursor,
                PageRequest.of(0, safeLimit)
        );
    }

    Page<Conversation> findByAssistantIsNotNull(Pageable pageable);

    Optional<Conversation> findByConversationIdAndAssistantIsNull(String conversationId);

}
