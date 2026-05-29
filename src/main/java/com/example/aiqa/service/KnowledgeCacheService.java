package com.example.aiqa.service;

import cn.hutool.crypto.digest.DigestUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Slf4j
@Service
public class KnowledgeCacheService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final String KNOWLEDGE_CHAT_KEY_PREFIX = "aiqa:knowledge:chat:";

    /**
     * 根据问题生成缓存 key
     */
    public String buildKnowledgeChatKey(String question) {
        String questionMd5 = DigestUtil.md5Hex(question);
        return KNOWLEDGE_CHAT_KEY_PREFIX + questionMd5;
    }

    /**
     * 从 Redis 中获取知识库问答缓存
     */
    public String getKnowledgeChatCache(String question) {
        try {
            String key = buildKnowledgeChatKey(question);
            return stringRedisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("读取知识库问答缓存失败，已降级为直接调用大模型。原因：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 保存知识库问答缓存
     */
    public void saveKnowledgeChatCache(String question, String answer) {
        try {
            String key = buildKnowledgeChatKey(question);

            stringRedisTemplate.opsForValue().set(
                    key,
                    answer,
                    Duration.ofMinutes(10)
            );
        } catch (Exception e) {
            log.warn("保存知识库问答缓存失败，已忽略本次缓存写入。原因：{}", e.getMessage());
        }
    }

    /**
     * 清空知识库问答缓存
     * 当上传或删除文档后调用，避免旧答案继续生效
     */
    public void clearKnowledgeChatCache() {
        try {
            Set<String> keys = stringRedisTemplate.keys(KNOWLEDGE_CHAT_KEY_PREFIX + "*");

            if (keys != null && !keys.isEmpty()) {
                stringRedisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("清理知识库问答缓存失败，已忽略本次缓存清理。原因：{}", e.getMessage());
        }
    }
}
