<template>
  <div class="item10">
    <div class="map-container" ref="mapContainer"></div>
    <div class="map-title">青芽茶园种植分布图</div>
    
    <!-- 数据统计面板 -->
    <div class="data-panel">
      <div class="panel-item">
        <div class="panel-label">总茶园数</div>
        <div class="panel-value">{{ totalTeaGardens }}</div>
      </div>
      <div class="panel-item">
        <div class="panel-label">平均指数</div>
        <div class="panel-value">{{ averageIndex }}</div>
      </div>
      <div class="panel-item">
        <div class="panel-label">优质茶园</div>
        <div class="panel-value">{{ highQualityGardens }}</div>
      </div>
    </div>
    
    <!-- 图例说明 -->
    <div class="legend-panel">
      <div class="legend-title">茶园等级</div>
      <div class="legend-items">
        <div class="legend-item">
          <div class="legend-color" style="background: rgba(35, 253, 192, 0.9)"></div>
          <span>优质茶园 (90-100)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color" style="background: rgba(0, 229, 255, 0.8)"></div>
          <span>良好茶园 (80-89)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color" style="background: rgba(0, 146, 202, 0.5)"></div>
          <span>一般茶园 (60-79)</span>
        </div>
      </div>
    </div>
    
    <!-- 实时数据指示器 -->
    <div class="realtime-indicator">
      <div class="indicator-dot"></div>
      <span>实时数据</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import * as echarts from 'echarts';

const mapContainer = ref(null);
let mapChart = null;

// 响应式数据
const teaGardenData = ref([
  // 临安区茶园 (适当分散)
  { name: '', value: [119.72, 30.23, 98], quality: '优质', area: 120, production: 850 },
  { name: '', value: [119.45, 30.35, 92], quality: '优质', area: 95, production: 720 },
  { name: '', value: [119.25, 30.14, 85], quality: '良好', area: 80, production: 580 },
  { name: '', value: [119.15, 30.25, 95], quality: '优质', area: 110, production: 780 },
  
  // 西湖区茶园 (核心产区)
  { name: '', value: [120.12, 30.25, 99], quality: '优质', area: 150, production: 980 },
  { name: '', value: [120.08, 30.20, 96], quality: '优质', area: 135, production: 920 },
  
  // 余杭区茶园 (北部山区)
  { name: '', value: [119.95, 30.45, 89], quality: '良好', area: 85, production: 680 },
  { name: '', value: [119.78, 30.52, 86], quality: '良好', area: 78, production: 620 },
  
  // 富阳区茶园 (南部丘陵)
  { name: '', value: [119.85, 30.05, 93], quality: '优质', area: 105, production: 750 },
  { name: '', value: [119.95, 29.98, 87], quality: '良好', area: 82, production: 640 },
  
  // 桐庐县茶园 (西南山区)
  { name: '', value: [119.68, 29.80, 90], quality: '优质', area: 98, production: 710 },
  { name: '', value: [119.45, 29.72, 85], quality: '良好', area: 75, production: 590 },
  
  // 建德市茶园 (西部山区)
  { name: '', value: [119.28, 29.48, 88], quality: '良好', area: 92, production: 670 },
  { name: '', value: [119.42, 29.65, 86], quality: '良好', area: 80, production: 600 },
  
  // 淳安县茶园 (千岛湖周边)
  { name: '', value: [118.95, 29.62, 91], quality: '优质', area: 115, production: 780 },
  { name: '', value: [118.75, 29.45, 83], quality: '良好', area: 72, production: 550 },
  
  // 萧山区茶园 (东南部)
  { name: '', value: [120.25, 30.15, 82], quality: '良好', area: 65, production: 520 },
  
  // 上城区茶园 (城区周边)
  { name: '', value: [120.18, 30.22, 88], quality: '良好', area: 45, production: 380 }
]);

// 计算属性
const totalTeaGardens = computed(() => teaGardenData.value.length);
const averageIndex = computed(() => {
  const sum = teaGardenData.value.reduce((acc, item) => acc + item.value[2], 0);
  return Math.round(sum / teaGardenData.value.length);
});
const highQualityGardens = computed(() => {
  return teaGardenData.value.filter(item => item.value[2] >= 90).length;
});

