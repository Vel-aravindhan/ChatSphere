package com.chatsphere.message_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class LiveEvent {

    // MESSAGE_SENT, MESSAGE_EDITED, MESSAGE_DELETED,
    // MESSAGE_DELIVERED, MESSAGE_READ, TYPING
    private String type;
    private Object payload;

    public LiveEvent(String type, Object payload) {
        this.type = type;
        this.payload = payload;
    }
}