/**
 * 语音服务工具类
 * 提供录音、语音转文字(STT)、文字转语音(TTS)功能
 */

class VoiceService {
  constructor() {
    this.mediaRecorder = null
    this.audioChunks = []
    this.isRecording = false
    this.stream = null
    
    // API配置
    this.apiBaseUrl = 'http://localhost:3000/api'
    
    // TTS优化相关
    this.audioCache = new Map() // 音频缓存
    this.ttsQueue = [] // TTS请求队列
    this.isProcessingTTS = false // TTS处理状态
    this.maxCacheSize = 50 // 最大缓存数量
    this.currentAudio = null // 当前播放的音频对象
    
    // 静音检测相关
    this.audioContext = null
    this.analyser = null
    this.silenceTimer = null
    this.silenceThreshold = 0.01 // 静音阈值
    this.silenceDuration = 2000 // 静音持续时间(毫秒)
    this.onSilenceDetected = null // 静音检测回调
    this.volumeCheckInterval = null
  }

  /**
   * 初始化录音功能
   */
  async initRecording() {
    try {
      // 请求麦克风权限 - 优化音频参数以提高识别准确率
      this.stream = await navigator.mediaDevices.getUserMedia({ 
        audio: {
          echoCancellation: true,
          noiseSuppression: true,
          autoGainControl: true,
          sampleRate: 16000,
          channelCount: 1, // 单声道，减少数据量
          sampleSize: 16,  // 16位采样
          volume: 1.0      // 最大音量
        } 
      })
      
      // 初始化音频分析器用于静音检测
      this.audioContext = new (window.AudioContext || window.webkitAudioContext)()
      this.analyser = this.audioContext.createAnalyser()
      const source = this.audioContext.createMediaStreamSource(this.stream)
      source.connect(this.analyser)
      
      this.analyser.fftSize = 256
      this.analyser.smoothingTimeConstant = 0.8
      
      // 创建MediaRecorder实例 - 尝试更好的编码格式
      let mimeType = 'audio/webm;codecs=opus'
      if (!MediaRecorder.isTypeSupported(mimeType)) {
        mimeType = 'audio/webm'
      }
      if (!MediaRecorder.isTypeSupported(mimeType)) {
        mimeType = 'audio/mp4'
      }
      
      this.mediaRecorder = new MediaRecorder(this.stream, {
        mimeType: mimeType,
        audioBitsPerSecond: 128000 // 提高音频比特率
      })
      
      console.log('使用的音频格式:', mimeType)
      
      // 监听录音数据
      this.mediaRecorder.ondataavailable = (event) => {
        if (event.data.size > 0) {
          this.audioChunks.push(event.data)
        }
      }
      
      return true
    } catch (error) {
      console.error('初始化录音失败:', error)
      throw new Error('无法访问麦克风，请检查权限设置')
    }
  }

  /**
   * 开始录音
   */
  async startRecording() {
    if (!this.mediaRecorder) {
      await this.initRecording()
    }
    
    if (this.mediaRecorder.state === 'inactive') {
      this.audioChunks = []
      this.mediaRecorder.start()
      this.isRecording = true
      console.log('开始录音...')
      return true
    }
    return false
  }

  /**
   * 开始录音并启用静音检测
   */
  async startRecordingWithSilenceDetection(onSilenceDetected) {
    if (!this.mediaRecorder) {
      await this.initRecording()
    }
    
    if (this.mediaRecorder.state === 'inactive') {
      this.audioChunks = []
      this.onSilenceDetected = onSilenceDetected
      this.mediaRecorder.start()
      this.isRecording = true
      this.startSilenceDetection()
      console.log('开始录音（启用静音检测）...')
      return true
    }
    return false
  }

  /**
   * 开始静音检测
   */
  startSilenceDetection() {
    if (!this.analyser) return
    
    const bufferLength = this.analyser.frequencyBinCount
    const dataArray = new Uint8Array(bufferLength)
    
    const checkVolume = () => {
      if (!this.isRecording) return
      
      this.analyser.getByteFrequencyData(dataArray)
      
      // 计算平均音量
      let sum = 0
      for (let i = 0; i < bufferLength; i++) {
        sum += dataArray[i]
      }
      const average = sum / bufferLength / 255 // 归一化到0-1
      
      if (average < this.silenceThreshold) {
        // 检测到静音
        if (!this.silenceTimer) {
          this.silenceTimer = setTimeout(() => {
            if (this.isRecording && this.onSilenceDetected) {
              console.log('检测到静音，自动停止录音')
              this.onSilenceDetected()
            }
          }, this.silenceDuration)
        }
      } else {
        // 有声音，清除静音计时器
        if (this.silenceTimer) {
          clearTimeout(this.silenceTimer)
          this.silenceTimer = null
        }
      }
    }
    
    this.volumeCheckInterval = setInterval(checkVolume, 100) // 每100ms检查一次
  }

