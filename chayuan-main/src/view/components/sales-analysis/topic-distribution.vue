<template>
  <div class="topic-distribution">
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

const topicData = ref([]);

const updateData = () => {
  let totalValue = 100;
  const changes = topicData.value.map(() => (Math.random() - 0.5) * 1);
  let newValues = topicData.value.map((item, index) => item.value + changes[index]);

  const currentTotal = newValues.reduce((sum, v) => sum + v, 0);
  newValues = newValues.map(v => Math.max(2, (v / currentTotal) * totalValue));
  
  const finalTotal = newValues.reduce((sum, v) => sum + v, 0);
  const correction = totalValue / finalTotal;
  
  topicData.value.forEach((item, index) => {
    item.value = parseFloat((newValues[index] * correction).toFixed(1));
  });

  if (chart) {
    chart.setOption({
      legend: {
        formatter: function(name) {
          const item = topicData.value.find(item => item.name === name);
          return `${name} ${item.value.toFixed(0)}%`;
        }
      },
      series: [{
        data: topicData.value.map(item => ({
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
    title: {
      text: '',
      textStyle: {
        color: '#34ebd8',
        fontSize: 16,
        fontWeight: 'bold'
      },
      left: 'center',
      top: '5%'
    },
    tooltip: {
      trigger: 'item',
      formatter: (params) => `${params.name}: ${params.value.toFixed(0)}% (${params.percent.toFixed(0)}%)`,
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: 'rgba(255,255,255,0.2)',
      borderWidth: 1,
      padding: 10,
      extraCssText: 'border-radius: 4px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);'
    },
    legend: {
      type: 'scroll',
      orient: 'vertical',
      right: '5%',
      top: 'center',
      itemWidth: 10,
      itemHeight: 10,
      itemGap: 10,
      textStyle: {
        color: 'rgba(255, 255, 255, 0.7)',
        fontSize: 12
      },
      formatter: function(name) {
        const item = topicData.value.find(item => item.name === name);
        return `${name} ${item.value.toFixed(0)}%`;
      }
    },
    series: [
      {
        name: '话题占比',
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 4,
          borderColor: 'rgba(0, 0, 0, 0.1)',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold',
            formatter: (params) => `${params.name}: ${params.value.toFixed(0)}%`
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
        data: topicData.value.map(item => ({
          value: item.value,
          name: item.name,
          itemStyle: {
            color: item.color
          }
        }))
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

const fetchTopicData = async () => {
  try {
    loading.value = true;
    const revenueData = await getHomeData('sales', 'tea-revenue-analysis');
    
    if (revenueData && revenueData.length > 0) {
      hasData.value = true;
      // 基于后端数据生成话题分布
      const totalSales = revenueData.reduce((sum, item) => sum + parseValue(item.sales_quantity), 0);
      
      const productMap = {};
      revenueData.forEach(item => {
        const productName = item.product_name || item.name || '其他';
        if (productMap[productName]) {
          productMap[productName] += parseValue(item.sales_quantity);
        } else {
          productMap[productName] = parseValue(item.sales_quantity);
        }
      });
      
      // 转换为百分比数据
      const colorPalette = [
        '#37A2FF', '#32C5E9', '#67E0E3', '#9FE6B8', '#FFDB5C',
        '#ff9f7f', '#fb7293', '#E062AE', '#B966F5', '#8C64F0'
      ];
      
      topicData.value = Object.entries(productMap)
        .map(([name, quantity], index) => ({
          name,
          value: Math.round((quantity / totalSales) * 100 * 10) / 10, // 精确到一位小数
          color: colorPalette[index % colorPalette.length]
        }))
        .sort((a, b) => b.value - a.value)
        .slice(0, 8); // 取前8个主要话题
        
      // 确保总和为100%
      const currentTotal = topicData.value.reduce((sum, item) => sum + item.value, 0);
      if (currentTotal !== 100) {
        const adjustment = 100 / currentTotal;
        topicData.value.forEach(item => {
          item.value = Math.round(item.value * adjustment * 10) / 10;
        });
      }
    } else {
      hasData.value = false;
      topicData.value = [];
    }
  } catch (err) {
    console.error('获取话题分布数据失败: ', err);
    hasData.value = false;
    topicData.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await fetchTopicData();
  if (hasData.value) {
    initChart();
    dataTimer = setInterval(updateData, 2200);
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
.topic-distribution {
  width: 100%;
  height: 100%;
  background: rgba(8, 35, 43, 0.7);
  border-radius: 10px;
  padding: 15px;
  box-sizing: border-box;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.5);
  
  .chart-container {
    width: 100%;
    height: 100%;
  }
}
</style>