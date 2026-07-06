<template>
  <div 
    class="ai-assistant"
    :style="{ 
      left: position.x + 'px', 
      top: position.y + 'px',
      width: isExpanded ? dynamicPanelSize.width + 'px' : 'auto',
      height: isExpanded ? dynamicPanelSize.height + 'px' : 'auto'
    }"
    @mousedown="startDrag"
    :class="{ dragging: isDragging, expanded: isExpanded }"
  >
    <!-- AI助手头像组件 -->
    <AIAvatar 
      v-show="!isExpanded"
      :current-character="currentCharacter"
      :character-size="characterSize"
      :is-thinking="isThinking"
      :enable-animation="enableAnimation"
      @toggle-expanded="toggleExpanded"
      @character-upload="handleCharacterUpload"
      @trigger-file-upload="triggerFileUpload"
    />
    
    <!-- 自定义外观面板组件 -->
    <CustomizationPanel 
      :visible="showCustomization"
      :character-options="characterOptions"
      :current-character="currentCharacter"
      :character-size="characterSize"
      :enable-animation="enableAnimation"
      :animation-speed="animationSpeed"
      :chat-opacity="chatOpacity"
      :interface-width="interfaceWidth"
      :interface-height="interfaceHeight"
      @close="showCustomization = false"
      @select-character="selectCharacter"
      @update-character-size="updateCharacterSize"
      @update-animation-setting="updateAnimationSetting"
      @update-animation-speed="updateAnimationSpeed"
      @update-chat-opacity="updateChatOpacity"
      @update-interface-width="updateInterfaceWidth"
      @update-interface-height="updateInterfaceHeight"
      @reset-interface-size="resetInterfaceSize"
      @trigger-file-upload="triggerFileUpload"
    />

    <!-- 展开的聊天界面 -->
    <div class="chat-container" v-show="isExpanded" :class="{ 'with-mcp-panel': showMCPPanel }">
      <!-- 主聊天面板 -->
      <div class="chat-panel" :style="{ backgroundColor: 'transparent' }">
        <div class="chat-header" @mousedown.stop>
          <div class="header-top">
            <span class="title">AI智能助手</span>
            <button @click="toggleExpanded" class="close-btn">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <div class="header-actions">
             <button @click="analyzeCurrentPage" class="analyze-btn" :disabled="isThinking">
               <i class="fas fa-chart-line"></i>
               <span>分析页面</span>
             </button>
             <button @click="stopThinking" class="stop-btn" v-show="isThinking">
               <i class="fas fa-stop"></i>
               <span>停止</span>
             </button>
             <button @click="toggleMCPPanel" class="mcp-btn" :class="{ active: showMCPPanel }">
               <i class="fas fa-plug"></i>
               <span>MCP</span>
             </button>
             <button @click="toggleVoiceMode" class="voice-mode-btn" :class="{ active: isVoiceModeEnabled }" :title="isVoiceModeEnabled ? '关闭语音模式' : '开启语音模式'">
               <i class="fas fa-microphone-alt"></i>
               <span>{{ isVoiceModeEnabled ? '语音开启' : '语音模式' }}</span>
             </button>
             <button @click="toggleCustomization" class="customize-btn">
               <i class="fas fa-palette"></i>
               <span>自定义</span>
             </button>
             <button @click="toggleToolsPanel" class="tools-toggle-btn" :class="{ collapsed: isToolsCollapsed }">
               <i class="fas fa-chevron-up" v-if="!isToolsCollapsed"></i>
               <i class="fas fa-chevron-down" v-else></i>
               <span>{{ isToolsCollapsed ? '展开工具' : '收起工具' }}</span>
             </button>
           </div>
        </div>
          
        <!-- 快捷操作组件 -->
        <QuickActions 
          v-show="!showHistory && !showTemplates"
          :is-tools-collapsed="isToolsCollapsed"
          :is-thinking="isThinking"
          @today-summary="getTodaySummary"
          @pest-alert="getPestAlert"
          @production-advice="getProductionAdvice"
          @weather-info="getWeatherInfo"
          @show-history="showHistory = true"
          @show-templates="showTemplates = true"

        />
          
        <!-- 历史记录面板组件 -->
        <HistoryPanel 
          :visible="showHistory"
          :chat-history="chatHistory"
          @close="showHistory = false"
          @clear-history="clearHistory"
          @load-session="loadChatHistory"
        />
        
        <!-- 快捷回复面板组件 -->
        <TemplatesPanel 
          :visible="showTemplates"
          :templates="templates"
          @close="showTemplates = false"
          @use-template="useTemplate"
        />
        

        
        <!-- 聊天消息区域 -->
        <div class="messages-wrapper">
          <ChatMessages 
            ref="chatMessagesRef"
            v-show="!showHistory && !showTemplates"
            :messages="messages"
            :is-thinking="isThinking"
            :thinking-text="thinkingText"
            @copy-message="copyMessage"
            @export-messages="exportMessages"
            @clear-chat="clearCurrentChat"
            @quick-chat="handleQuickChat"
          />
        </div>
        
        <!-- 聊天输入区域 - 始终显示 -->
        <div class="chat-input-wrapper">
          <ChatInput
            ref="chatInputRef"
            v-model="currentInput"
            :is-thinking="isThinking"
            :thinking-text="thinkingText"
            :is-tools-collapsed="isToolsCollapsed"
            :is-voice-active="isVoiceActive"
            :show-emoji-picker="showEmojiPicker"
            :mcp-search-enabled="mcpSearchEnabled"
            :mcp-fetch-enabled="mcpFetchEnabled"
            :is-voice-mode-enabled="isVoiceModeEnabled"
            @update:mcp-search-enabled="val => mcpSearchEnabled = val"
            @update:mcp-fetch-enabled="val => mcpFetchEnabled = val"
            @send-message="sendMessage"
            @toggle-voice="toggleVoiceInput"
            @toggle-emoji="showEmojiPicker = !showEmojiPicker"
            @add-emoji="addEmoji"
            @stop-thinking="stopThinking"
          />
        </div>
      </div>
      
      <!-- MCP面板 -->
      <MCPPanel 
        :visible="showMCPPanel"
        @close="showMCPPanel = false"
        @tool-result="handleMCPToolResult"
      />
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
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import AIAvatar from './AIAssistant/AIAvatar.vue'
import CustomizationPanel from './AIAssistant/CustomizationPanel.vue'
import QuickActions from './AIAssistant/QuickActions.vue'
import HistoryPanel from './AIAssistant/HistoryPanel.vue'
import TemplatesPanel from './AIAssistant/TemplatesPanel.vue'
import ChatMessages from './AIAssistant/ChatMessages.vue'
import ChatInput from './AIAssistant/ChatInput.vue'
import MCPPanel from './AIAssistant/MCPPanel.vue'
import { number } from 'echarts'

// 路由
const router = useRouter()

