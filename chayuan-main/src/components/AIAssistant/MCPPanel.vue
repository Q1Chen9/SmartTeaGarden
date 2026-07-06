<template>
  <div class="mcp-panel" v-show="visible">
    <div class="mcp-header">
      <h3><i class="fas fa-plug"></i> MCP 服务器连接</h3>
      <button @click="$emit('close')" class="close-btn">
        <i class="fas fa-times"></i>
      </button>
    </div>
    
    <div class="mcp-content">
      <!-- 服务器状态 -->
      <div class="server-status">
        <div class="status-indicator" :class="{ connected: isConnected, connecting: isConnecting }">
          <i class="fas fa-circle"></i>
          <span>{{ serverStatus }}</span>
        </div>
        
        <div class="server-info" v-if="isConnected">
          <p><strong>服务器:</strong> {{ selectedServer }}</p>
          <p><strong>工具数量:</strong> {{ availableTools.length }}</p>
        </div>
      </div>
      
      <!-- 服务器选择 -->
      <div class="server-selection">
        <div class="server-options">
          <button 
            @click="selectServer('bing-cn-mcp')" 
            :class="{ active: selectedServer === 'bing-cn-mcp' }"
            class="server-option"
          >
            <i class="fas fa-search"></i>
            <span>Bing搜索</span>
          </button>
          <button 
            @click="selectServer('playwright')" 
            :class="{ active: selectedServer === 'playwright' }"
            class="server-option"
          >
            <i class="fas fa-globe"></i>
            <span>浏览器自动化</span>
          </button>
        </div>
      </div>
      
      <!-- 连接控制 -->
      <div class="connection-controls">
        <button 
          @click="toggleConnection" 
          :disabled="isConnecting"
          class="connection-btn"
          :class="{ connected: isConnected, connecting: isConnecting }"
        >
          <i class="fas" :class="{
            'fa-play': !isConnected && !isConnecting,
            'fa-stop': isConnected && !isConnecting,
            'fa-spinner fa-spin': isConnecting
          }"></i>
          {{ connectionButtonText }}
        </button>
      </div>
      
      <!-- 可用工具列表 -->
      <div class="tools-section" v-if="isConnected">
        <div class="tools-header" @click="toggleToolsExpanded">
          <h4><i class="fas fa-tools"></i> 可用工具</h4>
          <button class="toggle-btn" :class="{ expanded: isToolsExpanded }">
            <i class="fas fa-chevron-down"></i>
          </button>
        </div>
        <div class="tools-list" v-show="isToolsExpanded">
          <div 
            v-for="tool in availableTools" 
            :key="tool.name"
            class="tool-item"
            @click="selectTool(tool)"
            :class="{ selected: selectedTool?.name === tool.name }"
          >
            <div class="tool-icon">
              <i class="fas fa-search" v-if="tool.name === 'bing_search'"></i>
              <i class="fas fa-globe" v-else-if="tool.name === 'fetch_webpage'"></i>
              <i class="fas fa-cog" v-else></i>
            </div>
            <div class="tool-info">
              <h5>{{ tool.name }}</h5>
              <p>{{ tool.description }}</p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 工具调用界面 -->
      <div class="tool-call-section" v-if="selectedTool && isToolsExpanded">
        <h4><i class="fas fa-play-circle"></i> 调用工具: {{ selectedTool.name }}</h4>
        
        <!-- bing_search 工具参数 -->
        <div v-if="selectedTool.name === 'bing_search'" class="tool-params">
          <div class="param-group">
            <label>搜索关键词:</label>
            <input 
              v-model="searchQuery" 
              type="text" 
              placeholder="输入搜索关键词"
              @keyup.enter="callTool"
            />
          </div>
          <div class="param-group">
            <label>结果数量:</label>
            <select v-model="numResults">
              <option value="3">3</option>
              <option value="5">5</option>
              <option value="10">10</option>
            </select>
          </div>
        </div>
        
        <!-- fetch_webpage 工具参数 -->
        <div v-if="selectedTool.name === 'fetch_webpage'" class="tool-params">
          <div class="param-group">
            <label>结果ID:</label>
            <input 
              v-model="resultId" 
              type="text" 
              placeholder="输入搜索结果ID"
              @keyup.enter="callTool"
            />
          </div>
        </div>
        
        <!-- playwright 工具参数 -->
        <div v-if="selectedTool.name.includes('screenshot') || selectedTool.name.includes('navigate')" class="tool-params">
          <div class="param-group">
            <label>目标URL:</label>
            <input 
              v-model="playwrightUrl" 
              type="text" 
              placeholder="输入要访问的网页URL"
              @keyup.enter="callTool"
            />
          </div>
        </div>
        
        <div v-if="selectedTool.name.includes('click') || selectedTool.name.includes('type')" class="tool-params">
          <div class="param-group">
            <label>选择器:</label>
            <input 
              v-model="playwrightSelector" 
              type="text" 
              placeholder="输入CSS选择器"
              @keyup.enter="callTool"
            />
          </div>
          <div class="param-group" v-if="selectedTool.name.includes('type')">
            <label>输入文本:</label>
            <input 
              v-model="playwrightText" 
              type="text" 
              placeholder="要输入的文本"
              @keyup.enter="callTool"
            />
          </div>
        </div>
        
        <button 
          @click="callTool" 
          :disabled="isCallingTool || !canCallTool"
          class="call-tool-btn"
        >
          <i class="fas" :class="{
            'fa-play': !isCallingTool,
            'fa-spinner fa-spin': isCallingTool
          }"></i>
          {{ isCallingTool ? '调用中...' : '调用工具' }}
        </button>
      </div>
      
      <!-- 调用结果 -->
      <div class="tool-result" v-if="toolResult">
        <div class="result-header">
          <h4><i class="fas fa-clipboard-list"></i> 调用结果</h4>
          <div class="result-meta">
            <span class="result-type">{{ getResultType(toolResult) }}</span>
            <span class="result-count" v-if="toolResult.results">{{ toolResult.results.length }} 条结果</span>
          </div>
        </div>
        
        <div class="result-content">
          <!-- 搜索结果展示 -->
          <div v-if="toolResult.results" class="search-results">
            <div class="results-summary">
              <i class="fas fa-search"></i>
              <span>找到 {{ toolResult.results.length }} 个相关结果</span>
            </div>
            
            <div 
              v-for="(result, index) in toolResult.results" 
              :key="index"
              class="search-result-item"
            >
              <div class="result-index">{{ index + 1 }}</div>
              <div class="result-main">
                <h5 class="result-title">
                  <i class="fas fa-link"></i>
                  {{ result.title }}
                </h5>
                <div class="result-url">
                  <i class="fas fa-globe"></i>
                  <a :href="result.url" target="_blank">{{ formatUrl(result.url) }}</a>
                </div>
                <div class="result-snippet" v-if="result.snippet">
                  <i class="fas fa-quote-left"></i>
                  <p>{{ result.snippet }}</p>
                </div>
                <div class="result-actions">
                  <button 
                    @click="copyResultItem(result)"
                    class="copy-item-btn"
                  >
                    <i class="fas fa-copy"></i>
                    复制
                  </button>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 内容展示区域 -->
          <div class="content-display">
            <!-- 网页内容展示 -->
            <div v-if="toolResult.content" class="content-section webpage-content">
              <div class="section-header">
                <div class="header-left">
                  <i class="fas fa-file-alt"></i>
                  <span class="section-title">网页内容</span>
                </div>
                <div class="header-right">
                  <span class="content-length">{{ formatContentLength(toolResult.content) }}</span>
                </div>
              </div>
              <div class="section-body">
                <div class="formatted-content">
                  <div class="content-preview">{{ formatContent(toolResult.content) }}</div>
                  <div v-if="isContentTruncated(toolResult.content)" class="content-expand">
                    <button @click="toggleContentExpansion" class="expand-btn">
                      <i class="fas fa-chevron-down"></i>
                      <span>显示完整内容</span>
                    </button>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 纯文本结果 -->
            <div v-else-if="typeof toolResult === 'string'" class="content-section text-result">
              <div class="section-header">
                <div class="header-left">
                  <i class="fas fa-align-left"></i>
                  <span class="section-title">文本结果</span>
                </div>
                <div class="header-right">
                  <span class="content-length">{{ formatContentLength(toolResult) }}</span>
                </div>
              </div>
              <div class="section-body">
                <div class="formatted-content">
                  <div class="text-lines">{{ formatTextContent(toolResult) }}</div>
                </div>
              </div>
            </div>
            
            <!-- JSON数据展示 -->
            <div v-else class="content-section json-result">
              <div class="section-header">
                <div class="header-left">
                  <i class="fas fa-code"></i>
                  <span class="section-title">结构化数据</span>
                </div>
                <div class="header-right">
                  <span class="data-type">JSON</span>
                </div>
              </div>
              <div class="section-body">
                <div class="formatted-content">
                  <pre class="json-display">{{ formatJsonContent(toolResult) }}</pre>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="result-actions">
          <button @click="copyResult" class="copy-btn">
            <i class="fas fa-copy"></i>
            复制结果
          </button>
          <button @click="sendToChat" class="send-chat-btn">
            <i class="fas fa-paper-plane"></i>
            发送到聊天
          </button>
        </div>
      </div>
      
      <!-- 错误信息 -->
      <div class="error-message" v-if="errorMessage">
        <i class="fas fa-exclamation-triangle"></i>
        {{ errorMessage }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['close', 'tool-result'])

