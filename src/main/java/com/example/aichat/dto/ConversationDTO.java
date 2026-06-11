// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\dto\ConversationDTO.java
package com.example.aichat.dto;

import com.example.aichat.entity.Conversation;

import java.time.LocalDateTime;

public class ConversationDTO {
    private Long id;
    private String title;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ConversationDTO(Conversation c) {
        this.id = c.getId();
        this.title = c.getTitle();
        this.createdAt = c.getCreatedAt();
        this.updatedAt = c.getUpdatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}