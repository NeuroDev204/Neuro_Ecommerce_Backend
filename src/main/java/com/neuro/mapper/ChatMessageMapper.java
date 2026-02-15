package com.neuro.mapper;

import com.neuro.dto.request.chat.ChatMessageRequest;
import com.neuro.dto.response.chat.ChatMessageResponse;
import com.neuro.entity.ChatMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {


    @Mapping(source="sender.userId", target ="senderId")
    @Mapping(source="sender.name", target ="senderName")
    @Mapping(source="conversation.conversationId", target ="conversationId")

    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);


}
