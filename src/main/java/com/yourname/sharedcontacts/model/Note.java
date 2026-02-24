package com.yourname.sharedcontacts.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="notes", indexes=@Index(columnList="contact_id"))
public class Note {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="contact_id", nullable=false)
    private Long contactId;

    @Column(name="tenant_id", nullable=false)
    private String tenantId;

    @Column(name="author_username", nullable=false)
    private String authorUsername;

    @Column(columnDefinition="TEXT", nullable=false)
    private String text;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Note() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getContactId() { return contactId; }
    public void setContactId(Long contactId) { this.contactId = contactId; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
