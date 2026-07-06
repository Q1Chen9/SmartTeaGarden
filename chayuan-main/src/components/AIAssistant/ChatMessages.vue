<template>
  <div class="chat-messages" ref="messagesContainer">
    
    <!-- 虚拟助手形象 -->
    <div class="virtual-assistant" v-show="messages.length === 0">
      <div class="assistant-avatar" :class="{ thinking: isThinking }">
        <div class="avatar-face">
          <div class="eyes">
            <div class="eye left-eye">
              <div class="pupil" :style="eyeStyle"></div>
            </div>
            <div class="eye right-eye">
              <div class="pupil" :style="eyeStyle"></div>
            </div>
          </div>
          <div class="mouth" :class="{ talking: isThinking }"></div>
        </div>
        <div class="avatar-glow"></div>
      </div>
      <div class="welcome-message">
        <h3>你好！我是茶园智能助手</h3>
        <p>我可以帮助您分析茶园数据、提供种植建议、预警病虫害等。有什么可以为您服务的吗？</p>
      </div>
    </div>
    
    <div 
      v-for="(message, index) in messages" 
      :key="index" 
      class="message"
      :class="{ 
        'user-message': message.type === 'user', 
        'ai-message': message.type === 'ai',
        'tool-message': message.type === 'tool'
      }"
    >
      <!-- AI消息的虚拟形象 -->
      <div class="message-avatar" v-if="message.type === 'ai'">
        <div class="mini-assistant-avatar" :class="{ thinking: isThinking && index === messages.length - 1 }">
          <div class="mini-avatar-face">
            <div class="mini-eyes">
              <div class="mini-eye"></div>
              <div class="mini-eye"></div>
            </div>
            <div class="mini-mouth"></div>
          </div>
        </div>
      </div>
      
      <!-- 工具消息的图标 -->
      <div class="message-avatar" v-if="message.type === 'tool'">
        <div class="tool-avatar" :class="message.toolType">
          <i class="fas fa-search" v-if="message.toolType === 'search' || message.toolType === 'search_with_content'"></i>
          <i class="fas fa-globe" v-else-if="message.toolType === 'webpage'"></i>
          <i class="fas fa-lightbulb" v-else-if="message.toolType === 'fetch_prompt'"></i>
          <i class="fas fa-tools" v-else></i>
        </div>
      </div>
      
      <div class="message-content">
        <!-- 工具消息特殊处理 -->
        <div v-if="message.type === 'tool'" class="tool-message-content">
          <div class="tool-header" @click="toggleToolMessage(index)">
            <span class="tool-title">
              <i class="fas fa-search" v-if="message.toolType === 'search' || message.toolType === 'search_with_content'"></i>
              <i class="fas fa-globe" v-else-if="message.toolType === 'webpage'"></i>
              <i class="fas fa-lightbulb" v-else-if="message.toolType === 'fetch_prompt'"></i>
              <i class="fas fa-tools" v-else></i>
              {{ getToolTitle(message.toolType) }}
            </span>
            <button class="toggle-btn" :class="{ expanded: isToolMessageExpanded(index) }">
              <i class="fas fa-chevron-down"></i>
            </button>
          </div>
          <div class="tool-result" v-show="isToolMessageExpanded(index)" v-html="formatMessage(message.content)"></div>

        </div>
        
        <!-- 普通消息 -->
        <div v-else class="message-text" v-html="formatMessage(message.content)"></div>
        
        <div class="message-time">{{ formatTime(message.timestamp) }}</div>
        <div class="message-actions" v-if="message.type === 'ai' || message.type === 'tool'">
          <button @click="playTTS(message.content, index)" class="action-icon" :title="isPlayingTTS(index) ? '停止播放' : '语音播放'" :disabled="isProcessingTTS(index)">
            <i v-if="isProcessingTTS(index)" class="fas fa-spinner fa-spin"></i>
            <i v-else-if="isPlayingTTS(index)" class="fas fa-stop"></i>
            <i v-else class="fas fa-volume-up"></i>
          </button>
          <button @click="copyMessage(message.content)" class="action-icon" title="复制">
            <i class="fas fa-copy"></i>
          </button>
          <button @click="exportMessage(message)" class="action-icon" title="导出">
            <i class="fas fa-download"></i>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 思考中的动画 -->
    <div v-if="isThinking" class="thinking-indicator">
      <div class="thinking-dots">
        <span></span>
        <span></span>
        <span></span>
      </div>
      <span class="thinking-text">AI正在思考中...</span>
    </div>
    
    <!-- 聊天工具栏 -->
    <div class="chat-toolbar" v-show="messages.length > 0">
      <button @click="$emit('clear-chat')" class="toolbar-btn clear-btn" title="清空对话">
        <i class="fas fa-trash"></i>
        <span>清空对话</span>
      </button>
      <button @click="$emit('export-messages')" class="toolbar-btn export-btn" title="导出对话">
        <i class="fas fa-download"></i>
        <span>导出对话</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, watch, onUnmounted } from 'vue'
