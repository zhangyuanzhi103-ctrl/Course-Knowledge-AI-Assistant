package com.example.aiqa.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentSearchServiceTest {

    private final DocumentSearchService documentSearchService = new DocumentSearchService();

    @Test
    void shouldSearchNaturalQuestionFromKnowledgeText() {
        String content = """
                课程说明：本课程面向 Java 后端学习者。
                学员信息：zyz 年龄是 20 岁，方向是 Spring Boot 后端开发。
                实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。
                """;

        String context = documentSearchService.searchContextFromFile(content, "zyz年龄是多少？", 3);

        assertThat(context).contains("zyz 年龄是 20 岁");
    }

    @Test
    void shouldRankSubmitRequirementForExperimentQuestion() {
        String content = """
                实验一要求完成 Python 基础语法练习，并提交代码截图。
                实验三要求使用 MATLAB 完成决策树分类实验，并提交 Word 格式实验报告。
                课程项目要求使用 Spring Boot 接入大模型接口。
                """;

        String context = documentSearchService.searchContextFromFile(content, "实验三要提交什么？", 1);

        assertThat(context).contains("Word 格式实验报告");
    }

    @Test
    void shouldReturnEmptyWhenQuestionHasNoRelatedContext() {
        String content = "实验一要求完成 Python 基础语法练习，并提交代码截图。";

        String context = documentSearchService.searchContextFromFile(content, "食堂今天吃什么？", 3);

        assertThat(context).isBlank();
    }
}
