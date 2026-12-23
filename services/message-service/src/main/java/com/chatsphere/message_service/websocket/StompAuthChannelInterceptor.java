package com.chatsphere.message_service.websocket;

import com.chatsphere.message_service.client.ChatClient;
import com.chatsphere.message_service.security.JwtService;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    public static final String AUTHORIZATION_ATTRIBUTE = "authorization";

    private static final String CHAT_TOPIC_PREFIX = "/topic/chat/";

    private final JwtService jwtService;
    private final ChatClient chatClient;

    public StompAuthChannelInterceptor(
            JwtService jwtService,
            ChatClient chatClient
    ) {
        this.jwtService = jwtService;
        this.chatClient = chatClient;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            authenticate(accessor);

        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            checkSubscription(accessor);
        }

        return message;
    }

    // On CONNECT: the token must be valid. Remember who the user is.
    private void authenticate(StompHeaderAccessor accessor) {

        String header = accessor.getFirstNativeHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            throw new MessagingException("Missing access token");
        }

        String token = header.substring(7);

        if (!jwtService.validateAccessToken(token)) {
            throw new MessagingException("Invalid or expired access token");
        }

        Long userId = jwtService.extractUserIdFromToken(token);

        if (userId == null) {
            throw new MessagingException("Token does not contain a user id");
        }

        accessor.setUser(new StompPrincipal(String.valueOf(userId)));

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

        if (sessionAttributes != null) {
            sessionAttributes.put(AUTHORIZATION_ATTRIBUTE, header);
        }
    }

    // On SUBSCRIBE to /topic/chat/{id}...: the user must be a member of that chat
    private void checkSubscription(StompHeaderAccessor accessor) {

        String destination = accessor.getDestination();

        if (destination == null || !destination.startsWith(CHAT_TOPIC_PREFIX)) {
            return;
        }

        Long chatId = parseChatId(destination);

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();

        String authorization = sessionAttributes == null
                ? null
                : (String) sessionAttributes.get(AUTHORIZATION_ATTRIBUTE);

        if (chatId == null
                || authorization == null
                || !chatClient.isMember(chatId, authorization)) {
            throw new MessagingException("You are not a member of this chat");
        }
    }

    private Long parseChatId(String destination) {

        String rest = destination.substring(CHAT_TOPIC_PREFIX.length());
        int slash = rest.indexOf('/');
        String id = slash >= 0 ? rest.substring(0, slash) : rest;

        try {
            return Long.valueOf(id);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}