import VoiceService from '../../utils/voiceService.js'

// Props
const props = defineProps({
  messages: {
    type: Array,
    default: () => []
  },
  isThinking: {
    type: Boolean,
    default: false
  },
  mousePosition: {
    type: Object,
    default: () => ({ x: 0, y: 0 })
  }
})

// Refs
const messagesContainer = ref(null)
const toolMessageExpanded = ref(new Map()) // 跟踪每个工具消息的展开状态
const autoCollapseTimers = ref(new Map()) // 跟踪自动收起定时器
const voiceService = ref(null)
const ttsPlayingStates = ref(new Map()) // 跟踪每个消息的TTS播放状态
const ttsProcessingStates = ref(new Map()) // 跟踪每个消息的TTS处理状态
const currentAudio = ref(null) // 当前播放的音频对象

// Computed
const eyeStyle = computed(() => {
  if (props.messages.length > 0) return {}
  
  const avatarCenter = { x: window.innerWidth / 2, y: window.innerHeight / 2 }
  const deltaX = props.mousePosition.x - avatarCenter.x
  const deltaY = props.mousePosition.y - avatarCenter.y
  const distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY)
  const maxDistance = 100
  
  const moveX = Math.max(-4, Math.min(4, (deltaX / maxDistance) * 4))
  const moveY = Math.max(-4, Math.min(4, (deltaY / maxDistance) * 4))
  
  return {
    transform: `translate(${moveX}px, ${moveY}px)`
  }
})

// Methods
const formatMessage = (content) => {
  // 保留原有的换行符处理，同时保持HTML格式
  let formattedContent = content.replace(/\n/g, '<br>')
    .replace(/✅/g, '<span class="status-icon success">✅</span>')
    .replace(/❌/g, '<span class="status-icon error">❌</span>')
    .replace(/⏸️/g, '<span class="status-icon pending">⏸️</span>')
  
  // 识别快捷聊天选项（以 - 开头的行）
  formattedContent = formattedContent.replace(/- ([^<]+?)(?=<br>|$)/g, (match, question) => {
    const trimmedQuestion = question.trim()
    return `<div class="quick-chat-option" onclick="handleQuickChat('${trimmedQuestion.replace(/'/g, "\\'")}')">
      <i class="fas fa-comment-dots"></i>
      <span>${trimmedQuestion}</span>
    </div>`
  })
  
  return formattedContent
}

