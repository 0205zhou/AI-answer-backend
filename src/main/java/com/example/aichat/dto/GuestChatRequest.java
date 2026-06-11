// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\dto\GuestChatRequest.java
package com.example.aichat.dto;

import jakarta.validation.constraints.NotBlank;

public class GuestChatRequest {

    @NotBlank(message = "消息不能为空")
    private String message;

    @NotBlank(message = "visitorId 不能为空")
    private String visitorId;

    // 可选：在已有会话中追加
    private Long conversationId;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }
}