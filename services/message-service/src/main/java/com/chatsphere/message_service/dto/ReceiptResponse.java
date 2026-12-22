package com.chatsphere.message_service.dto;

import com.chatsphere.message_service.entity.ReceiptStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class ReceiptResponse {

    private Long messageId;
    private Long userId;
    private ReceiptStatus status;
    private LocalDateTime deliveredAt;
    private LocalDateTime readAt;

    public ReceiptResponse(
            Long messageId,
            Long userId,
            ReceiptStatus status,
            LocalDateTime deliveredAt,
            LocalDateTime readAt
    ) {
        this.messageId = messageId;
        this.userId = userId;
        this.status = status;
        this.deliveredAt = deliveredAt;
        this.readAt = readAt;
    }
}