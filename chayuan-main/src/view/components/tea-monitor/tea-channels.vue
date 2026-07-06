<template>
  <div class="tea-channels">
    <div class="chart-container">
      <div class="chart-wrapper" ref="chartEl"></div>
      <!-- 空状态提示 -->
      <div v-if="!hasData" class="empty-state">
        <i class="fas fa-chart-line"></i>
        <p>暂无渠道数据</p>
      </div>
    </div>
    
    <div class="legend-list">
      <div class="legend-item" v-for="(item, index) in channelData" :key="index">
        <div class="legend-color" :style="{ background: item.itemStyle.color }"></div>
        <div class="legend-name">{{ item.name }} {{ item.value }}%</div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import { getHomeDataByCategory, arrayToObject, parseValue } from '@/utils/dataApi'

export default {
  name: 'TeaChannels',
  data() {
    return {
      chart: null,
      channelData: [],
      months: ['2025/03', '2025/02', '2025/01', '2024/12', '2024/11', '2024/10'],
      hasData: false
    }
  },
  async mounted() {
    await this.fetchData()
    this.initChart();
    window.addEventListener('resize', this.resizeChart);
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.resizeChart);
    if (this.chart) {
      this.chart.dispose();
      this.chart = null;
    }
  },
  methods: {
    initChart() {
      this.chart = echarts.init(this.$refs.chartEl);
      
      // 检查是否有数据
      const totalValue = this.channelData.reduce((sum, channel) => sum + channel.value, 0);
      const hasData = totalValue > 0;
      
      // 生成模拟的历史数据
      const generateHistoryData = (baseValue, volatility) => {
        return this.months.map(() => {
          if (!hasData) return 0;
          // 在基础值附近随机波动，但确保总和接近100%
          const randomChange = (Math.random() - 0.5) * volatility;
          return Math.max(1, baseValue + randomChange);
        });
      };
      
      // 为每个渠道生成历史数据
      const seriesData = this.channelData.map(channel => {
        return {
          name: channel.name,
          type: 'line',
          stack: '渠道占比',
          symbol: 'none',
          smooth: true,
          lineStyle: {
            width: 0
          },
          areaStyle: {
            color: channel.itemStyle.color,
            opacity: hasData ? 0.8 : 0.3
          },
          emphasis: {
            focus: 'series',
            areaStyle: {
              opacity: hasData ? 0.9 : 0.4
            }
          },
          data: generateHistoryData(channel.value, 4)
        };
      });
      
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross',
            label: {
              backgroundColor: '#6a7985'
            }
          },
          formatter: (params) => {
            let result = params[0].axisValueLabel + '<br/>';
            let sum = 0;
            
            // 计算总和并添加每个系列的数据
            params.forEach(param => {
              sum += param.data;
            });
            
            // 按照从大到小排序
            params.sort((a, b) => b.data - a.data);
            
            params.forEach(param => {
              const percentage = ((param.data / sum) * 100).toFixed(1);
              const color = param.color;
              result += `<span style="display:inline-block;margin-right:5px;border-radius:50%;width:10px;height:10px;background-color:${color};"></span>`;
              result += `${param.seriesName}: ${percentage}%<br/>`;
            });
            
            return result;
          }
        },
        legend: {
          show: false
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: this.months,
          axisLine: {
            lineStyle: {
              color: 'rgba(213, 241, 248, 0.2)'
            }
          },
          axisLabel: {
            color: 'rgba(213, 241, 248, 0.6)',
            fontSize: 10
          }
        },
        yAxis: {
          type: 'value',
          axisLine: {
            show: false
          },
          axisTick: {
            show: false
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(213, 241, 248, 0.1)'
            }
          },
          axisLabel: {
            color: 'rgba(213, 241, 248, 0.6)',
            fontSize: 10,
            formatter: '{value}%'
          }
        },
        series: seriesData
      };
      
      this.chart.setOption(option);
    },
    resizeChart() {
      this.chart && this.chart.resize();
    },
    async fetchData() {
      const channelsData = await getHomeDataByCategory('tea-channels')
      const channels = arrayToObject(channelsData)
      const colors = ['#FF5370', '#47C8FF', '#23fdc0', '#FFBA5A', '#A66CFF']
      const icons = ['fas fa-shopping-bag', 'fas fa-shopping-cart', 'fas fa-book', 'fas fa-tags', 'fas fa-shop']
      
      // 检查是否有数据，如果没有数据则显示0值
      const hasData = channelsData && channelsData.length > 0
      this.hasData = hasData
      
      this.channelData = [
        { name: '淘宝', value: hasData ? parseValue(channels['淘宝']?.value || 0) : 0, icon: icons[0], trend: 4.5, itemStyle: { color: colors[0] } },
        { name: '京东', value: hasData ? parseValue(channels['京东']?.value || 0) : 0, icon: icons[1], trend: 2.8, itemStyle: { color: colors[1] } },
        { name: '小红书', value: hasData ? parseValue(channels['小红书']?.value || 0) : 0, icon: icons[2], trend: 7.2, itemStyle: { color: colors[2] } },
        { name: '拼多多', value: hasData ? parseValue(channels['拼多多']?.value || 0) : 0, icon: icons[3], trend: 5.6, itemStyle: { color: colors[3] } },
        { name: '其他', value: hasData ? parseValue(channels['其他']?.value || 0) : 0, icon: icons[4], trend: -1.2, itemStyle: { color: colors[4] } }
      ]
    }
  }
}
</script>

<style lang="scss" scoped>
.tea-channels {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: row;
  padding: 6px;
  
  .chart-container {
    width: 75%;
    height: 100%;
    position: relative;
    
    .chart-wrapper {
      width: 100%;
      height: 100%;
    }
    
    .empty-state {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      text-align: center;
      color: rgba(213, 241, 248, 0.5);
      
      i {
        font-size: 24px;
        margin-bottom: 8px;
        display: block;
      }
      
      p {
        font-size: 12px;
        margin: 0;
      }
    }
  }
  
  .legend-list {
    width: 25%;
    height: 100%;
    padding-left: 5px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    
    .legend-item {
      display: flex;
      align-items: center;
      margin-bottom: 4px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .legend-color {
        width: 8px;
        height: 8px;
        border-radius: 2px;
        margin-right: 4px;
        flex-shrink: 0;
      }
      
      .legend-name {
        font-size: 9px;
        color: rgba(213, 241, 248, 0.8);
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
}
</style>