// 响应式数据
const position = reactive({ x: window.innerWidth - 100, y: window.innerHeight - 100 })
const isDragging = ref(false)
const isExpanded = ref(false)
const dragOffset = reactive({ x: 0, y: 0 })
const isThinking = ref(false)
const thinkingText = ref('AI正在思考中...')
const showCustomization = ref(false)
const isToolsCollapsed = ref(true)
const showHistory = ref(false)
const showTemplates = ref(false)
const showMCPPanel = ref(false)

// 新增：MCP 工具开关
const mcpSearchEnabled = ref(false)
const mcpFetchEnabled = ref(false)

const isVoiceActive = ref(false)
const showEmojiPicker = ref(false)
const isVoiceModeEnabled = ref(false) // 语音模式开关

// 消息相关
const messages = ref([])
const currentInput = ref('')
const chatMessagesRef = ref(null)
const chatInputRef = ref(null)

// 角色相关
const characterSize = ref(1)
const enableAnimation = ref(true)
const animationSpeed = ref('normal')
const chatOpacity = ref(0.95)
const fileInput = ref(null)

// 新增：界面大小相关
const interfaceWidth = ref(420)
const interfaceHeight = ref(600)

// 当前角色
const currentCharacter = ref({
  id: 1,
  name: '小茶',
  type: 'image',
  src: '/images/tea-assistant.png',
  icon: 'fas fa-leaf',
  color: '#4CAF50'
})

// 角色选项
const characterOptions = ref([
  {
    id: 1,
    name: '小茶',
    type: 'image',
    src: '/images/tea-assistant.png',
    icon: 'fas fa-leaf',
    color: '#4CAF50'
  },
  {
    id: 2,
    name: '茶博士',
    type: 'icon',
    icon: 'fas fa-user-graduate',
    color: '#2196F3'
  },
  {
    id: 3,
    name: '茶农',
    type: 'icon',
    icon: 'fas fa-seedling',
    color: '#8BC34A'
  }
])

// 历史记录
const chatHistory = ref([])

// 模板
const templates = ref([
  {
    id: 1,
    title: '茶园管理咨询',
    content: '请帮我分析一下当前茶园的管理状况，包括土壤、施肥、病虫害防治等方面的建议。'
  },
  {
    id: 2,
    title: '采摘时间建议',
    content: '根据当前茶叶生长情况和天气条件，什么时候采摘比较合适？'
  }
])

// 计算属性 - 动态面板尺寸
const dynamicPanelSize = computed(() => {
  const baseWidth = interfaceWidth.value
  const baseHeight = interfaceHeight.value
  const minWidth = 380
  const minHeight = 500
  const maxWidth = 800
  const maxHeight = 800
  
  let width = baseWidth
  let height = baseHeight
  
  // 根据MCP面板状态调整宽度
  if (showMCPPanel.value) {
    width = baseWidth + 350  // 聊天面板宽度 + MCP面板宽度
  }
  
  // 确保最小和最大尺寸
  width = Math.max(minWidth, Math.min(maxWidth, width))
  height = Math.max(minHeight, Math.min(maxHeight, height))
  
  return { width, height }
})



// 方法
const startDrag = (e) => {
  // 如果聊天面板已展开，禁用拖动功能
  if (isExpanded.value) {
    return
  }
  
  // 检查是否点击的是按钮或其他交互元素
  if (e.target.closest('button') || 
      e.target.closest('.header-actions') ||
      e.target.closest('.chat-input') ||
      e.target.closest('.chat-input-wrapper') ||
      e.target.closest('input') ||
      e.target.closest('textarea') ||
      e.target.closest('.emoji-picker') ||
      e.target.closest('.chat-messages')) {
    return
  }
  
  // 只在收起状态下允许拖拽
  isDragging.value = true
  dragOffset.x = e.clientX - position.x
  dragOffset.y = e.clientY - position.y
  
  document.addEventListener('mousemove', drag)
  document.addEventListener('mouseup', stopDrag)
  e.preventDefault()
}

const drag = (e) => {
  if (!isDragging.value) return
  
  position.x = e.clientX - dragOffset.x
  position.y = e.clientY - dragOffset.y
  
  // 动态边界检查，根据展开状态调整
  const panelWidth = isExpanded.value ? dynamicPanelSize.value.width : 80
  const panelHeight = isExpanded.value ? dynamicPanelSize.value.height : 80
  
  position.x = Math.max(0, Math.min(window.innerWidth - panelWidth, position.x))
  position.y = Math.max(0, Math.min(window.innerHeight - panelHeight, position.y))
}

const stopDrag = () => {
  isDragging.value = false
  document.removeEventListener('mousemove', drag)
  document.removeEventListener('mouseup', stopDrag)
  
  // 保存拖拽后的位置
  saveCustomSettings()
}

const toggleExpanded = () => {
  // 如果正在拖拽，先停止拖拽状态
  if (isDragging.value) {
    isDragging.value = false
    document.removeEventListener('mousemove', drag)
    document.removeEventListener('mouseup', stopDrag)
  }
  
  isExpanded.value = !isExpanded.value
  
  // 移除位置重置逻辑，保持当前拖拽位置
}

const handleClick = (e) => {
  e.stopPropagation()
}

const toggleToolsPanel = () => {
  isToolsCollapsed.value = !isToolsCollapsed.value
}

const scrollToBottom = () => {
  nextTick(() => {
    const chatMessages = document.querySelector('.chat-messages')
    if (chatMessages) {
      chatMessages.scrollTop = chatMessages.scrollHeight
    }
  })
}

// 页面跳转检测和执行
const checkAndHandlePageNavigation = (userMessage) => {
  const lowerMessage = userMessage.toLowerCase().replace(/[，。！？\s]/g, '')
  
  // 页面关键词映射
  const pageKeywords = {
    '/': ['首页', '主页', '回到首页', '返回首页', 'home'],
    '/sales': ['销售', '销售页面', '销售数据', '销售分析', '营销', '市场', 'sales'],
    '/production': ['生产', '生产页面', '生产数据', '制茶', '加工', 'production'],
    '/monitor': ['监控', '环境', '监测', '实时监控', '环境监测', 'monitor'],
    '/prediction': ['预测', '预警', '监测预警', 'prediction'],
    '/admin/data': ['数据中心', '数据管理', '管理后台', '后台管理', 'admin']
  }
  
  // 检查是否包含跳转意图
  const navigationIntents = ['跳转', '打开', '进入', '去', '到', '切换', '访问', '查看']
  const hasNavigationIntent = navigationIntents.some(intent => lowerMessage.includes(intent))
  
  // 如果没有明确的跳转意图，检查是否直接提到页面名称
  if (!hasNavigationIntent) {
    // 检查是否直接说"销售页面"、"生产数据"等
    const directPageMention = Object.entries(pageKeywords).find(([path, keywords]) => 
      keywords.some(keyword => lowerMessage.includes(keyword.toLowerCase()))
    )
    
    if (directPageMention && (lowerMessage.includes('页面') || lowerMessage.includes('数据') || lowerMessage.includes('分析'))) {
      return directPageMention[0]
    }
    return null
  }
  
  // 查找匹配的页面
  for (const [path, keywords] of Object.entries(pageKeywords)) {
    if (keywords.some(keyword => lowerMessage.includes(keyword.toLowerCase()))) {
      return path
    }
  }
  
  return null
}

