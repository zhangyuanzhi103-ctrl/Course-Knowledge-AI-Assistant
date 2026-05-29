package com.example.aiqa.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeDocument {

    private Long id;

    private String fileName;

    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    public KnowledgeDocument(String fileName, String content, LocalDateTime createTime) {
        this.fileName = fileName;
        this.content = content;
        this.createTime = createTime;
    }
}