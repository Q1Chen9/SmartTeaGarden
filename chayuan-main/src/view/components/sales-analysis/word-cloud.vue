<template>
  <div class="word-cloud" @dragover.prevent @drop.prevent="onDrop">
    <!-- 加载态 -->
    <div v-if="!hasVideo && !videoReady" class="loading-state">
      <i class="fas fa-spinner fa-spin"></i>
      <span>加载视频...</span>
    </div>

    <!-- 无视频：上传/拖拽 -->
    <div v-else-if="!hasVideo" class="no-data-state">
      <i class="fas fa-film"></i>
      <span>暂无视频</span>
      <div class="uploader">
        <input type="file" accept="video/*" @change="onFileChange" />
        <p class="tip">点击选择视频，或将视频文件拖拽到此区域</p>
      </div>
    </div>

    <!-- 有视频：16:9 容器中播放 -->
    <div v-else class="video-container">
      <div class="video-box">
        <div class="ratio"></div>
        <video
          ref="videoRef"
          :src="currentSrc"
          :poster="poster"
          :autoplay="autoplay"
          :loop="loop"
          :muted="muted"
          controls
          playsinline
          @canplay="onCanPlay"
          @error="onError"
        ></video>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';
// Wordcloud must be imported after echarts
import 'echarts-wordcloud';
import { getHomeData, arrayToObject, parseValue } from '@/utils/dataApi';

const chartContainer = ref(null);
let chart = null;
let dataTimer = null;
const loading = ref(true);
const hasData = ref(false);

const keywords = ref([]);

const updateData = () => {
  keywords.value = keywords.value.map(word => {
    // A moderate change to be visible over the long transition
    const change = (Math.random() - 0.45) * word.value * 0.1;
    return { ...word, value: Math.max(50, word.value + change) };
  });
  
  chart.setOption({
    series: [{
      data: keywords.value
    }]
  });
};

const initWordCloudChart = () => {
  if (!chartContainer.value) return;
  
  chart = echarts.init(chartContainer.value);
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      show: true,
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: 'rgba(255,255,255,0.2)',
      borderWidth: 1,
      padding: 10,
      extraCssText: 'border-radius: 4px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);',
      formatter: '{b}: {c}'
    },
    series: [{
      type: 'wordCloud',
      shape: 'circle',
      left: 'center',
      top: 'center',
      width: '100%',
      height: '100%',
      right: null,
      bottom: null,
      sizeRange: [12, 38], // 调整字体大小范围，适应更多词语
      rotationRange: [-30, 30], // 增加旋转角度范围，使词云更丰富
      rotationStep: 15,
      gridSize: 8, // 减小网格尺寸，让词语分布更紧密
      drawOutOfBound: false,
      // Add animation properties for smoother transitions
      animation: true,
      animationDurationUpdate: 4500, // Very long animation for a slow, smooth transition
      animationEasingUpdate: 'cubicInOut',
      textStyle: {
        fontFamily: 'sans-serif',
        fontWeight: 'bold',
        color: function() {
          return 'rgb(' + [
            Math.round(Math.random() * 100 + 155),
            Math.round(Math.random() * 150 + 105),
            Math.round(Math.random() * 100 + 155)
          ].join(',') + ')';
        }
      },
      emphasis: {
        textStyle: {
          shadowBlur: 10,
          shadowColor: '#333',
          fontWeight: 'bold',
          fontSize: '+=5' // 悬停时额外放大
        }
      },
      data: keywords.value
    }]
  };
  
  chart.setOption(option);
  window.addEventListener('resize', handleResize);
};

const handleResize = () => {
  chart && chart.resize();
};

const fetchWordCloudData = async () => {
  try {
    loading.value = true;
    const trendData = await getHomeData('sales', 'tea-sales-trend');
    if (trendData && trendData.length > 0) {
      hasData.value = true;
      // 从销售趋势数据生成关键词云
      const keywordMap = {};
      
      trendData.forEach(item => {
        const productName = item.product_name || item.name || '茶叶';
        const quantity = parseValue(item.sales_quantity) || 0;
        const region = item.region || '地区';
        const channel = item.channel || '渠道';
        
        // 产品名称作为主要关键词
        if (keywordMap[productName]) {
          keywordMap[productName] += quantity * 2;
        } else {
          keywordMap[productName] = quantity * 2;
        }
        
        // 地区关键词
        const regionName = region.split('省')[0] || region.split('市')[0] || region;
        if (keywordMap[regionName]) {
          keywordMap[regionName] += quantity;
        } else {
          keywordMap[regionName] = quantity;
        }
        
        // 渠道关键词
        if (keywordMap[channel]) {
          keywordMap[channel] += quantity * 1.5;
        } else {
          keywordMap[channel] = quantity * 1.5;
        }
      });
      
      // 补充一些茶叶相关的热门关键词
      const extraKeywords = {
        '有机茶': Math.random() * 800 + 200,
        '明前茶': Math.random() * 600 + 150,
        '雨前茶': Math.random() * 500 + 100,
        '春茶': Math.random() * 700 + 250,
        '古树茶': Math.random() * 400 + 100,
        '茶叶礼盒': Math.random() * 350 + 80,
        '茶艺': Math.random() * 300 + 70,
        '品茶': Math.random() * 250 + 60
      };
      
      Object.assign(keywordMap, extraKeywords);
      
      // 转换为词云数据格式
      keywords.value = Object.entries(keywordMap)
        .map(([name, value]) => ({ name, value: Math.round(value) }))
        .sort((a, b) => b.value - a.value)
        .slice(0, 25); // 取前25个关键词
        
    } else {
      hasData.value = false;
      keywords.value = [];
    }
  } catch (err) {
    console.error('获取销售趋势关键词数据失败: ', err);
    hasData.value = false;
    keywords.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await fetchWordCloudData();
  if (hasData.value) {
    initWordCloudChart();
    dataTimer = setInterval(updateData, 5000);
  }
});