const executePageNavigation = async (targetPath) => {
  try {
    await router.push(targetPath)
    
    // 页面名称映射
    const pageNames = {
      '/': '首页',
      '/sales': '销售页面',
      '/production': '生产页面', 
      '/monitor': '环境监控页面',
      '/prediction': '监测预警页面',
      '/admin/data': '数据管理页面'
    }
    
    const pageName = pageNames[targetPath] || '目标页面'
    
    // 添加成功跳转的AI回复
    messages.value.push({
      type: 'ai',
      content: `✅ 已为您跳转到${pageName}！\n\n如果您需要了解该页面的具体功能或数据分析，请随时告诉我。`,
      timestamp: new Date()
    })
    
    return true
  } catch (error) {
    console.error('页面跳转失败:', error)
    
    messages.value.push({
      type: 'ai', 
      content: '抱歉，页面跳转失败，请稍后再试或手动点击导航按钮。',
      timestamp: new Date()
    })
    
    return false
  }
}

const sendMessage = async (content, isAutoAnalysis = false) => {
  if (!content.trim() || isThinking.value) return
  
  // 只有非自动分析时才添加用户消息
  if (!isAutoAnalysis) {
    messages.value.push({
      type: 'user',
      content: content.trim(),
      timestamp: new Date()
    })
  }
  
  scrollToBottom()
  
  // 检查是否为页面跳转请求
  if (!isAutoAnalysis) {
    const targetPath = checkAndHandlePageNavigation(content.trim())
    if (targetPath) {
      const success = await executePageNavigation(targetPath)
      if (success) {
        scrollToBottom()
        saveChatSession()
        return // 跳转成功，直接返回
      }
      // 如果跳转失败，继续正常的AI对话流程
    }
  }
  
  // 开始AI思考
  isThinking.value = true
  thinkingText.value = isAutoAnalysis ? 'AI正在分析搜索和网页数据...' : 'AI正在分析您的问题...'
  
  try {
    let response
    
    if (isAutoAnalysis) {
      // 自动分析模式，直接调用AI API
      response = await callDeepSeekAPI(content.trim())
    } else {
      // 检查是否需要调用MCP工具
      const toolResult = await checkAndCallMCPTool(content.trim())
      
      if (toolResult) {
        // 先在聊天中显示工具调用结果
        const toolMessage = formatToolResult(toolResult)
        messages.value.push({
          type: 'tool',
          content: toolMessage.content,
          toolType: toolResult.type,
          rawData: toolResult.data,
          timestamp: new Date()
        })
        scrollToBottom()
        
        // 然后让AI基于工具结果进行分析
        thinkingText.value = 'AI正在分析获取的信息...'
        
        const contextualPrompt = buildContextualPrompt(content.trim(), toolResult)
        response = await callDeepSeekAPI(contextualPrompt)
      } else {
        // 正常调用AI API
        response = await callDeepSeekAPI(content.trim())
      }
    }
    
    // 添加AI回复
    const aiMessage = {
      type: 'ai',
      content: response,
      timestamp: new Date()
    }
    messages.value.push(aiMessage)
    
    // 语音模式下自动播放TTS
    if (isVoiceModeEnabled.value) {
      nextTick(() => {
        triggerAutoTTS(messages.value.length - 1)
      })
    }
  } catch (error) {
    console.error('AI回复失败:', error)
    messages.value.push({
      type: 'ai',
      content: '抱歉，我现在无法回复您的问题，请稍后再试。',
      timestamp: new Date()
    })
  } finally {
    isThinking.value = false
    scrollToBottom()
    // 自动保存当前对话
    saveChatSession()
  }
}

const analyzeCurrentPage = async () => {
  if (isThinking.value) return
  
  isThinking.value = true
  thinkingText.value = '正在分析当前页面...'
  
  try {
    const pageData = getCurrentPageData()
    
    // 构建极简分析提示
    const analysisPrompt = `分析${pageData.pageType}：${pageData.title}

关键信息：${pageData.dom.mainContent}

数据：${pageData.data.tables.length}表格，${pageData.data.charts.canvasCount + pageData.data.charts.svgCount}图表

请提供茶园管理分析。`
    
    messages.value.push({
      type: 'user',
      content: '分析当前页面',
      timestamp: new Date()
    })
    
    const response = await callDeepSeekAPI(analysisPrompt)
    
    const aiMessage = {
      type: 'ai',
      content: response,
      timestamp: new Date()
    }
    messages.value.push(aiMessage)
    
    // 语音模式下自动播放TTS
    if (isVoiceModeEnabled.value) {
      nextTick(() => {
        triggerAutoTTS(messages.value.length - 1)
      })
    }
  } catch (error) {
    console.error('页面分析失败:', error)
    messages.value.push({
      type: 'ai',
      content: '页面分析失败，请稍后再试。',
      timestamp: new Date()
    })
  } finally {
    isThinking.value = false
    scrollToBottom()
  }
}

