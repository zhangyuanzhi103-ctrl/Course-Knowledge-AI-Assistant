package com.example.aiqa.controller;

import com.example.aiqa.common.BusinessException;
import com.example.aiqa.common.Result;
import com.example.aiqa.dto.KnowledgeChatRequest;
import com.example.aiqa.entity.KnowledgeDocument;
import com.example.aiqa.service.KnowledgeDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/ai/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeDocumentService knowledgeDocumentService;

    /**
     * 上传知识库文档
     */
    @PostMapping("/upload")
    public Result<String> uploadKnowledge(@RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        String result = knowledgeDocumentService.upload(file);
        return Result.success(result);
    }

    /**
     * 查询知识库文档列表
     */
    @GetMapping("/list")
    public Result<List<KnowledgeDocument>> knowledgeList() {
        return Result.success(knowledgeDocumentService.findAll());
    }

    /**
     * 基于知识库文档问答
     */
    @PostMapping("/chat")
    public Result<String> knowledgeChat(@RequestBody KnowledgeChatRequest request) {

        if (request == null || request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        String answer = knowledgeDocumentService.chat(request.getQuestion());
        return Result.success(answer);
    }

    /**
     * 查询知识库文档详情
     */
    @GetMapping("/{id}")
    public Result<KnowledgeDocument> knowledgeDetail(@PathVariable Long id) {
        return Result.success(knowledgeDocumentService.findById(id));
    }

    /**
     * 删除知识库文档
     */
    @DeleteMapping("/{id}")
    public Result<String> deleteKnowledge(@PathVariable Long id) {
        String result = knowledgeDocumentService.deleteById(id);
        return Result.success(result);
    }
}