// 响应式数据
const selectedServer = ref('bing-cn-mcp')
const isConnected = ref(false)
const isConnecting = ref(false)
const availableTools = ref([])
const selectedTool = ref(null)
const toolResult = ref(null)
const errorMessage = ref('')
const isToolsExpanded = ref(true)
const isCallingTool = ref(false)
const isContentExpanded = ref(false)

// 工具参数
const searchQuery = ref('')
const numResults = ref(5)
const resultId = ref('')
const playwrightUrl = ref('')
const playwrightSelector = ref('')
const playwrightText = ref('')

// 切换工具列表展开状态
const toggleToolsExpanded = () => {
  isToolsExpanded.value = !isToolsExpanded.value
}

// 内容格式化相关方法
const formatContentLength = (content) => {
  if (!content) return '0 字符'
  const length = content.length
  if (length < 1000) return `${length} 字符`
  if (length < 1000000) return `${(length / 1000).toFixed(1)}K 字符`
  return `${(length / 1000000).toFixed(1)}M 字符`
}

const formatContent = (content) => {
  if (!content) return ''
  if (isContentExpanded.value) return content
  return content.length > 500 ? content.substring(0, 500) + '...' : content
}

const formatTextContent = (text) => {
  if (!text) return ''
  // 按行分割并格式化
  const lines = text.split('\n')
  return lines.map(line => line.trim()).filter(line => line.length > 0).join('\n')
}