const getCurrentPageData = () => {
  try {
    // 基础页面信息
    const basicInfo = {
      url: window.location.href,
      title: document.title,
      timestamp: new Date().toISOString(),
      viewport: {
        width: window.innerWidth,
        height: window.innerHeight
      }
    }

    // 精简的DOM结构信息
    const domInfo = {
      totalElements: document.querySelectorAll('*').length,
      headings: Array.from(document.querySelectorAll('h1, h2, h3')).map(h => ({
        tag: h.tagName.toLowerCase(),
        text: h.textContent.trim().substring(0, 50)
      })).slice(0, 5),
      mainContent: (() => {
        // 获取页面关键信息摘要（极简版）
        const routerView = document.querySelector('.router-view, #app > div:not(.ai-assistant)')
        let content = ''
        
        if (routerView) {
          content = routerView.innerText
        } else {
          const main = document.querySelector('main, .main-content, #main, .content')
          if (main) {
            content = main.innerText
          } else {
            const bodyText = document.body ? document.body.innerText : ''
            const aiAssistantText = document.querySelector('.ai-assistant')?.innerText || ''
            content = bodyText.replace(aiAssistantText, '').trim()
          }
        }
        
        // 提取关键信息：标题、数值、状态等
        const lines = content.split('\n').filter(line => line.trim().length > 0)
        const keyInfo = []
        
        // 提取包含数字的行（数据指标）
        const dataLines = lines.filter(line => /\d+/.test(line)).slice(0, 5)
        keyInfo.push(...dataLines)
        
        // 提取标题行（短且可能重要的行）
        const titleLines = lines.filter(line => line.length < 30 && line.length > 3).slice(0, 3)
        keyInfo.push(...titleLines)
        
        return keyInfo.join(' | ').substring(0, 200)
      })()
    }

    // 关键数据元素（针对茶园管理系统）
    const dataInfo = {
      // 查找数据表格
      tables: Array.from(document.querySelectorAll('table')).map(table => {
        const headers = Array.from(table.querySelectorAll('th')).map(th => th.textContent.trim()).slice(0, 5)
        const rowCount = table.querySelectorAll('tr').length
        return { headers, rowCount }
      }).slice(0, 3),
      
      // 查找图表元素
      charts: {
        canvasCount: document.querySelectorAll('canvas').length,
        svgCount: document.querySelectorAll('svg').length
      },
      
      // 查找关键数值
      numbers: (() => {
        const text = document.body ? document.body.innerText : ''
        const numberMatches = text.match(/\d+(?:\.\d+)?(?:%|元|kg|亩|℃|°C)/g) || []
        return numberMatches.slice(0, 10)
      })()
    }

    // 页面类型识别
    const pageType = (() => {
      const url = window.location.href.toLowerCase()
      const hash = window.location.hash.toLowerCase()
      const title = document.title.toLowerCase()
      
      // 检查Vue路由hash
      if (hash.includes('monitor') || url.includes('monitor') || title.includes('监控')) return '监控页面'
      if (hash.includes('production') || url.includes('production') || title.includes('生产')) return '生产页面'
      if (hash.includes('sales') || url.includes('sales') || title.includes('销售')) return '销售页面'
      if (hash.includes('prediction') || url.includes('prediction') || title.includes('预测')) return '预测页面'
      if (hash.includes('home') || url.includes('home') || url.includes('index') || title.includes('首页') || hash === '#/' || hash === '') return '首页'
      
      // 检查页面内容特征
      const pageContent = document.body ? document.body.innerText.toLowerCase() : ''
      if (pageContent.includes('环境监控') || pageContent.includes('温度') || pageContent.includes('湿度')) return '监控页面'
      if (pageContent.includes('生产管理') || pageContent.includes('采摘') || pageContent.includes('加工')) return '生产页面'
      if (pageContent.includes('销售数据') || pageContent.includes('销售额') || pageContent.includes('销量')) return '销售页面'
      if (pageContent.includes('预测分析') || pageContent.includes('趋势预测')) return '预测页面'
      
      return '其他页面'
    })()

    return {
      ...basicInfo,
      pageType,
      dom: domInfo,
      data: dataInfo,
      summary: `这是一个${pageType}，包含${domInfo.totalElements}个DOM元素，${dataInfo.tables.length}个数据表格，${dataInfo.charts.canvasCount + dataInfo.charts.svgCount}个图表元素。`
    }
  } catch (error) {
    console.error('获取页面数据时出错:', error)
    return {
      url: window.location.href,
      title: document.title,
      timestamp: new Date().toISOString(),
      error: '数据获取失败: ' + error.message,
      summary: '页面数据获取失败，请稍后重试。'
    }
  }
}

// 检查并调用MCP工具
const checkAndCallMCPTool = async (userMessage) => {
  try {
    // 仅当“联网搜索”开关开启时才调用 MCP 工具
    if (!mcpSearchEnabled.value) return null

    const lowerMessage = userMessage.toLowerCase()

    // 直接使用聊天输入框的原始内容作为搜索查询
    let searchQuery = (userMessage || '').trim()
    if (!searchQuery) return null

    // 对中文字符进行URL编码处理，避免传输过程中的编码问题
    const encodedQuery = encodeURIComponent(searchQuery)
    console.log('根据开关调用搜索工具，原始查询:', searchQuery, '编码后:', encodedQuery)

    // 调用MCP搜索工具
    try {
      const response = await fetch('http://localhost:3000/api/mcp/call-tool', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          //bing_search 搜索工具
          toolName: 'bing_search',
          params: {
            //搜索查询
           query: encodedQuery,
            //返回结果数量
            num_results: 5
          }
        })
      })

      if (response.ok) {
        const searchResult = await response.json()
        console.log('MCP搜索工具调用成功:', searchResult)

        // 是否自动获取网页内容：由“网页获取”开关控制
        const shouldFetchContent = mcpFetchEnabled.value

        if (shouldFetchContent && searchResult.results && searchResult.results.length > 0) {
          console.log('网页获取开关已开启，开始自动获取网页内容...')

          // 先返回搜索结果，让界面显示搜索工具调用
          const searchToolResult = { type: 'search', data: searchResult }

          // 异步获取网页内容，并在完成后显示网页获取工具调用
          setTimeout(async () => {
            try {
              // 获取前2个搜索结果的网页内容
              const fetchPromises = searchResult.results.slice(0, 2).map(async (result, index) => {
                try {
                  console.log(`正在获取第${index + 1}个网页内容:`, result.url)

                  const fetchResponse = await fetch('http://localhost:3000/api/mcp/call-tool', {
                    method: 'POST',
                    headers: {
                      'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                      toolName: 'fetch_webpage',
                      params: {
                        result_id: result.id || result.result_id || index.toString()
                      }
                    })
                  })

                  if (fetchResponse.ok) {
                    const webpageData = await fetchResponse.json()
                    console.log(`第${index + 1}个网页内容获取成功:`, result.url)
                    return {
                      ...result,
                      webpageContent: webpageData,
                      hasDetailedContent: true
                    }
                  } else {
                    console.error(`获取第${index + 1}个网页内容失败:`, result.url)
                    return {
                      ...result,
                      hasDetailedContent: false,
                      fetchError: '获取失败'
                    }
                  }
                } catch (error) {
                  console.error(`获取第${index + 1}个网页内容异常:`, error)
                  return {
                    ...result,
                    hasDetailedContent: false,
                    fetchError: error.message
                  }
                }
              })

              // 等待所有网页内容获取完成
              const enhancedResults = await Promise.all(fetchPromises)

              // 将未获取内容的结果也加入
              const remainingResults = searchResult.results.slice(2).map(result => ({
                ...result,
                hasDetailedContent: false
              }))

              const finalResult = {
                ...searchResult,
                results: [...enhancedResults, ...remainingResults],
                hasWebpageContent: true,
                fetchedCount: enhancedResults.filter(r => r.hasDetailedContent).length
              }

              console.log('网页内容获取完成，获取了', finalResult.fetchedCount, '个网页的详细内容')

              // 为每个成功获取的网页添加单独的网页获取工具调用结果
              enhancedResults.forEach((result, index) => {
                if (result.hasDetailedContent && result.webpageContent) {
                  const webpageToolMessage = formatToolResult({ type: 'webpage', data: result.webpageContent })
                  messages.value.push({
                    type: 'tool',
                    content: webpageToolMessage.content,
                    toolType: 'webpage',
                    rawData: result.webpageContent,
                    timestamp: new Date()
                  })
                }
              })

              // 添加搜索结果汇总
              const searchToolMessage = formatToolResult({ type: 'search_with_content', data: finalResult })
              messages.value.push({
                type: 'tool',
                content: searchToolMessage.content,
                toolType: 'search_with_content',
                rawData: finalResult,
                timestamp: new Date()
              })

              scrollToBottom()

              // AI分析获取到的数据
              setTimeout(async () => {
                try {
                  let analysisPrompt = `请基于以下搜索和网页内容数据进行分析：\n\n`
                  analysisPrompt += `搜索查询：${searchQuery}\n\n`
                  analysisPrompt += `搜索结果摘要：\n`
                  finalResult.results.forEach((result, index) => {
                    analysisPrompt += `${index + 1}. ${result.title}\n`
                    analysisPrompt += `   链接：${result.url}\n`
                    analysisPrompt += `   摘要：${result.snippet || '无摘要'}\n`
                    if (result.hasDetailedContent && result.webpageContent) {
                      const content = result.webpageContent.content || result.webpageContent.text || ''
                      const preview = content.length > 300 ? content.substring(0, 300) + '...' : content
                      analysisPrompt += `   详细内容：${preview}\n`
                    }
                    analysisPrompt += `\n`
                  })
                  analysisPrompt += `请对以上信息进行综合分析，提供有价值的见解和建议。`

                  await sendMessage(analysisPrompt, true)
                } catch (error) {
                  console.error('AI分析失败:', error)
                }
              }, 500)

            } catch (error) {
              console.error('网页内容获取失败:', error)
              messages.value.push({
                type: 'tool',
                content: '网页内容获取失败: ' + error.message,
                toolType: 'webpage',
                timestamp: new Date()
              })
              scrollToBottom()
            }
          }, 100)

          return searchToolResult
        }

        // 若不开启网页获取，仅返回搜索结果
        return { type: 'search', data: searchResult }
      } else {
        console.error('MCP搜索调用失败，HTTP状态:', response.status)
      }
    } catch (error) {
      console.error('MCP搜索调用失败:', error)
    }

    return null
  } catch (error) {
    console.error('MCP工具调用失败:', error)
    return null
  }
}

