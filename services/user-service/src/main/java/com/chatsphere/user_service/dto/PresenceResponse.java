package com.chatsphere.user_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PresenceResponse {

    private Long authUserId;
    private boolean online;
    private LocalDateTime lastSeen;
}