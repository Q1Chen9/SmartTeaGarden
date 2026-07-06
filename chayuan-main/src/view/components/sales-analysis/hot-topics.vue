<template>
  <div class="hot-topics">
    <div class="header">
      <div class="title">龙井茶热门话题</div>
      <div class="time">数据更新：{{ currentTime }}</div>
    </div>
    <template v-if="loading">
      <div class="loading-state" style="display:flex;align-items:center;justify-content:center;height:100%;color:#9adbf3;">
        <i class="fas fa-spinner fa-spin" style="margin-right:8px;"></i>
        <span>加载热门话题数据...</span>
      </div>
    </template>
    <template v-else-if="!hasData">
      <div class="no-data-state" style="display:flex;align-items:center;justify-content:center;height:100%;color:#9adbf3;">
        <i class="fas fa-comments" style="margin-right:8px;"></i>
        <span>暂无热门话题数据</span>
      </div>
    </template>
    <template v-else>
      <div class="topics-list">
        <div class="topic-item" v-for="(item, index) in topicsList" :key="index">
          <div class="rank-number" :class="{'top-three': index < 3}">{{ index + 1 }}</div>
          <div class="topic-content">
            <div class="topic-title">{{ item.title }}</div>
            <div class="topic-info">
              <span class="topic-source">
                <i :class="sourceIconMap[item.source]"></i>
                {{ item.source }}
              </span>
              <span class="topic-engagement">
                <i class="fas fa-fire"></i>
                {{ Math.round(item.engagement) }}万
              </span>
              <span class="topic-trend" :class="item.trend > 0 ? 'up' : 'down'">
                <i class="fas" :class="item.trend > 0 ? 'fa-arrow-up' : 'fa-arrow-down'"></i>
                {{ Math.round(Math.abs(item.trend)) }}%
              </span>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import dayjs from 'dayjs';
import { getHomeData } from '@/utils/dataApi';

const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'));
let dataTimer = null;

const loading = ref(true);
const hasData = ref(false);

const sourceIconMap = {
  '微博': 'fab fa-weibo',
  '知乎': 'fab fa-zhihu',
  '抖音': 'fab fa-tiktok',
  '小红书': 'fas fa-book',
  '淘宝': 'fab fa-taobao',
  '百度': 'fab fa-baidu'
};

const topicsList = ref([]);

const updateData = () => {
  currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss');
  topicsList.value = topicsList.value.map(topic => {
    const engagementChange = (Math.random() - 0.4) * topic.engagement * 0.02;
    const trendChange = (Math.random() - 0.5) * 5;
    return {
      ...topic,
      engagement: Math.max(100, topic.engagement + engagementChange),
      trend: topic.trend + trendChange
    };
  }).sort((a, b) => b.engagement - a.engagement);
};

const fetchHotTopicsData = async () => {
  try {
    loading.value = true;
    const topics = await getHomeData('sales', 'tea-hot-topics');

    if (topics && topics.length > 0) {
      hasData.value = true;
      topicsList.value = topics.map((item, index) => ({
        title: item.title || `热门话题 ${index + 1}`,
        source: item.source || '微博',
        engagement: Number(item.engagement ?? 0),
        trend: Number(item.trend ?? 0)
      })).sort((a, b) => b.engagement - a.engagement);
    } else {
      hasData.value = false;
      topicsList.value = [];
    }
  } catch (err) {
    console.error('获取热门话题数据失败: ', err);
    hasData.value = false;
    topicsList.value = [];
  } finally {
    loading.value = false;
  }
};

// 移除错误的动态导入，hasData/loading 已在本地定义
// const { hasData, loading } = await import('@/utils/dataApi');

onMounted(async () => {
  await fetchHotTopicsData();
  if (hasData.value) {
    dataTimer = setInterval(updateData, 3000);
  }
});

onBeforeUnmount(() => {
  if (dataTimer) clearInterval(dataTimer);
});

</script>

<style lang="scss" scoped>
.hot-topics {
  width: 100%;
  height: 100%;
  background: rgba(8, 35, 43, 0.7);
  border-radius: 10px;
  padding: 15px;
  box-sizing: border-box;
  color: #fff;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .title {
      font-size: 16px;
      font-weight: bold;
      color: #34ebd8;
    }
    
    .time {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.7);
    }
  }
  
  .topics-list {
    flex: 1;
    overflow-y: auto;
    
    &::-webkit-scrollbar {
      width: 4px;
    }
    
    &::-webkit-scrollbar-thumb {
      background: rgba(255, 255, 255, 0.2);
      border-radius: 2px;
    }
    
    &::-webkit-scrollbar-track {
      background: rgba(0, 0, 0, 0.1);
      border-radius: 2px;
    }
    
    .topic-item {
      display: flex;
      margin-bottom: 12px;
      padding-bottom: 12px;
      border-bottom: 1px solid rgba(255, 255, 255, 0.05);
      
      &:last-child {
        margin-bottom: 0;
        padding-bottom: 0;
        border-bottom: none;
      }
      
      .rank-number {
        width: 20px;
        height: 20px;
        display: flex;
        justify-content: center;
        align-items: center;
        border-radius: 3px;
        background: rgba(255, 255, 255, 0.1);
        font-size: 12px;
        font-weight: bold;
        margin-right: 10px;
        margin-top: 2px;
        
        &.top-three {
          background: linear-gradient(to right, #43e97b, #38f9d7);
          color: #000;
        }
      }
      
      .topic-content {
        flex: 1;
        
        .topic-title {
          font-size: 14px;
          margin-bottom: 5px;
          line-height: 1.4;
          color: rgba(255, 255, 255, 0.9);
        }
        
        .topic-info {
          display: flex;
          align-items: center;
          font-size: 12px;
          color: rgba(255, 255, 255, 0.6);
          
          .topic-source, .topic-engagement {
            margin-right: 15px;
            
            i {
              margin-right: 5px;
            }
          }
          
          .topic-trend {
            &.up {
              color: #4caf50;
            }
            
            &.down {
              color: #f44336;
            }
            
            i {
              margin-right: 3px;
            }
          }
        }
      }
    }
  }
}
</style>