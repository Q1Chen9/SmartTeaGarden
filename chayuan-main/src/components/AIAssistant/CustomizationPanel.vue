<template>
  <div v-if="visible">
    <!-- 遮罩层 -->
    <div class="panel-overlay" @click="$emit('close')"></div>
    
    <!-- 自定义面板 -->
    <div class="customization-panel">
      <div class="panel-header">
        <span>自定义外观</span>
        <button @click="$emit('close')" class="close-panel-btn">
          <i class="fas fa-times"></i>
        </button>
      </div>
    <div class="custom-content">
      <div class="character-options">
        <h4>虚拟形象</h4>
        <div class="character-upload">
          <button @click="$emit('trigger-file-upload')" class="upload-btn">
            <i class="fas fa-upload"></i>
            上传自定义形象
          </button>
          <p class="upload-tip">支持 PNG、JPG、GIF 格式</p>
        </div>
        <div class="character-grid">
          <div 
            v-for="character in characterOptions" 
            :key="character.id"
            class="character-option"
            :class="{ active: currentCharacter.id === character.id }"
            @click="$emit('select-character', character)"
          >
            <img 
              v-if="character.type === 'image'"
              :src="character.src" 
              :alt="character.name"
              class="character-preview"
            />
            <div v-else class="character-icon">
              <i :class="character.icon" :style="{ color: character.color }"></i>
            </div>
            <span class="character-name">{{ character.name }}</span>
          </div>
        </div>
      </div>
      
      <div class="size-options">
        <h4>形象大小</h4>
        <div class="size-controls">
          <label>大小调节</label>
          <div class="size-slider-container">
            <input 
              type="range" 
              min="0.5" 
              max="2" 
              step="0.1" 
              :value="characterSize"
              @input="$emit('update-character-size', $event.target.value)"
              class="size-slider"
            />
            <span class="size-value">{{ Math.round(characterSize * 100) }}%</span>
          </div>
        </div>
      </div>
      
      <div class="animation-options">
        <h4>动画设置</h4>
        <div class="animation-controls">
          <label class="animation-toggle">
            <input 
              type="checkbox" 
              :checked="enableAnimation"
              @change="$emit('update-animation-setting', $event.target.checked)"
            />
            <span>启用思考动画</span>
          </label>
          <div class="animation-speed">
            <label>动画速度</label>
            <select 
              :value="animationSpeed" 
              @change="$emit('update-animation-speed', $event.target.value)"
            >
              <option value="slow">慢速</option>
              <option value="normal">正常</option>
              <option value="fast">快速</option>
            </select>
          </div>
        </div>
      </div>
      
      <div class="opacity-options">
        <h4>透明度设置</h4>
        <div class="opacity-controls">
          <label>聊天背景透明度</label>
          <div class="opacity-slider-container">
            <input 
              type="range" 
              min="0.1" 
              max="1" 
              step="0.1" 
              :value="chatOpacity"
              @input="$emit('update-chat-opacity', $event.target.value)"
              class="opacity-slider"
            />
            <span class="opacity-value">{{ Math.round(chatOpacity * 100) }}%</span>
          </div>
        </div>
      </div>
      
      <div class="interface-size-options">
        <h4>界面大小设置</h4>
        <div class="interface-size-controls">
          <div class="size-control-group">
            <label>界面宽度</label>
            <div class="size-slider-container">
              <input 
                type="range" 
                min="380" 
                max="800" 
                step="20" 
                :value="interfaceWidth"
                @input="$emit('update-interface-width', $event.target.value)"
                class="size-slider"
              />
              <span class="size-value">{{ interfaceWidth }}px</span>
            </div>
          </div>
          
          <div class="size-control-group">
            <label>界面高度</label>
            <div class="size-slider-container">
              <input 
                type="range" 
                min="500" 
                max="800" 
                step="20" 
                :value="interfaceHeight"
                @input="$emit('update-interface-height', $event.target.value)"
                class="size-slider"
              />
              <span class="size-value">{{ interfaceHeight }}px</span>
            </div>
          </div>
          
          <div class="reset-size-group">
            <button @click="$emit('reset-interface-size')" class="reset-size-btn">
              <i class="fas fa-undo"></i>
              重置为默认大小
            </button>
          </div>
        </div>
      </div>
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
  characterOptions: {
    type: Array,
    required: true
  },
  currentCharacter: {
    type: Object,
    required: true
  },
  characterSize: {
    type: Number,
    default: 1
  },
  enableAnimation: {
    type: Boolean,
    default: true
  },
  animationSpeed: {
    type: String,
    default: 'normal'
  },
  chatOpacity: {
    type: Number,
    default: 0.9
  },
  interfaceWidth: {
    type: Number,
    default: 420
  },
  interfaceHeight: {
    type: Number,
    default: 600
  }
})

