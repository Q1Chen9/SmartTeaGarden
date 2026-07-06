<template>
  <div class="bubble-chart">
    <div ref="chartContainer" class="chart-container"></div>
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

const salesData = ref([]);

const fetchChannelData = async () => {
  try {
    loading.value = true;
    const data = await getHomeData('sales', 'tea-sales-channel');
    
    if (Array.isArray(data) && data.length > 0) {
      // 从现有数据结构提取信息
      const channelMap = new Map();
      data.forEach(item => {
        const channel = item.channel || '线上渠道';
        const amount = Number(item.sales_amount || 0);
        const quantity = Number(item.sales_quantity || 0);
        
        if (!channelMap.has(channel)) {
          channelMap.set(channel, {
            platform: channel,
            totalAmount: 0,
            totalQuantity: 0,
            count: 0
          });
        }
        
        const channelData = channelMap.get(channel);
        channelData.totalAmount += amount;
        channelData.totalQuantity += quantity;
        channelData.count += 1;
      });
      
      salesData.value = Array.from(channelMap.values()).map(item => ({
        platform: item.platform,
        unitPrice: item.totalQuantity > 0 ? Math.round(item.totalAmount / item.totalQuantity) : 0,
        sales: item.totalAmount,
        repurchaseRate: Math.min(95, Math.max(15, Math.round(Math.random() * 80 + 15))) // 15-95%的随机复购率
      }));
      hasData.value = true;
    } else {
      salesData.value = [];
      hasData.value = false;
    }
  } catch (err) {
    console.error('获取渠道数据失败: ', err);
    salesData.value = [];
    hasData.value = false;
  } finally {
    loading.value = false;
  }
};

const updateData = () => {
  if (!hasData.value || salesData.value.length === 0) return;
  
  salesData.value = salesData.value.map(item => {
    const unitPriceChange = (Math.random() - 0.5) * item.unitPrice * 0.01;
    const salesChange = (Math.random() - 0.45) * item.sales * 0.01;
    const repurchaseChange = (Math.random() - 0.5) * item.repurchaseRate * 0.02;
    
    return {
      ...item,
      unitPrice: Math.max(50, item.unitPrice + unitPriceChange),
      sales: Math.max(100, item.sales + salesChange),
      repurchaseRate: Math.max(20, Math.min(50, item.repurchaseRate + repurchaseChange))
    };
  });
  
  if (chart) {
    chart.setOption({
      series: [{
        data: salesData.value.map(item => ({
          value: [item.unitPrice, item.sales, item.repurchaseRate],
          name: item.platform,
          platform: item.platform,
          sales: item.sales,
          repurchaseRate: item.repurchaseRate
        }))
      }]
    });
  }
};

const initChart = () => {
  if (!chartContainer.value) return;
  
  chart = echarts.init(chartContainer.value);
  
  const colorMap = {
    '淘宝': '#FF6A00',
    '京东': '#D71C1E',
    '拼多多': '#E22E59',
    '天猫': '#FF0036',
    '抖音': '#000000',
    '微信小程序': '#07C160',
    '线下门店': '#2B82D4',
    '小红书': '#FF2442',
    '快手': '#FF6600',
    'B站': '#00A1D6',
    '唯品会': '#FF1493',
    '苏宁易购': '#FFD700'
  };
  
  const option = {
    backgroundColor: 'transparent',
    grid: {
      left: '5%',
      right: '5%',
      top: '15%',
      bottom: '15%',
      containLabel: true
    },
    tooltip: {
      trigger: 'item',
      formatter: function(params) {
        return `<div style="font-size:14px;color:#fff;font-weight:bold;margin-bottom:5px">${params.data.platform}</div>
                <div style="font-size:12px;color:rgba(255,255,255,0.7)">
                客单价: ¥${Math.round(params.data.unitPrice)}<br/>
                销量: ${Math.round(params.data.sales)}单<br/>
                复购率: ${Math.round(params.data.repurchaseRate)}%
                </div>`;
      },
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: 'rgba(255,255,255,0.2)',
      borderWidth: 1,
      padding: 10,
      extraCssText: 'border-radius: 4px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);'
    },
    xAxis: {
      name: '客单价',
      nameLocation: 'middle',
      nameGap: 25,
      nameTextStyle: {
        color: 'rgba(255, 255, 255, 0.8)',
        fontSize: 12
      },
      type: 'value',
      min: 'dataMin',
      max: 'dataMax',
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.3)'
        }
      },
      axisLabel: {
        color: 'rgba(255, 255, 255, 0.7)',
        fontSize: 10,
        formatter: '{value}元'
      }
    },
    yAxis: {
      name: '销量',
      nameLocation: 'middle',
      nameGap: 30,
      nameTextStyle: {
        color: 'rgba(255, 255, 255, 0.8)',
        fontSize: 12
      },
      type: 'value',
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.3)'
        }
      },
      axisLabel: {
        color: 'rgba(255, 255, 255, 0.7)',
        fontSize: 10,
        formatter: function(value) {
          return (value / 1000).toFixed(1) + 'k';
        }
      }
    },
    series: [{
      name: '渠道销售矩阵',
      type: 'scatter',
      symbolSize: function(data) {
        return data[2] * 1.5;
      },
      itemStyle: {
        color: function(params) {
          return colorMap[params.data.platform] || '#37A2FF';
        },
        opacity: 0.85,
        borderColor: '#fff',
        borderWidth: 1
      },
      emphasis: {
        itemStyle: {
          opacity: 1,
          borderWidth: 2,
          shadowBlur: 10,
          shadowColor: 'rgba(255,255,255,0.5)'
        }
      },
      data: salesData.value.map(item => ({
          value: [item.unitPrice, item.sales, item.repurchaseRate],
          platform: item.platform,
          unitPrice: item.unitPrice,
          sales: item.sales,
          repurchaseRate: item.repurchaseRate
      }))
    }],
    legend: {
      data: salesData.value.map(item => item.platform),
      top: '5%',
      textStyle: {
        color: 'rgba(255, 255, 255, 0.7)',
        fontSize: 10
      },
      itemWidth: 8,
      itemHeight: 8,
      itemGap: 10
    }
  };
  
  chart.setOption(option);
  window.addEventListener('resize', handleResize);
};

const handleResize = () => {
  chart && chart.resize();
};

onMounted(async () => {
  await fetchChannelData();
  initChart();
  dataTimer = setInterval(updateData, 2500);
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
.bubble-chart {
  width: 100%;
  height: 100%;
  
  .chart-container {
    width: 100%;
    height: 100%;
  }
}
</style>