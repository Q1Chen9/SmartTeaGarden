<template>
  <div 
    class="ai-avatar" 
    @click="$emit('toggle-expanded')" 
    :class="{ thinking: isThinking }" 
    :style="{ transform: `scale(${characterSize})` }"
  >
    <div class="virtual-character">
      <img 
        v-if="currentCharacter.type === 'image'"
        :src="currentCharacter.src" 
        :alt="currentCharacter.name"
        class="character-image"
        :class="{ animated: isThinking }"
      />
      <div 
        v-else
        class="character-fallback"
        :class="{ animated: isThinking }"
      >
        <i :class="currentCharacter.icon" :style="{ color: currentCharacter.color }"></i>
      </div>
    </div>
    <!-- 文件上传区域（隐藏） -->
    <input 
      ref="fileInput" 
      type="file" 
      accept="image/*,.gif" 
      @change="handleCharacterUpload" 
      style="display: none;"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue'

// Props
const props = defineProps({
  isThinking: {
    type: Boolean,
    default: false
  },
  characterSize: {
    type: Number,
    default: 1
  },
  currentCharacter: {
    type: Object,
    required: true
  }
})

// Emits
const emit = defineEmits(['toggle-expanded', 'character-uploaded'])

// Refs
const fileInput = ref(null)

// Methods
const handleCharacterUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const customCharacter = {
        id: Date.now(),
        type: 'image',
        src: e.target.result,
        name: '自定义形象'
      }
      emit('character-uploaded', customCharacter)
    }
    reader.readAsDataURL(file)
  }
}

// Expose methods for parent component
defineExpose({
  triggerFileUpload: () => fileInput.value?.click()
})
</script>

<style lang="scss" scoped>
.ai-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  background: transparent;
  
  &::before {
    content: '';
    position: absolute;
    top: -3px;
    left: -3px;
    right: -3px;
    bottom: -3px;
    border-radius: 50%;
    background: linear-gradient(135deg, 
      rgba(0, 164, 133, 0.3) 0%, 
      rgba(76, 175, 80, 0.3) 50%,
      rgba(0, 164, 133, 0.3) 100%);
    opacity: 0;
    transition: all 0.3s ease;
    z-index: -1;
  }
  
  &:hover {
    transform: scale(1.1) translateY(-2px);
    
    &::before {
      opacity: 1;
      transform: scale(1.1);
    }
    
    .virtual-character {
      box-shadow: 0 8px 30px rgba(0, 164, 133, 0.3);
    }
  }
  
  &.thinking {
    .virtual-character {
      animation: bounce 1.2s infinite ease-in-out;
    }
    
    &::before {
      opacity: 1;
      animation: thinking-ring 2s ease-in-out infinite;
    }
    
    box-shadow: 
      0 0 30px rgba(0, 164, 133, 0.6), 
      0 0 60px rgba(0, 164, 133, 0.4),
      0 0 90px rgba(0, 164, 133, 0.2);
    animation: thinking-glow 2s ease-in-out infinite;
  }
  
  .virtual-character {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    overflow: hidden;
    position: relative;
    box-shadow: 
      0 4px 20px rgba(0, 0, 0, 0.1),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
    transition: all 0.3s ease;
    
    &::after {
      content: '';
      position: absolute;
      top: 10%;
      left: 10%;
      width: 30%;
      height: 30%;
      background: radial-gradient(circle, 
        rgba(255, 255, 255, 0.3) 0%, 
        transparent 70%);
      border-radius: 50%;
      pointer-events: none;
    }
    
    .character-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border-radius: 50%;
      transition: all 0.3s ease;
      
      &.animated {
        animation: wiggle 1s infinite ease-in-out;
      }
    }
    
    .character-fallback {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, 
        #4CAF50 0%, 
        #45a049 50%,
        #3d8b40 100%);
      border-radius: 50%;
      position: relative;
      
      i {
        font-size: 26px;
        color: white;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
        transition: all 0.3s ease;
      }
      
      &.animated {
        animation: wiggle 1s infinite ease-in-out;
        
        i {
          animation: icon-pulse 1s infinite ease-in-out;
        }
      }
    }
  }
}

@keyframes wiggle {
  0%, 100% { transform: rotate(0deg) scale(1); }
  25% { transform: rotate(-2deg) scale(1.02); }
  75% { transform: rotate(2deg) scale(1.02); }
}

@keyframes bounce {
  0%, 100% { 
    transform: translateY(0) scale(1); 
  }
  50% { 
    transform: translateY(-8px) scale(1.05); 
  }
}

@keyframes thinking-glow {
  0%, 100% {
    box-shadow: 
      0 0 30px rgba(0, 164, 133, 0.6), 
      0 0 60px rgba(0, 164, 133, 0.4),
      0 0 90px rgba(0, 164, 133, 0.2);
  }
  50% {
    box-shadow: 
      0 0 40px rgba(0, 164, 133, 0.8), 
      0 0 80px rgba(0, 164, 133, 0.6),
      0 0 120px rgba(0, 164, 133, 0.3);
  }
}

@keyframes thinking-ring {
  0%, 100% {
    transform: scale(1);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.2);
    opacity: 1;
  }
}

@keyframes icon-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}
</style>