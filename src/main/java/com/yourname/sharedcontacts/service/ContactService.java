package com.yourname.sharedcontacts.service;

import com.yourname.sharedcontacts.config.TenantContext;
import com.yourname.sharedcontacts.dto.*;
import com.yourname.sharedcontacts.model.Contact;
import com.yourname.sharedcontacts.model.Note;
import com.yourname.sharedcontacts.repository.ContactRepository;
import com.yourname.sharedcontacts.repository.NoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContactService {

    private final ContactRepository contactRepo;
    private final NoteRepository noteRepo;

    public ContactService(ContactRepository contactRepo, NoteRepository noteRepo) {
        this.contactRepo = contactRepo;
        this.noteRepo = noteRepo;
    }

    private String getTenant() {
        return TenantContext.getCurrentTenant();
    }

    @Transactional
    public ContactDto create(CreateContactRequest req) {
        Contact c = new Contact();
        c.setTenantId(getTenant());
        c.setName(req.getName());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        c.setCompany(req.getCompany());
        Contact saved = contactRepo.save(c);
        return mapToDto(saved);
    }

    public Page<ContactDto> list(int page, int size) {
        return contactRepo.findByTenantId(getTenant(), PageRequest.of(page, size))
                .map(this::mapToDto);
    }

    public Page<ContactDto> search(String q, int page, int size) {
        return contactRepo.findByTenantIdAndNameContainingIgnoreCase(getTenant(), q, PageRequest.of(page, size))
                .map(this::mapToDto);
    }

    public ContactDto getById(Long id) {
        Contact c = contactRepo.findByIdAndTenantId(id, getTenant())
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        return mapToDto(c);
    }

    @Transactional
    public ContactDto update(Long id, UpdateContactRequest req) {
        Contact c = contactRepo.findByIdAndTenantId(id, getTenant())
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        
        c.setName(req.getName());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        c.setCompany(req.getCompany());
        
        // Triggers optimistic locking exception via Hibernate if versions mismatch.
        if (req.getVersion() != null) {
            c.setVersion(req.getVersion()); 
        }

        Contact updated = contactRepo.save(c);
        return mapToDto(updated);
    }

    @Transactional
    public void delete(Long id) {
        Contact c = contactRepo.findByIdAndTenantId(id, getTenant())
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        contactRepo.delete(c);
    }

    @Transactional
    public NoteDto appendNote(Long contactId, CreateNoteRequest req, String authorUsername) {
        Contact c = contactRepo.findByIdAndTenantId(contactId, getTenant())
                .orElseThrow(() -> new RuntimeException("Contact not found"));
        
        Note n = new Note();
        n.setContactId(c.getId());
        n.setTenantId(getTenant());
        n.setAuthorUsername(authorUsername);
        n.setText(req.getText());
        Note saved = noteRepo.save(n);
        
        return new NoteDto(saved.getId(), saved.getText(), saved.getAuthorUsername(), saved.getCreatedAt());
    }

    public List<NoteDto> listNotes(Long contactId) {
        return noteRepo.findByContactIdAndTenantIdOrderByCreatedAtDesc(contactId, getTenant())
                .stream()
                .map(n -> new NoteDto(n.getId(), n.getText(), n.getAuthorUsername(), n.getCreatedAt()))
                .collect(Collectors.toList());
    }

    private ContactDto mapToDto(Contact c) {
        ContactDto dto = new ContactDto();
        dto.setId(c.getId());
        dto.setName(c.getName());
        dto.setEmail(c.getEmail());
        dto.setPhone(c.getPhone());
        dto.setCompany(c.getCompany());
        dto.setVersion(c.getVersion());
        return dto;
    }
}
