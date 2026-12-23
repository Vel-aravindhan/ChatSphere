package com.chatsphere.message_service.websocket;

import java.security.Principal;

public class StompPrincipal implements Principal {

    private final String name;

    // The name holds the Auth user id, for example "2"
    public StompPrincipal(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }
}