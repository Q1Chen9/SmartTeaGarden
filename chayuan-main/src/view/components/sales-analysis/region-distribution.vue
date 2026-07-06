<template>
  <div class="region-distribution">
    <div v-if="loading" class="loading-overlay">
      <div class="loading-content">
        <i class="fas fa-spinner fa-spin"></i>
        <span>加载区域销售数据...</span>
      </div>
    </div>
    <div v-else-if="!hasData" class="no-data-overlay">
      <div class="no-data-content">
        <i class="fas fa-map-marked-alt"></i>
        <span>暂无区域销售数据</span>
      </div>
    </div>
    <template v-else>
      <div class="left-section">
        <div class="title">省份销量排行</div>
        <div class="ranking-list">
          <div class="ranking-item" v-for="(item, index) in regionData" :key="index">
            <div class="rank" :class="{'top-rank': index < 3}">{{ index + 1 }}</div>
            <div class="region-name">{{ item.name }}</div>
            <div class="sales-value">{{ item.value }}单</div>
            <div class="sales-bar">
              <div class="bar-inner" :style="{ width: (item.value / regionData[0].value * 100) + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
      <div class="right-section">
        <div ref="chartContainer" class="chart-container"></div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue';
import * as echarts from 'echarts';
import { getHomeData, arrayToObject, parseValue } from '@/utils/dataApi';

const chartContainer = ref(null);
let chart = null;
let dataTimer = null;
const loading = ref(true);
const hasData = ref(false);

const regionData = ref([]);

const updateData = () => {
  regionData.value = regionData.value.map(region => {
    const change = (Math.random() - 0.48) * region.value * 0.05;
    return { ...region, value: Math.max(100, Math.round(region.value + change)) };
  }).sort((a, b) => b.value - a.value);

  if (chart) {
    chart.setOption({
      series: [{
        data: regionData.value.map(item => ({
          value: item.value,
          name: item.name
        }))
      }]
    });
  }
};

const initChart = () => {
  if (!chartContainer.value) return;
  
  chart = echarts.init(chartContainer.value);
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: (params) => `${params.name}: ${params.value}单 (${params.percent.toFixed(0)}%)`,
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: 'rgba(255,255,255,0.2)',
      borderWidth: 1,
      padding: 10,
      extraCssText: 'border-radius: 4px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);'
    },
    legend: {
      show: false
    },
    series: [
      {
        name: '省份占比',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: 'rgba(0, 0, 0, 0.1)',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '14',
            fontWeight: 'bold',
            color: '#fff'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        labelLine: {
          show: false
        },
        data: regionData.value.map((item, index) => {
          const colors = [
            '#37A2FF', '#32C5E9', '#67E0E3', '#9FE6B8', '#FFDB5C',
            '#ff9f7f', '#fb7293', '#E062AE', '#7A6ADE', '#6A93EA'
          ];
          return {
            value: item.value,
            name: item.name,
            itemStyle: {
              color: colors[index % colors.length]
            }
          };
        })
      }
    ]
  };
  
  chart.setOption(option);
  
  // 响应式调整大小
  window.addEventListener('resize', handleResize);
};

const handleResize = () => {
  chart && chart.resize();
};

const fetchRegionData = async () => {
  try {
    loading.value = true;
    const regionResp = await getHomeData('sales', 'tea-sales-region');
    if (regionResp && regionResp.length > 0) {
      const mapped = regionResp.map(item => ({
        name: item.region || item.product_name || item.name,
        value: parseValue(item.sales_quantity) || 0
      })).filter(it => it.name && it.value >= 0);
      mapped.sort((a,b) => b.value - a.value);
      regionData.value = mapped;
      hasData.value = mapped.length > 0;
      if (chart) {
        chart.setOption({
          series: [{
            data: regionData.value.map((item, index) => {
              const colors = [
                '#37A2FF', '#32C5E9', '#67E0E3', '#9FE6B8', '#FFDB5C',
                '#ff9f7f', '#fb7293', '#E062AE', '#7A6ADE', '#6A93EA'
              ];
              return {
                value: item.value,
                name: item.name,
                itemStyle: { color: colors[index % colors.length] }
              };
            })
          }]
        });
      }
    } else {
      hasData.value = false;
      regionData.value = [];
    }
  } catch (err) {
    console.error('获取区域销售数据失败: ', err);
    hasData.value = false;
    regionData.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  initChart();
  await fetchRegionData();
  if (hasData.value) {
    dataTimer = setInterval(updateData, 3000);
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
</script>

<style lang="scss" scoped>
.region-distribution {
  width: 100%;
  height: 100%;
  display: flex;
  background: rgba(8, 35, 43, 0.7);
  border-radius: 10px;
  padding: 15px;
  box-sizing: border-box;
  color: #fff;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
  position: relative;
  
  .loading-overlay, .no-data-overlay {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    color: rgba(255,255,255,0.85);
    gap: 8px;
    background: rgba(8, 35, 43, 0.5);
    border-radius: 10px;
    z-index: 2;
  }
  
  .left-section {
    width: 100%;
    padding-right: 0px;
    
    .title {
      font-size: 16px;
      font-weight: bold;
      margin-bottom: 15px;
      color: #34ebd8;
    }
    
    .ranking-list {
      height: calc(100% - 30px);
      overflow-y: auto;
      
      &::-webkit-scrollbar {
        width: 5px;
      }
      
      &::-webkit-scrollbar-thumb {
        background: rgba(255, 255, 255, 0.2);
        border-radius: 2.5px;
      }
      
      &::-webkit-scrollbar-track {
        background: rgba(0, 0, 0, 0.1);
        border-radius: 2.5px;
      }
      
      .ranking-item {
        display: flex;
        align-items: center;
        padding: 8px 5px;
        border-bottom: 1px solid rgba(255, 255, 255, 0.05);
        
        &:last-child {
          border-bottom: none;
        }
        
        .rank {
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
          
          &.top-rank {
            background: linear-gradient(to right, #43e97b, #38f9d7);
            color: #000;
          }
        }
        
        .region-name {
          width: 60px;
          font-size: 14px;
          color: rgba(255, 255, 255, 0.9);
          margin-right: 10px;
        }
        
        .sales-value {
          width: 60px;
          font-size: 14px;
          color: #34ebd8;
          margin-right: 10px;
          text-align: right;
        }
        
        .sales-bar {
          flex: 1;
          height: 6px;
          background: rgba(255, 255, 255, 0.1);
          border-radius: 3px;
          overflow: hidden;
          
          .bar-inner {
            height: 100%;
            background: linear-gradient(to right, #43e97b, #38f9d7);
            border-radius: 3px;
          }
        }
      }
    }
  }
  
  .right-section {
    display: none;
    
    .chart-container {
      width: 100%;
      height: 100%;
    }
  }
}
</style>