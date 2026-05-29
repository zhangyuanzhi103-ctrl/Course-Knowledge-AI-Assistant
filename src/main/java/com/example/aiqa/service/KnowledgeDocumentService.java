package com.example.aiqa.service;

import com.example.aiqa.common.BusinessException;
import com.example.aiqa.entity.KnowledgeDocument;
import com.example.aiqa.mapper.KnowledgeDocumentMapper;
import com.example.aiqa.service.DocumentSearchService.SearchChunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeDocumentService {

    @Autowired
    private DocumentSearchService documentSearchService;
    @Autowired
    private KnowledgeCacheService knowledgeCacheService;
    @Autowired
    private AiChatService aiChatService;
    @Autowired
    private KnowledgeDocumentMapper knowledgeDocumentMapper;

    /**
     * 上传知识库文档
     */
    public String upload(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return "上传文件不能为空";
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.endsWith(".txt")) {
            return "目前只支持上传 txt 文件";
        }

        try {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);

            if (content.trim().isEmpty()) {
                return "文件内容不能为空";
            }

            KnowledgeDocument document = new KnowledgeDocument(
                    fileName,
                    content,
                    LocalDateTime.now()
            );

            knowledgeDocumentMapper.insert(document);

            knowledgeCacheService.clearKnowledgeChatCache();

            return "文档上传成功";

        } catch (Exception e) {
            e.printStackTrace();
            return "文档上传失败：" + e.getMessage();
        }
    }

    /**
     * 查询知识库文档列表
     */
    public List<KnowledgeDocument> findAll() {
        return knowledgeDocumentMapper.findAll();
    }

    /**
     * 基于已上传的知识库文档进行问答
     */
    public String chat(String question) {

        // 1. 校验问题是否为空
        if (question == null || question.trim().isEmpty()) {
            throw new BusinessException("问题不能为空");
        }

        // 2. 查询数据库中的所有知识库文档
        List<KnowledgeDocument> documents = knowledgeDocumentMapper.findAll();

        // 3. 如果知识库里没有文档，这是业务异常
        if (documents == null || documents.isEmpty()) {
            throw new BusinessException("知识库中暂无文档，请先上传资料");
        }

        // 4. 拼接检索到的相关资料
        StringBuilder contextBuilder = new StringBuilder();

        for (KnowledgeDocument document : documents) {

            if (document == null || document.getContent() == null) {
                continue;
            }

            List<SearchChunk> chunks = documentSearchService.searchTopChunks(
                    document.getContent(),
                    question,
                    3
            );

            if (!chunks.isEmpty()) {
                contextBuilder.append("【文档：")
                        .append(document.getFileName())
                        .append("】\n");

                for (int i = 0; i < chunks.size(); i++) {
                    SearchChunk chunk = chunks.get(i);
                    contextBuilder.append("片段")
                            .append(i + 1)
                            .append("（相关度：")
                            .append(String.format("%.2f", chunk.score()))
                            .append("）：")
                            .append(chunk.content())
                            .append("\n");
                }

                contextBuilder.append("\n");
            }
        }

        String context = contextBuilder.toString();

        // 5. 知识库有文档，但没检索到相关资料，这不是异常，是正常回答
        if (context.trim().isEmpty()) {
            return "资料中没有找到相关信息。";
        }

        // 6. 控制传给大模型的资料长度，避免 context 过长
        if (context.length() > 3000) {
            context = context.substring(0, 3000);
        }

        // 先查 Redis 缓存
        String cacheAnswer = knowledgeCacheService.getKnowledgeChatCache(question);

        if (cacheAnswer != null && !cacheAnswer.trim().isEmpty()) {
            aiChatService.saveChatRecord(question, cacheAnswer, "knowledge_chat_cache", 0L);
            return cacheAnswer;
        }

        long startTime = System.currentTimeMillis();

        String answer = aiChatService.docChat(context, question);

        long durationMs = System.currentTimeMillis() - startTime;

        // 保存问答记录
        aiChatService.saveChatRecord(question, answer, "knowledge_chat", durationMs);

        // 保存到 Redis 缓存
        knowledgeCacheService.saveKnowledgeChatCache(question, answer);

        return answer;
    }
    /**
     * 根据 id 查询知识库文档详情
     */
    public KnowledgeDocument findById(Long id) {

        if (id == null) {
            throw new BusinessException("文档ID不能为空");
        }

        KnowledgeDocument document = knowledgeDocumentMapper.findById(id);

        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        return document;
    }

    /**
     * 根据 id 删除知识库文档
     */
    public String deleteById(Long id) {

        if (id == null) {
            throw new BusinessException("文档ID不能为空");
        }

        KnowledgeDocument document = knowledgeDocumentMapper.findById(id);

        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        int rows = knowledgeDocumentMapper.deleteById(id);

        if (rows <= 0) {
            throw new BusinessException("文档删除失败");
        }

        knowledgeCacheService.clearKnowledgeChatCache();

        return "文档删除成功";
    }
}
