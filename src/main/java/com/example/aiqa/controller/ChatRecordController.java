package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import com.example.aiqa.entity.ChatRecord;
import com.example.aiqa.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai/records")
public class ChatRecordController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 查询全部问答记录
     */
    @GetMapping
    public Result<List<ChatRecord>> records() {
        return Result.success(aiChatService.findRecords());
    }

    /**
     * 查询最近 10 条问答记录
     */
    @GetMapping("/recent")
    public Result<List<ChatRecord>> recentRecords() {
        return Result.success(aiChatService.findRecentRecords());
    }
}