// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\dto\MessageDTO.java
package com.example.aichat.dto;

import com.example.aichat.entity.Message;

import java.time.LocalDateTime;

public class MessageDTO {
    private Long id;
    private String role;
    private String content;
    private LocalDateTime createdAt;

    public MessageDTO(Message m) {
        this.id = m.getId();
        this.role = m.getRole();
        this.content = m.getContent();
        this.createdAt = m.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}