const formatTime = (timestamp) => {
  return new Date(timestamp).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

const copyMessage = async (content) => {
  try {
    await navigator.clipboard.writeText(content)
  } catch (err) {
    // 降级方案
    const textArea = document.createElement('textarea')
    textArea.value = content
    document.body.appendChild(textArea)
    textArea.select()
    document.execCommand('copy')
    document.body.removeChild(textArea)
  }
}

const exportMessage = (message) => {
  const blob = new Blob([message.content], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `AI回复_${new Date().toLocaleString()}.txt`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}

// 获取工具标题
const getToolTitle = (toolType) => {
  const titles = {
    'search': '联网搜索',
    'search_with_content': '联网搜索',
    'webpage': '网页内容',
    'fetch_prompt': '获取提示',
    'unknown': '工具调用'
  }
  return titles[toolType] || '工具调用'
}

// 工具消息展开/收起相关方法
const isToolMessageExpanded = (index) => {
  return toolMessageExpanded.value.get(index) ?? true // 默认展开
}

const toggleToolMessage = (index) => {
  const currentState = isToolMessageExpanded(index)
  toolMessageExpanded.value.set(index, !currentState)
  
  // 如果展开了，清除自动收起定时器
  if (!currentState) {
    clearAutoCollapseTimer(index)
  }
}

const clearAutoCollapseTimer = (index) => {
  const timer = autoCollapseTimers.value.get(index)
  if (timer) {
    clearTimeout(timer)
    autoCollapseTimers.value.delete(index)
  }
}

const setAutoCollapseTimer = (index) => {
  // 清除已存在的定时器
  clearAutoCollapseTimer(index)
  
  // 设置新的自动收起定时器（2秒后自动收起）
  const timer = setTimeout(() => {
    toolMessageExpanded.value.set(index, false)
    autoCollapseTimers.value.delete(index)
  }, 2000)
  
  autoCollapseTimers.value.set(index, timer)
}

// TTS相关方法
const initVoiceService = async () => {
  try {
    voiceService.value = new VoiceService()
  } catch (error) {
    console.error('初始化语音服务失败:', error)
  }
}

const isPlayingTTS = (index) => {
  return ttsPlayingStates.value.get(index) || false
}

const isProcessingTTS = (index) => {
  return ttsProcessingStates.value.get(index) || false
}

const playTTS = async (content, index, onPlaybackComplete = null) => {
  if (!voiceService.value) {
    await initVoiceService()
  }
  
  if (!voiceService.value) {
    alert('语音服务未初始化')
    return
  }
  
  try {
    // 如果正在播放，则停止
    if (isPlayingTTS(index)) {
      stopTTS(index)
      return
    }
    
    // 停止其他正在播放的音频
    stopAllTTS()
    
    // 设置处理状态
    ttsProcessingStates.value.set(index, true)
    
    // 清理HTML标签和特殊字符，只保留纯文本
    const cleanText = content
      .replace(/<[^>]*>/g, '') // 移除HTML标签
      .replace(/&nbsp;/g, ' ') // 替换HTML空格
      .replace(/&lt;/g, '<')
      .replace(/&gt;/g, '>')
      .replace(/&amp;/g, '&')
      .trim()
    
    if (!cleanText) {
      alert('没有可播放的文本内容')
      return
    }
    
    // 调用TTS API
    const base64Audio = await voiceService.value.textToSpeech(cleanText)
    
    // 创建音频对象并播放
    const audio = new Audio(`data:audio/mp3;base64,${base64Audio}`)
    
    currentAudio.value = audio
    ttsPlayingStates.value.set(index, true)
    ttsProcessingStates.value.set(index, false)
    
    // 监听播放结束
    audio.onended = () => {
      ttsPlayingStates.value.set(index, false)
      if (currentAudio.value === audio) {
        currentAudio.value = null
      }
      // 执行播放完成回调
      if (onPlaybackComplete && typeof onPlaybackComplete === 'function') {
        onPlaybackComplete()
      }
    }
    
    // 监听播放错误
    audio.onerror = () => {
      ttsPlayingStates.value.set(index, false)
      ttsProcessingStates.value.set(index, false)
      if (currentAudio.value === audio) {
        currentAudio.value = null
      }
      alert('音频播放失败')
    }
    
    await audio.play()
    
  } catch (error) {
    console.error('TTS播放失败:', error)
    alert(`语音播放失败: ${error.message}`)
    ttsPlayingStates.value.set(index, false)
    ttsProcessingStates.value.set(index, false)
  }
}

const stopTTS = (index) => {
  if (currentAudio.value) {
    currentAudio.value.pause()
    currentAudio.value.currentTime = 0
    currentAudio.value = null
  }
  ttsPlayingStates.value.set(index, false)
}

const stopAllTTS = () => {
  if (currentAudio.value) {
    currentAudio.value.pause()
    currentAudio.value.currentTime = 0
    currentAudio.value = null
  }
  
  // 清除所有播放状态
  ttsPlayingStates.value.clear()
}

// 监听消息变化，为新的工具消息设置自动收起定时器
watch(() => props.messages, (newMessages, oldMessages) => {
  if (newMessages.length > (oldMessages?.length || 0)) {
    // 有新消息添加
    const newMessageIndex = newMessages.length - 1
    const newMessage = newMessages[newMessageIndex]
    
    if (newMessage.type === 'tool') {
      // 新的工具消息，设置为展开状态并启动自动收起定时器
      toolMessageExpanded.value.set(newMessageIndex, true)
      setAutoCollapseTimer(newMessageIndex)
    }
  }
}, { deep: true })

// Emits
const emit = defineEmits(['copy-message', 'export-messages', 'clear-chat', 'quick-chat'])

// 处理快捷聊天点击
const handleQuickChat = (question) => {
  emit('quick-chat', question)
}

// 将handleQuickChat方法暴露到全局，供HTML中的onclick使用
window.handleQuickChat = handleQuickChat

const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

// 组件卸载时清理
onUnmounted(() => {
  stopAllTTS()
  if (voiceService.value) {
    voiceService.value.cleanup()
  }
  
  // 清理所有定时器
  autoCollapseTimers.value.forEach(timer => clearTimeout(timer))
  autoCollapseTimers.value.clear()
})

// Expose methods
defineExpose({
  scrollToBottom,
  playTTS
})
</script>

<style lang="scss" scoped>
.chat-toolbar {
  display: flex;
  justify-content: center;
  gap: 8px;
  padding: 8px 0;
  margin-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.toolbar-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  font-size: 12px;
  font-weight: 400;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  min-width: 80px;
  justify-content: center;
}

.toolbar-btn:hover {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, rgba(255, 255, 255, 0.1) 100%);
  color: #fff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 164, 133, 0.15);
  border-color: rgba(255, 255, 255, 0.3);
}

.clear-btn:hover {
  background: linear-gradient(135deg, rgba(255, 107, 107, 0.3) 0%, rgba(255, 107, 107, 0.2) 100%);
  color: #ff6b6b;
  border-color: rgba(255, 107, 107, 0.4);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.2);
}

