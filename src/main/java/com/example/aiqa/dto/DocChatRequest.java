package com.example.aiqa.dto;

public class DocChatRequest {

    private String context;
    private String question;

    public DocChatRequest() {
    }

    public DocChatRequest(String context, String question) {
        this.context = context;
        this.question = question;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}