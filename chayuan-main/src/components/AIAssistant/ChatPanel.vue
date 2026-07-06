<template>
  <div class="chat-panel" :style="{ opacity: chatOpacity }">
    <!-- 聊天消息区域 -->
    <ChatMessages 
      :messages="messages"
      :is-thinking="isThinking"
      :thinking-text="thinkingText"
      @copy-message="$emit('copy-message', $event)"
      @export-messages="$emit('export-messages')"
      @clear-chat="$emit('clear-chat')"
    />
    
    <!-- 聊天输入区域 -->
    <ChatInput 
      :is-thinking="isThinking"
      :is-tools-collapsed="isToolsCollapsed"
      :is-voice-active="isVoiceActive"
      :show-emoji-picker="showEmojiPicker"
      @send-message="$emit('send-message', $event)"
      @toggle-voice="$emit('toggle-voice')"
      @toggle-emoji="$emit('toggle-emoji')"
      @add-emoji="$emit('add-emoji', $event)"
      @stop-thinking="$emit('stop-thinking')"
    />
  </div>
</template>

<script setup>
import ChatMessages from './ChatMessages.vue'
import ChatInput from './ChatInput.vue'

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
  thinkingText: {
    type: String,
    default: 'AI正在思考中...'
  },
  isVoiceActive: {
    type: Boolean,
    default: false
  },
  showEmojiPicker: {
    type: Boolean,
    default: false
  },
  isToolsCollapsed: {
    type: Boolean,
    default: false
  },
  chatOpacity: {
    type: Number,
    default: 1
  }
})

// Emits
defineEmits([
  'send-message',
  'copy-message',
  'export-messages',
  'toggle-voice',
  'toggle-emoji',
  'add-emoji',
  'stop-thinking'
])
</script>

<style lang="scss" scoped>
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  transition: opacity 0.3s ease;
}
</style>