const formatJsonContent = (data) => {
  try {
    return JSON.stringify(data, null, 2)
  } catch (error) {
    return String(data)
  }
}

const isContentTruncated = (content) => {
  return content && content.length > 500 && !isContentExpanded.value
}

const toggleContentExpansion = () => {
  isContentExpanded.value = !isContentExpanded.value
}

// 计算属性
const serverStatus = computed(() => {
  if (isConnecting.value) return '连接中...'
  if (isConnected.value) return '已连接'
  return '未连接'
})

const connectionButtonText = computed(() => {
  if (isConnecting.value) return '连接中...'
  if (isConnected.value) return '断开连接'
  return '启动服务器'
})

const canCallTool = computed(() => {
  if (!selectedTool.value) return false
  if (selectedTool.value.name === 'bing_search') {
    return searchQuery.value.trim() !== ''
  }
  if (selectedTool.value.name === 'fetch_webpage') {
    return resultId.value.trim() !== ''
  }
  if (selectedTool.value.name.includes('screenshot') || selectedTool.value.name.includes('navigate')) {
    return playwrightUrl.value.trim() !== ''
  }
  if (selectedTool.value.name.includes('click')) {
    return playwrightSelector.value.trim() !== ''
  }
  if (selectedTool.value.name.includes('type')) {
    return playwrightSelector.value.trim() !== '' && playwrightText.value.trim() !== ''
  }
  return false
})

