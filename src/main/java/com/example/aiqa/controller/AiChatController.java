package com.example.aiqa.controller;

import com.example.aiqa.common.BusinessException;
import com.example.aiqa.common.Result;
import com.example.aiqa.dto.*;
import com.example.aiqa.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/ai")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 单轮问答接口
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestBody ChatRequest request) {

        if (request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        String answer = aiChatService.chat(request.getQuestion());
        return Result.success(answer);
    }

    /**
     * 多轮问答接口
     */
    @PostMapping("/multi-chat")
    public Result<String> multiChat(@RequestBody MultiChatRequest request) {
        String answer = aiChatService.multiChat(request.getMessages());
        return Result.success(answer);
    }

    /**
     * 文档问答接口
     */
    @PostMapping("/doc-chat")
    public Result<String> docChat(@RequestBody DocChatRequest request) {

        if (request == null) {
            throw new BusinessException("请求参数不能为空");
        }

        if (request.getContext() == null || request.getContext().trim().isEmpty()) {
            throw new BusinessException("资料内容不能为空");
        }

        if (request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        String answer = aiChatService.docChat(request.getContext(), request.getQuestion());
        return Result.success(answer);
    }

    /**
     * 简化版 RAG 问答接口
     */
    @PostMapping("/simple-rag")
    public Result<String> simpleRag(@RequestBody SimpleRagRequest request) {

        if (request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        String answer = aiChatService.simpleRag(request.getQuestion());
        return Result.success(answer);
    }

    /**
     * 文件问答接口
     */
    @PostMapping("/file-chat")
    public Result<String> fileChat(@RequestParam("file") MultipartFile file,
                                   @RequestParam("question") String question) {

        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        if (question == null || question.trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        String answer = aiChatService.fileChat(file, question);
        return Result.success(answer);
    }
}