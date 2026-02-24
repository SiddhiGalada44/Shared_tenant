package com.yourname.sharedcontacts.service;

import com.yourname.sharedcontacts.config.TenantContext;
import com.yourname.sharedcontacts.dto.ContactDto;
import com.yourname.sharedcontacts.dto.CreateContactRequest;
import com.yourname.sharedcontacts.repository.ContactRepository;
import com.yourname.sharedcontacts.model.Contact;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
public class ContactServiceTest {

    @Autowired
    private ContactService contactService;

    @Autowired
    private ContactRepository contactRepository;

    @BeforeEach
    public void setup() {
        TenantContext.setCurrentTenant("tenant-A");
    }

    @AfterEach
    public void cleanup() {
        contactRepository.deleteAll();
        TenantContext.clear();
    }

    @Test
    public void testCreateContactSetsTenantId() {
        CreateContactRequest req = new CreateContactRequest();
        req.setName("Alice");
        req.setEmail("alice@example.com");

        ContactDto dto = contactService.create(req);
        
        assertNotNull(dto.getId());
        assertEquals("Alice", dto.getName());

        Contact saved = contactRepository.findById(dto.getId()).orElse(null);
        assertNotNull(saved);
        assertEquals("tenant-A", saved.getTenantId(), "Tenant ID should be automatically set via Context");
    }
}
