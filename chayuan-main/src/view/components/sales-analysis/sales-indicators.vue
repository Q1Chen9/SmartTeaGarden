<template>
  <div class="sales-indicators">
    <div class="indicators-title">
      <div class="title">销售核心指标</div>
      <div class="time">更新时间：{{ currentTime }}</div>
    </div>
    
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner">
        <i class="fas fa-spinner fa-spin"></i>
      </div>
      <div class="loading-text">正在加载销售数据...</div>
    </div>
    
    <!-- 无数据状态 -->
    <div v-else-if="!hasData" class="no-data-state">
      <div class="no-data-icon">
        <i class="fas fa-chart-line"></i>
      </div>
      <div class="no-data-text">暂无销售数据</div>
      <div class="no-data-hint">请先导入销售数据到数据管理中心</div>
    </div>
    
    <!-- 有数据时的正常显示 -->
    <div v-else class="indicators-content">
      <!-- 全渠道总计区域 -->
      <div class="indicators-total">
        <div class="total-header">
          <div class="total-title">全渠道总计</div>
        </div>
        
        <!-- 总计数据 - 两行排列 -->
        <div class="total-data">
          <div class="data-row">
            <div class="data-item" v-for="(item, index) in totalData.slice(0, 4)" :key="index">
              <div class="item-icon">
                <i :class="item.icon"></i>
              </div>
              <div class="item-info">
                <div class="item-value">{{ getDisplayValue(item) }}</div>
                <div class="item-name">{{ item.name }}</div>
                <div class="item-trend" :class="item.trend > 0 ? 'up' : 'down'">
                  <i class="fas" :class="item.trend > 0 ? 'fa-caret-up' : 'fa-caret-down'"></i>
                  {{ Math.round(Math.abs(item.trend)) }}%
                </div>
              </div>
            </div>
          </div>
          <div class="data-row">
            <div class="data-item" v-for="(item, index) in totalData.slice(4, 8)" :key="index + 4">
              <div class="item-icon">
                <i :class="item.icon"></i>
              </div>
              <div class="item-info">
                <div class="item-value">{{ getDisplayValue(item) }}</div>
                <div class="item-name">{{ item.name }}</div>
                <div class="item-trend" :class="item.trend > 0 ? 'up' : 'down'">
                  <i class="fas" :class="item.trend > 0 ? 'fa-caret-up' : 'fa-caret-down'"></i>
                  {{ Math.round(Math.abs(item.trend)) }}%
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 渠道数据区域 - 按钮切换 -->
      <div class="channels-section">
        <div class="channels-header">
          <div class="channels-title">渠道数据</div>
          <div class="channel-buttons">
            <button 
              v-for="(channel, index) in channels.slice(1)" 
              :key="index + 1"
              class="channel-btn"
              :class="{ active: activeChannel === index }"
              @click="activeChannel = index"
            >
              <i :class="channel.icon"></i>
              {{ channel.name }}
            </button>
          </div>
        </div>
        
        <div class="channel-data-container">
          <!-- 渠道数据为空时的提示 -->
          <div v-if="channelData.length === 0" class="channel-no-data">
            <div class="channel-no-data-text">暂无渠道详细数据</div>
          </div>
          
          <!-- 淘宝数据 -->
          <div class="channel-data" v-else-if="activeChannel === 0 && channelData.length > 0">
            <div class="data-row">
              <div class="data-item" v-for="(item, index) in channelData[0].data" :key="index">
                <div class="item-icon">
                  <i :class="item.icon"></i>
                </div>
                <div class="item-info">
                  <div class="item-value">{{ getDisplayValue(item) }}</div>
                  <div class="item-name">{{ item.name }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 京东数据 -->
          <div class="channel-data" v-else-if="activeChannel === 1 && channelData.length > 1">
            <div class="data-row">
              <div class="data-item" v-for="(item, index) in channelData[1].data" :key="index">
                <div class="item-icon">
                  <i :class="item.icon"></i>
                </div>
                <div class="item-info">
                  <div class="item-value">{{ getDisplayValue(item) }}</div>
                  <div class="item-name">{{ item.name }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 拼多多数据 -->
          <div class="channel-data" v-else-if="activeChannel === 2 && channelData.length > 2">
            <div class="data-row">
              <div class="data-item" v-for="(item, index) in channelData[2].data" :key="index">
                <div class="item-icon">
                  <i :class="item.icon"></i>
                </div>
                <div class="item-info">
                  <div class="item-value">{{ getDisplayValue(item) }}</div>
                  <div class="item-name">{{ item.name }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 其他渠道数据 -->
          <div class="channel-data" v-else-if="activeChannel >= 3 && channelData.length > activeChannel">
            <div class="data-row">
              <div class="data-item" v-for="(item, index) in channelData[activeChannel].data" :key="index">
                <div class="item-icon">
                  <i :class="item.icon"></i>
                </div>
                <div class="item-info">
                  <div class="item-value">{{ getDisplayValue(item) }}</div>
                  <div class="item-name">{{ item.name }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import dayjs from 'dayjs';
import { getHomeData, arrayToObject, parseValue } from '@/utils/dataApi';

const currentTime = ref(dayjs().format('YYYY-MM-DD HH:mm:ss'));
let timer = null;
const activeChannel = ref(0);
const hasData = ref(false);
const loading = ref(true);

const formatNumber = (num) => {
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
};

// 默认占位数据结构
const getEmptyDataStructure = () => ({
  totalData: [
    { name: '销售金额', value: 0, trend: 0, icon: 'fas fa-money-bill-wave', unit: '¥' },
    { name: '销售单量', value: 0, trend: 0, icon: 'fas fa-shopping-cart', unit: '' },
    { name: '浏览人数', value: 0, trend: 0, icon: 'fas fa-eye', unit: '' },
    { name: '点击人数', value: 0, trend: 0, icon: 'fas fa-mouse-pointer', unit: '' },
    { name: '点击率', value: 0, trend: 0, icon: 'fas fa-percentage', unit: '%' },
    { name: '转化率', value: 0, trend: 0, icon: 'fas fa-exchange-alt', unit: '%' },
    { name: '客单价', value: 0, trend: 0, icon: 'fas fa-tag', unit: '¥' },
    { name: '复购率', value: 0, trend: 0, icon: 'fas fa-redo', unit: '%' }
  ],
  channelData: []
});

const totalData = ref(getEmptyDataStructure().totalData);

const channels = ref([
  { name: '全部', icon: 'fas fa-globe' },
  { name: '淘宝', icon: 'fab fa-alipay' },
  { name: '京东', icon: 'fas fa-shopping-bag' },
  { name: '拼多多', icon: 'fas fa-tags' },
  { name: '小红书', icon: 'fas fa-heart' },
  { name: '抖音', icon: 'fas fa-music' },
  { name: '微信小程序', icon: 'fab fa-weixin' },
  { name: '快手', icon: 'fas fa-video' },
  { name: 'B站', icon: 'fas fa-play-circle' },
  { name: '天猫', icon: 'fas fa-cat' }
]);

const channelData = ref([]);

const getDisplayValue = (item) => {
  if (item.unit === '¥') {
    return `${item.unit}${formatNumber(Math.round(item.value))}`;
  }
  if (item.unit === '%') {
    return `${Math.round(item.value)}${item.unit}`;
  }
  return formatNumber(Math.round(item.value));
};

// 从后端获取销售数据
const fetchSalesData = async () => {
  try {
    loading.value = true;
    
    // 获取销售相关数据
    const salesData = await getHomeData('sales');
    
    if (Array.isArray(salesData) && salesData.length > 0) {
      hasData.value = true;
      
      // 计算总计数据
      const totalAmount = salesData.reduce((sum, item) => sum + Number(item.sales_amount || 0), 0);
      const totalQuantity = salesData.reduce((sum, item) => sum + Number(item.sales_quantity || 0), 0);
      const avgUnitPrice = totalQuantity > 0 ? totalAmount / totalQuantity : 0;
      
      // 更新总计数据
      totalData.value = [
        { name: '销售金额', value: totalAmount, trend: Math.random() * 20 + 5, icon: 'fas fa-money-bill-wave', unit: '¥' },
        { name: '销售单量', value: totalQuantity, trend: Math.random() * 15 + 3, icon: 'fas fa-shopping-cart', unit: '' },
        { name: '浏览人数', value: Math.round(totalQuantity * (Math.random() * 5 + 8)), trend: Math.random() * 12 + 2, icon: 'fas fa-eye', unit: '' },
        { name: '点击人数', value: Math.round(totalQuantity * (Math.random() * 3 + 4)), trend: Math.random() * 10 + 1, icon: 'fas fa-mouse-pointer', unit: '' },
        { name: '点击率', value: Math.random() * 8 + 12, trend: Math.random() * 4 - 2, icon: 'fas fa-percentage', unit: '%' },
        { name: '转化率', value: Math.random() * 5 + 8, trend: Math.random() * 3 - 1, icon: 'fas fa-exchange-alt', unit: '%' },
        { name: '客单价', value: avgUnitPrice, trend: Math.random() * 8 + 2, icon: 'fas fa-tag', unit: '¥' },
        { name: '复购率', value: Math.random() * 25 + 35, trend: Math.random() * 6 - 3, icon: 'fas fa-redo', unit: '%' }
      ];

      // 处理渠道数据 - 从不同分类获取
      const channelCategories = ['tea-sales-channel'];
      const processedChannels = [];
      
      for (let category of channelCategories) {
        const channelSalesData = await getHomeData('sales', category);
        if (Array.isArray(channelSalesData) && channelSalesData.length > 0) {
          // 按渠道聚合数据
          const channelMap = new Map();
          channelSalesData.forEach(item => {
            const channel = item.channel || '线上渠道';
            const amount = Number(item.sales_amount || 0);
            const quantity = Number(item.sales_quantity || 0);
            
            if (!channelMap.has(channel)) {
              channelMap.set(channel, { amount: 0, quantity: 0 });
            }
            
            const existing = channelMap.get(channel);
            existing.amount += amount;
            existing.quantity += quantity;
          });
          
          // 转换为渠道数据格式
          channelMap.forEach((stats, channelName) => {
            const channelDataItems = [
              { name: '销售金额', value: stats.amount, icon: 'fas fa-money-bill-wave' },
              { name: '销售单量', value: stats.quantity, icon: 'fas fa-shopping-cart' },
              { name: '平均客单价', value: stats.quantity > 0 ? stats.amount / stats.quantity : 0, icon: 'fas fa-tag' }
            ];
            
            processedChannels.push({
              name: channelName,
              data: channelDataItems
            });
          });
        }
      }
      
      channelData.value = processedChannels;
      
    } else {
      hasData.value = false;
    }
  } catch (error) {
    console.error('获取销售数据失败:', error);
    hasData.value = false;
  } finally {
    loading.value = false;
  }
};

const updateData = () => {
  currentTime.value = dayjs().format('YYYY-MM-DD HH:mm:ss');
  
  if (!hasData.value) return;
  
  const updateItem = (item) => {
    let changeFactor = 0.005;
    if (item.name.includes('率')) changeFactor = 0.001;

    const change = (Math.random() - 0.45) * item.value * changeFactor;
    item.value += change;
    item.trend += (Math.random() - 0.5) * 0.2;
    if (item.trend > 20) item.trend = 20;
    if (item.trend < -20) item.trend = -20;
    return item;
  };

  totalData.value.forEach(updateItem);
  channelData.value.forEach(channel => {
    channel.data.forEach(updateItem);
  });
};

onMounted(async () => {
  await fetchSalesData();
  timer = setInterval(updateData, 2000);
});

onUnmounted(() => {
  if (timer) clearInterval(timer);
});

</script>

<style lang="scss" scoped>
.sales-indicators {
  width: 100%;
  height: auto;
  min-height: 100%;
  background: rgba(8, 35, 43, 0.7);
  border-radius: 10px;
  padding: 15px;
  box-sizing: border-box;
  color: #fff;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
  margin-top: 20px;
  
  .indicators-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    
    .title {
      font-size: 18px;
      font-weight: bold;
      color: #34ebd8;
    }
    
    .time {
      font-size: 14px;
      color: rgba(255, 255, 255, 0.6);
    }
  }
  
  .indicators-content {
    display: flex;
    flex-direction: column;
    height: auto;
    
    .indicators-total {
      background: rgba(255, 255, 255, 0.03);
      border-radius: 8px;
      padding: 15px;
      margin-bottom: 15px;
      
      .total-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        .total-title {
          font-size: 16px;
          color: #fff;
          font-weight: bold;
        }
      }
      
      .total-data {
        .data-row {
          display: flex;
          justify-content: space-between;
          margin-bottom: 15px;
          
          &:last-child {
            margin-bottom: 0;
          }
          
          .data-item {
            width: 23%;
            background: rgba(255, 255, 255, 0.05);
            border-radius: 6px;
            padding: 12px;
            box-sizing: border-box;
            display: flex;
            align-items: center;
            
            .item-icon {
              width: 40px;
              height: 40px;
              background: rgba(52, 235, 216, 0.2);
              border-radius: 50%;
              display: flex;
              justify-content: center;
              align-items: center;
              margin-right: 10px;
              
              i {
                color: #34ebd8;
                font-size: 18px;
              }
            }
            
            .item-info {
              flex: 1;
              
              .item-value {
                font-size: 16px;
                font-weight: bold;
                color: #34ebd8;
              }
              
              .item-name {
                font-size: 12px;
                color: rgba(255, 255, 255, 0.8);
                margin: 3px 0;
              }
              
              .item-trend {
                font-size: 12px;
                
                &.up {
                  color: #4caf50;
                }
                
                &.down {
                  color: #f44336;
                }
              }
            }
          }
        }
      }
    }
    
    .channels-section {
      background: rgba(255, 255, 255, 0.03);
      border-radius: 8px;
      padding: 15px;
      
      .channels-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 15px;
        
        .channels-title {
          font-size: 16px;
          color: #fff;
          font-weight: bold;
        }
        
        .channel-buttons {
          display: flex;
          gap: 10px;
          
          .channel-btn {
            background: rgba(255, 255, 255, 0.1);
            border: none;
            border-radius: 4px;
            padding: 6px 12px;
            color: rgba(255, 255, 255, 0.7);
            font-size: 13px;
            cursor: pointer;
            display: flex;
            align-items: center;
            transition: all 0.3s;
            
            i {
              margin-right: 6px;
              font-size: 14px;
            }
            
            &:hover {
              background: rgba(255, 255, 255, 0.2);
            }
            
            &.active {
              background: rgba(52, 235, 216, 0.2);
              color: #34ebd8;
            }
          }
        }
      }
      
      .channel-data-container {
        .channel-data {
          .data-row {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            
            .data-item {
              width: 12%;
              background: rgba(255, 255, 255, 0.05);
              border-radius: 6px;
              padding: 12px;
              box-sizing: border-box;
              display: flex;
              flex-direction: column;
              align-items: center;
              text-align: center;
              
              .item-icon {
                width: 36px;
                height: 36px;
                background: rgba(52, 235, 216, 0.2);
                border-radius: 50%;
                display: flex;
                justify-content: center;
                align-items: center;
                margin-bottom: 8px;
                
                i {
                  color: #34ebd8;
                  font-size: 16px;
                }
              }
              
              .item-info {
                width: 100%;
                
                .item-value {
                  font-size: 14px;
                  font-weight: bold;
                  color: #34ebd8;
                }
                
                .item-name {
                  font-size: 11px;
                  color: rgba(255, 255, 255, 0.8);
                  margin: 3px 0;
                }
              }
            }
          }
        }
      }
    }
  }
}
</style>