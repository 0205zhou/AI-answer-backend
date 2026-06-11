// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\repository\VisitorRepository.java
package com.example.aichat.repository;

import com.example.aichat.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    Optional<Visitor> findByVisitorId(String visitorId);
}