onBeforeUnmount(() => {
  if (dataTimer) clearInterval(dataTimer);
  if (chart) {
    chart.dispose();
    chart = null;
  }
  window.removeEventListener('resize', handleResize);
});

// 可选：若未来父组件想传外链，这里仍支持
const props = defineProps({
  videoSrc: { type: String, default: '' },   // 可选外链/相对路径
  poster: { type: String, default: '' },     // 可选封面
  autoplay: { type: Boolean, default: true },
  loop: { type: Boolean, default: true },
  muted: { type: Boolean, default: true }
});

const videoRef = ref(null);
const videoReady = ref(false);
const hasVideo = ref(false);
const currentSrc = ref(''); // 实际播放源
let objectUrl = null;

// 优先级：props.videoSrc -> public 默认路径 -> 用户上传
const DEFAULT_PUBLIC_VIDEO = '/videos/default.mp4';

const initSource = () => {
  if (props.videoSrc) {
    currentSrc.value = props.videoSrc;
    hasVideo.value = true;
    videoReady.value = false;
  } else {
    // 先尝试默认公共路径，如果不存在会触发 error 回退到上传界面
    currentSrc.value = DEFAULT_PUBLIC_VIDEO;
    hasVideo.value = true;
    videoReady.value = false;
  }
};

const onCanPlay = () => {
  videoReady.value = true;
};

const onError = () => {
  // 默认路径或外链不可用时，进入上传模式
  videoReady.value = true;
  hasVideo.value = false;
  if (objectUrl) {
    URL.revokeObjectURL(objectUrl);
    objectUrl = null;
  }
  currentSrc.value = '';
};

const onFileChange = (e) => {
  const file = e.target.files?.[0];
  if (file) {
    if (objectUrl) URL.revokeObjectURL(objectUrl);
    objectUrl = URL.createObjectURL(file);
    currentSrc.value = objectUrl;
    hasVideo.value = true;
    videoReady.value = false;
  }
};

const onDrop = (e) => {
  const file = e.dataTransfer?.files?.[0];
  if (file && file.type.startsWith('video/')) {
    if (objectUrl) URL.revokeObjectURL(objectUrl);
    objectUrl = URL.createObjectURL(file);
    currentSrc.value = objectUrl;
    hasVideo.value = true;
    videoReady.value = false;
  }
};

watch(
  () => props.videoSrc,
  () => initSource()
);

onMounted(() => {
  initSource();
});

onBeforeUnmount(() => {
  if (videoRef.value) {
    videoRef.value.pause();
    videoRef.value.src = '';
  }
  if (objectUrl) {
    URL.revokeObjectURL(objectUrl);
    objectUrl = null;
  }
});
</script>

<style lang="scss" scoped>
.word-cloud {
  width: 100%;
  height: 100%;
  background: rgba(8, 35, 43, 0.7);
  border-radius: 10px;
  padding: 10px;
  box-sizing: border-box;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  margin-top: auto;

  .word-cloud-title {
    font-size: 16px;
    font-weight: bold;
    color: #34ebd8;
    margin-bottom: 8px;
    padding: 0 5px;
  }

  .video-container {
    width: 100%;
    flex: 1;
    min-height: 140px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  /* 固定 16:9（960×540）比例盒子 */
  .video-box {
    position: relative;
    width: 100%;
    max-width: 100%;
  }

  .video-box .ratio {
    width: 100%;
    padding-top: 56.25%; /* 540 / 960 = 0.5625 = 56.25% */
  }

  .video-box > video {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    object-fit: contain;   /* 等比缩放不裁剪 */
    background: #000;      /* 留黑边时更自然 */
    border-radius: 6px;
  }

  .uploader {
    margin-top: 12px;
    border: 1px dashed rgba(255, 255, 255, 0.3);
    border-radius: 6px;
    padding: 16px;
    text-align: center;
    color: #cfd8dc;

    input[type="file"] {
      display: block;
      margin: 0 auto 8px auto;
    }

    .tip {
      font-size: 12px;
      opacity: 0.8;
    }
  }

  /* 老的词云容器停用 */
  .chart-container {
    display: none;
  }
}
</style>