package com.chatsphere.message_service.websocket;

import com.chatsphere.message_service.client.ChatClient;
import com.chatsphere.message_service.dto.LiveEvent;
import com.chatsphere.message_service.dto.SendMessageRequest;
import com.chatsphere.message_service.dto.TypingEvent;
import com.chatsphere.message_service.dto.TypingRequest;
import com.chatsphere.message_service.service.MessageService;

import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class ChatSocketController {

    private final MessageService messageService;
    private final ChatClient chatClient;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatSocketController(
            MessageService messageService,
            ChatClient chatClient,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messageService = messageService;
        this.chatClient = chatClient;
        this.messagingTemplate = messagingTemplate;
    }

    // Send a message over the WebSocket. Everyone in the chat receives it live.
    @MessageMapping("/chat.send")
    public void send(
            @Payload SendMessageRequest request,
            Principal principal,
            SimpMessageHeaderAccessor headerAccessor
    ) {

        if (request.getChatId() == null || request.getType() == null) {
            throw new IllegalArgumentException("Chat id and message type are required");
        }

        Long userId = Long.valueOf(principal.getName());

        messageService.sendMessage(userId, authorization(headerAccessor), request);
    }

    // "Vel is typing..." indicator (not saved anywhere)
    @MessageMapping("/chat.typing")
    public void typing(
            @Payload TypingRequest request,
            Principal principal,
            SimpMessageHeaderAccessor headerAccessor
    ) {

        if (request.getChatId() == null) {
            throw new IllegalArgumentException("Chat id is required");
        }

        if (!chatClient.isMember(request.getChatId(), authorization(headerAccessor))) {
            throw new SecurityException("You are not a member of this chat");
        }

        Long userId = Long.valueOf(principal.getName());

        messagingTemplate.convertAndSend(
                "/topic/chat/" + request.getChatId(),
                new LiveEvent(
                        "TYPING",
                        new TypingEvent(request.getChatId(), userId, request.isTyping())
                )
        );
    }

    // Errors go back only to the user who caused them
    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public Map<String, String> handleException(Exception exception) {
        return Map.of("error", String.valueOf(exception.getMessage()));
    }

    private String authorization(SimpMessageHeaderAccessor headerAccessor) {

        Map<String, Object> attributes = headerAccessor.getSessionAttributes();

        Object value = attributes == null
                ? null
                : attributes.get(StompAuthChannelInterceptor.AUTHORIZATION_ATTRIBUTE);

        if (value == null) {
            throw new SecurityException("Not authenticated");
        }

        return (String) value;
    }
}