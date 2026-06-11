package com.example.aichat.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BailianService {

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final String model;
    private final String endpoint;

    private static final int MAX_HISTORY_TOKENS = 4000; // 粗略限制：避免超长上下文

    public BailianService(
            RestTemplate restTemplate,
            @Value("${bailian.api-key}") String apiKey,
            @Value("${bailian.model:qwen-plus}") String model,
            @Value("${bailian.endpoint:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}") String endpoint
    ) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.model = model;
        this.endpoint = endpoint;
    }

    /** 兼容旧调用：单条消息（无上下文） */
    public String chat(String userMessage) {
        return chat(userMessage, null, null);
    }

    /**
     * 带历史上下文调用 AI：
     * @param userMessage     当前用户消息
     * @param historyMessages 该会话之前的消息列表（按时间正序，user/assistant 交替）
     * @param username        当前用户名；不为空时 system prompt 会让模型知道用户是谁
     */
    public String chat(String userMessage, List<com.example.aichat.entity.Message> historyMessages, String username) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("请配置 BAILIAN_API_KEY");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        // 组装 messages 数组：system + 历史 + 当前用户消息
        List<Map<String, String>> messages = new ArrayList<>();

        // system：如果知道用户名，直接在系统提示里告诉模型，让它"记住"用户
        String systemPrompt = "你是一个专业、简洁、友好的AI助手。请用中文回复。";
        if (username != null && !username.isBlank()) {
            systemPrompt = "你是一个专业、简洁、友好的AI助手。当前用户的名字是：" + username
                    + "。请在对话中自然地称呼用户。请用中文回复。";
        }
        messages.add(Map.of("role", "system", "content", systemPrompt));

        // 历史消息：从最早到最近，只取最后若干条（避免上下文溢出）
        if (historyMessages != null && !historyMessages.isEmpty()) {
            int totalLen = 0;
            int startIdx = 0;
            // 从后向前累加长度，找到满足上限的起点
            for (int i = historyMessages.size() - 1; i >= 0; i--) {
                com.example.aichat.entity.Message m = historyMessages.get(i);
                totalLen += (m.getContent() == null ? 0 : m.getContent().length());
                if (totalLen > MAX_HISTORY_TOKENS) {
                    startIdx = i + 1;
                    break;
                }
                startIdx = i;
            }
            for (int i = startIdx; i < historyMessages.size(); i++) {
                com.example.aichat.entity.Message m = historyMessages.get(i);
                String role = "user".equalsIgnoreCase(m.getRole()) ? "user" : "assistant";
                if (m.getContent() != null && !m.getContent().isBlank()) {
                    messages.add(Map.of("role", role, "content", m.getContent()));
                }
            }
        }

        // 当前消息（历史里已经包含的话就不要重复加——这里依赖调用方保证消息是"本次之前"的历史）
        messages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", messages
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map> response = restTemplate.exchange(endpoint, HttpMethod.POST, entity, Map.class);

        Map body = response.getBody();
        if (body == null) {
            throw new IllegalStateException("百炼返回为空");
        }

        List choices = (List) body.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new IllegalStateException("百炼返回内容异常");
        }

        Map firstChoice = (Map) choices.get(0);
        Map message = (Map) firstChoice.get("message");
        Object content = message != null ? message.get("content") : null;

        if (content == null) {
            throw new IllegalStateException("百炼返回缺少 content");
        }

        return String.valueOf(content);
    }
}