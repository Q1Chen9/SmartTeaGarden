package com.chayuan.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIChatService {

    private final MaxKBApiService maxKBApiService;

    public String chat(String message, List<Map<String, Object>> history) {
        if (message == null || message.trim().isEmpty()) {
            return "消息内容不能为空";
        }

        try {
            // 构建消息列表
            List<Map<String, Object>> messages = buildMessages(message, history);

            // 使用MaxKB AI服务
            log.info("使用MaxKB AI服务");
            return maxKBApiService.chatCompletion(messages, false);
        } catch (Exception e) {
            log.error("AI聊天服务异常", e);
            return generateFallbackResponse(message);
        }
    }

    public String getGreeting() {
        try {
            // 获取MaxKB应用信息，其中可能包含开场白
            Map<String, Object> profile = maxKBApiService.getApplicationProfile();
            if (profile != null && profile.containsKey("prologue")) {
                String prologue = (String) profile.get("prologue");
                if (prologue != null && !prologue.trim().isEmpty()) {
                    return prologue;
                }
            }
            
            // 如果没有获取到开场白，返回默认开场白
            return "您好！我是茶芽智能的小茶，一个茶园领域的专家级AI助手。\n\n我可以帮助您：\n- 如何高效管理茶园？\n- 茶叶的病虫害有哪些？\n- 分析当前页面\n- 我们项目的特色\n\n有什么问题尽管问我吧！";
        } catch (Exception e) {
            log.error("获取AI开场白失败", e);
            return "您好！我是茶芽智能的小茶，一个茶园领域的专家级AI助手。\n\n我可以帮助您：\n- 如何高效管理茶园？\n- 茶叶的病虫害有哪些？\n- 分析当前页面\n- 我们项目的特色\n\n有什么问题尽管问我吧！";
        }
    }

    /**
     * 构建消息列表
     */
    private List<Map<String, Object>> buildMessages(String message, List<Map<String, Object>> history) {
        List<Map<String, Object>> messages = new ArrayList<>();
        
        // 添加系统提示
        messages.add(mapOf("role", "system", "content", 
            "你是一个专业的茶园管理AI助手，专门帮助用户分析茶园数据、诊断茶叶病虫害、优化生产管理。" +
            "请用专业但易懂的语言回答问题，并提供实用的建议。你能够记住之前的对话内容，为用户提供连续性的帮助。"));
        
        // 添加历史对话（最近8轮）
        if (history != null && !history.isEmpty()) {
            List<Map<String, Object>> recent = history.size() > 8 ? 
                history.subList(history.size() - 8, history.size()) : history;
            messages.addAll(recent);
        }
        
        // 添加当前用户消息
        messages.add(mapOf("role", "user", "content", message));
        
        return messages;
    }



    private String generateFallbackResponse(String message) {
        String lower = message.toLowerCase();
        if (lower.contains("病虫害") || lower.contains("病害") || lower.contains("虫害")) {
            return "根据您的问题，建议您：\n1. 定期检查茶叶叶片状况\n2. 保持适当的田间湿度\n3. 及时清理病虫害叶片\n4. 使用生物防治方法\n\n如需更详细的诊断，请上传相关图片进行AI检测。";
        }
        if (lower.contains("产量") || lower.contains("生产")) {
            return "关于茶园生产管理，建议：\n1. 合理安排采摘时间\n2. 控制采摘强度\n3. 加强肥水管理\n4. 注意天气变化影响\n\n您可以查看生产页面了解详细的生产数据分析。";
        }
        if (lower.contains("环境") || lower.contains("监控")) {
            return "环境监控是茶园管理的重要环节：\n1. 关注温湿度变化\n2. 监测土壤状况\n3. 注意空气质量\n4. 预防极端天气\n\n您可以在监控页面查看实时环境数据。";
        }
        if (lower.contains("销售") || lower.contains("市场")) {
            return "关于茶叶销售分析：\n1. 关注市场价格趋势\n2. 分析不同渠道表现\n3. 了解地域销售分布\n4. 优化库存管理\n\n建议查看销售页面获取详细的市场分析数据。";
        }
        return "感谢您的咨询！作为茶园管理AI助手，我可以帮您：\n\n🌱 分析茶园健康状况\n🔍 诊断病虫害问题\n📊 解读生产数据\n📈 提供销售建议\n🌡️ 监控环境指标\n\n请告诉我您具体想了解哪方面的信息，或点击\"分析当前页面\"按钮，我会根据当前页面数据为您提供专业分析。";
    }

    private Map<String, Object> mapOf(Object... kvs) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kvs.length; i += 2) m.put(String.valueOf(kvs[i]), kvs[i + 1]);
        return m;
    }
}