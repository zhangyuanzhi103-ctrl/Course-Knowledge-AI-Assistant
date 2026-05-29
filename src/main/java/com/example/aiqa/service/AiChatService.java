package com.example.aiqa.service;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.example.aiqa.config.AiProperties;
import com.example.aiqa.dto.ChatMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.aiqa.entity.ChatRecord;
import com.example.aiqa.mapper.ChatRecordMapper;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class AiChatService {

    @Autowired
    private DocumentSearchService documentSearchService;
    @Autowired
    private ChatRecordMapper chatRecordMapper;
    @Autowired
    private AiProperties aiProperties;
    @Autowired
    private LlmService llmService;

    /**
     * 单轮问答
     */
    public String chat(String question) {

        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        String prompt = buildPrompt(question);

        try {
            JSONArray messages = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.set("role", "system");
            systemMessage.set("content", "你是一个 AI 应用开发学习助手，请用 Java 后端初学者能听懂的话回答。");

            JSONObject userMessage = new JSONObject();
            userMessage.set("role", "user");
            userMessage.set("content", prompt);

            messages.add(systemMessage);
            messages.add(userMessage);

            JSONObject requestBody = buildRequestBody(messages, 0.7, 500);

            long startTime = System.currentTimeMillis();

            String answer = llmService.call(requestBody);

            long durationMs = System.currentTimeMillis() - startTime;

            saveChatRecord(question, answer, "chat", durationMs);

            return answer;

        } catch (Exception e) {
            e.printStackTrace();
            return "调用 DeepSeek 失败：" + e.getMessage();
        }
    }

    /**
     * 多轮问答
     */
    public String multiChat(List<ChatMessage> historyMessages) {

        if (historyMessages == null || historyMessages.isEmpty()) {
            return "消息列表不能为空";
        }

        try {
            JSONArray messages = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.set("role", "system");
            systemMessage.set("content", "你是一个 AI 应用开发学习助手，请结合上下文回答用户问题，回答要简洁清楚，适合 Java 后端初学者理解。");
            messages.add(systemMessage);

            for (ChatMessage historyMessage : historyMessages) {
                if (historyMessage == null) {
                    continue;
                }

                String role = historyMessage.getRole();
                String content = historyMessage.getContent();

                if (role == null || content == null || content.trim().isEmpty()) {
                    continue;
                }

                if (!role.equals("user") && !role.equals("assistant")) {
                    continue;
                }

                JSONObject messageJson = new JSONObject();
                messageJson.set("role", role);
                messageJson.set("content", content);

                messages.add(messageJson);
            }

            if (messages.size() <= 1) {
                return "有效消息不能为空";
            }

            JSONObject requestBody = buildRequestBody(messages, 0.7, 800);

            return llmService.call(requestBody);

        } catch (Exception e) {
            e.printStackTrace();
            return "调用 DeepSeek 失败：" + e.getMessage();
        }
    }


    /**
     * 单轮问答 Prompt
     */
    private String buildPrompt(String question) {
        return "请回答下面的问题。\n" +
                "要求：\n" +
                "1. 回答要通俗易懂。\n" +
                "2. 尽量结合 Spring Boot 后端开发场景。\n" +
                "3. 不要编造不确定的信息。\n" +
                "4. 回答控制在 300 字以内。\n" +
                "5. 使用中文回答。\n\n" +
                "用户问题：\n" +
                question;
    }

    /**
     * 文档问答：根据资料内容回答用户问题
     */
    public String docChat(String context, String question) {

        if (context == null || context.trim().isEmpty()) {
            return "资料内容不能为空";
        }

        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        try {
            JSONArray messages = new JSONArray();

            JSONObject systemMessage = new JSONObject();
            systemMessage.set("role", "system");
            systemMessage.set("content", "你是一个课程资料智能问答助手。你必须严格根据用户提供的资料内容回答问题，不能编造资料中不存在的信息。");
            messages.add(systemMessage);

            JSONObject userMessage = new JSONObject();
            userMessage.set("role", "user");
            userMessage.set("content", buildDocPrompt(context, question));
            messages.add(userMessage);

            JSONObject requestBody = buildRequestBody(messages, 0.3, 800);

            return llmService.call(requestBody);

        } catch (Exception e) {
            e.printStackTrace();
            return "调用 DeepSeek 失败：" + e.getMessage();
        }
    }
    /**
     * 文档问答 Prompt
     */
    private String buildDocPrompt(String context, String question) {
        return "请严格根据【资料内容】回答【用户问题】。\n\n" +
                "回答规则：\n" +
                "1. 只能依据【资料内容】中的信息进行回答。\n" +
                "2. 如果【资料内容】中没有相关信息，请回答：“资料中没有找到相关信息。”\n" +
                "3. 如果资料内容不完整，请说明“根据现有资料只能判断……”。\n" +
                "4. 不要编造资料中不存在的课程要求、实验步骤、提交格式、时间安排等信息。\n" +
                "5. 回答要简洁、准确，适合学生理解。\n\n" +
                "【资料内容】\n" +
                context + "\n\n" +
                "【用户问题】\n" +
                question + "\n\n" +
                "请用中文回答。";
    }

    /**
     * 简化版 RAG 问答
     */
    public String simpleRag(String question) {

        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        // 1. 先从本地知识库中检索相关资料
        String context = searchContext(question);

        // 2. 如果没有检索到相关资料，直接返回
        if (context == null || context.trim().isEmpty()) {
            return "资料中没有找到相关信息。";
        }

        // 3. 把检索到的资料和问题一起交给 docChat
        return docChat(context, question);
    }

    /**
     * 简单本地知识库检索
     * 目前先用写死的数据模拟，后面再替换成真正的向量检索
     */
    private String searchContext(String question) {

        String doc1 = "实验一要求完成 Python 基础语法练习，并提交代码截图。";
        String doc2 = "实验二要求完成 Spring Boot 接口开发，并提交项目源码。";
        String doc3 = "实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。";
        String doc4 = "实验四要求完成 AI 图像生成实验，需要根据文本提示词生成图片，并撰写实验总结。";
        String doc5 = "课程资料智能问答系统项目要求使用 Spring Boot 作为后端框架，接入大模型接口，并实现课程资料问答功能。";

        if (question.contains("实验一") || question.contains("Python")) {
            return doc1;
        }

        if (question.contains("实验二") || question.contains("Spring Boot") || question.contains("接口开发")) {
            return doc2;
        }

        if (question.contains("实验三") || question.contains("MATLAB") || question.contains("决策树")) {
            return doc3;
        }

        if (question.contains("实验四") || question.contains("图像生成") || question.contains("AI图像")) {
            return doc4;
        }

        if (question.contains("课程资料") || question.contains("智能问答") || question.contains("大模型")) {
            return doc5;
        }

        return "";
    }
    /**
     * 构造大模型请求体
     */
    private JSONObject buildRequestBody(JSONArray messages, double temperature, int maxTokens) {
        JSONObject requestBody = new JSONObject();

        requestBody.set("model", aiProperties.getModel());
        requestBody.set("stream", false);
        requestBody.set("temperature", temperature);
        requestBody.set("max_tokens", maxTokens);
        requestBody.set("messages", messages);

        if (!aiProperties.isThinkingEnabled()) {
            JSONObject thinking = new JSONObject();
            thinking.set("type", "disabled");
            requestBody.set("thinking", thinking);
        }

        return requestBody;
    }

    /**
     * 查询问答记录
     */
    public List<ChatRecord> findRecords() {
        return chatRecordMapper.findAll();
    }

    /**
     * 查询最近 10 条问答记录
     */
    public List<ChatRecord> findRecentRecords() {
        return chatRecordMapper.findRecent();
    }

    /**
     * 文件问答：读取上传的 txt 文件内容，再进行文档问答
     */
    public String fileChat(MultipartFile file, String question) {

        if (file == null || file.isEmpty()) {
            return "上传文件不能为空";
        }

        if (question == null || question.trim().isEmpty()) {
            return "问题不能为空";
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.endsWith(".txt")) {
            return "目前只支持上传 txt 文件";
        }

        try {
            String fileContent = new String(file.getBytes(), StandardCharsets.UTF_8);

            if (fileContent.trim().isEmpty()) {
                return "文件内容不能为空";
            }

            // 从文件中检索与问题相关的内容
            String context = documentSearchService.searchContextFromFile(fileContent, question);

            if (context == null || context.trim().isEmpty()) {
                return "资料中没有找到相关信息。";
            }

            return docChat(context, question);

        } catch (Exception e) {
            e.printStackTrace();
            return "读取文件失败：" + e.getMessage();
        }
    }

    /**
     * 保存问答记录
     */
    public void saveChatRecord(String question, String answer, String chatType, Long durationMs) {

        ChatRecord chatRecord = new ChatRecord(
                question,
                answer,
                LocalDateTime.now(),
                chatType,
                durationMs
        );

        try {
            chatRecordMapper.insert(chatRecord);
        } catch (Exception e) {
            log.warn("保存问答记录失败，已忽略本次记录写入。原因：{}", e.getMessage());
        }
    }


}
