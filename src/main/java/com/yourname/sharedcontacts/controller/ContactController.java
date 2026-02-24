package com.yourname.sharedcontacts.controller;

import com.yourname.sharedcontacts.dto.*;
import com.yourname.sharedcontacts.service.ContactService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    
    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<ContactDto> create(@RequestBody CreateContactRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactService.create(req));
    }

    @GetMapping
    public ResponseEntity<Page<ContactDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(contactService.list(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ContactDto>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(contactService.search(q, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactDto> update(@PathVariable Long id, @RequestBody UpdateContactRequest req) {
        return ResponseEntity.ok(contactService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // Simple RBAC check (Admin only deleted allowed)
        if (SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<NoteDto> appendNote(@PathVariable Long id, @RequestBody CreateNoteRequest req) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(contactService.appendNote(id, req, username));
    }

    @GetMapping("/{id}/notes")
    public ResponseEntity<List<NoteDto>> listNotes(@PathVariable Long id) {
        return ResponseEntity.ok(contactService.listNotes(id));
    }
}
