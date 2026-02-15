package com.neuro.controller;


import com.neuro.dto.request.chat.AdminCreateChatRequest;
import com.neuro.dto.request.chat.GetConversationMessageRequest;
import com.neuro.dto.request.chat.GetConversationPendingRequest;
import com.neuro.dto.response.ApiResponse;
import com.neuro.dto.response.chat.ConversationResponse;
import com.neuro.entity.Conversation;
import com.neuro.service.ConversationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ConversationController {

    ConversationService conversationService;

    @PostMapping("/client-create-conversation")
    public ApiResponse<ConversationResponse> clientCreateConversation () {

        return ApiResponse.<ConversationResponse>builder()
                .result( conversationService.clientCreateConversation())
                .build();
    }

    @PostMapping("/pending")
    public ApiResponse<List<ConversationResponse>> getConversationsPending (

            @RequestBody @Valid GetConversationPendingRequest request
            ) {

        return ApiResponse.<List<ConversationResponse>>builder()
                .result(conversationService.getConversationsPending(request))
                .build();
    }

    @GetMapping("")
    public ApiResponse<Page<ConversationResponse>> getConversations (
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        return ApiResponse.<Page<ConversationResponse>>builder()
                .result(conversationService.getConversations(page, size))
                .build();
    }

    @GetMapping("/client")
    public ApiResponse<ConversationResponse> getConversationClient (

    ) {

        return ApiResponse.<ConversationResponse>builder()
                .result(conversationService.getConversationClient())
                .build();
    }

    @PostMapping("/{id}")
    public ApiResponse<?> receiveConversation (
            @PathVariable String id
    ) {
        conversationService.receiveConversation(id);
        return ApiResponse.<String>builder()
                .result("Receive conversation successfully")
                .build();
    }



    @PostMapping("/get-conversation")
    public ApiResponse<ConversationResponse> getConversation (@RequestBody @Valid GetConversationMessageRequest request) {

        return  ApiResponse.<ConversationResponse>builder()
                .result(conversationService.getConversation(request))
                .build();
    }

    @PostMapping ("/read-conversation/{id}")
    public ApiResponse<String> readConversation (  @PathVariable String id) {
        conversationService.readConversation(id);
        return  ApiResponse.<String>builder()
                .result("Read successfully")
                .build();
    }





}
