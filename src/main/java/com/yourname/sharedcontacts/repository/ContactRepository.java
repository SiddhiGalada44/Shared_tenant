package com.yourname.sharedcontacts.repository;

import com.yourname.sharedcontacts.model.Contact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {
    Page<Contact> findByTenantId(String tenantId, Pageable pageable);
    Optional<Contact> findByIdAndTenantId(Long id, String tenantId);
    Page<Contact> findByTenantIdAndNameContainingIgnoreCase(String tenantId, String name, Pageable pageable);
}