// 智能提取搜索查询
const extractSearchQuery = (userMessage, lowerMessage) => {
  let searchQuery = userMessage
  
  // 特定领域的查询优化
  if (lowerMessage.includes('天气')) {
    searchQuery = userMessage.replace(/.*?(天气|气温|温度).*/, '当前天气预报')
  } else if (lowerMessage.includes('新闻')) {
    searchQuery = userMessage.replace(/.*?(新闻|消息|资讯).*/, '最新新闻')
  } else if (lowerMessage.includes('时间') || lowerMessage.includes('几点') || lowerMessage.includes('现在') || lowerMessage.includes('当前时间')) {
    searchQuery = '当前时间 北京时间'
  } else if (lowerMessage.includes('今天') || lowerMessage.includes('日期')) {
    searchQuery = '今天日期 当前日期'
  } else if (lowerMessage.includes('茶叶价格') || lowerMessage.includes('茶价')) {
    searchQuery = '茶叶市场价格 最新茶叶行情'
  } else if (lowerMessage.includes('病虫害')) {
    searchQuery = userMessage + ' 茶园病虫害防治'
  } else if (lowerMessage.includes('种植') || lowerMessage.includes('栽培')) {
    searchQuery = userMessage + ' 茶叶种植技术'
  } else {
    // 默认清理：去除客套/指令词与尾部语气词，保留核心查询
    const cleaned = userMessage
      .replace(/(请问|请|帮我|帮忙|能否|是否|可以|麻烦|告知|告诉我|我想知道|我想了解|想知道|想了解|查询|查找|搜索|联网|网上)/g, '')
      .replace(/[，。,.、？?！!；;：:~·]/g, ' ')
      .replace(/(吗|呢|吧|啊)$/g, '')
      .trim()

    // 去掉开头的“如何/怎么/怎样”等疑问词，仅当后面仍有内容时
    const m = cleaned.match(/^(?:如何|怎么|怎样|如何才能|如何能够|如何有效|如何更好地|如何更好|如何提高)(.+)$/)
    searchQuery = m && m[1].trim() ? m[1].trim() : cleaned

    // 防过度清理：若过短或只剩通用疑问词，则回退原始输入
    if (!searchQuery || searchQuery.length < 4 || ['如何','怎么','怎样'].includes(searchQuery)) {
      searchQuery = userMessage.trim()
    }
  }
  
  return searchQuery || userMessage
}

// 注释：已移除智能搜索查询提取功能，现在直接使用用户原始输入进行搜索

// 检查是否需要自动获取网页内容
const checkIfShouldFetchContent = (userMessage, lowerMessage) => {
  // 改为根据开关控制
  return mcpFetchEnabled.value
}

// 格式化工具调用结果用于聊天显示
const formatToolResult = (toolResult) => {
  if (toolResult.type === 'search') {
    const data = toolResult.data
    if (data.results && Array.isArray(data.results)) {
      let content = `🔍 联网搜索结果 (${data.results.length}条):\n\n`
      data.results.forEach((item, index) => {
        content += `${index + 1}. **${item.title}**\n`
        content += `   🔗 ${item.url}\n`
        content += `   📝 ${item.snippet || item.content || '暂无内容描述'}\n`
        if (item.source) content += `   📰 来源：${item.source}\n`
        content += '\n'
      })
      return { content, type: 'search' }
    }
  } else if (toolResult.type === 'search_with_content') {
    const data = toolResult.data
    if (data.results && Array.isArray(data.results)) {
      let content = `🔍 联网搜索结果 (${data.results.length}条，已获取${data.fetchedCount || 0}个网页详细内容):\n\n`
      data.results.forEach((item, index) => {
        content += `${index + 1}. **${item.title}**\n`
        content += `   🔗 ${item.url}\n`
        content += `   📝 ${item.snippet || item.content || '暂无内容描述'}\n`
        if (item.source) content += `   📰 来源：${item.source}\n`
        
        // 如果有详细网页内容，显示状态
        if (item.hasDetailedContent) {
          content += `   ✅ 已获取详细内容\n`
        } else if (item.fetchError) {
          content += `   ❌ 获取详细内容失败：${item.fetchError}\n`
        } else {
          content += `   ⏸️ 未获取详细内容\n`
        }
        content += '\n'
      })
      return { content, type: 'search_with_content' }
    }
  } else if (toolResult.type === 'webpage') {
    const data = toolResult.data
    let content = `📄 网页内容获取成功:\n\n`
    if (data.title) content += `**标题：** ${data.title}\n`
    if (data.url) content += `**链接：** ${data.url}\n`
    if (data.content) {
      const preview = data.content.length > 500 ? 
        data.content.substring(0, 500) + '...' : data.content
      content += `**内容预览：**\n${preview}\n`
    }
    return { content, type: 'webpage' }
  } else if (toolResult.type === 'fetch_prompt') {
    const data = toolResult.data
    let content = `💡 网页获取提示:\n\n`
    content += `${data.message}\n\n`
    if (data.suggestion) {
      content += `**建议：**\n${data.suggestion}\n`
    }
    return { content, type: 'fetch_prompt' }
  }
  
  // 默认格式化
  return {
    content: `🔧 工具调用结果:\n${JSON.stringify(toolResult.data, null, 2)}`,
    type: 'unknown'
  }
}