const initMap = async () => {
  try {
    // 获取杭州市GeoJSON数据
    const hangzhouJson = await fetch('/src/assets/geo/hangzhou.json')
      .then(res => {
        if (!res.ok) {
          throw new Error(`无法加载地图数据: ${res.status}`);
        }
        return res.json();
      })
      .catch(error => {
        console.error('加载杭州地图数据失败:', error);
        // 尝试使用相对路径
        return fetch('../../../assets/geo/hangzhou.json').then(res => res.json());
      });
    
    // 注册杭州地图
    echarts.registerMap('hangzhou', hangzhouJson);
    
    // 初始化地图
    if (mapContainer.value) {
      mapChart = echarts.init(mapContainer.value);
      
      // 地图配置项
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'item',
          formatter: function(params) {
            if (params.seriesName === '茶叶产地') {
              const data = teaGardenData.value.find(item => item.name === params.name);
              if (data) {
                return `
                  <div style="padding: 8px;">
                    <div style="font-size: 14px; font-weight: bold; color: #34ebd8; margin-bottom: 5px;">${params.name}</div>
                    <div style="margin-bottom: 3px;">种植指数: <span style="color: #23fdc0;">${data.value[2]}</span></div>
                    <div style="margin-bottom: 3px;">茶园等级: <span style="color: #23fdc0;">${data.quality}</span></div>
                    <div style="margin-bottom: 3px;">种植面积: <span style="color: #23fdc0;">${data.area}亩</span></div>
                    <div>年产量: <span style="color: #23fdc0;">${data.production}kg</span></div>
                  </div>
                `;
              }
            }
            return `${params.name}<br/>龙井茶种植指数: ${params.value || 'N/A'}`;
          },
          backgroundColor: 'rgba(8, 35, 43, 0.95)',
          borderColor: '#34ebd8',
          borderWidth: 2,
          textStyle: {
            color: '#fff',
            fontSize: 12
          },
          extraCssText: 'box-shadow: 0 0 15px rgba(52, 235, 216, 0.3);'
        },
        visualMap: {
          min: 60,
          max: 100,
          text: ['高', '低'],
          realtime: false,
          calculable: true,
          inRange: {
            color: ['rgba(0, 146, 202, 0.5)', 'rgba(0, 229, 255, 0.8)', 'rgba(35, 253, 192, 0.9)']
          },
          textStyle: {
            color: '#d5f1f8'
          },
          left: 10,
          bottom: 10
        },
        geo: {
            map: 'hangzhou',
            zoom: 1.2,
            scaleLimit: {
              min: 1.18,
              max: 2,
            },
            label: {
              show: true,

            },
            itemStyle: {   //普通状态下样式
              areaColor: '#d7effd',
            },
            emphasis: {
            label: {
              show: true,
              color: '#fff',
              fontSize: 14,
              fontWeight: 'bold'
            },
            itemStyle: {
              areaColor: 'rgba(35, 253, 192, 0.8)',
              borderColor: '#47C8FF',
              borderWidth: 3,
              shadowColor: 'rgba(0, 229, 255, 0.9)',
              shadowBlur: 15
            }
          },
          itemStyle: {
            areaColor: 'rgba(7, 30, 60, 0.5)',
            borderColor: 'rgba(0, 229, 255, 1)',
            borderWidth: 2.5,
            shadowColor: 'rgba(0, 229, 255, 0.7)',
            shadowBlur: 12
          },
          select: {
            itemStyle: {
              areaColor: 'rgba(35, 253, 192, 0.6)',
              borderColor: '#34ebd8',
              borderWidth: 3
            }
          },
          label: {
            show: true,
            color: 'rgba(255, 255, 255, 0.8)',
            fontSize: 12
          },
        },
        series: [
        // 茶叶标记点 - 使用更明显的效果
        {
          name: '茶叶产地',
          type: 'effectScatter',
          coordinateSystem: 'geo',
          symbol: 'circle',
          symbolSize: 15,
          showEffectOn: 'render',
          rippleEffect: {
            brushType: 'stroke',
            scale: 4,
            period: 3
          },
          hoverAnimation: true,
          itemStyle: {
            color: '#23fdc0',
            shadowBlur: 10,
            shadowColor: 'rgba(0, 229, 255, 0.8)'
          },
          emphasis: {
            scale: true
          },
          data: teaGardenData.value.map(item => ({
            name: item.name,
            value: item.value,
            itemStyle: {
              color: item.value[2] >= 90 ? '#23fdc0' : item.value[2] >= 80 ? '#00e5ff' : '#0092ca',
              shadowBlur: item.value[2] >= 90 ? 15 : 10,
              shadowColor: item.value[2] >= 90 ? 'rgba(35, 253, 192, 0.8)' : 'rgba(0, 229, 255, 0.6)'
            }
          })),
          zlevel: 2
        },
        // 添加文字标注层
        {
          name: '茶叶产地标签',
          type: 'scatter',
          coordinateSystem: 'geo',
          symbol: 'none',
          label: {
            show: true,
            position: 'right',
            formatter: '{b}',
            color: '#fff',
            fontSize: 12,
            backgroundColor: 'rgba(8, 35, 43, 0.7)',
            padding: [3, 5],
            borderRadius: 3
          },
          data: teaGardenData.value.map(item => ({
            name: item.name,
            value: item.value
          })),
          zlevel: 3
        }]
      };
      
      // 设置配置项
      mapChart.setOption(option);
      
      // 监听窗口大小变化，重新渲染图表
      window.addEventListener('resize', handleWindowResize);
    }
  } catch (error) {
    console.error('初始化地图失败:', error);
  }
};

