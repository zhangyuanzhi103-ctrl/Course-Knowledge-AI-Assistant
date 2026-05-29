package com.example.aiqa.dto;

import java.util.List;

public class MultiChatRequest {

    private List<ChatMessage> messages;

    public MultiChatRequest() {
    }

    public MultiChatRequest(List<ChatMessage> messages) {
        this.messages = messages;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages;
    }
}