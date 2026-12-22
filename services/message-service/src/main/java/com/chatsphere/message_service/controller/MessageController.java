package com.chatsphere.message_service.controller;

import com.chatsphere.message_service.dto.EditMessageRequest;
import com.chatsphere.message_service.dto.MessageResponse;
import com.chatsphere.message_service.dto.ReceiptResponse;
import com.chatsphere.message_service.dto.SendMessageRequest;
import com.chatsphere.message_service.service.MessageHistoryService;
import com.chatsphere.message_service.service.MessageService;
import com.chatsphere.message_service.service.ReceiptService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final MessageHistoryService historyService;
    private final ReceiptService receiptService;

    public MessageController(
            MessageService messageService,
            MessageHistoryService historyService,
            ReceiptService receiptService
    ) {
        this.messageService = messageService;
        this.historyService = historyService;
        this.receiptService = receiptService;
    }

    // Send a message
    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @RequestAttribute("authUserId") Long authUserId,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody SendMessageRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(messageService.sendMessage(authUserId, authorization, request));
    }

    // Message history of a chat (newest first)
    @GetMapping("/chat/{chatId}")
    public ResponseEntity<List<MessageResponse>> getHistory(
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                historyService.getHistory(authorization, chatId, page, size)
        );
    }

    // Edit my message
    @PutMapping("/{messageId}")
    public ResponseEntity<MessageResponse> editMessage(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long messageId,
            @Valid @RequestBody EditMessageRequest request
    ) {
        return ResponseEntity.ok(
                messageService.editMessage(authUserId, messageId, request.getContent())
        );
    }

    // Delete my message
    @DeleteMapping("/{messageId}")
    public ResponseEntity<MessageResponse> deleteMessage(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long messageId
    ) {
        return ResponseEntity.ok(
                messageService.deleteMessage(authUserId, messageId)
        );
    }

    // I received this message
    @PostMapping("/{messageId}/delivered")
    public ResponseEntity<ReceiptResponse> markDelivered(
            @RequestAttribute("authUserId") Long authUserId,
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long messageId
    ) {
        return ResponseEntity.ok(
                receiptService.markDelivered(authUserId, authorization, messageId)
        );
    }

    // I read this message
    @PostMapping("/{messageId}/read")
    public ResponseEntity<ReceiptResponse> markRead(
            @RequestAttribute("authUserId") Long authUserId,
            @RequestHeader("Authorization") String authorization,
            @PathVariable Long messageId
    ) {
        return ResponseEntity.ok(
                receiptService.markRead(authUserId, authorization, messageId)
        );
    }

    // Who received and read my message (sender only)
    @GetMapping("/{messageId}/receipts")
    public ResponseEntity<List<ReceiptResponse>> getReceipts(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long messageId
    ) {
        return ResponseEntity.ok(
                receiptService.getReceipts(authUserId, messageId)
        );
    }
}