<template>
  <div class="chat-input">
    <div class="input-container">
      <button 
        @click="toggleVoiceInput" 
        :class="['voice-btn', { active: isListening, processing: isProcessingVoice }]"
        :title="isProcessingVoice ? '正在处理...' : (isListening ? '点击停止录音' : '点击开始语音输入')"
        :disabled="isThinking || isProcessingVoice"
      >
        <i v-if="isProcessingVoice" class="fas fa-spinner fa-spin"></i>
        <i v-else :class="isListening ? 'fas fa-stop' : 'fas fa-microphone'"></i>
      </button>
      <input 
        v-model="inputValue" 
        @keyup.enter="handleSendMessage" 
        @input="handleUserInput"
        placeholder="请输入您的问题..."
        :disabled="isThinking"
        class="message-input"
        ref="messageInput"
      />

      <button 
        @click="showEmojiPicker = !showEmojiPicker" 
        class="emoji-btn" 
        :disabled="isThinking" 
        v-show="!isToolsCollapsed"
      >
        <i class="fas fa-smile"></i>
      </button>
      <button 
        @click="handleSendMessage" 
        :disabled="isThinking || !inputValue.trim()" 
        class="send-btn"
      >
        <i class="fas fa-paper-plane"></i>
      </button>
    </div>

    <!-- MCP 开关：滑动式（移至第二行，始终可见） -->
    <div class="mcp-toggle-bar">
      <div class="toggle-group">
        <span class="toggle-label">联网搜索</span>
        <label class="switch">
          <input type="checkbox" :checked="localMcpSearch" @change="onToggleSearch($event)" />
          <span class="slider"></span>
        </label>
      </div>
      <div class="toggle-group" :class="{ disabled: !localMcpSearch }">
        <span class="toggle-label">网页获取</span>
        <label class="switch">
          <input type="checkbox" :checked="localMcpFetch" @change="onToggleFetch($event)" :disabled="!localMcpSearch" />
          <span class="slider"></span>
        </label>
      </div>
    </div>
    <!-- /MCP 开关 -->
    
    <!-- 表情选择器 -->
    <div class="emoji-picker" v-show="showEmojiPicker && !isToolsCollapsed">
      <div class="emoji-grid">
        <span 
          v-for="emoji in commonEmojis" 
          :key="emoji" 
          @click="addEmoji(emoji)" 
          class="emoji-item"
        >
          {{ emoji }}
        </span>
      </div>
    </div>
    
    <!-- 语音输入状态 -->
    <div class="voice-status" v-show="isListening">
      <div class="voice-animation">
        <div class="wave"></div>
        <div class="wave"></div>
        <div class="wave"></div>
      </div>
      <span>正在听取语音...</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import VoiceService from '../../utils/voiceService.js'

// Props
const props = defineProps({
  isThinking: { type: Boolean, default: false },
  isToolsCollapsed: { type: Boolean, default: false },
  isVoiceModeEnabled: { type: Boolean, default: false },
  // 新增：从父组件接收 MCP 开关值
  mcpSearchEnabled: { type: Boolean, default: false },
  mcpFetchEnabled: { type: Boolean, default: false }
})

// Emits
const emit = defineEmits(['send-message', 'user-typing', 'update:mcp-search-enabled', 'update:mcp-fetch-enabled'])

// Refs
const inputValue = ref('')
const showEmojiPicker = ref(false)
const isListening = ref(false)
const messageInput = ref(null)
const voiceService = ref(null)
const isProcessingVoice = ref(false)

// MCP 本地副本用于控制 switch 动画的即时反馈
const localMcpSearch = ref(props.mcpSearchEnabled)
const localMcpFetch = ref(props.mcpFetchEnabled)

watch(() => props.mcpSearchEnabled, v => { localMcpSearch.value = v })
watch(() => props.mcpFetchEnabled, v => { localMcpFetch.value = v })

// Data
const commonEmojis = ref(['😊', '😂', '🤔', '👍', '👎', '❤️', '🎉', '😢', '😮', '🙏'])

// Methods
const handleSendMessage = () => {
  if (!inputValue.value.trim() || props.isThinking) return
  const message = inputValue.value.trim()
  inputValue.value = ''
  showEmojiPicker.value = false
  emit('send-message', message)
}

