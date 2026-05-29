package com.example.aiqa.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class DocumentSearchService {

    private static final int MAX_CHUNK_LENGTH = 500;
    private static final double MIN_RELEVANCE_SCORE = 1.8;
    private static final Pattern TOKEN_PATTERN = Pattern.compile("[\\p{IsHan}]+|[a-zA-Z0-9_\\-]+");
    private static final Set<String> STOP_TERMS = Set.of(
            "什么", "多少", "怎么", "如何", "请问", "一下", "这个", "那个",
            "是否", "可以", "需要", "里面", "哪些", "相关"
    );

    /**
     * 默认最多返回 5 行相关资料
     */
    public String searchContextFromFile(String fileContent, String question) {
        return searchContextFromFile(fileContent, question, 5);
    }

    /**
     * 从文件内容中检索相关资料，并限制最多返回 maxLines 个片段
     */
    public String searchContextFromFile(String fileContent, String question, int maxLines) {
        List<SearchChunk> chunks = searchTopChunks(fileContent, question, maxLines);

        StringBuilder contextBuilder = new StringBuilder();
        for (SearchChunk chunk : chunks) {
            contextBuilder.append(chunk.content()).append("\n");
        }

        return contextBuilder.toString();
    }

    /**
     * 返回按相关度排序的 TopK 文档片段，便于上层拼接来源、分数等元信息。
     */
    public List<SearchChunk> searchTopChunks(String fileContent, String question, int maxChunks) {
        if (fileContent == null || fileContent.trim().isEmpty()) {
            return List.of();
        }

        if (question == null || question.trim().isEmpty()) {
            return List.of();
        }

        int limit = Math.max(1, maxChunks);
        List<String> chunks = splitToChunks(fileContent);
        if (chunks.isEmpty()) {
            return List.of();
        }

        Set<String> questionTerms = tokenize(question);
        if (questionTerms.isEmpty()) {
            return List.of();
        }

        String normalizedQuestion = normalize(question);
        List<SearchChunk> scoredChunks = new ArrayList<>();

        for (String chunk : chunks) {
            double score = calculateScore(chunk, normalizedQuestion, questionTerms);
            if (score >= MIN_RELEVANCE_SCORE) {
                scoredChunks.add(new SearchChunk(chunk, score));
            }
        }

        scoredChunks.sort(Comparator.comparingDouble(SearchChunk::score).reversed());

        if (scoredChunks.size() <= limit) {
            return scoredChunks;
        }

        return new ArrayList<>(scoredChunks.subList(0, limit));
    }

    /**
     * 按段落和句号切片。课程资料通常是 txt，这里保持轻量、可解释，方便答辩说明。
     */
    private List<String> splitToChunks(String fileContent) {
        String normalizedContent = fileContent
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .trim();

        List<String> chunks = new ArrayList<>();
        String[] blocks = normalizedContent.split("\\n\\s*\\n|\\n");

        for (String block : blocks) {
            String trimmedBlock = block.trim();
            if (trimmedBlock.isEmpty()) {
                continue;
            }

            appendChunk(chunks, trimmedBlock);
        }

        return chunks;
    }

    private void appendChunk(List<String> chunks, String text) {
        if (text.length() <= MAX_CHUNK_LENGTH) {
            chunks.add(text);
            return;
        }

        String[] sentences = text.split("(?<=[。！？!?；;])");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            String trimmedSentence = sentence.trim();
            if (trimmedSentence.isEmpty()) {
                continue;
            }

            if (trimmedSentence.length() > MAX_CHUNK_LENGTH) {
                flushChunk(chunks, current);
                appendFixedLengthChunks(chunks, trimmedSentence);
                continue;
            }

            if (current.length() + trimmedSentence.length() > MAX_CHUNK_LENGTH) {
                flushChunk(chunks, current);
            }

            current.append(trimmedSentence);
        }

        flushChunk(chunks, current);
    }

    private void appendFixedLengthChunks(List<String> chunks, String text) {
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + MAX_CHUNK_LENGTH, text.length());
            chunks.add(text.substring(start, end));
            start = end;
        }
    }

    private void flushChunk(List<String> chunks, StringBuilder current) {
        if (!current.isEmpty()) {
            chunks.add(current.toString());
            current.setLength(0);
        }
    }

    private double calculateScore(String chunk, String normalizedQuestion, Set<String> questionTerms) {
        String normalizedChunk = normalize(chunk);
        double score = 0;
        int hitCount = 0;

        if (!normalizedQuestion.isEmpty() && normalizedChunk.contains(normalizedQuestion)) {
            score += 8;
        }

        for (String term : questionTerms) {
            if (!normalizedChunk.contains(term)) {
                continue;
            }

            hitCount++;
            score += term.matches("[a-z0-9_\\-]+") ? 2.5 : 1.5;

            if (term.length() >= 3) {
                score += 0.6;
            }
        }

        if (hitCount > 0) {
            score += ((double) hitCount / questionTerms.size()) * 4;
        }

        return score;
    }

    private Set<String> tokenize(String text) {
        Set<String> terms = new HashSet<>();
        Matcher matcher = TOKEN_PATTERN.matcher(normalize(text));

        while (matcher.find()) {
            String token = matcher.group();
            if (token.matches("[a-z0-9_\\-]+")) {
                addTerm(terms, token);
                continue;
            }

            if (token.length() <= 4) {
                addTerm(terms, token);
            }

            for (int i = 0; i < token.length() - 1; i++) {
                addTerm(terms, token.substring(i, i + 2));
            }
        }

        return terms;
    }

    private void addTerm(Set<String> terms, String term) {
        if (term == null || term.length() < 2 || STOP_TERMS.contains(term)) {
            return;
        }
        terms.add(term);
    }

    private String normalize(String text) {
        if (text == null) {
            return "";
        }

        return text
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", "")
                .replace("：", ":")
                .replace("，", ",")
                .replace("。", ".")
                .replace("？", "?")
                .replace("！", "!");
    }

    public record SearchChunk(String content, double score) {
    }
}
