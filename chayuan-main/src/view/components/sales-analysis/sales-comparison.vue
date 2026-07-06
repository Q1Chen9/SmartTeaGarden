<template>
  <div class="sales-comparison">
    <div v-if="loading" class="loading-state">
      <i class="fas fa-spinner fa-spin"></i>
      <span>加载中...</span>
    </div>
    <div v-else-if="!hasData" class="no-data-state">
      <i class="fas fa-chart-bar"></i>
      <span>暂无产品销售数据</span>
    </div>
    <div v-else ref="chartContainer" class="chart-container"></div>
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

// 各品牌销量数据
const brandsData = ref([]);

const updateData = () => {
  brandsData.value = brandsData.value.map(brand => {
    const change = (Math.random() - 0.45) * brand.sales * 0.03;
    return { ...brand, sales: Math.max(2000, brand.sales + change) };
  });

  const sortedData = [...brandsData.value].sort((a, b) => b.sales - a.sales);

  chart.setOption({
    xAxis: {
      data: sortedData.map(item => item.name),
    },
    series: [{
      data: sortedData.map((item, index) => ({
        ...chart.getOption().series[0].data[index],
        value: item.sales
      }))
    }]
  });
};


const initChart = () => {
  if (!chartContainer.value) return;
  
  chart = echarts.init(chartContainer.value);
  
  // 排序从高到低
  const sortedData = [...brandsData.value].sort((a, b) => b.sales - a.sales);
  
  // 为不同品牌设置不同颜色
  const brandColors = [
    ['#43e97b', '#38f9d7'], // 西湖龙井 - 绿色渐变
    ['#6a82fb', '#8c9eff'], // 狮峰龙井 - 蓝色渐变
    ['#fa709a', '#fee140'], // 梅家坞龙井 - 粉红到黄色渐变
    ['#30cfd0', '#330867'], // 五云龙井 - 青色到深蓝渐变
    ['#a18cd1', '#fbc2eb'], // 虎跑龙井 - 紫色到粉色渐变
    ['#4facfe', '#00f2fe']  // 龙坞龙井 - 蓝色到青色渐变
  ];
  
  const option = {
    backgroundColor: 'transparent',
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '8%',
      containLabel: true
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: function(params) {
        const data = params[0];
        return `<div style="font-size:14px;color:#fff;font-weight:bold;margin-bottom:5px">${data.name}</div>
                <div style="font-size:12px;color:rgba(255,255,255,0.7)">
                销量: ${Math.round(data.value)}单
                </div>`;
      },
      backgroundColor: 'rgba(0,0,0,0.7)',
      borderColor: 'rgba(255,255,255,0.2)',
      borderWidth: 1,
      padding: 10,
      extraCssText: 'border-radius: 4px; box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);'
    },
    xAxis: {
      type: 'category',
      data: sortedData.map(item => item.name),
      axisLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.3)'
        }
      },
      axisLabel: {
        color: 'rgba(255, 255, 255, 0.7)',
        interval: 0,
        rotate: 30,
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      name: '销量',
      nameTextStyle: {
        color: 'rgba(255, 255, 255, 0.8)',
        fontSize: 12,
        padding: [0, 0, 0, -5] // 减少名称占用空间
      },
      splitLine: {
        lineStyle: {
          color: 'rgba(255, 255, 255, 0.1)'
        }
      },
      axisLine: {
        show: true,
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
      name: '销量',
      type: 'bar',
      barWidth: '60%',
      data: sortedData.map((item, index) => ({
        value: item.sales,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: brandColors[index][0] },
            { offset: 1, color: brandColors[index][1] }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowColor: 'rgba(' + brandColors[index][0].replace(/[^\d,]/g, '') + ', 0.5)'
          }
        }
      }))
    }]
  };
  
  chart.setOption(option);
  
  // 响应式调整大小
  window.addEventListener('resize', handleResize);
};

const handleResize = () => {
  chart && chart.resize();
};

const fetchBrandsData = async () => {
  try {
    loading.value = true;
    const productData = await getHomeData('sales', 'tea-sales-product');
    if (productData && productData.length > 0) {
      hasData.value = true;
      brandsData.value = productData.map(item => ({
        name: item.product_name || item.name,
        sales: parseValue(item.sales_quantity) || 0,
        highlight: false
      }));
    } else {
      hasData.value = false;
      brandsData.value = [];
    }
  } catch (e) {
    console.error('获取产品销量数据失败: ', e);
    hasData.value = false;
    brandsData.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(async () => {
  await fetchBrandsData();
  if (hasData.value) {
    initChart();
    dataTimer = setInterval(updateData, 2800);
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
.sales-comparison {
  width: 100%;
  height: 100%;
  
  .chart-container {
    width: 100%;
    height: 100%;
  }

  .loading-state, .no-data-state {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: rgba(255,255,255,0.8);
    flex-direction: column;
    gap: 8px;
  }
}
</style>