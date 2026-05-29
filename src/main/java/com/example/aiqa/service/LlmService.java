package com.example.aiqa.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.example.aiqa.config.AiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LlmService {

    @Autowired
    private AiProperties aiProperties;

    /**
     * 调用大模型接口
     */
    public String call(JSONObject requestBody) {
        if (aiProperties.getApiKey() == null || aiProperties.getApiKey().trim().isEmpty()) {
            return "大模型未配置：请先配置环境变量 DEEPSEEK_API_KEY。";
        }

        try {
            HttpResponse httpResponse = HttpRequest.post(aiProperties.getBaseUrl())
                    .header("Authorization", "Bearer " + aiProperties.getApiKey())
                    .header("Content-Type", "application/json")
                    .body(requestBody.toString())
                    .timeout(aiProperties.getTimeoutMs())
                    .execute();

            String response = httpResponse.body();
            log.info("大模型响应状态码：{}，响应长度：{}", httpResponse.getStatus(), response == null ? 0 : response.length());

            if (httpResponse.getStatus() < 200 || httpResponse.getStatus() >= 300) {
                return "大模型调用失败：" + parseErrorMessage(response, "HTTP 状态码 " + httpResponse.getStatus());
            }

            JSONObject responseJson = new JSONObject(response);

            if (responseJson.containsKey("error")) {
                return "大模型调用失败：" + parseErrorMessage(response, "接口返回 error");
            }

            JSONArray choices = responseJson.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return "大模型调用失败：响应中没有 choices 数据。";
            }

            JSONObject message = choices
                    .getJSONObject(0)
                    .getJSONObject("message");

            if (message == null || message.getStr("content") == null) {
                return "大模型调用失败：响应中没有 message.content 数据。";
            }

            return message.getStr("content");

        } catch (Exception e) {
            log.error("大模型服务调用异常", e);
            return "大模型服务暂时不可用，请稍后再试。错误原因：" + e.getMessage();
        }
    }

    private String parseErrorMessage(String response, String defaultMessage) {
        if (response == null || response.trim().isEmpty()) {
            return defaultMessage;
        }

        try {
            JSONObject responseJson = new JSONObject(response);
            JSONObject error = responseJson.getJSONObject("error");
            if (error != null && error.getStr("message") != null) {
                return error.getStr("message");
            }
        } catch (Exception ignored) {
            // 不是 JSON 错误体时，返回默认错误信息即可。
        }

        return defaultMessage;
    }
}
