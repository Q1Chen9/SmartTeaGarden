import axios from 'axios'

// API基础地址
const API_BASE = '/api/admin/data'

/**
 * 通用数据获取方法
 * @param {string} page 页面类型：home, monitor, sales, production
 * @param {string} category 分类过滤器（可选）
 * @returns {Promise<Array>} 数据列表
 */
export const getHomeData = async (page = 'home', category = null) => {
  try {
    const params = {
      pageIndex: 0,
      pageSize: 100 // 获取足够多的数据
    }
    
    if (category) {
      params.category = category
    }
    
    const response = await axios.get(`${API_BASE}/${page}`, { params })
    return response.data || []
  } catch (error) {
    console.error('获取数据失败:', error)
    return []
  }
}

/**
 * 按分类获取首页数据
 * @param {string} category 分类名称
 * @returns {Promise<Array>} 分类数据列表
 */
export const getHomeDataByCategory = async (category) => {
  return await getHomeData('home', category)
}

/**
 * 将数据数组转换为键值对对象
 * @param {Array} dataArray 数据数组
 * @returns {Object} 键值对对象
 */
export const arrayToObject = (dataArray) => {
  const result = {}
  dataArray.forEach(item => {
    result[item.name] = {
      value: item.value,
      unit: item.unit || '',
      type: item.type || 'text'
    }
  })
  return result
}

/**
 * 从数据中提取数值（去除逗号等格式符）
 * @param {string} value 原始值
 * @returns {number} 数值
 */
export const parseValue = (value) => {
  if (typeof value === 'number') return value
  const numStr = String(value).replace(/,/g, '')
  const num = parseFloat(numStr)
  return isNaN(num) ? 0 : num
}

/**
 * 格式化数值显示
 * @param {number|string} value 数值
 * @param {string} unit 单位
 * @returns {string} 格式化后的字符串
 */
export const formatValue = (value, unit = '') => {
  const numValue = parseValue(value)
  const formattedValue = numValue.toLocaleString()
  return unit ? `${formattedValue} ${unit}` : formattedValue
}