package com.neuro.controller;


import com.neuro.dto.request.chat.ChatMessageRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.chat.ChatMessageResponse;
import com.neuro.service.ChatMessageService;
import com.cloudinary.Api;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat-messages")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessageController {

    ChatMessageService chatMessageService;

    @PostMapping("")
    public ApiResponse<ChatMessageResponse> chatMessage (@RequestBody @Valid ChatMessageRequest chatMessageRequest) {
        return ApiResponse.<ChatMessageResponse>builder()
                .result(chatMessageService.chatMessage(chatMessageRequest))
                .build();
    }
}