.export-btn:hover {
  background: linear-gradient(135deg, rgba(74, 144, 226, 0.3) 0%, rgba(74, 144, 226, 0.2) 100%);
  color: #4a90e2;
  border-color: rgba(74, 144, 226, 0.4);
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.2);
}

.chat-messages {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  height: 100%;
  min-height: 0;
  background: linear-gradient(180deg, 
    rgba(255, 255, 255, 0.02) 0%, 
    rgba(0, 164, 133, 0.01) 100%);
  
  /* 确保在父容器中正确处理滚动 */
  display: flex;
  flex-direction: column;
  
  &::-webkit-scrollbar {
    width: 8px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba(255, 255, 255, 0.05);
    border-radius: 4px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: linear-gradient(180deg, 
      rgba(0, 164, 133, 0.6) 0%, 
      rgba(0, 100, 84, 0.8) 100%);
    border-radius: 4px;
    border: 1px solid rgba(255, 255, 255, 0.1);
    
    &:hover {
      background: linear-gradient(180deg, 
        rgba(0, 164, 133, 0.8) 0%, 
        rgba(0, 100, 84, 1) 100%);
    }
  }
  
  .virtual-assistant {
    display: flex;
    flex-direction: column;
    align-items: center;
    text-align: center;
    padding: 30px;
    background: linear-gradient(135deg, 
      rgba(255, 255, 255, 0.15) 0%, 
      rgba(255, 255, 255, 0.05) 100%);
    border-radius: 20px;
    border: 1px solid rgba(255, 255, 255, 0.2);
    backdrop-filter: blur(10px);
    box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1);
    margin-bottom: 20px;
    
    .assistant-avatar {
      width: 100px;
      height: 100px;
      margin-bottom: 20px;
      position: relative;
      
      &.thinking {
        animation: pulse 2s infinite;
      }
      
      .avatar-face {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, 
          #006454 0%, 
          #00a085 50%,
          #00b894 100%);
        border-radius: 50%;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        position: relative;
        box-shadow: 
          0 8px 32px rgba(0, 100, 84, 0.3),
          inset 0 2px 0 rgba(255, 255, 255, 0.2);
        
        .eyes {
          display: flex;
          gap: 10px;
          margin-bottom: 8px;
          
          .eye {
            width: 14px;
            height: 14px;
            background: white;
            border-radius: 50%;
            position: relative;
            box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.1);
            
            .pupil {
              width: 7px;
              height: 7px;
              background: #333;
              border-radius: 50%;
              position: absolute;
              top: 50%;
              left: 50%;
              transform: translate(-50%, -50%);
              transition: transform 0.2s ease;
            }
          }
        }
        
        .mouth {
          width: 18px;
          height: 9px;
          border: 2px solid white;
          border-top: none;
          border-radius: 0 0 18px 18px;
          
          &.talking {
            animation: talk 0.5s infinite alternate;
          }
        }
      }
      
      .avatar-glow {
        position: absolute;
        top: -8px;
        left: -8px;
        right: -8px;
        bottom: -8px;
        border-radius: 50%;
        background: linear-gradient(135deg, #006454 0%, #00a085 100%);
        opacity: 0.3;
        z-index: -1;
        animation: glow 3s ease-in-out infinite;
      }
    }
    
    .welcome-message {
      h3 {
        background: linear-gradient(135deg, #006454 0%, #00a085 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
        margin-bottom: 15px;
        font-size: 20px;
        font-weight: 700;
      }
      
      p {
        color: rgba(0, 100, 84, 0.8);
        line-height: 1.6;
        font-size: 15px;
        font-weight: 500;
      }
    }
  }
  
  .message {
    margin-bottom: 20px;
    display: flex;
    align-items: flex-start;
    gap: 12px;
    animation: messageSlideIn 0.3s ease-out;
    
    &.user-message {
      flex-direction: row-reverse;
      
      .message-content {
        background: linear-gradient(135deg, 
          #006454 0%, 
          #00a085 50%,
          #00b894 100%);
        color: white;
        border-radius: 20px 20px 6px 20px;
        box-shadow: 
          0 4px 20px rgba(0, 100, 84, 0.3),
          inset 0 1px 0 rgba(255, 255, 255, 0.2);
      }
    }
    
    &.ai-message {
      .message-content {
        background: linear-gradient(135deg, 
          rgba(255, 255, 255, 0.95) 0%, 
          rgba(255, 255, 255, 0.85) 100%);
        color: #2c3e50;
        border-radius: 20px 20px 20px 6px;
        border: 1px solid rgba(0, 164, 133, 0.2);
        box-shadow: 
          0 4px 20px rgba(0, 164, 133, 0.1),
          inset 0 1px 0 rgba(255, 255, 255, 0.8);
        backdrop-filter: blur(10px);
      }
    }
    
    &.tool-message {
      .message-content {
        background: linear-gradient(135deg, 
          rgba(0, 164, 133, 0.1) 0%, 
          rgba(0, 164, 133, 0.05) 100%);
        color: #2c3e50;
        border-radius: 20px 20px 20px 6px;
        border: 1px solid rgba(0, 164, 133, 0.3);
        box-shadow: 0 4px 20px rgba(0, 164, 133, 0.15);
        backdrop-filter: blur(10px);
      }
    }
    
    .message-avatar {
      width: 36px;
      height: 36px;
      flex-shrink: 0;
      
      .mini-assistant-avatar {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, #006454 0%, #00a085 100%);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 4px 15px rgba(0, 100, 84, 0.3);
        
        &.thinking {
          animation: pulse 1s infinite;
        }
        
        .mini-avatar-face {
          .mini-eyes {
            display: flex;
            gap: 3px;
            margin-bottom: 3px;
            
            .mini-eye {
              width: 4px;
              height: 4px;
              background: white;
              border-radius: 50%;
            }
          }
          
          .mini-mouth {
            width: 8px;
            height: 4px;
            border: 1px solid white;
            border-top: none;
            border-radius: 0 0 8px 8px;
          }
        }
      }
      
      .tool-avatar {
        width: 100%;
        height: 100%;
        background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        box-shadow: 0 4px 15px rgba(74, 144, 226, 0.3);
        color: white;
        font-size: 16px;
        
        &.search {
          background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%);
          box-shadow: 0 4px 15px rgba(255, 107, 107, 0.3);
        }
        
        &.webpage {
          background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
          box-shadow: 0 4px 15px rgba(78, 205, 196, 0.3);
        }
      }
    }
    
    .message-content {
      max-width: 75%;
      padding: 14px 18px;
      position: relative;
      
      .message-text {
        line-height: 1.5;
        word-wrap: break-word;
        font-size: 15px;
      }
      
      .tool-message-content {
        .tool-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 8px;
          margin-bottom: 12px;
          padding: 8px 12px;
          background: rgba(0, 100, 84, 0.1);
          border-radius: 8px;
          border-left: 3px solid #006454;
          cursor: pointer;
          transition: all 0.2s ease;
          
          &:hover {
            background: rgba(0, 100, 84, 0.15);
          }
          
          .tool-title {
            display: flex;
            align-items: center;
            gap: 6px;
            font-weight: 600;
            font-size: 14px;
            color: #00a085;
            flex: 1;
            
            i {
              font-size: 16px;
            }
          }
          
          .toggle-btn {
            background: none;
            border: none;
            color: #006454;
            cursor: pointer;
            padding: 4px;
            border-radius: 4px;
            transition: all 0.2s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            
            &:hover {
              background: rgba(0, 100, 84, 0.1);
            }
            
            i {
              font-size: 12px;
              transition: transform 0.2s ease;
            }
            
            &.expanded i {
              transform: rotate(180deg);
            }
          }
        }
        
        .tool-result {
          background: rgba(255, 255, 255, 0.05);
          padding: 12px;
          border-radius: 8px;
          font-family: 'Courier New', monospace;
          font-size: 13px;
          line-height: 1.5;
          color: rgba(255, 255, 255, 0.9);
          white-space: pre-wrap;
          word-break: break-word;
          border: 1px solid rgba(255, 255, 255, 0.1);
          transition: all 0.3s ease;
          overflow: hidden;
          margin-bottom: 12px;
          
          .status-icon {
            &.success {
              color: #00ff88;
            }
            &.error {
              color: #ff6b6b;
            }
            &.pending {
              color: #ffd93d;
            }
          }
        }
        
        .tool-actions {
          display: flex;
          flex-direction: column;
          gap: 8px;
          margin-top: 12px;
          
          .fetch-btn {
            background: linear-gradient(135deg, #00a085 0%, #006454 100%);
            border: none;
            color: white;
            padding: 8px 12px;
            border-radius: 8px;
            cursor: pointer;
            font-size: 12px;
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            gap: 6px;
            
            &:hover {
              transform: translateY(-1px);
              box-shadow: 0 4px 15px rgba(0, 164, 133, 0.3);
            }
            
            i {
              font-size: 10px;
            }
          }
        }
      }
      
      .message-time {
        font-size: 12px;
        opacity: 0.7;
        margin-top: 8px;
        font-weight: 500;
      }
      
      .message-actions {
        display: flex;
        gap: 8px;
        margin-top: 10px;
        opacity: 0;
        transition: all 0.3s ease;
        transform: translateY(5px);
        
        .action-icon {
          background: rgba(255, 255, 255, 0.15);
          border: none;
          color: inherit;
          opacity: 0.8;
          cursor: pointer;
          padding: 6px 8px;
          border-radius: 6px;
          transition: all 0.3s ease;
          backdrop-filter: blur(10px);
          border: 1px solid rgba(255, 255, 255, 0.2);
          
          &:hover {
            opacity: 1;
            background: rgba(0, 100, 84, 0.25);
            transform: translateY(-1px);
            box-shadow: 0 4px 15px rgba(0, 100, 84, 0.2);
          }
        }
      }
      
      &:hover .message-actions {
        opacity: 1;
        transform: translateY(0);
      }
    }
  }
  
  .thinking-indicator {
    display: flex;
    align-items: center;
    gap: 15px;
    padding: 18px 20px;
    background: linear-gradient(135deg, 
      rgba(0, 164, 133, 0.15) 0%, 
      rgba(0, 164, 133, 0.05) 100%);
    border-radius: 16px;
    border: 1px solid rgba(0, 164, 133, 0.3);
    backdrop-filter: blur(10px);
    box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1);
    animation: thinkingPulse 2s ease-in-out infinite;
    
    .thinking-dots {
      display: flex;
      gap: 6px;
      
      span {
        width: 10px;
        height: 10px;
        background: linear-gradient(135deg, #00a085 0%, #006454 100%);
        border-radius: 50%;
        animation: thinking 1.6s infinite;
        box-shadow: 0 2px 8px rgba(0, 164, 133, 0.3);
        
        &:nth-child(1) { animation-delay: 0s; }
        &:nth-child(2) { animation-delay: 0.2s; }
        &:nth-child(3) { animation-delay: 0.4s; }
      }
    }
    
    .thinking-text {
      color: #006454;
      font-size: 15px;
      font-weight: 500;
    }
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes talk {
  0% { transform: scaleY(1); }
  100% { transform: scaleY(0.5); }
}

@keyframes glow {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.6; }
}

@keyframes thinking {
  0%, 80%, 100% { 
    transform: scale(0.8); 
    opacity: 0.3; 
  }
  40% { 
    transform: scale(1.2); 
    opacity: 1; 
  }
}

@keyframes thinkingPulse {
  0%, 100% {
    box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1);
  }
  50% {
    box-shadow: 0 12px 40px rgba(0, 164, 133, 0.2);
  }
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

// 状态图标样式
.status-icon {
  display: inline-block;
  font-size: 14px;
  font-weight: bold;
  margin-right: 4px;
  padding: 2px 4px;
  border-radius: 4px;
  
  &.success {
    color: #4CAF50;
    background: rgba(76, 175, 80, 0.1);
    border: 1px solid rgba(76, 175, 80, 0.3);
  }
  
  &.error {
    color: #f44336;
    background: rgba(244, 67, 54, 0.1);
    border: 1px solid rgba(244, 67, 54, 0.3);
  }
  
  &.pending {
    color: #ff9800;
    background: rgba(255, 152, 0, 0.1);
    border: 1px solid rgba(255, 152, 0, 0.3);
  }
}

// 快捷聊天选项样式
.quick-chat-option {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin: 8px 4px;
  padding: 10px 16px;
  background: linear-gradient(135deg, 
    rgba(0, 164, 133, 0.1) 0%, 
    rgba(0, 164, 133, 0.05) 100%);
  border: 1px solid rgba(0, 164, 133, 0.3);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  font-size: 14px;
  color: #006454;
  font-weight: 500;
  
  i {
    color: #00a085;
    font-size: 12px;
  }
  
  &:hover {
    background: linear-gradient(135deg, 
      rgba(0, 164, 133, 0.2) 0%, 
      rgba(0, 164, 133, 0.1) 100%);
    border-color: rgba(0, 164, 133, 0.5);
    transform: translateY(-2px);
    box-shadow: 0 4px 15px rgba(0, 164, 133, 0.2);
    
    i {
      color: #006454;
    }
  }
  
  &:active {
    transform: translateY(0);
    box-shadow: 0 2px 8px rgba(0, 164, 133, 0.15);
  }
}
</style>