  /**
   * 停止静音检测
   */
  stopSilenceDetection() {
    if (this.silenceTimer) {
      clearTimeout(this.silenceTimer)
      this.silenceTimer = null
    }
    if (this.volumeCheckInterval) {
      clearInterval(this.volumeCheckInterval)
      this.volumeCheckInterval = null
    }
  }

  /**
   * 停止录音并返回音频Blob
   */
  async stopRecording() {
    return new Promise((resolve, reject) => {
      if (!this.mediaRecorder || this.mediaRecorder.state === 'inactive') {
        reject(new Error('录音器未启动'))
        return
      }
      
      // 停止静音检测
      this.stopSilenceDetection()
      
      this.mediaRecorder.onstop = () => {
        const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' })
        this.isRecording = false
        console.log('录音结束，音频大小:', audioBlob.size, 'bytes')
        
        // 检查音频大小，确保有足够的数据
        if (audioBlob.size < 1000) { // 小于1KB可能是无效录音
          console.warn('录音数据太小，可能录音时间过短或无声音输入')
          reject(new Error('录音数据不足，请确保录音时间至少1秒并有声音输入'))
          return
        }
        
        resolve(audioBlob)
      }
      
      this.mediaRecorder.stop()
    })
  }

  /**
   * 将WebM音频转换为WAV格式 - 优化为标准16kHz单声道
   */
  async convertToWav(audioBlob) {
    try {
      const audioContext = new (window.AudioContext || window.webkitAudioContext)()
      const arrayBuffer = await audioBlob.arrayBuffer()
      const audioBuffer = await audioContext.decodeAudioData(arrayBuffer)
      
      console.log('原始音频信息:', {
        sampleRate: audioBuffer.sampleRate,
        channels: audioBuffer.numberOfChannels,
        duration: audioBuffer.duration,
        length: audioBuffer.length
      })
      
      // 重采样到16kHz并转换为单声道
      const targetSampleRate = 16000
      const resampledBuffer = await this.resampleAudio(audioBuffer, targetSampleRate)
      
      // 转换为WAV格式
      const wavBuffer = this.audioBufferToWav(resampledBuffer)
      const wavBlob = new Blob([wavBuffer], { type: 'audio/wav' })
      
      console.log('转换后WAV信息:', {
        size: wavBlob.size,
        sampleRate: targetSampleRate,
        channels: 1
      })
      
      return wavBlob
    } catch (error) {
      console.error('音频格式转换失败:', error)
      // 如果转换失败，直接返回原始音频
      return audioBlob
    }
  }

  /**
   * 重采样音频到指定采样率并转换为单声道
   */
  async resampleAudio(audioBuffer, targetSampleRate) {
    const originalSampleRate = audioBuffer.sampleRate
    const channels = audioBuffer.numberOfChannels
    
    // 如果已经是目标采样率且是单声道，直接返回
    if (originalSampleRate === targetSampleRate && channels === 1) {
      return audioBuffer
    }
    
    // 创建离线音频上下文进行重采样
    const offlineContext = new (window.OfflineAudioContext || window.webkitOfflineAudioContext)(
      1, // 单声道
      Math.ceil(audioBuffer.length * targetSampleRate / originalSampleRate),
      targetSampleRate
    )
    
    // 创建音频源
    const source = offlineContext.createBufferSource()
    source.buffer = audioBuffer
    
    // 连接到输出
    source.connect(offlineContext.destination)
    source.start(0)
    
    // 渲染音频
    return await offlineContext.startRendering()
  }
  