// 在组件挂载后初始化地图
onMounted(() => {
  initMap();
});

// 定义窗口resize处理函数，便于移除
const handleWindowResize = () => {
  if (mapChart) {
    mapChart.resize();
  }
};

// 组件卸载时清除事件与实例
onUnmounted(() => {
  window.removeEventListener('resize', handleWindowResize);
  if (mapChart) {
    mapChart.dispose();
    mapChart = null;
  }
});
</script>

<style lang="scss" scoped>
.item10 {
  width: 100%;
  height: 100%;
  position: relative;
  background: rgba(8, 35, 43, 0.6);
  border-radius: 10px;
  box-shadow: 0 0 15px rgba(0, 0, 0, 0.3);
  overflow: hidden;

  .map-container {
  width: 100%;
  height: 100%;
}

  .map-title {
    position: absolute;
    top: 10px;
    left: 0;
    width: 100%;
    text-align: center;
    font-size: 20px;
    font-weight: bold;
    color: #34ebd8;
    text-shadow: 0 0 10px rgba(35, 253, 192, 0.5);
    z-index: 10;
  }
  
  // 数据统计面板
  .data-panel {
    position: absolute;
    top: 50px;
    right: 15px;
    background: rgba(8, 35, 43, 0.9);
    border: 1px solid rgba(52, 235, 216, 0.5);
    border-radius: 8px;
    padding: 12px;
    min-width: 120px;
    z-index: 10;
    box-shadow: 0 0 15px rgba(0, 0, 0, 0.3);
    
    .panel-item {
      margin-bottom: 8px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .panel-label {
        font-size: 11px;
        color: rgba(255, 255, 255, 0.7);
        margin-bottom: 2px;
      }
      
      .panel-value {
        font-size: 16px;
        font-weight: bold;
        color: #23fdc0;
        text-shadow: 0 0 8px rgba(35, 253, 192, 0.5);
      }
    }
  }
  
  // 图例说明
  .legend-panel {
    position: absolute;
    bottom: 15px;
    left: 15px;
    background: rgba(8, 35, 43, 0.9);
    border: 1px solid rgba(52, 235, 216, 0.5);
    border-radius: 8px;
    padding: 10px;
    z-index: 10;
    box-shadow: 0 0 15px rgba(0, 0, 0, 0.3);
    
    .legend-title {
      font-size: 12px;
      color: #34ebd8;
      font-weight: bold;
      margin-bottom: 8px;
      text-align: center;
    }
    
    .legend-items {
      .legend-item {
        display: flex;
        align-items: center;
        margin-bottom: 4px;
        font-size: 10px;
        color: rgba(255, 255, 255, 0.8);
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .legend-color {
          width: 12px;
          height: 8px;
          border-radius: 2px;
          margin-right: 6px;
          box-shadow: 0 0 4px rgba(0, 0, 0, 0.3);
        }
      }
    }
  }
  
  // 实时数据指示器
  .realtime-indicator {
    position: absolute;
    top: 50px;
    left: 15px;
    display: flex;
    align-items: center;
    background: rgba(8, 35, 43, 0.9);
    border: 1px solid rgba(52, 235, 216, 0.5);
    border-radius: 15px;
    padding: 6px 12px;
    font-size: 11px;
    color: #23fdc0;
    z-index: 10;
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.3);
    
    .indicator-dot {
      width: 8px;
      height: 8px;
      background: #23fdc0;
      border-radius: 50%;
      margin-right: 6px;
      animation: pulse 2s infinite;
      box-shadow: 0 0 8px rgba(35, 253, 192, 0.8);
    }
    
    @keyframes pulse {
      0%, 100% {
        opacity: 1;
        transform: scale(1);
      }
      50% {
        opacity: 0.6;
        transform: scale(1.2);
      }
    }
  }
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, 
      rgba(71, 200, 255, 0), 
      rgba(71, 200, 255, 0.5), 
      rgba(35, 253, 192, 0.8), 
      rgba(71, 200, 255, 0.5), 
      rgba(71, 200, 255, 0)
    );
  }
  
  &::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(90deg, 
      rgba(71, 200, 255, 0), 
      rgba(71, 200, 255, 0.5), 
      rgba(35, 253, 192, 0.8), 
      rgba(71, 200, 255, 0.5), 
      rgba(71, 200, 255, 0)
    );
  }
}
</style>
