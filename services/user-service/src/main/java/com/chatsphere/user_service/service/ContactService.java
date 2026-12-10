package com.chatsphere.user_service.service;

import com.chatsphere.user_service.dto.ContactRequest;
import com.chatsphere.user_service.dto.ContactResponse;
import com.chatsphere.user_service.entity.Contact;
import com.chatsphere.user_service.entity.UserProfile;
import com.chatsphere.user_service.repository.ContactRepository;
import com.chatsphere.user_service.repository.UserProfileRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactRepository contactRepository;
    private final UserProfileRepository userProfileRepository;

    public ContactService(
            ContactRepository contactRepository,
            UserProfileRepository userProfileRepository
    ) {
        this.contactRepository = contactRepository;
        this.userProfileRepository = userProfileRepository;
    }

    // 1. Add a contact to my list
    @Transactional
    public ContactResponse addContact(
            Long ownerUserId,
            ContactRequest request
    ) {

        Long contactUserId = request.getContactUserId();

        if (ownerUserId.equals(contactUserId)) {
            throw new IllegalArgumentException(
                    "You cannot add yourself as a contact"
            );
        }

        UserProfile contactProfile = userProfileRepository
                .findByAuthUserId(contactUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (contactRepository.existsByOwnerUserIdAndContactUserId(
                ownerUserId, contactUserId)) {
            throw new IllegalStateException("Contact already added");
        }

        Contact contact = new Contact();
        contact.setOwnerUserId(ownerUserId);
        contact.setContactUserId(contactUserId);
        contact.setNickname(request.getNickname());

        return toResponse(contactRepository.save(contact), contactProfile);
    }

    // 2. Remove a contact from my list
    @Transactional
    public void removeContact(Long ownerUserId, Long contactUserId) {

        Contact contact = contactRepository
                .findByOwnerUserIdAndContactUserId(ownerUserId, contactUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Contact not found")
                );

        contactRepository.delete(contact);
    }

    // 3. List my contacts with their profile details
    @Transactional(readOnly = true)
    public List<ContactResponse> getContacts(Long ownerUserId) {

        return contactRepository.findByOwnerUserId(ownerUserId)
                .stream()
                .map(contact -> {
                    UserProfile profile = userProfileRepository
                            .findByAuthUserId(contact.getContactUserId())
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "Contact profile is missing"
                                    )
                            );
                    return toResponse(contact, profile);
                })
                .toList();
    }

    // Shared helper: contact + profile to response
    private ContactResponse toResponse(
            Contact contact,
            UserProfile profile
    ) {

        return new ContactResponse(
                contact.getContactUserId(),
                profile.getUsername(),
                profile.getDisplayName(),
                profile.getAbout(),
                profile.getProfilePictureUrl(),
                contact.getNickname(),
                contact.getCreatedAt()
        );
    }
}