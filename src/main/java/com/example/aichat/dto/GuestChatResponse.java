// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\dto\GuestChatResponse.java
package com.example.aichat.dto;

public class GuestChatResponse {
    private String answer;
    private int remainingUses;
    private Long conversationId;

    public GuestChatResponse(String answer, int remainingUses, Long conversationId) {
        this.answer = answer;
        this.remainingUses = remainingUses;
        this.conversationId = conversationId;
    }

    public String getAnswer() {
        return answer;
    }

    public int getRemainingUses() {
        return remainingUses;
    }

    public Long getConversationId() {
        return conversationId;
    }
}