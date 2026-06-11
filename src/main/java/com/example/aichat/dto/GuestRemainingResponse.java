// D:\javacode\chat-work\backend-java\src\main\java\com\example\aichat\dto\GuestRemainingResponse.java
package com.example.aichat.dto;

public class GuestRemainingResponse {
    private int remainingUses;

    public GuestRemainingResponse(int remainingUses) {
        this.remainingUses = remainingUses;
    }

    public int getRemainingUses() {
        return remainingUses;
    }
}