// 构建上下文提示词
const buildContextualPrompt = (userQuestion, toolResult) => {
  let formattedResult = ''
  
  if (toolResult.type === 'search') {
    const data = toolResult.data
    if (data.results && Array.isArray(data.results)) {
      formattedResult = `搜索到${data.results.length}条相关信息：\n`
      data.results.forEach((item, index) => {
        formattedResult += `${index + 1}. 标题：${item.title}\n   链接：${item.url}\n   内容：${item.snippet || item.content || '暂无内容描述'}\n   来源：${item.source || '网络搜索'}\n\n`
      })
    }
    
    return `用户问题：${userQuestion}\n\n我已经通过联网搜索为您找到了以下相关信息：\n${formattedResult}\n请您作为茶园管理AI助手，基于以上搜索结果为用户提供专业、准确的回答。请注意：\n1. 直接回答用户的问题，不要说"根据搜索结果"\n2. 整合多个来源的信息\n3. 提供实用的建议和指导\n4. 如果信息不够准确，请说明并建议进一步查证`
  } else if (toolResult.type === 'search_with_content') {
    const data = toolResult.data
    if (data.results && Array.isArray(data.results)) {
      formattedResult = `搜索到${data.results.length}条相关信息，其中${data.fetchedCount || 0}条已获取详细内容：\n\n`
      
      data.results.forEach((item, index) => {
        formattedResult += `${index + 1}. 标题：${item.title}\n   链接：${item.url}\n   摘要：${item.snippet || item.content || '暂无内容描述'}\n   来源：${item.source || '网络搜索'}\n`
        
        // 如果有详细网页内容，添加到提示词中
        if (item.hasDetailedContent && item.webpageContent) {
          const webContent = item.webpageContent
          formattedResult += `   详细内容：\n`
          if (webContent.title) formattedResult += `   - 网页标题：${webContent.title}\n`
          if (webContent.content) {
            // 限制内容长度，避免提示词过长
            const contentPreview = webContent.content.length > 1000 ? 
              webContent.content.substring(0, 1000) + '...' : webContent.content
            formattedResult += `   - 网页内容：${contentPreview}\n`
          }
          if (webContent.meta) {
            formattedResult += `   - 元信息：${JSON.stringify(webContent.meta)}\n`
          }
        } else if (item.fetchError) {
          formattedResult += `   注意：详细内容获取失败（${item.fetchError}）\n`
        }
        formattedResult += '\n'
      })
    }
    
    return `用户问题：${userQuestion}\n\n我已经通过联网搜索并获取了详细网页内容：\n${formattedResult}\n请您作为茶园管理AI助手，基于以上搜索结果和详细网页内容为用户提供专业、准确的回答。请注意：\n1. 优先使用详细网页内容中的信息\n2. 整合多个来源的信息，提供全面的回答\n3. 如果不同来源信息有冲突，请指出并分析\n4. 提供实用的建议和具体的操作指导\n5. 引用具体的数据和事实支持您的回答`
  } else if (toolResult.type === 'webpage') {
    const data = toolResult.data
    formattedResult = `网页标题：${data.title || '未知'}\n网页链接：${data.url || '未知'}\n网页内容：${data.content || '无法获取内容'}`
    
    return `用户问题：${userQuestion}\n\n我已经为您获取了以下网页内容：\n${formattedResult}\n\n请您作为茶园管理AI助手，基于以上网页内容为用户提供专业分析和回答。请注意：\n1. 直接回答用户的问题\n2. 提取网页中的关键信息\n3. 如果内容与茶园管理相关，请结合专业知识给出建议\n4. 保持回答的自然流畅和专业性`
  }
  
  // 默认处理
  return `用户问题：${userQuestion}\n\n工具调用结果：${JSON.stringify(toolResult.data, null, 2)}\n\n请基于以上信息为用户提供专业回答。`
}

const callDeepSeekAPI = async (message) => {
  if (!message) {
    throw new Error('消息内容不能为空')
  }
  try {
    // 构建对话历史，严格限制长度以避免token超限
    const conversationHistory = messages.value
      .slice(-3) // 只取最近3条消息
      .filter(msg => msg.type === 'user' || msg.type === 'ai') // 排除工具消息
      .map(msg => ({
        role: msg.type === 'user' ? 'user' : 'assistant',
        content: msg.content.substring(0, 500) // 限制每条消息最多500字符
      }))
    
    // 添加当前消息
    conversationHistory.push({
      role: 'user',
      content: message
    })
    
    const response = await fetch('http://localhost:3000/api/ai-chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ 
        message: message,
        history: conversationHistory
      })
    })
    
    if (!response.ok) {
      throw new Error(`HTTP error! status: ${response.status}`)
    }
    
    const data = await response.json()
    return data.response
  } catch (error) {
    console.error('调用AI API失败:', error)
    throw error
  }
}

const stopThinking = () => {
  isThinking.value = false
}

const getTodaySummary = async () => {
  await sendMessage('请给我今日茶园管理总结')
}

const getPestAlert = async () => {
  await sendMessage('请检查当前病虫害预警信息')
}

const getProductionAdvice = async () => {
  await sendMessage('请提供生产管理建议')
}

const getWeatherInfo = async () => {
  await sendMessage('请提供天气信息和影响分析')
}

const useTemplate = (template) => {
  sendMessage(template.content)
  showTemplates.value = false
}











// 获取AI开场白
const getAIGreeting = async () => {
  try {
    const response = await fetch('http://localhost:3000/api/ai-greeting')
    if (response.ok) {
      const data = await response.json()
      return data.greeting || '您好！我是您的茶园智能助手，可以帮您分析茶园状况、提供管理建议、预警病虫害等。有什么需要帮助的吗？'
    }
  } catch (error) {
    console.error('获取AI开场白失败:', error)
  }
  return '您好！我是您的茶园智能助手，可以帮您分析茶园状况、提供管理建议、预警病虫害等。有什么需要帮助的吗？'
}

// 清空当前对话
const clearCurrentChat = async () => {
  messages.value = []
  localStorage.removeItem('ai_assistant_current_session')
  
  // 获取并添加AI开场白
  const greeting = await getAIGreeting()
  const welcomeMessage = {
    type: 'ai',
    content: greeting,
    timestamp: new Date()
  }
  messages.value.push(welcomeMessage)
  
  // 语音模式下自动播放TTS
  if (isVoiceModeEnabled.value) {
    nextTick(() => {
      triggerAutoTTS(0)
    })
  }
  
  scrollToBottom()
}



const loadChatHistory = (session) => {
  messages.value = [...session.messages]
  showHistory.value = false
  scrollToBottom()
}

const clearHistory = () => {
  chatHistory.value = []
  localStorage.removeItem('ai_assistant_history')
  // 同时清空当前对话
  messages.value = []
  localStorage.removeItem('ai_assistant_current_session')
}



