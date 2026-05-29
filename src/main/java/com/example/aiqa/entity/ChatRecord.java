package com.example.aiqa.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRecord {

    private Long id;
    private String question;
    private String answer;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")//东八区
    private LocalDateTime createTime;
    private String chatType;
    private Long durationMs;
    //自定义构造：不包含 id，用于新增记录
    public ChatRecord(String question, String answer, LocalDateTime createTime, String chatType, Long durationMs) {
        this.question = question;
        this.answer = answer;
        this.createTime = createTime;
        this.chatType = chatType;
        this.durationMs = durationMs;
    }
}