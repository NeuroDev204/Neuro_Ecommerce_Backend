package com.neuro.service;

import com.neuro.dto.request.chat.ChatMessageRequest;
import com.neuro.dto.response.chat.ChatMessageResponse;
import com.neuro.dto.response.chat.ConversationResponse;
import com.neuro.entity.ChatMessage;
import com.neuro.entity.Conversation;
import com.neuro.entity.User;
import com.neuro.enums.ChatMessageStatus;
import com.neuro.exception.AppException;
import com.neuro.exception.ConversationErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.mapper.ChatMessageMapper;
import com.neuro.repository.ChatMessageRepository;
import com.neuro.repository.ConversationRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    ConversationRepository conversationRepository;
    ChatMessageMapper chatMessageMapper;
    UserRepository userRepository;
    SimpMessagingTemplate messagingTemplate;

    public ChatMessageResponse chatMessage (ChatMessageRequest chatMessageRequest) {
        Conversation conversation = conversationRepository.findById(chatMessageRequest.getConversationId())
                .orElseThrow(() -> new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST));
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        if (!existConversation(conversation, id) ) {
            throw new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST);
        }

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setConversation(conversation);
        chatMessage.setMessage(chatMessageRequest.getMessage());
        chatMessage.setTimestamp(System.currentTimeMillis());
        chatMessage.setSender(user);
        chatMessage.setStatus(ChatMessageStatus.SENT);
        chatMessage.setIsAssistant(true);
        chatMessage.setCreatedAt(LocalDateTime.now());
        if (user.getRole().getName().equals("CLIENT")) {
            chatMessage.setIsAssistant(false);
            conversation.setAssistantUnread(conversation.getAssistantUnread() + 1);
        } else {
            conversation.setUserUnread(conversation.getUserUnread() + 1);
        }
        ChatMessageResponse chatMessageResponse =  chatMessageMapper.toChatMessageResponse(chatMessageRepository.save(chatMessage));
        conversation.setLastMessageAt(LocalDateTime.now());





        conversationRepository.save(conversation);
        if (conversation.getAssistant() == null) {
            pushRequestCommentSocket(chatMessageResponse);
        }
        else if (conversation.getUser().getUserId().equals(id)) {
            pushMessageSocket(chatMessageResponse, conversation.getAssistant().getUserId());
        }
        else if (conversation.getAssistant().getUserId().equals(id)) {
            pushMessageSocket(chatMessageResponse, conversation.getUser().getUserId());
        }

        return chatMessageResponse;
    }

    public boolean existConversation (Conversation conversation, String userId) {

        if ( conversation.getAssistant() != null && conversation.getAssistant().getUserId().equals(userId)) {
            return  true;
        }
        return conversation.getUser() !=null && conversation.getUser().getUserId().equals(userId);
    }

    public void pushRequestCommentSocket(ChatMessageResponse chatMessageResponse) {
        messagingTemplate.convertAndSend("/topic/message-pending", chatMessageResponse);
    }



    public void pushMessageSocket (ChatMessageResponse chatMessageResponse, String userId) {
        messagingTemplate.convertAndSendToUser(userId, "/queue/message", chatMessageResponse);
    }



}
