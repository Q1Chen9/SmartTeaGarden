package com.chayuan.backend.controller;

import com.chayuan.backend.config.WarningSettings;
import com.chayuan.backend.dto.*;
import com.chayuan.backend.service.AIChatService;
import com.chayuan.backend.service.JdbcService;
import com.chayuan.backend.service.McpService;
import com.chayuan.backend.service.SpeechToTextService;
import com.chayuan.backend.service.TextToSpeechService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class ApiController {

    private final WarningSettings warningSettings;
    private final AIChatService aiChatService;
    private final JdbcService jdbc;
    private final McpService mcpService;
    private final JdbcTemplate jdbcTemplate;
    private final SpeechToTextService speechToTextService;
    private final TextToSpeechService textToSpeechService;

    @PostMapping("/api/ai-chat")
    public Map<String, Object> aiChat(@RequestBody Map<String, Object> body) {
        String message = Optional.ofNullable(body.get("message")).map(Object::toString).orElse("");
        List<Map<String, Object>> history = (List<Map<String, Object>>) body.get("history");
        String response = aiChatService.chat(message, history);
        return Collections.singletonMap("response", response);
    }

    @GetMapping("/api/ai-greeting")
    public Map<String, Object> getAIGreeting() {
        String greeting = aiChatService.getGreeting();
        return Collections.singletonMap("greeting", greeting);
    }

    @GetMapping("/")
    public String root() {
        return "Backend server is running!";
    }

    @GetMapping("/api/warning-settings")
    public WarningSettings getWarningSettings() {
        return warningSettings;
    }

    @PostMapping("/api/warning-settings")
    public ResponseEntity<String> setWarningSettings(@RequestBody WarningSettings newSettings) {
        // 简化处理：直接替换内存对象
        warningSettings.setWarningThresholds(newSettings.getWarningThresholds());
        warningSettings.setNotificationRules(newSettings.getNotificationRules());
        return ResponseEntity.ok("Settings saved successfully");
    }

    @GetMapping("/api/warnings")
    public List<WarningDTO> getWarnings() {
        // 1. 拉取所有非健康标签
        List<String> labelsRaw = jdbc.queryForList("SELECT label FROM imgrecords WHERE label NOT LIKE '%健康%'");
        Map<String, Integer> diseaseCounts = new HashMap<>();
        for (String labelJson : labelsRaw) {
            List<String> labels = parseLabels(labelJson);
            for (String l : labels) {
                if (l != null && !l.equals("健康")) {
                    diseaseCounts.put(l, diseaseCounts.getOrDefault(l, 0) + 1);
                }
            }
        }

        // 3. 最新50条记录
        List<Map<String, Object>> rows = jdbc.queryForRows("SELECT * FROM imgrecords ORDER BY id DESC LIMIT 50");
        List<WarningDTO> warnings = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            String labelStr = Objects.toString(r.get("label"), null);
            String label = parseLabels(labelStr).stream().findFirst().orElse(null);
            if (label == null || label.equals("健康")) continue;
            int count = diseaseCounts.getOrDefault(label, 0);
            String level = levelByCount(count);
            WarningDTO dto = new WarningDTO();
            dto.setId(((Number) r.get("id")).intValue());
            dto.setName(label);
            dto.setLevel(level);
            dto.setArea("茶园" + ((((Number) r.get("id")).intValue() % 3) + 1) + "区");
            dto.setTime(Objects.toString(r.get("start_time"), null));
            dto.setSuggestion(Objects.toString(r.get("suggestion"), "暂无建议"));
            dto.setUser(Objects.toString(r.get("username"), "未知用户"));
            warnings.add(dto);
        }
        return warnings.stream().limit(30).collect(Collectors.toList());
    }

    @GetMapping("/api/user-detections")
    public List<Map<String, Object>> userDetections() {
        String sql = "SELECT username as name, COUNT(*) as count FROM (" +
                "SELECT username FROM imgrecords WHERE username IS NOT NULL UNION ALL " +
                "SELECT username FROM leafgraderecords WHERE username IS NOT NULL" +
                ") AS combined_records GROUP BY username ORDER BY count DESC LIMIT 5";
        return jdbc.queryForRows(sql);
    }

    @GetMapping("/api/pest-distribution")
    public Map<String, Object> pestDistribution() {
        List<String> labelsRaw = jdbc.queryForList("SELECT label FROM imgrecords");
        Map<String, Integer> counts = new HashMap<>();
        int totalDetections = 0;
        for (String labelJson : labelsRaw) {
            for (String l : parseLabels(labelJson)) {
                if (l != null && !l.equals("健康")) {
                    counts.put(l, counts.getOrDefault(l, 0) + 1);
                    totalDetections++;
                }
            }
        }
        Map<String, String> colors = new HashMap<String, String>() {{
            put("藻斑病", "#FF5370");
            put("褐枯病", "#FFBA5A");
            put("灰枯病", "#5A66FF");
            put("健康", "#23fdc0");
            put("茶盲蝽", "#47C8FF");
            put("赤叶枯病", "#A66CFF");
        }};
        List<Map<String, Object>> distribution = counts.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("percentage", e.getValue());
                    m.put("color", colors.getOrDefault(e.getKey(), "#FFFFFF"));
                    return m;
                }).collect(Collectors.toList());
        Map<String, Object> resp = new HashMap<>();
        resp.put("distribution", distribution);
        resp.put("total", totalDetections);
        return resp;
    }

    @GetMapping("/api/leaf-grade-stats")
    public Map<String, Object> leafGradeStats() {
        List<Map<String, Object>> rows = jdbc.queryForRows("SELECT label, COUNT(*) as count FROM leafgraderecords GROUP BY label");
        Map<String, String> leafGradeColors = new HashMap<String, String>() {{
            put("1-2天", "#67C23A");
            put("2-4天", "#E6A23C");
            put("4-7天", "#F56C6C");
            put("7+天", "#909399");
        }};
        List<Map<String, Object>> stats = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            String labelStr = Objects.toString(row.get("label"), null);
            String label;
            try { label = (String) com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(labelStr).get(0).asText(); }
            catch (Exception e) { label = labelStr; }
            if (label == null) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("name", label);
            item.put("value", ((Number) row.get("count")).intValue());
            Map<String, Object> itemStyle = new HashMap<>();
            itemStyle.put("color", leafGradeColors.getOrDefault(label, "#5A66FF"));
            item.put("color", leafGradeColors.getOrDefault(label, "#5A66FF"));
            stats.add(item);
        }
        Map<String, Map<String, Object>> aggregated = new HashMap<>();
        for (Map<String, Object> it : stats) {
            String name = Objects.toString(it.get("name"), "");
            Map<String, Object> agg = aggregated.computeIfAbsent(name, k -> {
                Map<String, Object> m = new HashMap<>();
                m.put("name", k);
                m.put("value", 0);
                Map<String, Object> style = new HashMap<>();
                style.put("color", it.get("color"));
                m.put("itemStyle", style);
                return m;
            });
            agg.put("value", ((Integer) agg.get("value")) + ((Integer) it.get("value")));
        }
        int total = aggregated.values().stream().mapToInt(m -> ((Integer) m.get("value"))).sum();
        Map<String, Object> resp = new HashMap<>();
        resp.put("stats", new ArrayList<>(aggregated.values()));
        resp.put("total", total);
        return resp;
    }

    @PostMapping("/api/tasks")
    public ResponseEntity<?> createTask(@RequestBody Map<String, Object> body) {
        String name = Objects.toString(body.get("name"), null);
        String area = Objects.toString(body.get("area"), null);
        String type = Objects.toString(body.get("type"), null);
        String assignedUser = Objects.toString(body.get("assignedUser"), null);
        if (name == null || area == null || type == null || assignedUser == null) {
            return ResponseEntity.badRequest().body("Missing required fields");
        }
        String sql = "INSERT INTO detection_tasks (name, area, type, assignedUser) VALUES (?, ?, ?, ?)";
        int id = jdbc.insertAndReturnId(sql, name, area, type, assignedUser);
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", id);
        resp.putAll(body);
        return ResponseEntity.status(201).body(resp);
    }

    @GetMapping("/api/severity-stats")
    public Map<String, Object> severityStats() {
        List<String> labelsRaw = jdbc.queryForList("SELECT label FROM imgrecords WHERE label NOT LIKE '%健康%'");
        Map<String, Integer> diseaseCounts = new HashMap<>();
        for (String labelJson : labelsRaw) {
            for (String l : parseLabels(labelJson)) {
                if (l != null && !l.equals("健康")) {
                    diseaseCounts.put(l, diseaseCounts.getOrDefault(l, 0) + 1);
                }
            }
        }
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("紧急", new StatItem("紧急", 0, "#FF5370"));
        stats.put("高", new StatItem("高", 0, "#FFBA5A"));
        stats.put("中", new StatItem("中", 0, "#47C8FF"));
        stats.put("低", new StatItem("低", 0, "#23fdc0"));
        for (Integer count : diseaseCounts.values()) {
            String level = levelByCount(count);
            StatItem item = (StatItem) stats.get(level);
            item.setCount(item.getCount() + 1);
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("stats", stats.values());
        resp.put("thresholds", warningSettings.getWarningThresholds());
        return resp;
    }

    @GetMapping("/api/detection-trend")
    public Map<String, Object> detectionTrend() {
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(6);
        String sql = "SELECT DATE(STR_TO_DATE(start_time, '%Y-%m-%d %H:%i:%s')) AS detection_date, COUNT(*) as count FROM imgrecords WHERE STR_TO_DATE(start_time, '%Y-%m-%d %H:%i:%s') >= ? GROUP BY detection_date ORDER BY detection_date ASC";
        List<Map<String, Object>> result = jdbc.queryForRows(sql, java.sql.Date.valueOf(sevenDaysAgo));
        Map<String, Integer> dailyCounts = new HashMap<>();
        DateTimeFormatter kFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map<String, Object> row : result) {
            Date d = (Date) row.get("detection_date");
            Calendar cal = Calendar.getInstance();
            cal.setTime(d);
            String key = String.format("%d-%02d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH));
            dailyCounts.put(key, ((Number) row.get("count")).intValue());
        }
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_MONTH, -i);
            String key = String.format("%d-%02d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            labels.add((c.get(Calendar.MONTH) + 1) + "/" + c.get(Calendar.DAY_OF_MONTH));
            values.add(dailyCounts.getOrDefault(key, 0));
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("labels", labels);
        resp.put("values", values);
        return resp;
    }

    @GetMapping("/api/health-stats")
    public List<Map<String, Object>> healthStats() {
        List<String> labelsRaw = jdbc.queryForList("SELECT label FROM imgrecords");
        int healthy = 0, unhealthy = 0;
        for (String labelJson : labelsRaw) {
            List<String> labels = parseLabels(labelJson);
            boolean isUnhealthy = labels.stream().anyMatch(l -> l != null && !l.equals("健康"));
            boolean isHealthy = labels.contains("健康") && !isUnhealthy;
            if (isHealthy) healthy++; else if (isUnhealthy) unhealthy++;
        }
        return Arrays.asList(
                mapOf("name", "健康", "value", healthy, "color", "#23fdc0"),
                mapOf("name", "存在病害", "value", unhealthy, "color", "#FF5370")
        );
    }

    @GetMapping("/api/tasks")
    public List<Map<String, Object>> getTasks() {
        return jdbc.queryForRows("SELECT * FROM detection_tasks ORDER BY createdAt DESC");
    }

    @GetMapping("/api/environment")
    public Map<String, Object> environment() {
        return mapOf(
                "temperature", 22.5,
                "humidity", 65,
                "lightIntensity", 45000,
                "windSpeed", 2.3,
                "rainfall", 12.5,
                "uvIndex", 6,
                "timestamp", new Date()
        );
    }

    @GetMapping("/api/soil")
    public Map<String, Object> soil() {
        return mapOf(
                "soilMoisture", 45,
                "soilTemperature", 18.5,
                "ph", 6.2,
                "nitrogen", 85,
                "phosphorus", 42,
                "potassium", 78,
                "organicMatter", 3.2,
                "timestamp", new Date()
        );
    }

    @GetMapping("/api/air-quality")
    public Map<String, Object> airQuality() {
        return mapOf(
                "pm25", 35,
                "pm10", 58,
                "co2", 420,
                "o3", 85,
                "no2", 25,
                "so2", 8,
                "aqi", 72,
                "quality", "良好",
                "timestamp", new Date()
        );
    }

    @PostMapping("/api/mcp/connect")
    public Map<String, Object> mcpConnect(@RequestBody Map<String, Object> body) throws Exception {
        String command = Objects.toString(body.get("command"), null);
        List<String> args = (List<String>) body.get("args");
        if (command == null) throw new IllegalArgumentException("缺少command");
        mcpService.connect(command, args == null ? Collections.emptyList() : args);
        // 获取工具列表并标准化为前端需要的形态：[{ name, description }]
        Object toolsRaw = mcpService.listTools();
        List<Map<String, Object>> toolList = new ArrayList<>();
        try {
            Object maybeList = toolsRaw;
            if (toolsRaw instanceof Map) {
                Object inner = ((Map<?, ?>) toolsRaw).get("tools");
                if (inner != null) {
                    maybeList = inner;
                }
            }
            if (maybeList instanceof Collection) {
                for (Object it : (Collection<?>) maybeList) {
                    if (it instanceof Map) {
                        Map<?, ?> m = (Map<?, ?>) it;
                        String name = Objects.toString(m.get("name"), null);
                        String description = Objects.toString(m.get("description"), "");
                        Map<String, Object> simplified = new LinkedHashMap<>();
                        simplified.put("name", name);
                        simplified.put("description", description);
                        toolList.add(simplified);
                    } else if (it != null) {
                        Map<String, Object> simplified = new LinkedHashMap<>();
                        simplified.put("name", String.valueOf(it));
                        simplified.put("description", "");
                        toolList.add(simplified);
                    }
                }
            }
        } catch (Exception ignore) { }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("message", "MCP服务器连接成功");
        resp.put("tools", toolList);
        return resp;
    }

    @PostMapping("/api/mcp/disconnect")
    public Map<String, Object> mcpDisconnect() {
        mcpService.disconnect();
        return mapOf("success", true, "message", "MCP服务器已断开");
    }

    @PostMapping("/api/mcp/call-tool")
    public ResponseEntity<?> mcpCallTool(@RequestBody Map<String, Object> body) {
        if (!mcpService.isConnected()) {
            return ResponseEntity.badRequest().body(mapOf("error", "MCP服务器未连接"));
        }
        String toolName = Objects.toString(body.get("toolName"), null);
        Object params = body.get("params");
        try {
            Object result = mcpService.callTool(toolName, params);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(mapOf("error", e.getMessage()));
        }
    }

    @GetMapping("/api/mcp/status")
    public Map<String, Object> mcpStatus() {
        return mapOf("connected", mcpService.isConnected(), "processRunning", mcpService.isProcessRunning());
    }

    // 新增：Playwright MCP服务器连接端点
    @PostMapping("/api/mcp/connect-playwright")
    public Map<String, Object> mcpConnectPlaywright(@RequestBody Map<String, Object> body) throws Exception {
        // 使用playwright MCP服务器的标准配置
        String command = "npx";
        List<String> args = Arrays.asList("-y", "@executeautomation/playwright-mcp-server");
        
        mcpService.connect(command, args);
        
        // 获取playwright工具列表
        Object toolsRaw = mcpService.listTools();
        List<Map<String, Object>> toolList = new ArrayList<>();
        try {
            Object maybeList = toolsRaw;
            if (toolsRaw instanceof Map) {
                Object inner = ((Map<?, ?>) toolsRaw).get("tools");
                if (inner != null) {
                    maybeList = inner;
                }
            }
            if (maybeList instanceof Collection) {
                for (Object it : (Collection<?>) maybeList) {
                    if (it instanceof Map) {
                        Map<?, ?> m = (Map<?, ?>) it;
                        String name = Objects.toString(m.get("name"), null);
                        String description = Objects.toString(m.get("description"), "");
                        Map<String, Object> simplified = new LinkedHashMap<>();
                        simplified.put("name", name);
                        simplified.put("description", description);
                        toolList.add(simplified);
                    }
                }
            }
        } catch (Exception ignore) { }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("message", "Playwright MCP服务器连接成功");
        resp.put("serverType", "playwright");
        resp.put("tools", toolList);
        return resp;
    }

    // 临时接口：清空特定类别的数据用于测试
    @DeleteMapping("/api/test/clear-data/{category}")
    public Map<String, Object> clearTestData(@PathVariable String category) {
        try {
            int deletedRows = jdbcTemplate.update("DELETE FROM home_data WHERE category = ?", category);
            
            // 如果表已空，则重置自增ID，从1重新开始
            if (deletedRows > 0) {
                Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM home_data", Integer.class);
                if (count != null && count == 0) {
                    jdbcTemplate.execute("ALTER TABLE home_data AUTO_INCREMENT = 1");
                }
            }
            
            return mapOf("success", true, "deletedRows", deletedRows, "category", category);
        } catch (Exception e) {
            return mapOf("success", false, "error", e.getMessage());
        }
    }

    private String levelByCount(int count) {
        WarningSettings.Thresholds t = warningSettings.getWarningThresholds();
        if (count > t.getCritical()) return "紧急";
        if (count > t.getHigh()) return "高";
        if (count > t.getMedium()) return "中";
        return "低";
    }

    private List<String> parseLabels(String jsonOrText) {
        List<String> labels = new ArrayList<>();
        if (jsonOrText == null) return labels;
        try {
            com.fasterxml.jackson.databind.JsonNode node = com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(jsonOrText);
            if (node.isArray()) {
                for (com.fasterxml.jackson.databind.JsonNode n : node) labels.add(n.asText());
            } else if (node.isTextual()) {
                labels.add(node.asText());
            }
        } catch (Exception e) {
            labels.add(jsonOrText);
        }
        return labels;
    }

    private Map<String, Object> mapOf(Object... kvs) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kvs.length; i += 2) m.put(String.valueOf(kvs[i]), kvs[i + 1]);
        return m;
    }

    // ==================== STT & TTS API接口 ====================

    /**
     * 语音转文字接口
     * @param audioFile 音频文件
     * @return 识别结果
     */
    @PostMapping("/api/stt/convert")
    public ResponseEntity<?> speechToText(@RequestParam("audio") MultipartFile audioFile) {
        try {
            String result = speechToTextService.convertSpeechToText(audioFile);
            return ResponseEntity.ok(mapOf(
                "success", true,
                "text", result,
                "message", "语音识别成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mapOf(
                "success", false,
                "error", e.getMessage(),
                "message", "语音识别失败"
            ));
        }
    }

    /**
     * 文字转语音接口（返回Base64编码的音频）
     * @param body 请求体，包含text、model（可选）、voice（可选）
     * @return Base64编码的音频数据
     */
    @PostMapping("/api/tts/convert")
    public ResponseEntity<?> textToSpeech(@RequestBody Map<String, Object> body) {
        try {
            String text = Objects.toString(body.get("text"), "");
            String model = Objects.toString(body.get("model"), "cosyvoice-v2");
            String voice = Objects.toString(body.get("voice"), "longwan_v2");
            
            if (text.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(mapOf(
                    "success", false,
                    "error", "文本内容不能为空",
                    "message", "请提供要转换的文本"
                ));
            }
            
            String audioBase64 = textToSpeechService.convertTextToSpeech(text, model, voice);
            return ResponseEntity.ok(mapOf(
                "success", true,
                "audio", audioBase64,
                "format", "mp3",
                "encoding", "base64",
                "message", "语音合成成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mapOf(
                "success", false,
                "error", e.getMessage(),
                "message", "语音合成失败"
            ));
        }
    }

    /**
     * 文字转语音接口（直接返回音频文件）
     * @param body 请求体，包含text、model（可选）、voice（可选）
     * @return 音频文件流
     */
    @PostMapping("/api/tts/audio")
    public ResponseEntity<byte[]> textToSpeechAudio(@RequestBody Map<String, Object> body) {
        try {
            String text = Objects.toString(body.get("text"), "");
            String model = Objects.toString(body.get("model"), "cosyvoice-v2");
            String voice = Objects.toString(body.get("voice"), "longwan_v2");
            
            if (text.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            byte[] audioBytes = textToSpeechService.convertTextToSpeechBytes(text, model, voice);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
            headers.setContentDispositionFormData("attachment", "speech.mp3");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(audioBytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取支持的TTS音色列表
     * @return 音色列表
     */
    @GetMapping("/api/tts/voices")
    public ResponseEntity<?> getTTSVoices() {
        try {
            String[] voices = textToSpeechService.getSupportedVoices();
            return ResponseEntity.ok(mapOf(
                "success", true,
                "voices", voices,
                "message", "获取音色列表成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mapOf(
                "success", false,
                "error", e.getMessage(),
                "message", "获取音色列表失败"
            ));
        }
    }

    /**
     * 获取支持的TTS模型列表
     * @return 模型列表
     */
    @GetMapping("/api/tts/models")
    public ResponseEntity<?> getTTSModels() {
        try {
            String[] models = textToSpeechService.getSupportedModels();
            return ResponseEntity.ok(mapOf(
                "success", true,
                "models", models,
                "message", "获取模型列表成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mapOf(
                "success", false,
                "error", e.getMessage(),
                "message", "获取模型列表失败"
            ));
        }
    }

    /**
     * AI助手语音对话接口（STT + AI聊天 + TTS）
     * @param audioFile 用户语音文件
     * @return AI回复的语音（Base64编码）
     */
    @PostMapping("/api/ai-voice-chat")
    public ResponseEntity<?> aiVoiceChat(@RequestParam("audio") MultipartFile audioFile) {
        try {
            // 1. 语音转文字
            String userText = speechToTextService.convertSpeechToText(audioFile);
            
            // 2. AI聊天
            String aiResponse = aiChatService.chat(userText, null);
            
            // 3. 文字转语音
            String audioBase64 = textToSpeechService.convertTextToSpeech(aiResponse);
            
            return ResponseEntity.ok(mapOf(
                "success", true,
                "userText", userText,
                "aiResponse", aiResponse,
                "audio", audioBase64,
                "format", "mp3",
                "encoding", "base64",
                "message", "AI语音对话成功"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(mapOf(
                "success", false,
                "error", e.getMessage(),
                "message", "AI语音对话失败"
            ));
        }
    }
}