const handleUserInput = () => {
  emit('user-typing')
}

const onToggleSearch = (e) => {
  const checked = e.target.checked
  localMcpSearch.value = checked
  emit('update:mcp-search-enabled', checked)
  if (!checked) {
    // 同时关闭网页获取
    localMcpFetch.value = false
    emit('update:mcp-fetch-enabled', false)
  }
}

const onToggleFetch = (e) => {
  const checked = e.target.checked
  localMcpFetch.value = checked
  emit('update:mcp-fetch-enabled', checked)
}

const initVoiceService = async () => {
  try {
    voiceService.value = new VoiceService()
    const support = VoiceService.checkSupport()
    
    if (!support.isSupported) {
      console.warn('浏览器不完全支持语音功能:', support)
    }
  } catch (error) {
    console.error('初始化语音服务失败:', error)
  }
}

// 录音计时器
let recordingTimer = null
let recordingStartTime = 0

const toggleVoiceInput = async () => {
  if (!voiceService.value) {
    alert('语音服务未初始化')
    return
  }
  
  if (isProcessingVoice.value) {
    return // 防止重复操作
  }
  
  try {
    if (isListening.value) {
      // 手动停止录音并处理
      await stopRecordingAndProcess()
    } else {
      // 开始录音
      if (props.isVoiceModeEnabled) {
        // 语音模式下启用静音检测
        await voiceService.value.startRecordingWithSilenceDetection(async () => {
          // 静音检测回调：自动停止录音
          await stopRecordingAndProcess()
        })
      } else {
        // 普通模式下手动控制
        await voiceService.value.startRecording()
      }
      
      isListening.value = true
      recordingStartTime = Date.now()
      
      // 启动计时器（可选：显示录音时长）
      recordingTimer = setInterval(() => {
        const duration = Math.floor((Date.now() - recordingStartTime) / 1000)
        console.log(`录音中... ${duration}秒`)
      }, 1000)
    }
  } catch (error) {
    console.error('语音操作失败:', error)
    alert(`语音操作失败: ${error.message}`)
    isListening.value = false
    
    // 清除计时器
    if (recordingTimer) {
      clearInterval(recordingTimer)
      recordingTimer = null
    }
  } finally {
    isProcessingVoice.value = false
  }
}

// 停止录音并处理的通用方法
const stopRecordingAndProcess = async () => {
  if (!isListening.value || isProcessingVoice.value) return
  
  isProcessingVoice.value = true
  
  // 清除计时器
  if (recordingTimer) {
    clearInterval(recordingTimer)
    recordingTimer = null
  }
  
  // 检查录音时长
  const recordingDuration = Date.now() - recordingStartTime
  if (recordingDuration < 1000) {
    alert('录音时间太短，请至少录音1秒钟')
    isListening.value = false
    isProcessingVoice.value = false
    return
  }
  
  try {
    const audioBlob = await voiceService.value.stopRecording()
    isListening.value = false
    
    // 调用STT API
    const text = await voiceService.value.speechToText(audioBlob)
    if (text && text.trim()) {
      inputValue.value = text.trim()
      // 语音模式下自动发送消息
      if (props.isVoiceModeEnabled) {
        handleSendMessage()
      }
    }
  } catch (error) {
    console.error('处理录音失败:', error)
    alert(`处理录音失败: ${error.message}`)
    isListening.value = false
  } finally {
    isProcessingVoice.value = false
  }
}

const addEmoji = (emoji) => {
  inputValue.value += emoji
  showEmojiPicker.value = false
  messageInput.value?.focus()
}

const focusInput = () => { messageInput.value?.focus() }

// 自动开始录音（用于语音模式下的自动聆听）
const startAutoListening = async () => {
  if (!props.isVoiceModeEnabled || isListening.value || isProcessingVoice.value) {
    return
  }
  
  try {
    if (!voiceService.value) {
      console.error('语音服务未初始化')
      return
    }
    
    // 直接启动带静音检测的录音
    await voiceService.value.startRecordingWithSilenceDetection(async () => {
      // 静音检测回调：自动停止录音并处理
      await stopRecordingAndProcess()
    })
    
    isListening.value = true
    recordingStartTime = Date.now()
    
    // 启动计时器
    recordingTimer = setInterval(() => {
      const duration = Math.floor((Date.now() - recordingStartTime) / 1000)
      console.log(`自动录音中... ${duration}秒`)
    }, 1000)
    
    console.log('自动录音已启动（启用静音检测）')
  } catch (error) {
    console.error('自动开始录音失败:', error)
    isListening.value = false
    if (recordingTimer) {
      clearInterval(recordingTimer)
      recordingTimer = null
    }
  }
}