// Emits
defineEmits([
  'close',
  'trigger-file-upload',
  'select-character',
  'update-character-size',
  'update-animation-setting',
  'update-animation-speed',
  'update-chat-opacity',
  'update-interface-width',
  'update-interface-height',
  'reset-interface-size'
])
</script>

<style lang="scss" scoped>
.panel-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(5px);
  z-index: 10000;
  animation: fadeIn 0.3s ease;
  
  @keyframes fadeIn {
    from {
      opacity: 0;
    }
    to {
      opacity: 1;
    }
  }
}

.customization-panel {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 360px;
  max-width: 90vw;
  max-height: 80vh;
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.98) 0%, 
    rgba(255, 255, 255, 0.95) 100%);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(0, 164, 133, 0.2);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 100, 84, 0.15), 
              0 8px 30px rgba(0, 164, 133, 0.1);
  z-index: 10001;
  overflow: hidden;
  animation: slideIn 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  
  @keyframes slideIn {
    from {
      opacity: 0;
      transform: translate(-50%, -50%) scale(0.9);
    }
    to {
      opacity: 1;
      transform: translate(-50%, -50%) scale(1);
    }
  }
  
  .panel-header {
    background: linear-gradient(135deg, #006454 0%, #00a085 50%, #4caf50 100%);
    color: white;
    padding: 20px;
    border-radius: 20px 20px 0 0;
    display: flex;
    justify-content: space-between;
    align-items: center;
    position: relative;
    
    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(45deg, 
        rgba(255, 255, 255, 0.1) 0%, 
        transparent 50%,
        rgba(255, 255, 255, 0.05) 100%);
    }
    
    span {
      font-weight: 700;
      font-size: 18px;
      position: relative;
      z-index: 1;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    }
    
    .close-panel-btn {
      background: rgba(255, 255, 255, 0.2);
      border: 1px solid rgba(255, 255, 255, 0.3);
      color: white;
      cursor: pointer;
      padding: 8px;
      border-radius: 12px;
      transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
      backdrop-filter: blur(10px);
      position: relative;
      z-index: 1;
      
      &:hover {
        background: rgba(255, 255, 255, 0.3);
        transform: scale(1.1) rotate(90deg);
        box-shadow: 0 4px 15px rgba(255, 255, 255, 0.2);
      }
    }
  }
  
  .custom-content {
    padding: 24px;
    max-height: 450px;
    overflow-y: auto;
    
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
    
    h4 {
      color: #006454;
      margin-bottom: 18px;
      font-size: 16px;
      font-weight: 700;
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
    
    .character-options {
      margin-bottom: 30px;
      
      .character-upload {
        margin-bottom: 18px;
        
        .upload-btn {
          background: linear-gradient(135deg, #006454 0%, #00a085 50%, #4caf50 100%);
          color: white;
          border: none;
          padding: 12px 18px;
          border-radius: 12px;
          cursor: pointer;
          font-size: 13px;
          font-weight: 600;
          transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
          display: flex;
          align-items: center;
          gap: 10px;
          box-shadow: 0 4px 15px rgba(0, 164, 133, 0.3);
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
            transform: translateY(-3px) scale(1.02);
            box-shadow: 0 8px 25px rgba(0, 164, 133, 0.4);
            
            &::before {
              left: 100%;
            }
          }
        }
        
        .upload-tip {
          font-size: 12px;
          color: #888;
          margin-top: 8px;
          font-style: italic;
        }
      }
      
      .character-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 14px;
        
        .character-option {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 14px 10px;
          border: 2px solid rgba(0, 164, 133, 0.2);
          border-radius: 16px;
          cursor: pointer;
          transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
          background: linear-gradient(135deg, 
            rgba(255, 255, 255, 0.8) 0%, 
            rgba(255, 255, 255, 0.6) 100%);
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
          
          &:hover {
            border-color: rgba(0, 164, 133, 0.5);
            background: linear-gradient(135deg, 
              rgba(255, 255, 255, 0.9) 0%, 
              rgba(255, 255, 255, 0.7) 100%);
            transform: translateY(-3px) scale(1.02);
            box-shadow: 0 8px 25px rgba(0, 164, 133, 0.2);
            
            &::before {
              opacity: 1;
            }
          }
          
          &.active {
            border-color: #00a085;
            background: linear-gradient(135deg, 
              rgba(0, 160, 133, 0.15) 0%, 
              rgba(0, 160, 133, 0.1) 100%);
            box-shadow: 0 8px 25px rgba(0, 160, 133, 0.3);
            
            &::before {
              opacity: 1;
            }
          }
          
          .character-preview {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            object-fit: cover;
            margin-bottom: 8px;
            border: 2px solid rgba(255, 255, 255, 0.8);
            transition: all 0.3s ease;
            position: relative;
            z-index: 1;
          }
          
          .character-icon {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
            margin-bottom: 8px;
            box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
            position: relative;
            z-index: 1;
            
            i {
              font-size: 20px;
              color: white;
            }
          }
          
          &:hover .character-preview,
          &:hover .character-icon {
            transform: scale(1.05);
          }
          
          .character-name {
            font-size: 12px;
            color: #006454;
            text-align: center;
            font-weight: 600;
            position: relative;
            z-index: 1;
          }
        }
      }
    }
    
    .size-options, .animation-options, .opacity-options, .interface-size-options {
      margin-bottom: 30px;
      
      .size-controls, .animation-controls, .opacity-controls, .interface-size-controls {
        background: linear-gradient(135deg, 
          rgba(0, 164, 133, 0.05) 0%, 
          rgba(0, 164, 133, 0.02) 100%);
        border: 1px solid rgba(0, 164, 133, 0.15);
        border-radius: 12px;
        padding: 16px;
        
        .size-control-group {
          margin-bottom: 16px;
          
          &:last-child {
            margin-bottom: 0;
          }
        }
        
        .reset-size-group {
          margin-top: 16px;
          padding-top: 16px;
          border-top: 1px solid rgba(0, 164, 133, 0.1);
          
          .reset-size-btn {
            background: linear-gradient(135deg, #006454 0%, #00a085 50%, #4caf50 100%);
            color: white;
            border: none;
            padding: 10px 16px;
            border-radius: 8px;
            cursor: pointer;
            font-size: 12px;
            font-weight: 600;
            transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
            display: flex;
            align-items: center;
            gap: 8px;
            width: 100%;
            justify-content: center;
            box-shadow: 0 2px 8px rgba(0, 164, 133, 0.2);
            
            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 4px 15px rgba(0, 164, 133, 0.3);
            }
            
            i {
              font-size: 11px;
            }
          }
        }
        
        label {
          display: block;
          font-size: 13px;
          color: #006454;
          margin-bottom: 12px;
          font-weight: 600;
        }
        
        .size-slider-container, .opacity-slider-container {
          display: flex;
          align-items: center;
          gap: 12px;
          
          .size-slider, .opacity-slider {
            flex: 1;
            height: 6px;
            border-radius: 3px;
            background: linear-gradient(135deg, 
              rgba(0, 164, 133, 0.2) 0%, 
              rgba(0, 164, 133, 0.1) 100%);
            outline: none;
            transition: all 0.3s ease;
            
            &::-webkit-slider-thumb {
              appearance: none;
              width: 20px;
              height: 20px;
              border-radius: 50%;
              background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
              cursor: pointer;
              box-shadow: 0 4px 12px rgba(0, 160, 133, 0.4);
              transition: all 0.3s ease;
              
              &:hover {
                transform: scale(1.2);
                box-shadow: 0 6px 20px rgba(0, 160, 133, 0.5);
              }
            }
            
            &::-moz-range-thumb {
              width: 20px;
              height: 20px;
              border-radius: 50%;
              background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
              cursor: pointer;
              border: none;
              box-shadow: 0 4px 12px rgba(0, 160, 133, 0.4);
            }
          }
          
          .size-value, .opacity-value {
            font-size: 13px;
            color: #006454;
            min-width: 45px;
            font-weight: 700;
            background: linear-gradient(135deg, #006454 0%, #00a085 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
          }
        }
        
        .animation-toggle {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 16px;
          cursor: pointer;
          padding: 8px;
          border-radius: 8px;
          transition: all 0.3s ease;
          
          &:hover {
            background: rgba(0, 164, 133, 0.05);
          }
          
          input[type="checkbox"] {
            width: 18px;
            height: 18px;
            accent-color: #00a085;
            cursor: pointer;
          }
          
          span {
            font-size: 13px;
            color: #006454;
            font-weight: 600;
          }
        }
        
        .animation-speed {
          select {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid rgba(0, 164, 133, 0.3);
            border-radius: 8px;
            background: linear-gradient(135deg, 
              rgba(255, 255, 255, 0.9) 0%, 
              rgba(255, 255, 255, 0.8) 100%);
            font-size: 13px;
            color: #006454;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            
            &:focus {
              outline: none;
              border-color: #00a085;
              box-shadow: 0 0 0 3px rgba(0, 160, 133, 0.1);
            }
            
            &:hover {
              border-color: #00a085;
            }
          }
        }
      }
    }
  }
}
</style>