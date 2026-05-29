package com.example.aiqa.dto;

public class SimpleRagRequest {

    private String question;

    public SimpleRagRequest() {
    }

    public SimpleRagRequest(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}