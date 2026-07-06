package com.chayuan.backend.service;

import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesisParam;
import com.alibaba.dashscope.audio.ttsv2.SpeechSynthesizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 文字转语音服务
 * 使用阿里云百炼的CosyVoice-v1模型
 */
@Slf4j
@Service
public class TextToSpeechService {

    @Value("${dashscope.api.key}")
    private String apiKey;

    // 默认使用的模型和音色
    private static final String DEFAULT_MODEL = "cosyvoice-v2";
    private static final String DEFAULT_VOICE = "longwan_v2";
    
    // 性能优化参数
    private static final int MAX_TEXT_LENGTH = 2000;
    private static final int OPTIMAL_TEXT_LENGTH = 500; // 最佳文本长度
    
    // 连接池管理（简单实现）
    private final Object synthesizerLock = new Object();
    private volatile long lastRequestTime = 0;
    private static final long MIN_REQUEST_INTERVAL = 100; // 最小请求间隔100ms

    /**
     * 将文本转换为语音
     * @param text 要转换的文本
     * @return
     */
    public String convertTextToSpeech(String text) {
        return convertTextToSpeech(text, DEFAULT_MODEL, DEFAULT_VOICE);
    }

    /**
     * 将文本转换为语音
     * @param text 要转换的文本
     * @param model 使用的模型
     * @param voice 使用的音色
     * @return Base64编码的音频数据
     */
    public String convertTextToSpeech(String text, String model, String voice) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("文本内容不能为空");
        }

        // 检查文本长度限制
        if (text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("文本长度不能超过" + MAX_TEXT_LENGTH + "字符");
        }
        
        // 请求限流 - 避免过于频繁的请求
        synchronized (synthesizerLock) {
            long currentTime = System.currentTimeMillis();
            long timeSinceLastRequest = currentTime - lastRequestTime;
            
            if (timeSinceLastRequest < MIN_REQUEST_INTERVAL) {
                try {
                    Thread.sleep(MIN_REQUEST_INTERVAL - timeSinceLastRequest);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            lastRequestTime = System.currentTimeMillis();
        }

        SpeechSynthesizer synthesizer = null;
        long startTime = System.currentTimeMillis();
        
        try {
            // 优化的请求参数
            SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .voice(voice)
                    // 添加性能优化参数
                    .parameter("sample_rate", 22050) // 降低采样率提高速度
                    .parameter("format", "mp3") // 使用MP3格式减小文件大小
                    .build();

            // 同步模式：禁用回调（第二个参数为null）
            synthesizer = new SpeechSynthesizer(param, null);
            
            // 阻塞直至音频返回
            ByteBuffer audio = synthesizer.call(text);
            
            if (audio != null) {
                // 将ByteBuffer转换为byte数组
                byte[] audioBytes = new byte[audio.remaining()];
                audio.get(audioBytes);
                
                // 转换为Base64编码
                String base64Audio = Base64.getEncoder().encodeToString(audioBytes);
                
                long endTime = System.currentTimeMillis();
                log.info("TTS转换成功 - 文本长度: {}, 音频大小: {} bytes, 耗时: {}ms", 
                        text.length(), audioBytes.length, (endTime - startTime));
                
                return base64Audio;
            } else {
                throw new RuntimeException("语音合成失败，返回的音频数据为空");
            }
            
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            log.error("TTS转换失败 - 文本: {}, 耗时: {}ms", 
                    text.length() > 50 ? text.substring(0, 50) + "..." : text, 
                    (endTime - startTime), e);
            throw new RuntimeException("文字转语音失败: " + e.getMessage(), e);
        } finally {
            // 任务结束关闭websocket连接
            if (synthesizer != null) {
                try {
                    synthesizer.getDuplexApi().close(1000, "bye");
                } catch (Exception e) {
                    log.warn("关闭TTS连接时发生异常", e);
                }
            }
        }
    }

    /**
     * 将文本转换为语音并返回字节数组
     * @param text 要转换的文本
     * @return 音频字节数组
     */
    public byte[] convertTextToSpeechBytes(String text) {
        return convertTextToSpeechBytes(text, DEFAULT_MODEL, DEFAULT_VOICE);
    }

    /**
     * 将文本转换为语音并返回字节数组
     * @param text 要转换的文本
     * @param model 使用的模型
     * @param voice 使用的音色
     * @return 音频字节数组
     */
    public byte[] convertTextToSpeechBytes(String text, String model, String voice) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("文本内容不能为空");
        }

        // 检查文本长度限制
        if (text.length() > 2000) {
            throw new IllegalArgumentException("文本长度不能超过2000字符");
        }

        SpeechSynthesizer synthesizer = null;
        try {
            // 请求参数
            SpeechSynthesisParam param = SpeechSynthesisParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .voice(voice)
                    .build();

            // 同步模式
            synthesizer = new SpeechSynthesizer(param, null);
            
            // 执行语音合成
            ByteBuffer audio = synthesizer.call(text);
            
            if (audio != null) {
                // 将ByteBuffer转换为byte数组
                byte[] audioBytes = new byte[audio.remaining()];
                audio.get(audioBytes);
                
                log.info("文字转语音成功，文本长度: {}, 音频大小: {} bytes", text.length(), audioBytes.length);
                
                return audioBytes;
            } else {
                throw new RuntimeException("语音合成失败，返回的音频数据为空");
            }
            
        } catch (Exception e) {
            log.error("文字转语音失败，文本: {}", text, e);
            throw new RuntimeException("文字转语音失败: " + e.getMessage(), e);
        } finally {
            // 关闭连接
            if (synthesizer != null) {
                try {
                    synthesizer.getDuplexApi().close(1000, "bye");
                } catch (Exception e) {
                    log.warn("关闭TTS连接时发生异常", e);
                }
            }
        }
    }

    /**
     * 获取支持的音色列表
     * @return 音色列表
     */
    public String[] getSupportedVoices() {
        // CosyVoice-v1支持的音色
        return new String[]{
            "longxiaochun",     // 龙小春（默认）
            "longyueyue",       // 龙悦悦
            "longxiaoxin",      // 龙小新
            "longxiaoyu",       // 龙小雨
            "longxiaoyun",      // 龙小云
            "longxiaoxia",      // 龙小夏
            "longxiaodong",     // 龙小冬
            "longxiaoqiu"       // 龙小秋
        };
    }

    /**
     * 获取支持的模型列表
     * @return 模型列表
     */
    public String[] getSupportedModels() {
        return new String[]{
            "cosyvoice-v1",
            "cosyvoice-v2"
        };
    }

    /**
     * 智能文本分段处理 - 提高长文本TTS效率
     */
    public String convertLongTextToSpeech(String text, String model, String voice) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("文本内容不能为空");
        }
        
        // 如果文本较短，直接处理
        if (text.length() <= OPTIMAL_TEXT_LENGTH) {
            return convertTextToSpeech(text, model, voice);
        }
        
        // 分段处理长文本
        List<String> segments = splitTextIntoSegments(text, OPTIMAL_TEXT_LENGTH);
        List<byte[]> audioSegments = new ArrayList<>();
        
        log.info("长文本分段处理，总长度: {}, 分段数: {}", text.length(), segments.size());
        
        for (int i = 0; i < segments.size(); i++) {
            String segment = segments.get(i);
            try {
                String base64Audio = convertTextToSpeech(segment, model, voice);
                byte[] audioBytes = Base64.getDecoder().decode(base64Audio);
                audioSegments.add(audioBytes);
                
                log.debug("分段 {}/{} 处理完成", i + 1, segments.size());
            } catch (Exception e) {
                log.error("分段 {}/{} 处理失败: {}", i + 1, segments.size(), segment.substring(0, Math.min(50, segment.length())), e);
                throw new RuntimeException("分段TTS处理失败: " + e.getMessage(), e);
            }
        }
        
        // 合并音频片段
        byte[] mergedAudio = mergeAudioSegments(audioSegments);
        return Base64.getEncoder().encodeToString(mergedAudio);
    }
    
    /**
     * 智能文本分段
     */
    private List<String> splitTextIntoSegments(String text, int maxLength) {
        List<String> segments = new ArrayList<>();
        
        // 按句号、问号、感叹号分割
        String[] sentences = text.split("[。！？.!?]\\s*");
        
        StringBuilder currentSegment = new StringBuilder();
        
        for (String sentence : sentences) {
            if (sentence.trim().isEmpty()) continue;
            
            // 如果当前段落加上新句子超过最大长度，先保存当前段落
            if (currentSegment.length() + sentence.length() > maxLength && currentSegment.length() > 0) {
                segments.add(currentSegment.toString().trim());
                currentSegment = new StringBuilder();
            }
            
            currentSegment.append(sentence).append("。");
        }
        
        // 添加最后一个段落
        if (currentSegment.length() > 0) {
            segments.add(currentSegment.toString().trim());
        }
        
        return segments;
    }
    
    /**
     * 合并音频片段（简单实现）
     */
    private byte[] mergeAudioSegments(List<byte[]> audioSegments) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            for (byte[] segment : audioSegments) {
                outputStream.write(segment);
            }
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("合并音频片段失败", e);
            throw new RuntimeException("合并音频片段失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 流式文字转语音（实时合成）
     * 注：此方法为扩展功能，可用于长文本实时合成场景
     */
    public void streamingTextToSpeech(String text) {
        // TODO: 实现流式语音合成功能
        // 可以参考阿里云文档中的流式调用示例
        log.info("流式语音合成功能待实现，文本: {}", text);
    }
}