// 方法
const selectServer = (serverType) => {
  if (isConnected.value) {
    // 如果已连接，先断开
    disconnectServer()
  }
  selectedServer.value = serverType
  selectedTool.value = null
  toolResult.value = null
  errorMessage.value = ''
}

const toggleConnection = async () => {
  if (isConnected.value) {
    await disconnectServer()
  } else {
    await connectServer()
  }
}

const connectServer = async () => {
  isConnecting.value = true
  errorMessage.value = ''
  
  try {
    let endpoint = 'http://localhost:3000/api/mcp/connect'
    let requestBody = {}
    
    if (selectedServer.value === 'playwright') {
      endpoint = 'http://localhost:3000/api/mcp/connect-playwright'
      requestBody = {
        serverType: 'playwright'
      }
    } else {
      // bing-cn-mcp 服务器
      requestBody = {
        //连接到指定的服务名称
        serverName: 'bing-cn-mcp',
        //启动命令
        command:'npx',
        //启动参数
        args:['bing-cn-mcp']
      }
    }
    
    const response = await fetch(endpoint, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(requestBody)
    })
    
    if (response.ok) {
      const data = await response.json()
      isConnected.value = true
      availableTools.value = data.tools || []
    } else {
      const errorData = await response.json()
      throw new Error(errorData.error || '连接失败')
    }
  } catch (error) {
    console.error('MCP服务器连接失败:', error)
    errorMessage.value = '连接失败: ' + error.message
  } finally {
    isConnecting.value = false
  }
}

const disconnectServer = async () => {
  try {
    await fetch('http://localhost:3000/api/mcp/disconnect', {
      method: 'POST'
    })
  } catch (error) {
    console.error('断开连接失败:', error)
  }
  
  isConnected.value = false
  availableTools.value = []
  selectedTool.value = null
  toolResult.value = null
  errorMessage.value = ''
}

const selectTool = (tool) => {
  selectedTool.value = tool
  toolResult.value = null
  errorMessage.value = ''
  
  // 重置参数
  searchQuery.value = ''
  resultId.value = ''
  playwrightUrl.value = ''
  playwrightSelector.value = ''
  playwrightText.value = ''
}

const callTool = async () => {
  if (!canCallTool.value) return
  
  isCallingTool.value = true
  errorMessage.value = ''
  
  try {
    let params = {}
    
    if (selectedTool.value.name === 'bing_search') {
      params = {
        query: searchQuery.value.trim(),
        num_results: parseInt(numResults.value)
      }
    } else if (selectedTool.value.name === 'fetch_webpage') {
      params = {
        result_id: resultId.value.trim()
      }
    } else if (selectedTool.value.name.includes('screenshot') || selectedTool.value.name.includes('navigate')) {
      params = {
        url: playwrightUrl.value.trim()
      }
    } else if (selectedTool.value.name.includes('click')) {
      params = {
        selector: playwrightSelector.value.trim()
      }
    } else if (selectedTool.value.name.includes('type')) {
      params = {
        selector: playwrightSelector.value.trim(),
        text: playwrightText.value.trim()
      }
    }
    
    const response = await fetch('http://localhost:3000/api/mcp/call-tool', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        toolName: selectedTool.value.name,
        params: params
      })
    })
    
    if (response.ok) {
      const result = await response.json()
      toolResult.value = result
      emit('tool-result', result)
    } else {
      throw new Error('工具调用失败')
    }
  } catch (error) {
    console.error('工具调用失败:', error)
    errorMessage.value = '工具调用失败: ' + error.message
  } finally {
    isCallingTool.value = false
  }
}



