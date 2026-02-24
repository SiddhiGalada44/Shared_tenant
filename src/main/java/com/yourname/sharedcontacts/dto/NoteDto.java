package com.yourname.sharedcontacts.dto;

import java.time.LocalDateTime;

public class NoteDto {
    private Long id;
    private String text;
    private String authorUsername;
    private LocalDateTime createdAt;

    public NoteDto() {}

    public NoteDto(Long id, String text, String authorUsername, LocalDateTime createdAt) {
        this.id = id;
        this.text = text;
        this.authorUsername = authorUsername;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getAuthorUsername() { return authorUsername; }
    public void setAuthorUsername(String authorUsername) { this.authorUsername = authorUsername; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
