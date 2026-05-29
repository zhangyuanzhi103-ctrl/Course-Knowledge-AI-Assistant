package com.example.aiqa.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
/**
 * 把 AiProperties 这个类交给 Spring 管理。
 * Spring 启动时会创建一个 AiProperties 对象，并把配置值填进去。
 */
@ConfigurationProperties(prefix = "ai")
/**
 * 把 application.yml 中 ai 开头的配置，绑定到这个 Java 类里。
 * Spring Boot 会自动把中划线命名转换成 Java 的驼峰命名。
 */

public class AiProperties {

    private String apiKey;
    private String baseUrl;
    private String model;
    private int timeoutMs = 30000;
    private boolean thinkingEnabled = false;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public boolean isThinkingEnabled() {
        return thinkingEnabled;
    }

    public void setThinkingEnabled(boolean thinkingEnabled) {
        this.thinkingEnabled = thinkingEnabled;
    }
}
