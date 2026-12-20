package com.chatsphere.chat_service.controller;

import com.chatsphere.chat_service.dto.AddMemberRequest;
import com.chatsphere.chat_service.dto.ChatResponse;
import com.chatsphere.chat_service.dto.GroupCreateRequest;
import com.chatsphere.chat_service.dto.GroupUpdateRequest;
import com.chatsphere.chat_service.service.GroupService;
import com.chatsphere.chat_service.service.MembershipService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chats/groups")
public class GroupController {

    private final GroupService groupService;
    private final MembershipService membershipService;

    public GroupController(
            GroupService groupService,
            MembershipService membershipService
    ) {
        this.groupService = groupService;
        this.membershipService = membershipService;
    }

    // Create a group (I become its admin)
    @PostMapping
    public ResponseEntity<ChatResponse> createGroup(
            @RequestAttribute("authUserId") Long authUserId,
            @Valid @RequestBody GroupCreateRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(groupService.createGroup(authUserId, request));
    }

    // Rename a group / change its description (admin only)
    @PutMapping("/{chatId}")
    public ResponseEntity<ChatResponse> updateGroup(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId,
            @Valid @RequestBody GroupUpdateRequest request
    ) {
        return ResponseEntity.ok(
                groupService.updateGroup(authUserId, chatId, request)
        );
    }

    // Delete a group for everyone (admin only)
    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> deleteGroup(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId
    ) {
        groupService.deleteGroup(authUserId, chatId);
        return ResponseEntity.noContent().build();
    }

    // Add a member (admin only)
    @PostMapping("/{chatId}/members")
    public ResponseEntity<ChatResponse> addMember(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId,
            @Valid @RequestBody AddMemberRequest request
    ) {
        return ResponseEntity.ok(
                membershipService.addMember(authUserId, chatId, request.getUserId())
        );
    }

    // Remove a member (admin only)
    @DeleteMapping("/{chatId}/members/{userId}")
    public ResponseEntity<ChatResponse> removeMember(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                membershipService.removeMember(authUserId, chatId, userId)
        );
    }

    // Leave a group
    @PostMapping("/{chatId}/leave")
    public ResponseEntity<Void> leaveGroup(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId
    ) {
        membershipService.leaveGroup(authUserId, chatId);
        return ResponseEntity.noContent().build();
    }

    // Make a member an admin (admin only)
    @PutMapping("/{chatId}/admins/{userId}")
    public ResponseEntity<ChatResponse> makeAdmin(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                membershipService.makeAdmin(authUserId, chatId, userId)
        );
    }

    // Remove admin rights (admin only)
    @DeleteMapping("/{chatId}/admins/{userId}")
    public ResponseEntity<ChatResponse> removeAdmin(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long chatId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                membershipService.removeAdmin(authUserId, chatId, userId)
        );
    }
}