// 保存当前对话会话
const saveChatSession = () => {
  if (messages.value.length > 0) {
    const currentSession = {
      id: Date.now(),
      title: messages.value[0]?.content?.substring(0, 30) + '...' || '新对话',
      messages: messages.value,
      timestamp: new Date().toISOString()
    }
    localStorage.setItem('ai_assistant_current_session', JSON.stringify(currentSession))
  }
}

// 加载当前对话会话
const loadCurrentSession = () => {
  const saved = localStorage.getItem('ai_assistant_current_session')
  if (saved) {
    try {
      const session = JSON.parse(saved)
      if (session.messages && Array.isArray(session.messages)) {
        messages.value = session.messages
        scrollToBottom()
      }
    } catch (error) {
      console.error('加载对话会话失败:', error)
    }
  }
}

const copyMessage = (message) => {
  navigator.clipboard.writeText(message.content)
}

const exportMessages = () => {
  const content = messages.value.map(msg => 
    `[${msg.type.toUpperCase()}] ${msg.content}`
  ).join('\n\n')
  
  const blob = new Blob([content], { type: 'text/plain' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `chat_export_${new Date().toISOString().split('T')[0]}.txt`
  a.click()
  URL.revokeObjectURL(url)
}

const toggleVoiceInput = () => {
  isVoiceActive.value = !isVoiceActive.value
}

const addEmoji = (emoji) => {
  currentInput.value += emoji
  showEmojiPicker.value = false
}

const toggleCustomization = () => {
  showCustomization.value = !showCustomization.value
}

const toggleVoiceMode = () => {
  isVoiceModeEnabled.value = !isVoiceModeEnabled.value
  console.log('语音模式:', isVoiceModeEnabled.value ? '已开启' : '已关闭')
}

// 语音模式下自动播放TTS
const triggerAutoTTS = async (messageIndex) => {
  if (!chatMessagesRef.value) {
    console.warn('ChatMessages组件引用不存在')
    return
  }
  
  try {
    const message = messages.value[messageIndex]
    if (message && message.type === 'ai' && message.content) {
      // 延迟一小段时间确保DOM更新完成
      setTimeout(() => {
        // 定义播放完成后的回调函数
        const onPlaybackComplete = () => {
          // TTS播放完成后，在语音模式下自动开始录音
          if (isVoiceModeEnabled.value && chatInputRef.value) {
            setTimeout(() => {
              chatInputRef.value.startAutoListening()
            }, 1000) // 延迟1秒后开始录音，给用户一点反应时间
          }
        }
        
        chatMessagesRef.value.playTTS(message.content, messageIndex, onPlaybackComplete)
      }, 500)
    }
  } catch (error) {
    console.error('自动播放TTS失败:', error)
  }
}

const toggleMCPPanel = () => {
  showMCPPanel.value = !showMCPPanel.value
}

const handleMCPToolResult = (result) => {
  if (result.sendToChat && result.message) {
    // 直接发送到聊天
    sendMessage(result.message)
  } else {
    // 添加工具调用结果到消息
    const toolResultMessage = {
      type: 'ai',
      content: `MCP工具调用结果：\n${typeof result === 'string' ? result : JSON.stringify(result, null, 2)}`,
      timestamp: new Date()
    }
    messages.value.push(toolResultMessage)
    
    // 语音模式下自动播放TTS
    if (isVoiceModeEnabled.value) {
      nextTick(() => {
        triggerAutoTTS(messages.value.length - 1)
      })
    }
    
    scrollToBottom()
  }
}



const selectCharacter = (character) => {
  currentCharacter.value = character
  saveCustomSettings()
}

const updateCharacterSize = (size) => {
  characterSize.value = size
  saveCustomSettings()
}

const updateAnimationSetting = (enabled) => {
  enableAnimation.value = enabled
  saveCustomSettings()
}

const updateAnimationSpeed = (speed) => {
  animationSpeed.value = speed
  saveCustomSettings()
}

const updateChatOpacity = (opacity) => {
  chatOpacity.value = parseFloat(opacity)
  saveCustomSettings()
}

const updateInterfaceWidth = (width) => {
  interfaceWidth.value = width
  saveCustomSettings()
}

const updateInterfaceHeight = (height) => {
  interfaceHeight.value = height
  saveCustomSettings()
}

const resetInterfaceSize = () => {
  interfaceWidth.value = 420
  interfaceHeight.value = 600
  saveCustomSettings()
}

const triggerFileUpload = () => {
  fileInput.value?.click()
}

const handleCharacterUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    const reader = new FileReader()
    reader.onload = (e) => {
      const newCharacter = {
        id: Date.now(),
        name: '自定义形象',
        type: 'image',
        src: e.target.result
      }
      characterOptions.value.push(newCharacter)
      selectCharacter(newCharacter)
    }
    reader.readAsDataURL(file)
  }
}

const saveCustomSettings = () => {
  const settings = {
    currentCharacter: currentCharacter.value,
    characterSize: characterSize.value,
    enableAnimation: enableAnimation.value,
    animationSpeed: animationSpeed.value,
    chatOpacity: chatOpacity.value,
    interfaceWidth: interfaceWidth.value,
    interfaceHeight: interfaceHeight.value,
    position: { x: position.x, y: position.y }
  }
  localStorage.setItem('ai_assistant_settings', JSON.stringify(settings))
}

const loadCustomSettings = () => {
  const saved = localStorage.getItem('ai_assistant_settings')
  if (saved) {
    const settings = JSON.parse(saved)
    currentCharacter.value = settings.currentCharacter || currentCharacter.value
    characterSize.value = settings.characterSize || characterSize.value
    enableAnimation.value = settings.enableAnimation ?? enableAnimation.value
    animationSpeed.value = settings.animationSpeed || animationSpeed.value
    chatOpacity.value = settings.chatOpacity || chatOpacity.value
    interfaceWidth.value = settings.interfaceWidth || interfaceWidth.value
    interfaceHeight.value = settings.interfaceHeight || interfaceHeight.value
    
    // 加载保存的位置
    if (settings.position) {
      position.x = settings.position.x
      position.y = settings.position.y
    }
  }
}

// 处理快捷聊天点击
const handleQuickChat = (question) => {
  // 将问题填充到输入框
  if (chatInputRef.value) {
    chatInputRef.value.setInputValue(question)
  }
  
  // 自动发送消息
  nextTick(() => {
    sendMessage(question)
  })
}

// 生命周期
onMounted(async () => {
  loadCustomSettings()
  
  // 加载当前对话会话
  loadCurrentSession()
  
  // 如果没有历史对话，添加AI开场白
  if (messages.value.length === 0) {
    const greeting = await getAIGreeting()
    messages.value.push({
      type: 'ai',
      content: greeting,
      timestamp: new Date()
    })
  }
  
  // 点击外部关闭面板
  document.addEventListener('click', (e) => {
    if (!e.target.closest('.ai-assistant')) {
      showCustomization.value = false
      showEmojiPicker.value = false
    }
  })
})

