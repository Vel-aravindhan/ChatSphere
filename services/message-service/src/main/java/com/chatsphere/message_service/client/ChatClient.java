package com.chatsphere.message_service.client;

import com.chatsphere.message_service.exception.ServiceUnavailableException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

@Component
public class ChatClient {

    private final RestClient restClient;

    public ChatClient(@Value("${chat-service.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    // Asks Chat Service: is the user behind this token a member of this chat?
    public boolean isMember(Long chatId, String authorizationHeader) {

        try {
            Map<?, ?> body = restClient.get()
                    .uri("/api/chats/{chatId}/membership", chatId)
                    .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                    .retrieve()
                    .body(Map.class);

            return body != null && Boolean.TRUE.equals(body.get("member"));

        } catch (RestClientResponseException exception) {

            if (exception.getStatusCode().is5xxServerError()) {
                throw new ServiceUnavailableException(
                        "Chat service is not available"
                );
            }

            return false;

        } catch (RestClientException exception) {
            throw new ServiceUnavailableException(
                    "Chat service is not reachable"
            );
        }
    }
}