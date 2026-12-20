package com.chatsphere.chat_service.controller;

import com.chatsphere.chat_service.dto.ChatResponse;
import com.chatsphere.chat_service.dto.PrivateChatRequest;
import com.chatsphere.chat_service.service.ConversationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final ConversationService conversationService;

    public ChatController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    // Start a private chat with another user, or get the existing one
    @PostMapping("/private")
    public ResponseEntity<ChatResponse> createOrGetPrivateChat(
            @RequestAttribute("authUserId") Long authUserId,
            @Valid @RequestBody PrivateChatRequest request
    ) {
        return ResponseEntity.ok(
                conversationService.createOrGetPrivateChat(
                        authUserId,
                        request.getUserId()
                )
        );
    }

    // List my chats
    @GetMapping
    public ResponseEntity<List<ChatResponse>> getMyChats(
            @RequestAttribute("authUserId") Long authUserId
    ) {
        return ResponseEntity.ok(conversationService.getMyChats(authUserId));
    }

    // Get one chat (members only)
    @GetMapping("/{chatId}")
    public ResponseEntity<ChatResponse> getChat(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId
    ) {
        return ResponseEntity.ok(conversationService.getChat(authUserId, chatId));
    }

    // Am I a member of this chat? (Message Service will use this later)
    @GetMapping("/{chatId}/membership")
    public ResponseEntity<Map<String, Object>> checkMembership(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId
    ) {
        return ResponseEntity.ok(Map.of(
                "chatId", chatId,
                "userId", authUserId,
                "member", conversationService.isMember(chatId, authUserId)
        ));
    }
}