onUnmounted(() => {
  document.removeEventListener('mousemove', drag)
  document.removeEventListener('mouseup', stopDrag)
})
</script>

<style lang="scss" scoped>
.ai-assistant {
  position: fixed;
  z-index: 9999;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 
    0 20px 60px rgba(0, 100, 84, 0.15),
    0 8px 32px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(24px) saturate(180%);
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.25) 0%, 
    rgba(255, 255, 255, 0.1) 50%,
    rgba(0, 100, 84, 0.05) 100%);
  border: 1px solid rgba(255, 255, 255, 0.3);
  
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
    pointer-events: none;
    opacity: 0;
    transition: opacity 0.3s ease;
  }
  
  &:hover::before {
    opacity: 1;
  }
  
  &.dragging {
    cursor: grabbing;
    transform: scale(1.08) rotate(2deg);
    box-shadow: 
      0 30px 80px rgba(0, 100, 84, 0.25),
      0 15px 50px rgba(0, 0, 0, 0.2),
      0 0 0 1px rgba(255, 255, 255, 0.2);
    
    &::before {
      opacity: 1;
    }
  }
  
  &.expanded {
    cursor: default;
    border-radius: 20px;
    transition: width 0.3s ease, height 0.3s ease;
    
    &::before {
      opacity: 0.7;
    }
  }
}

.chat-container {
  width: 100%;
  height: 100%;
  display: flex;
  position: relative;
  
  &.with-mcp-panel {
    .chat-panel {
      width: calc(100% - 350px);
    }
  }
}

.chat-panel {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 1;
  transition: width 0.3s ease;
  overflow: hidden;
  
  .chat-header {
    background: linear-gradient(135deg, 
      rgba(255, 255, 255, 0.2) 0%, 
      rgba(255, 255, 255, 0.1) 100%);
    padding: 12px 8px 12px 16px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.15);
    backdrop-filter: blur(10px);
    position: relative;
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .header-top {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .close-btn {
        background: rgba(231, 76, 60, 0.15);
        border: 1px solid rgba(231, 76, 60, 0.3);
        color: #e74c3c;
        cursor: pointer;
        padding: 6px 8px;
        border-radius: 6px;
        font-size: 12px;
        transition: all 0.3s ease;
        display: flex;
        align-items: center;
        justify-content: center;
        min-width: 32px;
        height: 28px;
        
        &:hover {
          background: rgba(231, 76, 60, 0.25);
          transform: scale(1.05);
          box-shadow: 0 4px 12px rgba(231, 76, 60, 0.2);
        }
      }
    }
    
    &::before {
      content: '';
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      height: 1px;
      background: linear-gradient(90deg, 
        transparent 0%, 
        rgba(0, 164, 133, 0.5) 50%, 
        transparent 100%);
    }
    
    .title {
      font-weight: 700;
      background: linear-gradient(135deg, #006454 0%, #00a085 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      font-size: 16px;
      letter-spacing: 0.3px;
      text-shadow: 0 2px 4px rgba(0, 100, 84, 0.1);
      white-space: nowrap;
      flex-shrink: 0;
    }
    
    .header-actions {
      display: flex;
      gap: 6px;
      flex-wrap: wrap;
      align-items: center;
      justify-content: flex-start;
      
      button {
          background: rgba(255, 255, 255, 0.15);
          border: none;
          color: #006454;
          cursor: pointer;
          padding: 6px 12px;
          border-radius: 8px;
          font-size: 11px;
          font-weight: 500;
          transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
          display: flex;
          align-items: center;
          gap: 6px;
          backdrop-filter: blur(10px);
          border: 1px solid rgba(255, 255, 255, 0.2);
          position: relative;
          overflow: hidden;
          white-space: nowrap;
          min-height: 32px;
          
          span {
            font-size: 11px;
            font-weight: 500;
          }
          
          i {
            font-size: 12px;
            flex-shrink: 0;
          }
        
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
        
        &:hover:not(:disabled) {
          background: rgba(0, 100, 84, 0.25);
          transform: translateY(-2px) scale(1.05);
          box-shadow: 0 8px 25px rgba(0, 100, 84, 0.2);
          border-color: rgba(0, 164, 133, 0.3);
          
          &::before {
            left: 100%;
          }
        }
        
        &:active {
          transform: translateY(0) scale(0.98);
        }
        
        &:disabled {
          opacity: 0.4;
          cursor: not-allowed;
          transform: none;
        }
        
        &.stop-btn {
          background: rgba(231, 76, 60, 0.2);
          color: #e74c3c;
          border-color: rgba(231, 76, 60, 0.3);
          
          &:hover {
            background: rgba(231, 76, 60, 0.35);
            box-shadow: 0 8px 25px rgba(231, 76, 60, 0.2);
            border-color: rgba(231, 76, 60, 0.5);
          }
        }
        
        &.mcp-btn {
          &.active {
            background: rgba(0, 100, 84, 0.25);
            border-color: rgba(0, 164, 133, 0.4);
            box-shadow: 0 4px 15px rgba(0, 100, 84, 0.15);
            color: #00a085;
          }
        }
        
        &.tools-toggle-btn {
          &.collapsed {
            background: rgba(0, 100, 84, 0.25);
            border-color: rgba(0, 164, 133, 0.4);
            box-shadow: 0 4px 15px rgba(0, 100, 84, 0.15);
          }
        }
        
        &.voice-mode-btn {
          &.active {
            background: rgba(76, 175, 80, 0.25);
            border-color: rgba(76, 175, 80, 0.4);
            box-shadow: 0 4px 15px rgba(76, 175, 80, 0.15);
            color: #4caf50;
            
            i {
              animation: pulse 2s infinite;
            }
          }
          
          &:hover:not(.active) {
            background: rgba(76, 175, 80, 0.15);
            border-color: rgba(76, 175, 80, 0.3);
            color: #4caf50;
          }
        }
        
        &.mcp-btn {
          &.active {
            background: rgba(0, 100, 84, 0.25);
            border-color: rgba(0, 164, 133, 0.4);
            box-shadow: 0 4px 15px rgba(0, 100, 84, 0.15);
          }
        }
        
        i {
          font-size: 14px;
          transition: transform 0.3s ease;
        }
        
        &:hover i {
          transform: scale(1.1);
        }
        
        &.close-btn {
          position: absolute;
          top: 8px;
          right: 8px;
          background: rgba(231, 76, 60, 0.15);
          color: #e74c3c;
          border-color: rgba(231, 76, 60, 0.2);
          z-index: 10;
          
          &:hover {
            background: rgba(231, 76, 60, 0.25);
            box-shadow: 0 4px 12px rgba(231, 76, 60, 0.2);
            border-color: rgba(231, 76, 60, 0.4);
          }
        }
      }
    }
  }
  
  .messages-wrapper {
    flex: 1;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  
  .chat-input-wrapper {
    position: relative;
    z-index: 1001;
    margin-top: auto;
    flex-shrink: 0;
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}
</style>