  /**
   * AudioBuffer转WAV格式
   */
  audioBufferToWav(buffer) {
    const length = buffer.length
    const numChannels = 1 // 强制单声道
    const sampleRate = buffer.sampleRate
    const bytesPerSample = 2
    const blockAlign = numChannels * bytesPerSample
    const byteRate = sampleRate * blockAlign
    const dataSize = length * blockAlign
    const fileSize = 36 + dataSize
    
    const arrayBuffer = new ArrayBuffer(44 + dataSize)
    const view = new DataView(arrayBuffer)
    
    // WAV文件头 - 标准格式
    const writeString = (offset, string) => {
      for (let i = 0; i < string.length; i++) {
        view.setUint8(offset + i, string.charCodeAt(i))
      }
    }
    
    // RIFF头
    writeString(0, 'RIFF')
    view.setUint32(4, fileSize, true)
    writeString(8, 'WAVE')
    
    // fmt块
    writeString(12, 'fmt ')
    view.setUint32(16, 16, true)           // fmt块大小
    view.setUint16(20, 1, true)            // PCM格式
    view.setUint16(22, numChannels, true)  // 声道数
    view.setUint32(24, sampleRate, true)   // 采样率
    view.setUint32(28, byteRate, true)     // 字节率
    view.setUint16(32, blockAlign, true)   // 块对齐
    view.setUint16(34, 16, true)           // 位深度
    
    // data块
    writeString(36, 'data')
    view.setUint32(40, dataSize, true)
    
    // 写入音频数据 - 确保单声道
    const channelData = buffer.getChannelData(0)
    let offset = 44
    for (let i = 0; i < length; i++) {
      // 限制在-1到1之间，然后转换为16位整数
      const sample = Math.max(-1, Math.min(1, channelData[i]))
      const intSample = Math.round(sample * 32767)
      view.setInt16(offset, intSample, true)
      offset += 2
    }
    
    return arrayBuffer
  }

  /**
   * 调用后端STT API进行语音转文字
   */
  async speechToText(audioBlob) {
    try {
      console.log('开始语音识别，原始音频大小:', audioBlob.size, 'bytes')
      
      // 转换为WAV格式以提高识别准确率
      const wavBlob = await this.convertToWav(audioBlob)
      console.log('WAV转换完成，转换后大小:', wavBlob.size, 'bytes')
      
      const formData = new FormData()
      formData.append('audio', wavBlob, 'recording.wav')
      
      console.log('发送STT请求到:', `${this.apiBaseUrl}/stt/convert`)
      const response = await fetch(`${this.apiBaseUrl}/stt/convert`, {
        method: 'POST',
        body: formData
      })
      
      if (!response.ok) {
        throw new Error(`STT请求失败: ${response.status}`)
      }
      
      const result = await response.json()
      console.log('STT响应结果:', result)
      
      if (result.success) {
        if (!result.text || result.text.trim() === '') {
          console.warn('语音识别成功但结果为空，可能是：1)录音无声音 2)录音时间太短 3)语音不清晰')
          throw new Error('未识别到语音内容，请确保录音时有清晰的语音输入')
        }
        console.log('语音识别成功:', result.text)
        return result.text
      } else {
        throw new Error(result.error || '语音识别失败')
      }
    } catch (error) {
      console.error('语音转文字失败:', error)
      throw error
    }
  }

