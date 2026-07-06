<template>
  <div>
    <!-- 简化工具栏（工具收起时显示） -->
    <div class="mini-toolbar" v-show="isToolsCollapsed">
      <button 
        @click="$emit('today-summary')" 
        class="mini-btn" 
        :disabled="isThinking" 
        title="今日总结"
      >
        <i class="fas fa-chart-bar"></i>
      </button>
      <button 
        @click="$emit('pest-alert')" 
        class="mini-btn" 
        :disabled="isThinking" 
        title="病虫害预警"
      >
        <i class="fas fa-exclamation-triangle"></i>
      </button>
      <button 
        @click="$emit('production-advice')" 
        class="mini-btn" 
        :disabled="isThinking" 
        title="生产建议"
      >
        <i class="fas fa-lightbulb"></i>
      </button>
      <button 
        @click="$emit('show-history')" 
        class="mini-btn" 
        title="历史记录"
      >
        <i class="fas fa-history"></i>
      </button>
      <button 
        @click="$emit('show-templates')" 
        class="mini-btn" 
        title="快捷回复"
      >
        <i class="fas fa-comments"></i>
      </button>

    </div>
    
    <!-- 快捷操作面板 -->
    <div class="quick-actions" v-show="!isToolsCollapsed">
      <div class="action-grid">
        <button 
          @click="$emit('today-summary')" 
          class="action-btn" 
          :disabled="isThinking"
        >
          <i class="fas fa-chart-bar"></i>
          <span>今日总结</span>
        </button>
        <button 
          @click="$emit('pest-alert')" 
          class="action-btn" 
          :disabled="isThinking"
        >
          <i class="fas fa-exclamation-triangle"></i>
          <span>病虫害预警</span>
        </button>
        <button 
          @click="$emit('production-advice')" 
          class="action-btn" 
          :disabled="isThinking"
        >
          <i class="fas fa-lightbulb"></i>
          <span>生产建议</span>
        </button>
        <button 
          @click="$emit('weather-info')" 
          class="action-btn" 
          :disabled="isThinking"
        >
          <i class="fas fa-cloud-sun"></i>
          <span>天气信息</span>
        </button>
        <button 
          @click="$emit('show-history')" 
          class="action-btn"
        >
          <i class="fas fa-history"></i>
          <span>历史记录</span>
        </button>
        <button 
          @click="$emit('show-templates')" 
          class="action-btn"
        >
          <i class="fas fa-comments"></i>
          <span>快速回复</span>
        </button>

      </div>
    </div>
  </div>
</template>

<script setup>
// Props
const props = defineProps({
  isToolsCollapsed: {
    type: Boolean,
    default: false
  },
  isThinking: {
    type: Boolean,
    default: false
  }
})

// Emits
defineEmits([
  'today-summary',
  'pest-alert',
  'production-advice',
  'weather-info',
  'show-history',
  'show-templates',

])
</script>

<style lang="scss" scoped>
.mini-toolbar {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding: 15px 20px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.08) 0%, rgba(255, 255, 255, 0.03) 100%);
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  
  .mini-btn {
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, rgba(255, 255, 255, 0.1) 100%);
    border: 1px solid rgba(255, 255, 255, 0.3);
    color: #006454;
    cursor: pointer;
    padding: 10px;
    border-radius: 12px;
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
    display: flex;
    align-items: center;
    justify-content: center;
    width: 40px;
    height: 40px;
    backdrop-filter: blur(10px);
    box-shadow: 0 4px 15px rgba(0, 164, 133, 0.1);
    position: relative;
    overflow: hidden;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: -100%;
      width: 100%;
      height: 100%;
      background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.2) 50%, transparent 100%);
      transition: left 0.5s ease;
    }
    
    &:hover:not(:disabled) {
      background: linear-gradient(135deg, rgba(0, 100, 84, 0.25) 0%, rgba(0, 100, 84, 0.15) 100%);
      transform: translateY(-3px) scale(1.05);
      box-shadow: 0 8px 25px rgba(0, 100, 84, 0.25);
      border-color: rgba(0, 164, 133, 0.4);
      
      &::before {
        left: 100%;
      }
    }
    
    &:active {
      transform: translateY(-1px) scale(0.98);
    }
    
    &:disabled {
      opacity: 0.4;
      cursor: not-allowed;
      transform: none;
    }
    
    i {
      font-size: 16px;
      transition: transform 0.3s ease;
    }
    
    &:hover:not(:disabled) i {
      transform: scale(1.1);
    }
  }
}

.quick-actions {
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.05) 0%, rgba(255, 255, 255, 0.02) 100%);
  
  .action-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    
    .action-btn {
      background: linear-gradient(135deg, rgba(255, 255, 255, 0.15) 0%, rgba(255, 255, 255, 0.05) 100%);
      border: 1px solid rgba(255, 255, 255, 0.3);
      color: #006454;
      cursor: pointer;
      padding: 20px 16px;
      border-radius: 16px;
      transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      min-height: 85px;
      backdrop-filter: blur(10px);
      box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1);
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(135deg, rgba(0, 164, 133, 0.1) 0%, transparent 50%, rgba(76, 175, 80, 0.05) 100%);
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
        background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.2) 50%, transparent 100%);
        transition: left 0.6s ease;
      }
      
      &:hover:not(:disabled) {
        background: linear-gradient(135deg, rgba(0, 100, 84, 0.2) 0%, rgba(0, 100, 84, 0.1) 100%);
        transform: translateY(-4px) scale(1.02);
        box-shadow: 0 15px 40px rgba(0, 100, 84, 0.25);
        border-color: rgba(0, 164, 133, 0.4);
        
        &::before {
          opacity: 1;
        }
        
        &::after {
          left: 100%;
        }
        
        i {
          transform: scale(1.15) translateY(-2px);
          color: #00a085;
        }
      }
      
      &:active {
        transform: translateY(-2px) scale(0.98);
      }
      
      &:disabled {
        opacity: 0.4;
        cursor: not-allowed;
        transform: none;
        
        &:hover {
          transform: none;
          box-shadow: 0 8px 32px rgba(0, 164, 133, 0.1);
          
          &::before {
            opacity: 0;
          }
          
          i {
            transform: none;
            color: #006454;
          }
        }
      }
      
      i {
        font-size: 22px;
        margin-bottom: 4px;
        transition: all 0.3s ease;
        position: relative;
        z-index: 1;
      }
      
      span {
        font-size: 12px;
        font-weight: 600;
        text-align: center;
        line-height: 1.3;
        position: relative;
        z-index: 1;
      }
    }
  }
}
</style>