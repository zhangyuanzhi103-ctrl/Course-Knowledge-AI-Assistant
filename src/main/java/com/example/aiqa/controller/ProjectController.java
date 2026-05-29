package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ProjectController {

    @GetMapping("/project/info")
    public Result<Map<String, Object>> projectInfo() {
        Map<String, Object> data = new LinkedHashMap<>();

        data.put("name", "课程资料智能问答系统");
        data.put("description", "基于 Spring Boot + 大模型 + RAG + Redis 的课程资料智能问答系统，支持资料上传、知识库检索、AI问答、问答记录保存和缓存加速。");

        data.put("techStack", List.of(
                "Spring Boot",
                "MyBatis",
                "MySQL",
                "Redis",
                "Docker",
                "大模型 API",
                "RAG 检索增强生成",
                "AOP 日志",
                "统一异常处理",
                "HTML + CSS + JavaScript"
        ));

        data.put("features", List.of(
                "支持课程资料上传并保存到知识库",
                "支持基于资料内容的智能问答",
                "支持知识库检索优化，提高回答准确性",
                "支持问答记录保存，便于后续查看",
                "接入 Redis 缓存，提升重复问题响应速度",
                "使用 AOP 记录接口访问日志",
                "统一返回结果格式，提升前后端交互规范性",
                "统一异常处理，提高系统稳定性"
        ));

        data.put("highlights", List.of(
                "后端采用分层架构设计，Controller、Service、Mapper 职责清晰",
                "使用 RAG 思路解决大模型无法直接读取课程资料的问题",
                "通过 Redis 缓存优化知识库问答性能",
                "通过 AOP 实现接口日志记录，便于问题排查",
                "具备企业级项目常见的异常处理、参数校验和统一响应结构"
        ));

        return Result.success(data);
    }
}