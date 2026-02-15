package com.neuro.service;

import com.neuro.dto.request.chat.GetConversationMessageRequest;
import com.neuro.dto.request.chat.GetConversationPendingRequest;
import com.neuro.dto.response.chat.ChatMessageResponse;
import com.neuro.dto.response.chat.ConversationResponse;
import com.neuro.entity.ChatMessage;
import com.neuro.entity.Conversation;
import com.neuro.entity.User;
import com.neuro.exception.AppException;
import com.neuro.exception.ConversationErrorCode;
import com.neuro.exception.UserErrorCode;
import com.neuro.mapper.ChatMessageMapper;
import com.neuro.mapper.ConversationMapper;
import com.neuro.repository.ChatMessageRepository;
import com.neuro.repository.ConversationRepository;
import com.neuro.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.management.relation.RoleStatus;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationService {

    ConversationRepository conversationRepository;
    UserRepository userRepository;
    ConversationMapper conversationMapper;
    ChatMessageRepository chatMessageRepository;
    ChatMessageMapper chatMessageMapper;
    SimpMessagingTemplate messagingTemplate;

    // client muon nhan tin voi nhan vien
    @PreAuthorize("hasRole('CLIENT')")
   public ConversationResponse clientCreateConversation () {
       var context = SecurityContextHolder.getContext();
       String id = context.getAuthentication().getName();
       Conversation conversation = conversationRepository.findByUser_UserId(id).orElse(null);
       if (conversation != null) {
           throw new AppException(ConversationErrorCode.CONVERSATION_EXIST);
       }

       User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
       conversation = new Conversation();
       conversation.setUser(user);
       conversation.setCreatedAt(LocalDateTime.now());
       conversation.setLastMessageAt(LocalDateTime.now());
       ConversationResponse conversationResponse = conversationMapper.toConversationResponse(conversationRepository.save(conversation));
        pushRequestCommentSocket(conversationResponse);
       return conversationResponse;
   }

    // lay danh sach hoi thoai dang cho nhan vien
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<ConversationResponse> getConversationsPending (GetConversationPendingRequest request) {

        List<Conversation> conversations = conversationRepository.findConversationsBefore(request.getTime(), request.getLimit());

        return conversations.stream()
                .map(conversationMapper::toConversationResponse)
                .collect(Collectors.toList());
    }


    // lay danh sach hoi thoai da nhan
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public Page<ConversationResponse> getConversations (int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("lastMessageAt").descending());
//       toConversationResponse

        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Page<Conversation> conversations = Page.empty(pageable);
        if (user.getRole().getName().equals("ADMIN")) {
            conversations = conversationRepository.findByAssistantIsNotNull(pageable);

        } else if (user.getRole().getName().equals("STAFF")){
            conversations = conversationRepository.findByAssistant_UserId(id, pageable);
        }


        return  conversations.map(conversationMapper::toConversationResponse);
    }

    @PreAuthorize("hasRole('CLIENT')")
    public  ConversationResponse getConversationClient () {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        Conversation conversation = conversationRepository.findByUser_UserId(id).orElseThrow(() -> new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST));
        return conversationMapper.toConversationResponse(conversation);
    }

    // nhan doan hoi thoai cua clien
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public void receiveConversation (String conversationId) {
        Conversation conversation = conversationRepository.findByConversationIdAndAssistantIsNull(conversationId)
                .orElseThrow(() -> new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST));
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));
        conversation.setAssistant(user);
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);
   }

   // lay noi dung cua cuoc hoi thoai
   public ConversationResponse getConversation (GetConversationMessageRequest request) {

        var context = SecurityContextHolder.getContext();
       String id = context.getAuthentication().getName();
       User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

       Conversation conversation = conversationRepository.findById(request.getConversationId())
               .orElseThrow(() -> new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST));


       if (!user.getRole().getName().equals("ADMIN")) {
           if (conversation.getAssistant() != null) {
               if (!existConversation(conversation, user.getUserId())) {
                   throw new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST);
               }
           }
       }

       ConversationResponse conversationResponse = conversationMapper.toConversationResponse(conversation);
       List<ChatMessage> chatMessages = chatMessageRepository.findMessagesNative(request.getConversationId(), request.getTime(),request.getLimit());

       List<ChatMessageResponse> chatMessageResponses = new ArrayList<>();
       for (ChatMessage chatMessage : chatMessages) {
           chatMessageResponses.add(chatMessageMapper.toChatMessageResponse(chatMessage));
       }
       conversationResponse.setChatMessageResponses(chatMessageResponses);

       return conversationResponse;
   }

    public boolean existConversation (Conversation conversation, String userId) {
        if ( conversation.getAssistant() != null && conversation.getAssistant().getUserId().equals(userId)) {
            return  true;
        }
        return conversation.getUser() != null && conversation.getUser().getUserId().equals(userId);
    }



    public void pushRequestCommentSocket(ConversationResponse commentResponse) {
        messagingTemplate.convertAndSend("/topic/conversation-pending", commentResponse);
    }



    public void readConversation (String idConversation) {
        var context = SecurityContextHolder.getContext();
        String id = context.getAuthentication().getName();
        User user = userRepository.findById(id).orElseThrow(() -> new AppException(UserErrorCode.USER_NOT_EXISTED));

        Conversation conversation = conversationRepository.findById(idConversation)
                .orElseThrow(() -> new AppException(ConversationErrorCode.CONVERSATION_NOT_EXIST));


        if (conversation.getAssistant() != null && existConversation(conversation, user.getUserId())) {
            if (user.getRole().getName().equals("CLIENT") )   {
                conversation.setUserUnread(0);
            } else {
                conversation.setAssistantUnread(0);
            }
            conversationRepository.save(conversation);
        }



    }











}
