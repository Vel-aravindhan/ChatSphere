package com.chatsphere.message_service.websocket;

import com.chatsphere.message_service.dto.LiveEvent;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class LiveEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public LiveEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Sends the event only after the database transaction has committed,
    // so users never see a message that was rolled back
    public void publish(Long chatId, String type, Object payload) {

        Runnable send = () -> messagingTemplate.convertAndSend(
                "/topic/chat/" + chatId,
                new LiveEvent(type, payload)
        );

        if (TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            send.run();
                        }
                    }
            );

        } else {
            send.run();
        }
    }
}