<template>
  <div class="tea-variety">
    <div class="chart-container">
      <div class="chart-wrapper" ref="chartEl"></div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getHomeDataByCategory, arrayToObject, parseValue } from '@/utils/dataApi'

export default {
  name: 'TeaVariety',
  data() {
    return {
      chart: null,
      varietyData: [],
      ageData: []
    }
  },
  async mounted() {
    await this.fetchData()
    this.initChart()
    window.addEventListener('resize', this.resizeChart)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.resizeChart)
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    async fetchData() {
      const varieties = arrayToObject(await getHomeDataByCategory('tea-variety'))
      const ages = arrayToObject(await getHomeDataByCategory('tea-age'))
      // 品种列表（按需求可排序）
      this.varietyData = [
        { 
          name: '龙井43号', 
          value: parseValue(varieties['龙井43号']?.value || varieties['龙井']?.value || 0),
          itemStyle: { color: '#4CAF50' }
        },
        { 
          name: '龙井群体种', 
          value: parseValue(varieties['龙井群体种']?.value || varieties['碧螺春']?.value || 0),
          itemStyle: { color: '#2196F3' }
        },
        { 
          name: '龙井长叶', 
          value: parseValue(varieties['龙井长叶']?.value || varieties['铁观音']?.value || 0),
          itemStyle: { color: '#FF9800' }
        },
        { 
          name: '其他品种', 
          value: parseValue(varieties['其他品种']?.value || varieties['其他']?.value || 0),
          itemStyle: { color: '#9C27B0' }
        }
      ]
      
      // 树龄数据映射到图表中使用的名称
      this.ageData = [
        { 
          name: '3年以下', 
          value: parseValue(ages['3年以下']?.value || ages['1-5年']?.value || 0),
          itemStyle: { color: '#81C784' }
        },
        { 
          name: '3-10年', 
          value: parseValue(ages['3-10年']?.value || ages['6-10年']?.value || 0),
          itemStyle: { color: '#64B5F6' }
        },
        { 
          name: '10-20年', 
          value: parseValue(ages['10-20年']?.value || ages['11-15年']?.value || 0),
          itemStyle: { color: '#FFB74D' }
        },
        { 
          name: '20年以上', 
          value: parseValue(ages['20年以上']?.value || ages['16年以上']?.value || 0),
          itemStyle: { color: '#F06292' }
        }
      ]
    },
    initChart() {
      this.$nextTick(() => {
        this.chart = echarts.init(this.$refs.chartEl);
        
        // 准备数据
        const varietyNames = this.varietyData.map(item => item.name);
        const varietyValues = this.varietyData.map(item => item.value);
        const varietyColors = this.varietyData.map(item => item.itemStyle.color);
        
        const ageNames = this.ageData.map(item => item.name);
        const ageValues = this.ageData.map(item => item.value);
        const ageColors = this.ageData.map(item => item.itemStyle.color);
        
        const option = {
          backgroundColor: 'transparent',
          grid: {
            left: '3%',
            right: '4%',
            bottom: '8%',
            top: '5%',
            containLabel: true
          },
          tooltip: {
            trigger: 'item',
            axisPointer: {
              type: 'shadow'
            },
            formatter: function(params) {
              // 只显示当前悬停的项目
              if (params.value === '-') return '';
              
              const categoryName = params.seriesIndex < 4 ? '茶叶品种' : '茶树茶龄';
              
              return `<div style="font-size:12px;">
                <div style="margin-bottom:5px;"><b>${categoryName}</b></div>
                <div style="display:flex;align-items:center;">
                  <span style="display:inline-block;width:8px;height:8px;border-radius:4px;background:${params.color};margin-right:5px;"></span>
                  <span>${params.seriesName}: ${params.value}%</span>
                </div>
              </div>`;
            }
          },
          xAxis: {
            type: 'value',
            max: 100,
            axisLine: {
              lineStyle: {
                color: 'rgba(213, 241, 248, 0.2)'
              }
            },
            axisLabel: {
              color: 'rgba(213, 241, 248, 0.6)',
              fontSize: 10,
              formatter: '{value}%'
            },
            splitLine: {
              lineStyle: {
                color: 'rgba(213, 241, 248, 0.1)'
              }
            }
          },
          yAxis: [
            {
              type: 'category',
              data: ['茶叶品种', '茶树茶龄'],
              axisLine: {
                lineStyle: {
                  color: 'rgba(213, 241, 248, 0.2)'
                }
              },
              axisLabel: {
                color: 'rgba(213, 241, 248, 0.9)',
                fontSize: 12
              },
              axisTick: {
                show: false
              }
            }
          ],
          series: [
            {
              name: '龙井43号',
              type: 'bar',
              stack: '茶叶品种',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: [varietyValues[0], '-'],
              itemStyle: {
                color: varietyColors[0]
              },
              label: {
                show: varietyValues[0] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '龙井群体种',
              type: 'bar',
              stack: '茶叶品种',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: [varietyValues[1], '-'],
              itemStyle: {
                color: varietyColors[1]
              },
              label: {
                show: varietyValues[1] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '龙井长叶',
              type: 'bar',
              stack: '茶叶品种',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: [varietyValues[2], '-'],
              itemStyle: {
                color: varietyColors[2]
              },
              label: {
                show: varietyValues[2] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '其他品种',
              type: 'bar',
              stack: '茶叶品种',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: [varietyValues[3], '-'],
              itemStyle: {
                color: varietyColors[3]
              },
              label: {
                show: varietyValues[3] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '3年以下',
              type: 'bar',
              stack: '茶树茶龄',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: ['-', ageValues[0]],
              itemStyle: {
                color: ageColors[0]
              },
              label: {
                show: ageValues[0] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '3-10年',
              type: 'bar',
              stack: '茶树茶龄',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: ['-', ageValues[1]],
              itemStyle: {
                color: ageColors[1]
              },
              label: {
                show: ageValues[1] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '10-20年',
              type: 'bar',
              stack: '茶树茶龄',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: ['-', ageValues[2]],
              itemStyle: {
                color: ageColors[2]
              },
              label: {
                show: ageValues[2] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            },
            {
              name: '20年以上',
              type: 'bar',
              stack: '茶树茶龄',
              emphasis: {
                focus: 'self',
                itemStyle: {
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)'
                }
              },
              data: ['-', ageValues[3]],
              itemStyle: {
                color: ageColors[3]
              },
              label: {
                show: ageValues[3] > 5,
                position: 'inside',
                formatter: '{c}%',
                fontSize: 10,
                color: '#fff'
              }
            }
          ]
        };
        
        this.chart.setOption(option);
      });
    },
    resizeChart() {
      this.chart && this.chart.resize();
    }
  }
}
</script>

<style lang="scss" scoped>
.tea-variety {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  
  .chart-container {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    
    .chart-wrapper {
      flex: 1;
      width: 100%;
    }
  }
}
</style>