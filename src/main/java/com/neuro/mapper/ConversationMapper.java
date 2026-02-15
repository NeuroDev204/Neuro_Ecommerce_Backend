package com.neuro.mapper;

import com.neuro.dto.response.chat.ConversationResponse;
import com.neuro.entity.Conversation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConversationMapper {


    @Mapping(source="assistant.userId", target ="assistantId")
    @Mapping(source="user.userId", target ="userId")
    @Mapping(source="assistant.name", target ="assistantName")
    @Mapping(source="user.name", target ="userName")
    @Mapping(source="user.imageUrl", target ="avatar")

    ConversationResponse toConversationResponse(Conversation conversation);

}
