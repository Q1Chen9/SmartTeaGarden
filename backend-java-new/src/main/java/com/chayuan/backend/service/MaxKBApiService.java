package com.chayuan.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * MaxKB API 适配器服务
 * 将 OpenAI API 格式的请求转换为 MaxKB API 调用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaxKBApiService {

    @Value("${maxkb.baseUrl}")
    private String maxkbBaseUrl;

    @Value("${maxkb.apiKey}")
    private String maxkbApiKey;

    @Value("${maxkb.applicationId}")
    private String applicationId;

    private final ObjectMapper mapper = new ObjectMapper();
    
    // 当前会话ID缓存
    private String currentChatId = null;

    /**
     * OpenAI 格式的聊天完成请求
     * @param messages OpenAI 格式的消息列表
     * @param stream 是否流式响应
     * @return AI 回复内容
     */
    public String chatCompletion(List<Map<String, Object>> messages, boolean stream) {
        try {
            // 1. 检查是否需要新会话（历史记录为空时创建新会话）
            boolean needNewSession = isHistoryEmpty(messages);
            if (needNewSession) {
                currentChatId = null; // 清空当前会话ID
                log.info("检测到历史记录为空，将创建新会话");
            }
            
            // 2. 获取或创建会话ID
            String chatId = getCurrentChatSession();
            if (chatId == null) {
                throw new RuntimeException("无法获取会话ID");
            }

            // 3. 提取用户消息
            String userMessage = extractUserMessage(messages);
            if (userMessage == null || userMessage.trim().isEmpty()) {
                return "消息内容不能为空";
            }

            // 4. 调用MaxKB对话接口
            return sendChatMessage(chatId, userMessage, stream);

        } catch (Exception e) {
            log.error("MaxKB API调用失败", e);
            return "抱歉，AI服务暂时不可用，请稍后再试。";
        }
    }
    
    /**
     * 检查历史记录是否为空（只有系统消息和当前用户消息）
     */
    private boolean isHistoryEmpty(List<Map<String, Object>> messages) {
        if (messages == null || messages.size() <= 2) {
            return true;
        }
        
        // 过滤掉系统消息，检查是否只有当前用户消息
        long userMessageCount = messages.stream()
            .filter(msg -> "user".equals(msg.get("role")))
            .count();
            
        return userMessageCount <= 1;
    }
    
    /**
     * 获取当前会话ID，如果不存在则创建新的
     */
    private String getCurrentChatSession() {
        if (currentChatId == null) {
            currentChatId = getChatSession();
            log.info("创建新会话ID: {}", currentChatId);
        }
        return currentChatId;
    }

    /**
     * 获取会话ID
     */
    private String getChatSession() {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(maxkbBaseUrl + "/chat/api/open");
            request.setHeader("Authorization", "Bearer " + maxkbApiKey);
            request.setHeader("Accept", "application/json");

            try (CloseableHttpResponse response = client.execute(request)) {
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.debug("获取会话ID响应: {}", responseBody);

                JsonNode jsonNode = mapper.readTree(responseBody);
                if (jsonNode.has("code") && jsonNode.get("code").asInt() == 200) {
                    return jsonNode.get("data").asText();
                } else {
                    log.error("获取会话ID失败: {}", responseBody);
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("获取会话ID异常", e);
            return null;
        }
    }

    /**
     * 发送聊天消息
     */
    private String sendChatMessage(String chatId, String message, boolean stream) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            String url = maxkbBaseUrl + "/chat/api/chat_message/" + chatId;
            HttpPost request = new HttpPost(url);
            request.setHeader("Authorization", "Bearer " + maxkbApiKey);
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Accept", "application/json");

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("message", message);
            requestBody.put("stream", stream);
            requestBody.put("re_chat", false);

            String jsonBody = mapper.writeValueAsString(requestBody);
            request.setEntity(new StringEntity(jsonBody, StandardCharsets.UTF_8));

            log.debug("发送聊天消息: {}", jsonBody);

            try (CloseableHttpResponse response = client.execute(request)) {
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                log.debug("聊天响应: {}", responseBody);

                if (stream) {
                    // 处理流式响应
                    return parseStreamResponse(responseBody);
                } else {
                    // 处理普通响应
                    return parseNormalResponse(responseBody);
                }
            }
        } catch (Exception e) {
            log.error("发送聊天消息异常", e);
            throw new RuntimeException("发送消息失败: " + e.getMessage());
        }
    }

    /**
     * 从OpenAI格式的消息列表中提取用户消息
     */
    private String extractUserMessage(List<Map<String, Object>> messages) {
        if (messages == null || messages.isEmpty()) {
            return null;
        }

        // 获取最后一条用户消息
        for (int i = messages.size() - 1; i >= 0; i--) {
            Map<String, Object> message = messages.get(i);
            if ("user".equals(message.get("role"))) {
                return (String) message.get("content");
            }
        }

        return null;
    }

    /**
     * 解析普通响应
     */
    private String parseNormalResponse(String responseBody) {
        try {
            JsonNode jsonNode = mapper.readTree(responseBody);
            
            // 检查是否有错误
            if (jsonNode.has("code")) {
                int code = jsonNode.get("code").asInt();
                if (code != 200) {
                    String message = jsonNode.has("message") ? jsonNode.get("message").asText() : "未知错误";
                    log.error("MaxKB API返回错误: code={}, message={}", code, message);
                    return "抱歉，处理您的请求时出现错误: " + message;
                }
            }

            // 尝试提取回复内容
            if (jsonNode.has("data")) {
                JsonNode data = jsonNode.get("data");
                if (data.has("content")) {
                    return data.get("content").asText();
                }
                if (data.isTextual()) {
                    return data.asText();
                }
            }

            // 如果是直接的文本响应
            if (jsonNode.isTextual()) {
                return jsonNode.asText();
            }

            log.warn("无法解析响应内容: {}", responseBody);
            return "收到了回复，但无法解析内容格式";

        } catch (Exception e) {
            log.error("解析响应异常", e);
            return "解析AI回复时出现错误";
        }
    }

    /**
     * 解析流式响应
     */
    private String parseStreamResponse(String responseBody) {
        // MaxKB的流式响应可能是SSE格式或者分块传输
        // 这里先简单处理，实际可能需要根据MaxKB的具体实现调整
        try {
            // 如果是JSON格式的响应
            if (responseBody.trim().startsWith("{")) {
                return parseNormalResponse(responseBody);
            }

            // 如果是SSE格式，提取data字段
            StringBuilder result = new StringBuilder();
            String[] lines = responseBody.split("\n");
            for (String line : lines) {
                if (line.startsWith("data: ")) {
                    String data = line.substring(6).trim();
                    if (!"[DONE]".equals(data) && !data.isEmpty()) {
                        try {
                            JsonNode jsonNode = mapper.readTree(data);
                            if (jsonNode.has("content")) {
                                result.append(jsonNode.get("content").asText());
                            }
                        } catch (Exception e) {
                            // 忽略解析错误，继续处理下一行
                        }
                    }
                }
            }

            return result.length() > 0 ? result.toString() : "收到了流式回复，但无法解析内容";

        } catch (Exception e) {
            log.error("解析流式响应异常", e);
            return "解析流式回复时出现错误";
        }
    }

    /**
     * 获取应用信息
     */
    public Map<String, Object> getApplicationProfile() {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(maxkbBaseUrl + "/chat/api/application/profile");
            request.setHeader("Authorization", "Bearer " + maxkbApiKey);
            request.setHeader("Accept", "application/json");

            try (CloseableHttpResponse response = client.execute(request)) {
                String responseBody = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                JsonNode jsonNode = mapper.readTree(responseBody);
                
                if (jsonNode.has("code") && jsonNode.get("code").asInt() == 200) {
                    return mapper.convertValue(jsonNode.get("data"), Map.class);
                } else {
                    log.error("获取应用信息失败: {}", responseBody);
                    return null;
                }
            }
        } catch (Exception e) {
            log.error("获取应用信息异常", e);
            return null;
        }
    }

    /**
     * 健康检查
     */
    public boolean isHealthy() {
        try {
            Map<String, Object> profile = getApplicationProfile();
            return profile != null && profile.containsKey("name");
        } catch (Exception e) {
            log.error("健康检查失败", e);
            return false;
        }
    }
}