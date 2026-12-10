package com.chatsphere.user_service.controller;

import com.chatsphere.user_service.dto.ContactRequest;
import com.chatsphere.user_service.dto.ContactResponse;
import com.chatsphere.user_service.service.ContactService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/contacts")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    // Add a contact to my list
    @PostMapping
    public ResponseEntity<ContactResponse> addContact(
            @RequestAttribute("authUserId") Long authUserId,
            @Valid @RequestBody ContactRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(contactService.addContact(authUserId, request));
    }

    // List my contacts
    @GetMapping
    public ResponseEntity<List<ContactResponse>> getContacts(
            @RequestAttribute("authUserId") Long authUserId
    ) {
        return ResponseEntity.ok(contactService.getContacts(authUserId));
    }

    // Remove a contact from my list
    @DeleteMapping("/{contactUserId}")
    public ResponseEntity<Void> removeContact(
            @RequestAttribute("authUserId") Long authUserId,
            @PathVariable Long contactUserId
    ) {
        contactService.removeContact(authUserId, contactUserId);
        return ResponseEntity.noContent().build();
    }
}