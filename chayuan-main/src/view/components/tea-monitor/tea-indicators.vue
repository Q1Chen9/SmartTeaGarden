<template>
  <div class="tea-indicators">
    <div class="indicator-wrapper" v-for="(item, index) in indicators" :key="index">
      <div class="indicator-card">
        <div class="indicator-icon">
          <i :class="item.icon || 'fas fa-circle' "></i>
        </div>
        <div class="indicator-content">
          <div class="indicator-value">{{ item.display }}</div>
          <div class="indicator-name">{{ item.name }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getHomeDataByCategory, arrayToObject, formatValue } from '@/utils/dataApi'

export default {
  name: 'TeaIndicators',
  data() {
    return {
      indicators: []
    }
  },
  async mounted() {
    await this.fetchData()
  },
  methods: {
    async fetchData() {
      const data = await getHomeDataByCategory('tea-indicators')
      const obj = arrayToObject(data)
      const list = [
        { key: '茶园面积', icon: 'fas fa-tree' },
        { key: '预测产量', icon: 'fas fa-scale-balanced' },
        { key: '预测产值', icon: 'fas fa-sack-dollar' },
        { key: '农户数量', icon: 'fas fa-house-user' }
      ]
      this.indicators = list.map(item => {
        const val = obj[item.key] || { value: '-', unit: '' }
        return {
          name: item.key,
          value: val.value,
          unit: val.unit,
          icon: item.icon,
          display: formatValue(val.value, val.unit)
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
/* 保持原样式不变 */
.tea-indicators {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: row;
  align-items: stretch;
  justify-content: space-between;
  gap: 10px;
  flex-wrap: nowrap; /* 横向单行排列 */
}

.indicator-wrapper {
  display: flex;
  flex: 1 1 0%;
  min-width: 0;
}

.indicator-card {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 8px;
  background: rgba(6, 30, 65, 0.5);
  border: 1px solid rgba(71, 200, 255, 0.2);
  width: 100%;
  height: 100%; /* 填充容器高度，避免溢出 */
  min-height: 0;
}

.indicator-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: rgba(35, 253, 192, 0.15);
  display: flex;
  justify-content: center;
  align-items: center;
  margin-right: 10px;
}

.indicator-icon i {
  font-size: 18px;
  color: #23fdc0;
}

.indicator-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.indicator-value {
  font-size: 26px;
  font-weight: 700;
  color: #d5f1f8;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 4px;
}

.indicator-name {
  font-size: 14px;
  color: rgba(213, 241, 248, 0.7);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>