const copyResult = () => {
  const text = typeof toolResult.value === 'string' 
    ? toolResult.value 
    : JSON.stringify(toolResult.value, null, 2)
  navigator.clipboard.writeText(text)
}

const sendToChat = () => {
  let message = ''
  
  if (toolResult.value.results && Array.isArray(toolResult.value.results)) {
    message = `搜索结果：\n`
    toolResult.value.results.forEach((item, index) => {
      message += `${index + 1}. ${item.title}\n${item.url}\n${item.snippet || ''}\n\n`
    })
  } else {
    message = typeof toolResult.value === 'string' 
      ? toolResult.value 
      : JSON.stringify(toolResult.value, null, 2)
  }
  
  emit('tool-result', { message, sendToChat: true })
}

// 获取结果类型
const getResultType = (result) => {
  if (result.results) return '搜索结果'
  if (result.content) return '网页内容'
  if (typeof result === 'string') return '文本结果'
  return '结构化数据'
}

// 格式化URL显示
const formatUrl = (url) => {
  try {
    const urlObj = new URL(url)
    return urlObj.hostname + (urlObj.pathname !== '/' ? urlObj.pathname : '')
  } catch {
    return url
  }
}

// 复制单个结果项
const copyResultItem = (result) => {
  const text = `${result.title}\n${result.url}\n${result.snippet || ''}`
  navigator.clipboard.writeText(text)
}

// 监听面板显示状态
watch(() => props.visible, (newVal) => {
  if (!newVal) {
    // 面板关闭时重置状态
    selectedTool.value = null
    toolResult.value = null
    errorMessage.value = ''
  }
})
</script>

