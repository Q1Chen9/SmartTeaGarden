<template>
  <div class="history-panel" v-show="visible">
    <div class="panel-header">
      <span>历史对话</span>
      <div class="panel-actions">
        <button @click="$emit('clear-history')" class="clear-btn">
          <i class="fas fa-trash"></i>
          清空
        </button>
        <button @click="$emit('close')" class="back-btn">
          <i class="fas fa-arrow-left"></i>
          返回
        </button>
      </div>
    </div>
    <div class="history-list">
      <div 
        v-for="(session, index) in chatHistory" 
        :key="index" 
        class="history-item"
        @click="$emit('load-session', session)"
      >
        <div class="history-title">{{ session.title }}</div>
        <div class="history-time">{{ formatDate(session.timestamp) }}</div>
        <div class="history-preview">{{ session.preview }}</div>
      </div>
      <div v-if="chatHistory.length === 0" class="empty-history">
        <i class="fas fa-comments"></i>
        <p>暂无历史记录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  chatHistory: {
    type: Array,
    default: () => []
  }
})

// Emits
defineEmits(['close', 'clear-history', 'load-session'])

// Methods
const formatDate = (timestamp) => {
  return new Date(timestamp).toLocaleString('zh-CN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style lang="scss" scoped>
.history-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.12) 0%, 
    rgba(255, 255, 255, 0.06) 100%);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 20px;
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 40px rgba(0, 164, 133, 0.1);
  overflow: hidden;
  
  .panel-header {
    background: linear-gradient(135deg, 
      rgba(255, 255, 255, 0.15) 0%, 
      rgba(255, 255, 255, 0.08) 100%);
    padding: 20px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.2);
    display: flex;
    justify-content: space-between;
    align-items: center;
    backdrop-filter: blur(10px);
    
    span {
      font-weight: 700;
      color: #006454;
      font-size: 18px;
      background: linear-gradient(135deg, #006454 0%, #00a085 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      position: relative;
      padding-left: 16px;
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 4px;
        height: 20px;
        background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
        border-radius: 2px;
      }
    }
    
    .panel-actions {
      display: flex;
      gap: 12px;
      
      .clear-btn, .back-btn {
        background: linear-gradient(135deg, 
          rgba(255, 255, 255, 0.2) 0%, 
          rgba(255, 255, 255, 0.1) 100%);
        border: 1px solid rgba(255, 255, 255, 0.3);
        color: #006454;
        cursor: pointer;
        padding: 10px 14px;
        border-radius: 12px;
        font-size: 13px;
        font-weight: 600;
        transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
        display: flex;
        align-items: center;
        gap: 6px;
        backdrop-filter: blur(10px);
        position: relative;
        overflow: hidden;
        
        &::before {
          content: '';
          position: absolute;
          top: 0;
          left: -100%;
          width: 100%;
          height: 100%;
          background: linear-gradient(90deg, 
            transparent 0%, 
            rgba(255, 255, 255, 0.2) 50%, 
            transparent 100%);
          transition: left 0.5s ease;
        }
        
        &:hover {
          background: linear-gradient(135deg, 
            rgba(0, 100, 84, 0.2) 0%, 
            rgba(0, 100, 84, 0.1) 100%);
          transform: translateY(-2px) scale(1.05);
          box-shadow: 0 8px 25px rgba(0, 100, 84, 0.2);
          
          &::before {
            left: 100%;
          }
        }
      }
      
      .clear-btn {
        color: #e74c3c;
        
        &:hover {
          background: linear-gradient(135deg, 
            rgba(231, 76, 60, 0.2) 0%, 
            rgba(231, 76, 60, 0.1) 100%);
          box-shadow: 0 8px 25px rgba(231, 76, 60, 0.2);
        }
      }
    }
  }
  
  .history-list {
    flex: 1;
    overflow-y: auto;
    padding: 20px;
    
    &::-webkit-scrollbar {
      width: 6px;
    }
    
    &::-webkit-scrollbar-track {
      background: rgba(0, 164, 133, 0.1);
      border-radius: 3px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
      border-radius: 3px;
      
      &:hover {
        background: linear-gradient(135deg, #008a73 0%, #45a049 100%);
      }
    }
    
    .history-item {
      background: linear-gradient(135deg, 
        rgba(255, 255, 255, 0.15) 0%, 
        rgba(255, 255, 255, 0.08) 100%);
      border: 1px solid rgba(255, 255, 255, 0.3);
      border-radius: 16px;
      padding: 20px;
      margin-bottom: 16px;
      cursor: pointer;
      transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
      backdrop-filter: blur(10px);
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(135deg, 
          rgba(0, 164, 133, 0.1) 0%, 
          transparent 50%,
          rgba(76, 175, 80, 0.05) 100%);
        opacity: 0;
        transition: opacity 0.3s ease;
      }
      
      &::after {
        content: '';
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(90deg, 
          transparent 0%, 
          rgba(255, 255, 255, 0.2) 50%, 
          transparent 100%);
        transition: left 0.6s ease;
      }
      
      &:hover {
        background: linear-gradient(135deg, 
          rgba(255, 255, 255, 0.2) 0%, 
          rgba(255, 255, 255, 0.12) 100%);
        border-color: rgba(0, 164, 133, 0.4);
        transform: translateY(-4px) scale(1.02);
        box-shadow: 0 15px 35px rgba(0, 100, 84, 0.2);
        
        &::before {
          opacity: 1;
        }
        
        &::after {
          left: 100%;
        }
      }
      
      .history-title {
        font-weight: 700;
        color: #006454;
        margin-bottom: 8px;
        font-size: 15px;
        line-height: 1.3;
        position: relative;
        z-index: 1;
      }
      
      .history-time {
        font-size: 12px;
        color: #666;
        margin-bottom: 12px;
        font-weight: 500;
        position: relative;
        z-index: 1;
      }
      
      .history-preview {
        font-size: 13px;
        color: #888;
        line-height: 1.5;
        display: -webkit-box;
        line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        position: relative;
        z-index: 1;
      }
    }
    
    .empty-history {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 60px 20px;
      color: #999;
      text-align: center;
      background: linear-gradient(135deg, 
        rgba(255, 255, 255, 0.1) 0%, 
        rgba(255, 255, 255, 0.05) 100%);
      border: 1px solid rgba(255, 255, 255, 0.15);
      border-radius: 16px;
      backdrop-filter: blur(10px);
      
      i {
        font-size: 56px;
        margin-bottom: 20px;
        opacity: 0.6;
        background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }
      
      p {
        font-size: 15px;
        margin: 0;
        font-weight: 500;
      }
    }
  }
}
</style>