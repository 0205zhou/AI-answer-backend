// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\repository\MessageRepository.java
package com.example.aichat.repository;

import com.example.aichat.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByConversationIdOrderByCreatedAtAsc(Long conversationId);
    void deleteByConversationId(Long conversationId);
}