// Lifecycle
onMounted(async () => {
  await initVoiceService()
})

onUnmounted(() => {
  if (voiceService.value) {
    voiceService.value.cleanup()
  }
})

// 设置输入框内容的方法
const setInputValue = (value) => {
  inputValue.value = value
  // 聚焦到输入框
  nextTick(() => {
    if (messageInput.value) {
      messageInput.value.focus()
    }
  })
}

// Expose methods
defineExpose({ focusInput, startAutoListening, setInputValue })
</script>

<style lang="scss" scoped>
.chat-input {
  padding: 20px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.15);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  backdrop-filter: blur(10px);
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, transparent 0%, rgba(0, 164, 133, 0.5) 50%, transparent 100%);
  }

  .input-container {
    display: flex;
    align-items: center;
    gap: 12px;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, rgba(255, 255, 255, 0.1) 100%);
    border-radius: 28px;
    padding: 10px;
    border: 1px solid rgba(255, 255, 255, 0.3);
    backdrop-filter: blur(15px);
    box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.2);

    .voice-btn, .emoji-btn, .send-btn {
      background: rgba(255, 255, 255, 0.15);
      border: 1px solid rgba(255, 255, 255, 0.2);
      color: #006454;
      cursor: pointer;
      padding: 10px;
      border-radius: 50%;
      transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
      display: flex;
      align-items: center;
      justify-content: center;
      width: 40px;
      height: 40px;
      backdrop-filter: blur(10px);

      &:hover:not(:disabled) { background: rgba(0, 100, 84, 0.2); transform: translateY(-2px) scale(1.1); box-shadow: 0 8px 25px rgba(0, 100, 84, 0.2); border-color: rgba(0, 164, 133, 0.4); }
      &:active { transform: translateY(0) scale(0.95); }
      &:disabled { opacity: 0.4; cursor: not-allowed; transform: none; }
      &.active { background: linear-gradient(135deg, rgba(231, 76, 60, 0.3) 0%, rgba(231, 76, 60, 0.2) 100%); color: #e74c3c; border-color: rgba(231, 76, 60, 0.4); animation: voicePulse 1.5s infinite ease-in-out; box-shadow: 0 8px 25px rgba(231, 76, 60, 0.3); }
      &.processing { background: linear-gradient(135deg, rgba(255, 165, 2, 0.3) 0%, rgba(255, 165, 2, 0.2) 100%); color: #ffa502; border-color: rgba(255, 165, 2, 0.4); cursor: not-allowed; }
    }

    .message-input { flex: 1; background: none; border: none; outline: none; color: #2c3e50; font-size: 15px; font-weight: 500; padding: 12px 16px; }
    .message-input::placeholder { color: rgba(0, 100, 84, 0.7); font-weight: 400; }
    .message-input:disabled { opacity: 0.5; }

    .send-btn { background: linear-gradient(135deg, #006454 0%, #00a085 50%, #00b894 100%); color: white; position: relative; overflow: hidden; }
    .send-btn::before { content: ''; position: absolute; top: 0; left: -100%; width: 100%; height: 100%; background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.3) 50%, transparent 100%); transition: left 0.5s ease; }
    .send-btn:hover:not(:disabled) { background: linear-gradient(135deg, #00a085 0%, #00b894 50%, #00d2a4 100%); transform: translateY(-2px) scale(1.05); box-shadow: 0 12px 35px rgba(0, 100, 84, 0.4); }
    .send-btn:hover:not(:disabled)::before { left: 100%; }
    .send-btn:disabled { background: rgba(0, 100, 84, 0.3); }
  }

  /* 第二行：MCP 滑动开关栏，避免与输入行冲突 */
  .mcp-toggle-bar {
    margin-top: 10px;
    display: flex;
    align-items: center;
    gap: 16px;
    flex-wrap: wrap;
    padding: 8px 12px;
    border-radius: 14px;
    background: linear-gradient(135deg, rgba(255,255,255,0.5) 0%, rgba(255,255,255,0.35) 100%);
    border: 1px solid rgba(0,0,0,0.06);
    box-shadow: 0 4px 16px rgba(0, 100, 84, 0.08), inset 0 1px 0 rgba(255,255,255,0.6);

    .toggle-group { display: flex; align-items: center; gap: 8px; }
    .toggle-group.disabled { opacity: 0.6; }
    .toggle-label { font-size: 12px; color: #006454; font-weight: 700; letter-spacing: 0.2px; }

    .switch { position: relative; display: inline-block; width: 46px; height: 26px; }
    .switch input { opacity: 0; width: 0; height: 0; }
    .slider { position: absolute; cursor: pointer; top: 0; left: 0; right: 0; bottom: 0; background-color: rgba(0,0,0,0.15); transition: .25s; border-radius: 999px; box-shadow: inset 0 2px 6px rgba(0,0,0,0.08); }
    .slider:before { position: absolute; content: ""; height: 20px; width: 20px; left: 3px; top: 3px; background-color: #fff; transition: .25s cubic-bezier(0.22, 0.61, 0.36, 1); border-radius: 50%; box-shadow: 0 2px 6px rgba(0,0,0,0.15); }
    .switch input:checked + .slider { background: linear-gradient(135deg, #00a085 0%, #00c896 100%); }
    .switch input:checked + .slider:before { transform: translateX(20px); }
  }

  .emoji-picker { position: absolute; bottom: 100%; right: 0; margin-bottom: 10px; background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.9) 100%); border: 1px solid rgba(255, 255, 255, 0.3); border-radius: 16px; padding: 20px; box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15), 0 8px 32px rgba(0, 164, 133, 0.1); backdrop-filter: blur(20px); z-index: 1000; animation: emojiPickerSlideIn 0.3s ease-out; }
  .emoji-grid { display: grid; grid-template-columns: repeat(5, 1fr); gap: 10px; }
  .emoji-item { background: rgba(255, 255, 255, 0.1); border: 1px solid rgba(255, 255, 255, 0.2); font-size: 22px; cursor: pointer; padding: 10px; border-radius: 10px; text-align: center; transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); backdrop-filter: blur(10px); }
  .emoji-item:hover { background: rgba(0, 100, 84, 0.15); transform: scale(1.2) translateY(-2px); box-shadow: 0 8px 25px rgba(0, 100, 84, 0.2); border-color: rgba(0, 164, 133, 0.3); }
  .emoji-item:active { transform: scale(1.1); }

  .voice-status { display: flex; align-items: center; gap: 12px; margin-top: 15px; padding: 15px 20px; background: linear-gradient(135deg, rgba(0, 100, 84, 0.15) 0%, rgba(0, 100, 84, 0.1) 100%); border-radius: 16px; color: #006454; border: 1px solid rgba(0, 164, 133, 0.2); backdrop-filter: blur(10px); box-shadow: 0 8px 25px rgba(0, 100, 84, 0.1); }
  .voice-animation { display: flex; gap: 4px; }
  .wave { width: 4px; height: 20px; background: linear-gradient(135deg, #006454 0%, #00a085 100%); border-radius: 2px; animation: wave 1.2s infinite ease-in-out; }
  .wave:nth-child(1) { animation-delay: 0s; }
  .wave:nth-child(2) { animation-delay: 0.15s; }
  .wave:nth-child(3) { animation-delay: 0.3s; }
  span { font-size: 15px; font-weight: 600; }
}

@keyframes wave { 0%, 100% { transform: scaleY(0.3) } 50% { transform: scaleY(1) } }
@keyframes emojiPickerSlideIn { from { opacity: 0; transform: translateY(10px) } to { opacity: 1; transform: translateY(0) } }
@keyframes voicePulse { 0% { box-shadow: 0 0 0 0 rgba(231, 76, 60, .4) } 70% { box-shadow: 0 0 0 12px rgba(231, 76, 60, 0) } 100% { box-shadow: 0 0 0 0 rgba(231, 76, 60, 0) } }
</style>