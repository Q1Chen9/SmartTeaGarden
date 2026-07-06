package com.chayuan.backend.service;

import com.alibaba.dashscope.audio.asr.recognition.Recognition;
import com.alibaba.dashscope.audio.asr.recognition.RecognitionParam;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 语音转文字服务
 * 使用阿里云百炼的paraformer-realtime-v2模型
 */
@Slf4j
@Service
public class SpeechToTextService {

    @Value("${dashscope.api.key}")
    private String apiKey;

    /**
     * 将音频文件转换为文字
     * @param audioFile 音频文件
     * @return 识别结果文本
     */
    public String convertSpeechToText(MultipartFile audioFile) {
        if (audioFile == null || audioFile.isEmpty()) {
            throw new IllegalArgumentException("音频文件不能为空");
        }

        File tempFile = null;
        try {
            // 创建临时文件
            tempFile = createTempFile(audioFile);
            
            // 创建Recognition实例
            Recognition recognizer = new Recognition();
            
            // 创建RecognitionParam - 优化参数提高识别准确率
            RecognitionParam param = RecognitionParam.builder()
                    .apiKey(apiKey)
                    .model("paraformer-realtime-v2")
                    .format(getAudioFormat(audioFile.getOriginalFilename()))
                    .sampleRate(16000)
                    // 支持中文和英文，优先中文
                    .parameter("language_hints", new String[]{"zh-cn", "zh", "en"})
                    // 添加更多优化参数
                    .parameter("enable_punctuation_prediction", true)
                    .parameter("enable_inverse_text_normalization", true)
                    .parameter("enable_voice_detection", true)
                    .parameter("max_sentence_silence", 800)
                    .parameter("enable_words", true)
                    .build();
            
            log.info("STT参数配置: 模型={}, 格式={}, 采样率={}", 
                    "paraformer-realtime-v2", 
                    getAudioFormat(audioFile.getOriginalFilename()), 
                    16000);

            // 执行语音识别
            String result = recognizer.call(param, tempFile);
            
            log.info("语音识别原始结果: {}", result);
            log.info("[Metric] requestId: {}, first package delay ms: {}, last package delay ms: {}", 
                    recognizer.getLastRequestId(), 
                    recognizer.getFirstPackageDelay(), 
                    recognizer.getLastPackageDelay());
            
            // 解析JSON响应，提取文本内容
            String extractedText = extractTextFromResponse(result);
            log.info("提取的文本内容: {}", extractedText);
            
            return extractedText;
            
        } catch (Exception e) {
            log.error("语音转文字失败", e);
            throw new RuntimeException("语音转文字失败: " + e.getMessage(), e);
        } finally {
            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                try {
                    Files.delete(tempFile.toPath());
                } catch (IOException e) {
                    log.warn("删除临时文件失败: {}", tempFile.getAbsolutePath(), e);
                }
            }
        }
    }

    /**
     * 创建临时文件
     */
    private File createTempFile(MultipartFile audioFile) throws IOException {
        String originalFilename = audioFile.getOriginalFilename();
        String suffix = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : ".wav";
        
        Path tempFile = Files.createTempFile("stt_", suffix);
        Files.copy(audioFile.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
        
        return tempFile.toFile();
    }

    /**
     * 根据文件名获取音频格式
     */
    private String getAudioFormat(String filename) {
        if (filename == null) {
            return "wav";
        }
        
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".wav")) {
            return "wav";
        } else if (lowerFilename.endsWith(".mp3")) {
            return "mp3";
        } else if (lowerFilename.endsWith(".flac")) {
            return "flac";
        } else if (lowerFilename.endsWith(".m4a")) {
            return "m4a";
        } else {
            // 默认使用wav格式
            return "wav";
        }
    }

    /**
     * 从阿里云STT API响应中提取文本内容
     * @param jsonResponse 阿里云API返回的JSON字符串
     * @return 提取的文本内容
     */
    private String extractTextFromResponse(String jsonResponse) {
        if (jsonResponse == null || jsonResponse.trim().isEmpty()) {
            log.warn("STT响应为空");
            return "";
        }
        
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            
            // 检查是否有sentences数组
            JsonNode sentencesNode = rootNode.get("sentences");
            if (sentencesNode != null && sentencesNode.isArray()) {
                StringBuilder textBuilder = new StringBuilder();
                
                // 遍历所有句子，提取text字段
                for (JsonNode sentence : sentencesNode) {
                    JsonNode textNode = sentence.get("text");
                    if (textNode != null && !textNode.asText().trim().isEmpty()) {
                        if (textBuilder.length() > 0) {
                            textBuilder.append(" ");
                        }
                        textBuilder.append(textNode.asText().trim());
                    }
                }
                
                String extractedText = textBuilder.toString().trim();
                if (extractedText.isEmpty()) {
                    log.warn("从STT响应中未提取到有效文本内容");
                    return "";
                }
                
                return extractedText;
            } else {
                // 如果没有sentences数组，尝试直接获取text字段
                JsonNode textNode = rootNode.get("text");
                if (textNode != null) {
                    return textNode.asText().trim();
                }
                
                log.warn("STT响应格式不符合预期，未找到sentences或text字段");
                return "";
            }
            
        } catch (Exception e) {
            log.error("解析STT响应JSON失败: {}", jsonResponse, e);
            // 如果JSON解析失败，返回原始响应（向后兼容）
            return jsonResponse;
        }
    }
    
    /**
     * 流式语音识别（实时识别）
     * 注：此方法为扩展功能，可用于实时语音识别场景
     */
    public void streamingSpeechToText() {
        // TODO: 实现流式语音识别功能
        // 可以参考阿里云文档中的流式调用示例
        log.info("流式语音识别功能待实现");
    }
}