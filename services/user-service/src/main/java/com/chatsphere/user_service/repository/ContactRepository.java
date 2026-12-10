package com.chatsphere.user_service.repository;

import com.chatsphere.user_service.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    List<Contact> findByOwnerUserId(Long ownerUserId);

    Optional<Contact> findByOwnerUserIdAndContactUserId(Long ownerUserId, Long contactUserId);

    boolean existsByOwnerUserIdAndContactUserId(Long ownerUserId, Long contactUserId);
}