  /**
   * 调用后端TTS API进行文字转语音 - 优化版本
   */
  async textToSpeech(text, voice = 'longwan_v2', model = 'cosyvoice-v2') {
    const cacheKey = `${text}_${voice}_${model}`
    
    // 检查缓存
    if (this.audioCache.has(cacheKey)) {
      console.log('使用缓存的TTS音频:', text.substring(0, 50) + '...')
      return this.audioCache.get(cacheKey)
    }
    
    try {
      console.log('开始TTS请求:', text.substring(0, 50) + '...')
      const startTime = performance.now()
      
      const response = await fetch(`${this.apiBaseUrl}/tts/convert`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ text, voice, model })
      })
      
      if (!response.ok) {
        throw new Error(`TTS请求失败: ${response.status}`)
      }
      
      const result = await response.json()
      const endTime = performance.now()
      
      if (result.success) {
        console.log(`TTS请求完成，耗时: ${(endTime - startTime).toFixed(2)}ms`)
        
        // 缓存音频数据
        this.cacheAudio(cacheKey, result.audio)
        
        return result.audio
      } else {
        throw new Error(result.error || '语音合成失败')
      }
    } catch (error) {
      console.error('文字转语音失败:', error)
      throw error
    }
  }
  
  /**
   * 缓存音频数据
   */
  cacheAudio(key, audioData) {
    // 如果缓存已满，删除最旧的条目
    if (this.audioCache.size >= this.maxCacheSize) {
      const firstKey = this.audioCache.keys().next().value
      this.audioCache.delete(firstKey)
    }
    
    this.audioCache.set(key, audioData)
    console.log(`音频已缓存，当前缓存数量: ${this.audioCache.size}`)
  }
  
  /**
   * 批量TTS处理 - 提高效率
   */
  async batchTextToSpeech(texts, voice = 'longwan_v2', model = 'cosyvoice-v2') {
    const results = []
    const uncachedTexts = []
    
    // 检查哪些文本需要请求TTS
    for (const text of texts) {
      const cacheKey = `${text}_${voice}_${model}`
      if (this.audioCache.has(cacheKey)) {
        results.push(this.audioCache.get(cacheKey))
      } else {
        uncachedTexts.push(text)
        results.push(null) // 占位符
      }
    }
    
    // 并发处理未缓存的文本
    if (uncachedTexts.length > 0) {
      const promises = uncachedTexts.map(text => this.textToSpeech(text, voice, model))
      const audioResults = await Promise.all(promises)
      
      // 填充结果
      let audioIndex = 0
      for (let i = 0; i < results.length; i++) {
        if (results[i] === null) {
          results[i] = audioResults[audioIndex++]
        }
      }
    }
    
    return results
  }

  /**
   * 播放Base64编码的音频 - 优化版本
   */
  async playAudio(base64Audio) {
    try {
      // 停止当前播放的音频
      if (this.currentAudio) {
        this.currentAudio.pause()
        this.currentAudio.currentTime = 0
      }
      
      const audio = new Audio(`data:audio/mp3;base64,${base64Audio}`)
      this.currentAudio = audio
      
      // 预加载音频
      audio.preload = 'auto'
      
      return new Promise((resolve, reject) => {
        audio.onended = () => {
          this.currentAudio = null
          resolve()
        }
        
        audio.onerror = (error) => {
          this.currentAudio = null
          reject(error)
        }
        
        audio.oncanplaythrough = () => {
          console.log('音频预加载完成，开始播放')
        }
        
        // 开始播放
        audio.play().catch(reject)
      })
    } catch (error) {
      console.error('音频播放失败:', error)
      this.currentAudio = null
      throw error
    }
  }
  
  /**
   * 停止当前音频播放
   */
  stopAudio() {
    if (this.currentAudio) {
      this.currentAudio.pause()
      this.currentAudio.currentTime = 0
      this.currentAudio = null
      console.log('音频播放已停止')
    }
  }
  
  /**
   * 预加载音频 - 提前缓存常用文本的音频
   */
  async preloadAudio(texts, voice = 'longwan_v2', model = 'cosyvoice-v2') {
    console.log('开始预加载音频，文本数量:', texts.length)
    
    const promises = texts.map(async (text) => {
      try {
        await this.textToSpeech(text, voice, model)
        console.log('预加载完成:', text.substring(0, 30) + '...')
      } catch (error) {
        console.warn('预加载失败:', text.substring(0, 30) + '...', error)
      }
    })
    
    await Promise.allSettled(promises)
    console.log('音频预加载完成')
  }

  /**
   * 获取支持的音色列表
   */
  async getVoices() {
    try {
      const response = await fetch(`${this.apiBaseUrl}/tts/voices`)
      const result = await response.json()
      
      if (result.success) {
        return result.voices
      } else {
        throw new Error(result.error || '获取音色列表失败')
      }
    } catch (error) {
      console.error('获取音色列表失败:', error)
      return ['longwan_v2'] // 返回默认音色
    }
  }

  /**
   * AI语音对话（STT + AI聊天 + TTS）
   */
  async aiVoiceChat(audioBlob) {
    try {
      const wavBlob = await this.convertToWav(audioBlob)
      
      const formData = new FormData()
      formData.append('audio', wavBlob, 'recording.wav')
      
      const response = await fetch(`${this.apiBaseUrl}/ai-voice-chat`, {
        method: 'POST',
        body: formData
      })
      
      if (!response.ok) {
        throw new Error(`AI语音对话请求失败: ${response.status}`)
      }
      
      const result = await response.json()
      
      if (result.success) {
        console.log('AI语音对话成功')
        return {
          userText: result.userText,
          aiResponse: result.aiResponse,
          audio: result.audio
        }
      } else {
        throw new Error(result.error || 'AI语音对话失败')
      }
    } catch (error) {
      console.error('AI语音对话失败:', error)
      throw error
    }
  }

  /**
   * 清理资源
   */
  cleanup() {
    if (this.stream) {
      this.stream.getTracks().forEach(track => track.stop())
      this.stream = null
    }
    
    if (this.mediaRecorder) {
      this.mediaRecorder = null
    }
    
    this.audioChunks = []
    this.isRecording = false
  }

  /**
   * 检查浏览器支持
   */
  static checkSupport() {
    const support = {
      mediaRecorder: typeof MediaRecorder !== 'undefined',
      getUserMedia: !!(navigator.mediaDevices && navigator.mediaDevices.getUserMedia),
      audioContext: !!(window.AudioContext || window.webkitAudioContext)
    }
    
    return {
      ...support,
      isSupported: Object.values(support).every(Boolean)
    }
  }
}

export default VoiceService