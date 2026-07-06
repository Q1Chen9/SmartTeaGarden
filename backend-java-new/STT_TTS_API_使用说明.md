# STT & TTS API 使用说明

本文档介绍如何使用茶园管理系统后端集成的语音转文字（STT）和文字转语音（TTS）功能。

## 配置要求

### 1. 阿里云API Key配置

在 `application.properties` 文件中配置您的阿里云百炼API Key：

```properties
# 阿里云百炼配置
dashscope.api.key=YOUR_ACTUAL_API_KEY
```

**重要提示：** 请将 `YOUR_ACTUAL_API_KEY` 替换为您实际的阿里云百炼API Key。

### 2. 获取API Key的步骤

1. 访问 [阿里云百炼控制台](https://bailian.console.aliyun.com/)
2. 开通语音识别和语音合成服务
3. 获取API Key并配置到环境变量或配置文件中

## API接口说明

### 1. 语音转文字 (STT)

#### 接口地址
```
POST /api/stt/convert
```

#### 请求参数
- `audio`: 音频文件（支持wav、mp3、flac、m4a格式）
- Content-Type: `multipart/form-data`

#### 响应示例
```json
{
  "success": true,
  "text": "你好，这是语音识别的结果",
  "message": "语音识别成功"
}
```

#### 使用示例（curl）
```bash
curl -X POST http://localhost:3000/api/stt/convert \
  -F "audio=@/path/to/your/audio.wav"
```

### 2. 文字转语音 (TTS) - 返回Base64

#### 接口地址
```
POST /api/tts/convert
```

#### 请求参数
```json
{
  "text": "要转换的文本内容",
  "model": "cosyvoice-v1",  // 可选，默认cosyvoice-v1
  "voice": "longxiaochun"   // 可选，默认longxiaochun
}
```

#### 响应示例
```json
{
  "success": true,
  "audio": "base64编码的音频数据...",
  "format": "mp3",
  "encoding": "base64",
  "message": "语音合成成功"
}
```

#### 使用示例（curl）
```bash
curl -X POST http://localhost:3000/api/tts/convert \
  -H "Content-Type: application/json" \
  -d '{"text":"你好，这是测试文本","voice":"longxiaochun"}'
```

### 3. 文字转语音 (TTS) - 直接返回音频文件

#### 接口地址
```
POST /api/tts/audio
```

#### 请求参数
```json
{
  "text": "要转换的文本内容",
  "model": "cosyvoice-v1",  // 可选
  "voice": "longxiaochun"   // 可选
}
```

#### 响应
- Content-Type: `audio/mpeg`
- 直接返回MP3音频文件流

### 4. 获取支持的音色列表

#### 接口地址
```
GET /api/tts/voices
```

#### 响应示例
```json
{
  "success": true,
  "voices": [
    "longxiaochun",
    "longyueyue",
    "longxiaoxin",
    "longxiaoyu",
    "longxiaoyun",
    "longxiaoxia",
    "longxiaodong",
    "longxiaoqiu"
  ],
  "message": "获取音色列表成功"
}
```

### 5. 获取支持的模型列表

#### 接口地址
```
GET /api/tts/models
```

#### 响应示例
```json
{
  "success": true,
  "models": [
    "cosyvoice-v1",
    "cosyvoice-v2"
  ],
  "message": "获取模型列表成功"
}
```

### 6. AI语音对话 (STT + AI聊天 + TTS)

#### 接口地址
```
POST /api/ai-voice-chat
```

#### 请求参数
- `audio`: 用户语音文件
- Content-Type: `multipart/form-data`

#### 响应示例
```json
{
  "success": true,
  "userText": "用户说的话",
  "aiResponse": "AI的回复内容",
  "audio": "base64编码的AI回复语音...",
  "format": "mp3",
  "encoding": "base64",
  "message": "AI语音对话成功"
}
```

## 前端集成示例

### JavaScript示例

#### 1. 语音转文字
```javascript
async function speechToText(audioFile) {
  const formData = new FormData();
  formData.append('audio', audioFile);
  
  const response = await fetch('/api/stt/convert', {
    method: 'POST',
    body: formData
  });
  
  const result = await response.json();
  if (result.success) {
    console.log('识别结果:', result.text);
    return result.text;
  } else {
    console.error('识别失败:', result.error);
    throw new Error(result.error);
  }
}
```

#### 2. 文字转语音
```javascript
async function textToSpeech(text, voice = 'longxiaochun') {
  const response = await fetch('/api/tts/convert', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ text, voice })
  });
  
  const result = await response.json();
  if (result.success) {
    // 播放Base64音频
    const audio = new Audio(`data:audio/mp3;base64,${result.audio}`);
    audio.play();
    return result.audio;
  } else {
    console.error('合成失败:', result.error);
    throw new Error(result.error);
  }
}
```

#### 3. AI语音对话
```javascript
async function aiVoiceChat(audioFile) {
  const formData = new FormData();
  formData.append('audio', audioFile);
  
  const response = await fetch('/api/ai-voice-chat', {
    method: 'POST',
    body: formData
  });
  
  const result = await response.json();
  if (result.success) {
    console.log('用户:', result.userText);
    console.log('AI:', result.aiResponse);
    
    // 播放AI回复的语音
    const audio = new Audio(`data:audio/mp3;base64,${result.audio}`);
    audio.play();
    
    return result;
  } else {
    console.error('对话失败:', result.error);
    throw new Error(result.error);
  }
}
```

## 注意事项

1. **文本长度限制**: 单次TTS请求的文本长度不能超过2000字符
2. **音频格式**: STT支持wav、mp3、flac、m4a等常见格式
3. **采样率**: 建议使用16kHz采样率的音频文件以获得最佳识别效果
4. **API Key安全**: 请勿在前端代码中直接暴露API Key，应通过后端代理调用
5. **错误处理**: 请妥善处理API调用可能出现的异常情况
6. **网络超时**: 语音处理可能需要较长时间，建议设置合适的超时时间

## 故障排除

### 常见问题

1. **API Key无效**
   - 检查配置文件中的API Key是否正确
   - 确认API Key对应的服务是否已开通

2. **音频格式不支持**
   - 确认音频文件格式是否为支持的格式
   - 检查音频文件是否损坏

3. **文本长度超限**
   - 确认输入文本长度不超过2000字符
   - 对长文本进行分段处理

4. **网络连接问题**
   - 检查服务器网络连接
   - 确认阿里云服务是否正常

### 日志查看

查看应用日志以获取详细的错误信息：
```bash
tail -f logs/application.log
```

## 技术支持

如需技术支持，请参考：
- [阿里云百炼语音识别文档](https://help.aliyun.com/zh/model-studio/paraformer-real-time-speech-recognition-java-sdk)
- [阿里云百炼语音合成文档](https://help.aliyun.com/zh/model-studio/cosyvoice-java-sdk)