<style lang="scss" scoped>
.mcp-panel {
  position: relative;
  width: 350px;
  height: 100%;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-left: 1px solid rgba(0, 0, 0, 0.1);
  border-radius: 0 24px 24px 0;
  overflow: hidden;
  z-index: 1;
  flex-shrink: 0;
  
  .mcp-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    background: linear-gradient(135deg, #00a085 0%, #4caf50 100%);
    color: white;
    
    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      
      i {
        margin-right: 8px;
      }
    }
    
    .close-btn {
      background: none;
      border: none;
      color: white;
      font-size: 16px;
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;
      transition: background-color 0.2s;
      
      &:hover {
        background: rgba(255, 255, 255, 0.2);
      }
    }
  }
  
  .mcp-content {
    padding: 20px;
    height: calc(100% - 60px);
    overflow-y: auto;
    
    .server-status {
      margin-bottom: 12px;
      
      .status-indicator {
        display: flex;
        align-items: center;
        margin-bottom: 6px;
        
        i {
          margin-right: 8px;
          color: #f44336; // 默认未连接状态为红色
        }
        
        &.connecting i {
          color: #ff9800;
          animation: pulse 1.5s infinite;
        }
        
        &.connected i {
          color: #4caf50; // 连接成功为绿色
        }
        
        span {
          font-weight: 600;
          color: #000; // 黑色字体
        }
      }
      
      .server-info {
        background: #f5f5f5;
        padding: 6px;
        border-radius: 8px;
        font-size: 14px;
        color: #000; // 黑色字体
        
        p {
          margin: 4px 0;
        }
      }
    }
    
    .server-selection {
      margin-bottom: 16px;
      
      .server-options {
        display: flex;
        gap: 8px;
        
        .server-option {
          flex: 1;
          padding: 10px 12px;
          border: 2px solid #e0e0e0;
          border-radius: 8px;
          background: white;
          color: #666;
          font-size: 12px;
          font-weight: 500;
          cursor: pointer;
          transition: all 0.3s;
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          
          &:hover {
            border-color: #00a085;
            color: #00a085;
          }
          
          &.active {
            border-color: #00a085;
            background: rgba(0, 160, 133, 0.1);
            color: #00a085;
          }
          
          i {
            font-size: 16px;
          }
          
          span {
            font-size: 11px;
          }
        }
      }
    }
    
    .connection-controls {
      margin-bottom: 20px;
      
      .connection-btn {
        width: 100%;
        padding: 12px;
        border: none;
        border-radius: 8px;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.3s;
        background: #00a085;
        color: white;
        
        &:hover:not(:disabled) {
          background: #008a73;
        }
        
        &:disabled {
          opacity: 0.6;
          cursor: not-allowed;
        }
        
        &.connected {
          background: #f44336;
          
          &:hover:not(:disabled) {
            background: #d32f2f;
          }
        }
        
        i {
          margin-right: 8px;
        }
      }
    }
    
    .tools-section {
      margin-bottom: 20px;
      
      .tools-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        cursor: pointer;
        padding: 8px 0;
        border-radius: 6px;
        transition: background-color 0.2s;
        
        &:hover {
          background: rgba(0, 164, 133, 0.05);
        }
        
        h4 {
          margin: 0;
          font-size: 14px;
          color: #666;
          
          i {
            margin-right: 8px;
          }
        }
        
        .toggle-btn {
          background: none;
          border: none;
          color: #666;
          cursor: pointer;
          padding: 4px;
          border-radius: 4px;
          transition: all 0.3s ease;
          
          i {
            font-size: 12px;
            transition: transform 0.3s ease;
          }
          
          &.expanded i {
            transform: rotate(180deg);
          }
          
          &:hover {
            background: rgba(0, 164, 133, 0.1);
            color: #00a085;
          }
        }
      }
      
      .tools-list {
        transition: all 0.3s ease;
        .tool-item {
          display: flex;
          align-items: center;
          padding: 12px;
          border: 1px solid #e0e0e0;
          border-radius: 8px;
          margin-bottom: 8px;
          cursor: pointer;
          transition: all 0.2s;
          
          &:hover {
            border-color: #00a085;
            background: #f8f9fa;
          }
          
          &.selected {
            border-color: #00a085;
            background: rgba(0, 160, 133, 0.1);
          }
          
          .tool-icon {
            width: 32px;
            height: 32px;
            display: flex;
            align-items: center;
            justify-content: center;
            background: #00a085;
            color: white;
            border-radius: 6px;
            margin-right: 12px;
            
            i {
              font-size: 14px;
            }
          }
          
          .tool-info {
            flex: 1;
            
            h5 {
              margin: 0 0 4px 0;
              font-size: 14px;
              font-weight: 600;
              color: black;
            }
            
            p {
              margin: 0;
              font-size: 12px;
              color: #666;
              line-height: 1.4;
            }
          }
        }
      }
    }
    
    .tool-call-section {
      margin-bottom: 20px;
      
      h4 {
        margin: 0 0 12px 0;
        font-size: 14px;
        color: #666;
        
        i {
          margin-right: 8px;
        }
      }
      
      .tool-params {
        margin-bottom: 16px;
        
        .param-group {
          margin-bottom: 12px;
          
          label {
            display: block;
            margin-bottom: 4px;
            font-size: 12px;
            font-weight: 500;
            color: #333;
          }
          
          input, select {
            width: 100%;
            padding: 8px 12px;
            border: 1px solid #ddd;
            border-radius: 6px;
            font-size: 14px;
            
            &:focus {
              outline: none;
              border-color: #00a085;
            }
          }
        }
      }
      
      .call-tool-btn {
        width: 100%;
        padding: 10px;
        border: none;
        border-radius: 6px;
        background: #4caf50;
        color: white;
        font-size: 14px;
        font-weight: 500;
        cursor: pointer;
        transition: background-color 0.2s;
        
        &:hover:not(:disabled) {
          background: #45a049;
        }
        
        &:disabled {
          opacity: 0.6;
          cursor: not-allowed;
        }
        
        i {
          margin-right: 8px;
        }
      }
    }
    
    .tool-result {
      margin-bottom: 20px;
      
      .result-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
        
        h4 {
          margin: 0;
          color: #333;
          font-size: 14px;
          
          i {
            margin-right: 8px;
            color: #00a085;
          }
        }
        
        .result-meta {
          display: flex;
          gap: 8px;
          
          .result-type {
            background: #00a085;
            color: white;
            padding: 2px 8px;
            border-radius: 12px;
            font-size: 10px;
            font-weight: 500;
          }
          
          .result-count {
            background: #f0f0f0;
            color: #666;
            padding: 2px 8px;
            border-radius: 12px;
            font-size: 10px;
          }
        }
      }
      
      .result-content {
        background: #f8f9fa;
        border: 1px solid #e9ecef;
        border-radius: 8px;
        padding: 16px;
        margin-bottom: 12px;
        max-height: 400px;
        overflow-y: auto;
        color: black;
        
        pre {
          margin: 0;
          font-size: 12px;
          line-height: 1.4;
          white-space: pre-wrap;
          word-break: break-word;
        }
        
        .search-results {
          .results-summary {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 16px;
            padding: 8px 12px;
            background: #e3f2fd;
            border-radius: 6px;
            font-size: 12px;
            color: #1976d2;
            
            i {
              color: #1976d2;
            }
          }
          
          .search-result-item {
            display: flex;
            background: white;
            border: 1px solid #e9ecef;
            border-radius: 8px;
            padding: 16px;
            margin-bottom: 16px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.05);
            transition: box-shadow 0.2s;
            
            &:hover {
              box-shadow: 0 4px 8px rgba(0,0,0,0.1);
            }
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .result-index {
              flex-shrink: 0;
              width: 24px;
              height: 24px;
              background: #00a085;
              color: white;
              border-radius: 50%;
              display: flex;
              align-items: center;
              justify-content: center;
              font-size: 11px;
              font-weight: 600;
              margin-right: 12px;
            }
            
            .result-main {
              flex: 1;
              
              .result-title {
                margin: 0 0 8px 0;
                color: #333;
                font-size: 13px;
                font-weight: 600;
                line-height: 1.3;
                display: flex;
                align-items: center;
                gap: 6px;
                
                i {
                  color: #00a085;
                  font-size: 11px;
                }
              }
              
              .result-url {
                margin: 0 0 8px 0;
                font-size: 11px;
                color: #666;
                display: flex;
                align-items: center;
                gap: 6px;
                
                i {
                  color: #999;
                }
                
                a {
                  color: #1976d2;
                  text-decoration: none;
                  
                  &:hover {
                    text-decoration: underline;
                  }
                }
              }
              
              .result-snippet {
                margin: 0 0 12px 0;
                
                i {
                  color: #999;
                  margin-right: 6px;
                  font-size: 10px;
                }
                
                p {
                  margin: 0;
                  font-size: 12px;
                  color: #555;
                  line-height: 1.4;
                  padding-left: 16px;
                }
              }
              
              .result-actions {
                display: flex;
                gap: 8px;
                
                button {
                  border: none;
                  padding: 6px 12px;
                  border-radius: 4px;
                  font-size: 11px;
                  cursor: pointer;
                  transition: all 0.2s;
                  display: flex;
                  align-items: center;
                  gap: 4px;
                  
                  &:disabled {
                    opacity: 0.6;
                    cursor: not-allowed;
                  }
                }
                
                .fetch-btn {
                  background: #00a085;
                  color: white;
                  
                  &:hover:not(:disabled) {
                    background: #008a73;
                  }
                }
                
                .copy-item-btn {
                  background: #f5f5f5;
                  color: #666;
                  
                  &:hover:not(:disabled) {
                    background: #e0e0e0;
                    color: #333;
                  }
                }
              }
            }
          }
        }
        
        .content-display {
          .content-section {
            margin-bottom: 16px;
            border: 1px solid #e9ecef;
            border-radius: 8px;
            overflow: hidden;
            background: white;
            
            &:last-child {
              margin-bottom: 0;
            }
            
            .section-header {
              display: flex;
              justify-content: space-between;
              align-items: center;
              padding: 12px 16px;
              background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
              border-bottom: 1px solid #dee2e6;
              
              .header-left {
                display: flex;
                align-items: center;
                gap: 8px;
                
                i {
                  color: #1976d2;
                  font-size: 14px;
                }
                
                .section-title {
                  font-size: 13px;
                  font-weight: 600;
                  color: #1976d2;
                }
              }
              
              .header-right {
                display: flex;
                align-items: center;
                gap: 8px;
                
                .content-length, .data-type {
                  background: #e3f2fd;
                  color: #1976d2;
                  padding: 2px 8px;
                  border-radius: 12px;
                  font-size: 10px;
                  font-weight: 500;
                }
              }
            }
            
            .section-body {
              padding: 16px;
              
              .formatted-content {
                .content-preview, .text-lines {
                  font-size: 12px;
                  line-height: 1.6;
                  color: #333;
                  white-space: pre-wrap;
                  word-break: break-word;
                  background: #f8f9fa;
                  padding: 12px;
                  border-radius: 6px;
                  border: 1px solid #e9ecef;
                }
                
                .json-display {
                  background: #f8f9fa;
                  border: 1px solid #e9ecef;
                  border-radius: 6px;
                  padding: 12px;
                  margin: 0;
                  white-space: pre-wrap;
                  word-break: break-word;
                  font-size: 11px;
                  line-height: 1.5;
                  color: #333;
                  font-family: 'Fira Code', 'Courier New', monospace;
                  overflow-x: auto;
                }
                
                .content-expand {
                  margin-top: 12px;
                  text-align: center;
                  
                  .expand-btn {
                    background: #f8f9fa;
                    border: 1px solid #dee2e6;
                    border-radius: 6px;
                    padding: 8px 16px;
                    font-size: 12px;
                    color: #6c757d;
                    cursor: pointer;
                    transition: all 0.2s ease;
                    display: inline-flex;
                    align-items: center;
                    gap: 6px;
                    
                    &:hover {
                      background: #e9ecef;
                      color: #495057;
                      border-color: #adb5bd;
                    }
                    
                    i {
                      transition: transform 0.2s ease;
                    }
                  }
                }
              }
            }
          }
          
          // 特定内容类型的样式
          .webpage-content {
            .section-header {
              background: linear-gradient(135deg, #e8f5e8 0%, #d4edda 100%);
              
              .header-left i {
                color: #28a745;
              }
              
              .header-left .section-title {
                color: #28a745;
              }
              
              .header-right .content-length {
                background: #d1ecf1;
                color: #0c5460;
              }
            }
          }
          
          .text-result {
            .section-header {
              background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%);
              
              .header-left i {
                color: #856404;
              }
              
              .header-left .section-title {
                color: #856404;
              }
              
              .header-right .content-length {
                background: #fff3cd;
                color: #856404;
              }
            }
          }
          
          .json-result {
            .section-header {
              background: linear-gradient(135deg, #f8d7da 0%, #f5c6cb 100%);
              
              .header-left i {
                color: #721c24;
              }
              
              .header-left .section-title {
                color: #721c24;
              }
              
              .header-right .data-type {
                background: #f8d7da;
                color: #721c24;
              }
            }
          }
        }
      }
      
      .result-actions {
        display: flex;
        gap: 8px;
        
        button {
          flex: 1;
          padding: 8px 12px;
          border: none;
          border-radius: 6px;
          font-size: 12px;
          font-weight: 500;
          cursor: pointer;
          transition: background-color 0.2s;
          
          i {
            margin-right: 4px;
          }
        }
        
        .copy-btn {
          background: #6c757d;
          color: white;
          
          &:hover {
            background: #5a6268;
          }
        }
        
        .send-chat-btn {
          background: #00a085;
          color: white;
          
          &:hover {
            background: #008a73;
          }
        }
      }
    }
    
    .error-message {
      background: #ffebee;
      border: 1px solid #ffcdd2;
      border-radius: 6px;
      padding: 12px;
      color: #c62828;
      font-size: 14px;
      
      i {
        margin-right: 8px;
      }
    }
  }
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}
</style>