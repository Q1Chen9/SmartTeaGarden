<template>
  <div class="data-management">
    <!-- 固定顶部导航栏 -->
    <div class="top-navbar">
      <div class="navbar-content">
        <div class="navbar-left">
          <h1 class="navbar-title">
            <i class="fas fa-database"></i>
            数据中心
          </h1>
          <div class="navbar-breadcrumb">
            <span>管理后台</span>
            <i class="fas fa-chevron-right"></i>
            <span class="current">数据管理</span>
          </div>
        </div>
        <div class="navbar-actions">
          <el-button type="primary" icon="Refresh" @click="refreshData" size="small">刷新</el-button>
          <el-button type="success" icon="Plus" @click="showCreateDialog" size="small">新增</el-button>
          <el-button type="info" icon="Upload" @click="showImportDialog" size="small">导入</el-button>
        </div>
      </div>
    </div>

    <!-- 可滚动内容区域 -->
    <div class="scrollable-content">
    
    <!-- 页面选择器 -->
    <div class="page-selector-card">
      <div class="selector-header">
        <h3>数据表选择</h3>
        <span class="selector-desc">选择要管理的数据类型</span>
      </div>
      <el-radio-group v-model="currentPage" @change="onPageChange" class="page-tabs">
        <el-radio-button label="home" class="tab-item">
          <div class="tab-content">
            <i class="fas fa-home"></i>
            <span>首页数据</span>
            <small>主页展示数据</small>
          </div>
        </el-radio-button>
        <el-radio-button label="monitor" class="tab-item">
          <div class="tab-content">
            <i class="fas fa-chart-line"></i>
            <span>监控数据</span>
            <small>实时监控参数</small>
          </div>
        </el-radio-button>
        <el-radio-button label="sales" class="tab-item">
          <div class="tab-content">
            <i class="fas fa-shopping-cart"></i>
            <span>销售数据</span>
            <small>销售业绩统计</small>
          </div>
        </el-radio-button>
        <el-radio-button label="production" class="tab-item">
          <div class="tab-content">
            <i class="fas fa-industry"></i>
            <span>生产数据</span>
            <small>生产过程数据</small>
          </div>
        </el-radio-button>
      </el-radio-group>
    </div>

    <!-- 搜索和筛选 -->
    <div class="search-card">
      <div class="search-row">
        <div class="search-left">
          <el-input
            v-model="searchText"
            placeholder="搜索数据..."
            prefix-icon="Search"
            clearable
            @input="handleSearch"
            class="search-input"
          />
          <el-select v-model="categoryFilter" placeholder="筛选分类" clearable @change="handleCategoryFilter" class="category-filter">
            <el-option label="全部分类" value="" />
            <el-option 
              v-for="category in uniqueCategories" 
              :key="category" 
              :label="category" 
              :value="category" 
            />
          </el-select>
          <el-button-group class="view-mode-toggle">
            <el-button :type="viewMode === 'table' ? 'primary' : ''" @click="viewMode = 'table'" size="small">
              <i class="fas fa-table"></i> 表格视图
            </el-button>
            <el-button :type="viewMode === 'cards' ? 'primary' : ''" @click="() => { viewMode = 'cards'; categoryFilter = '' }" size="small">
              <i class="fas fa-th-large"></i> 分类卡片
            </el-button>
          </el-button-group>
        </div>
        <div class="search-right">
          <el-button-group>
            <el-button icon="Download" @click="exportData">导出</el-button>
            <el-button icon="Upload" @click="showImportDialog">导入</el-button>
          </el-button-group>
        </div>
      </div>
    </div>

    <!-- 数据统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fas fa-database"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ filteredData.length }}</div>
          <div class="stat-label">总记录数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fas fa-tags"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ uniqueCategories.length }}</div>
          <div class="stat-label">分类数量</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fas fa-clock"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ lastUpdateTime }}</div>
          <div class="stat-label">最后更新</div>
        </div>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-card" ref="tableCardRef" v-if="viewMode === 'table'">
      <div class="table-header">
        <h3>数据列表</h3>
        <div class="table-actions">
          <el-checkbox v-model="showSelectColumn" @change="toggleSelectColumn">批量操作</el-checkbox>
          <el-button 
            v-if="selectedRows.length > 0" 
            type="danger" 
            icon="Delete" 
            @click="batchDelete"
            size="small"
          >
            删除选中 ({{ selectedRows.length }})
          </el-button>
        </div>
      </div>
      
      <el-table 
        ref="tableRef"
        :data="paginatedData" 
        style="width: 100%" 
        v-loading="loading"
        :height="tableHeight"
        @selection-change="handleSelectionChange"
        :header-cell-style="{ backgroundColor: '#f5f7fa', color: '#606266' }"
        :row-style="{ cursor: 'pointer' }"
        @row-click="handleRowClick"
      >
        <el-table-column v-if="showSelectColumn" type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column
          v-for="column in currentColumns"
          :key="column.prop"
          :prop="column.prop"
          :label="column.label"
          :width="column.width"
          :sortable="column.sortable !== false"
          :show-overflow-tooltip="true"
        >
          <template #default="scope" v-if="column.prop === 'category'">
            <el-tag :type="getCategoryTagType(scope.row.category)" size="small">
              {{ scope.row.category }}
            </el-tag>
          </template>
          <template #default="scope" v-else-if="column.prop === 'type'">
            <el-tag :type="scope.row.type === 'number' ? 'success' : 'info'" size="small">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" type="primary" icon="Edit" @click.stop="editRow(scope.row)">
                编辑
              </el-button>
              <el-button size="small" icon="CopyDocument" @click.stop="duplicateRow(scope.row)">
                复制
              </el-button>
              <el-button size="small" type="danger" icon="Delete" @click.stop="deleteRow(scope.row)">
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper" ref="paginationRef">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredData.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <!-- 分类卡片视图 -->
    <div v-else class="category-grid">
      <div v-for="(items, cat) in groupedByCategory" :key="cat" class="category-card">
        <div class="category-card__header">
          <div class="category-card__title">
            <el-tag type="success" effect="dark">{{ cat }}</el-tag>
            <span>共 {{ items.length }} 条</span>
          </div>
          <div>
            <el-button type="primary" size="small" @click="() => { categoryFilter = cat; viewMode = 'table' }">查看表格</el-button>
          </div>
        </div>
        <div class="category-card__body">
          <div v-if="items.length === 0" class="empty-category">
            <i class="fas fa-inbox"></i>
            <span>暂无数据</span>
            <el-button type="primary" size="small" @click="() => showCreateDialog(cat)" style="margin-top: 8px;">
              添加数据
            </el-button>
          </div>
          <div v-else>
            <div v-for="row in items.slice(0, 8)" :key="row.id" class="category-item-row">
              <span class="name">{{ getDisplayName(row) }}</span>
              <span class="value">{{ getDisplayValue(row) }}</span>
            </div>
            <div v-if="items.length > 8" style="margin-top:8px;text-align:right;">
              <el-button text size="small" @click="() => { categoryFilter = cat; viewMode = 'table' }">查看更多</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div class="dialog-content">
        <el-form
          ref="formRef"
          :model="formData"
          :rules="formRules"
          label-width="120px"
          label-position="left"
        >
          <div class="form-grid">
            <el-form-item
              v-for="field in currentFields"
              :key="field.prop"
              :label="field.label"
              :prop="field.prop"
              :class="{ 'form-item-required': field.required }"
            >
              <el-input
                v-if="field.type === 'text'"
                v-model="formData[field.prop]"
                :placeholder="field.placeholder || `请输入${field.label}`"
                clearable
              />
              <el-input-number
                v-else-if="field.type === 'number'"
                v-model="formData[field.prop]"
                :min="0"
                :precision="2"
                style="width: 100%"
                :placeholder="`请输入${field.label}`"
              />
              <el-date-picker
                v-else-if="field.type === 'datetime' || field.type === 'date'"
                v-model="formData[field.prop]"
                :type="field.type"
                :placeholder="`选择${field.label}`"
                style="width: 100%"
                format="YYYY-MM-DD HH:mm:ss"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
              <el-select
                v-else-if="field.type === 'select'"
                v-model="formData[field.prop]"
                :placeholder="`请选择${field.label}`"
                style="width: 100%"
                clearable
              >
                <el-option
                  v-for="option in field.options"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
              
              <div v-if="field.prop === 'category'" class="category-suggestions">
                <small class="suggestion-label">常用分类:</small>
                <el-tag 
                  v-for="cat in getCurrentCategorySuggestions()" 
                  :key="cat"
                  @click="formData.category = cat"
                  class="category-suggestion"
                  size="small"
                  type="info"
                >
                  {{ cat }}
                </el-tag>
              </div>
            </el-form-item>
          </div>
        </el-form>
      </div>
      
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleSubmit" size="large" :loading="submitting">
            {{ dialogMode === 'create' ? '新增' : '保存' }}
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="数据导入" width="500px">
      <div class="import-content">
        <el-upload
          drag
          :auto-upload="false"
          :on-change="handleFileChange"
          :show-file-list="false"
          accept=".json,.csv"
        >
          <i class="el-icon-upload"></i>
          <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
          <div class="el-upload__tip">支持 JSON 和 CSV 格式</div>
        </el-upload>
        <div v-if="importFile" class="import-preview">
          <p>已选择文件: {{ importFile.name }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="importDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleImport" :disabled="!importFile">导入</el-button>
      </template>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { Plus, Edit, Delete, CopyDocument, Search, Download, Upload, Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

const currentPage = ref('home')
const tableData = ref([])
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const importDialogVisible = ref(false)
const dialogMode = ref('create')
const formRef = ref()
const formData = ref({})
const searchText = ref('')
const categoryFilter = ref('')
const showSelectColumn = ref(false)
const selectedRows = ref([])
const importFile = ref(null)
const tableRef = ref(null)
const tableCardRef = ref(null)
const paginationRef = ref(null)
const tableHeight = ref(420)
// 新增：视图模式（table/cards）
const viewMode = ref('table')

// 顶部导航按钮适配旧逻辑

// 计算表格高度（随浏览器大小自适应）
const computeTableHeight = () => {
  try {
    const viewportH = window.innerHeight || document.documentElement.clientHeight
    const tableEl = tableRef.value?.$el
    const cardEl = tableCardRef.value
    if (!tableEl || !cardEl) return

    const tableRect = tableEl.getBoundingClientRect()
    const cardRect = cardEl.getBoundingClientRect()

    const headerEl = cardEl.querySelector('.table-header')
    const headerH = headerEl ? headerEl.offsetHeight : 0
    const paginationH = paginationRef.value?.offsetHeight || 0

    // 计算卡片内可用高度（扣除 header、分页、内边距等）
    let available = Math.floor(cardRect.height - headerH - paginationH - 24) // 24 作为安全余量
// 如果卡片高度不足（页面内容较少），允许表格自适应内容高度
if (available < 280) {
  tableHeight.value = 280
} else {
  tableHeight.value = available
}
  } catch (e) {
    // fallback
    tableHeight.value = 420
  }
}

// 窗口尺寸变化时重新计算
const onResize = () => {
  computeTableHeight()
}

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 首页分类建议
const homeCategorySuggestions = [
  'env-health', 'tea-indicators', 'tea-sales', 'tea-variety', 
  'tea-age', 'tea-harvest-pick', 'tea-harvest-production', 
  'tea-harvest-package', 'tea-harvest-summary', 'tea-channels', 
  'tea-regions', 'tea-inventory', 'tea-inventory-boxes', 'tea-inventory-summary'
]

// 销售数据分类建议
const salesCategorySuggestions = [
  'tea-sales-monthly', 'tea-sales-quarterly', 'tea-sales-yearly', 'tea-sales-daily',
  'tea-sales-product', 'tea-sales-region', 'tea-sales-channel', 'tea-sales-customer',
  'tea-revenue-analysis', 'tea-market-share', 'tea-sales-trend', 'tea-sales-forecast'
]

// 监控数据分类建议
const monitorCategorySuggestions = [
  'env-temperature', 'env-humidity', 'env-ph', 'env-light',
  'soil-moisture', 'soil-nutrients', 'weather-data', 'air-quality',
  'irrigation-system', 'pest-monitoring', 'growth-monitoring', 'equipment-status'
]

// 生产数据分类建议
const productionCategorySuggestions = [
  'tea-picking', 'tea-processing', 'tea-drying', 'tea-packaging',
  'quality-control', 'batch-tracking', 'worker-performance', 'equipment-maintenance',
  'production-schedule', 'material-usage', 'waste-management', 'safety-records'
]

// 对话框标题
const dialogTitle = computed(() => {
  const pageNames = { home: '首页数据', monitor: '监控数据', sales: '销售数据', production: '生产数据' }
  const action = dialogMode.value === 'create' ? '新增' : '编辑'
  return `${action}${pageNames[currentPage.value] || '数据'}`
})

// 不同页面的字段配置（优化后）
const pageConfigs = {
  home: {
    columns: [
      { prop: 'category', label: '分类', width: 140 },
      { prop: 'name', label: '名称', width: 150 },
      { prop: 'value', label: '值', width: 120 },
      { prop: 'unit', label: '单位', width: 80 },
      { prop: 'type', label: '类型', width: 100 },
      { prop: 'created_at', label: '创建时间', width: 160 },
    ],
    fields: [
      { prop: 'category', label: '分类', type: 'text', required: true, placeholder: '如: tea-indicators' },
      { prop: 'name', label: '名称', type: 'text', required: true, placeholder: '如: 茶园面积' },
      { prop: 'value', label: '值', type: 'text', required: true, placeholder: '如: 8,520 或 87' },
      { prop: 'unit', label: '单位', type: 'text', placeholder: '如: 亩、分、%' },
      { prop: 'type', label: '类型', type: 'select', options: [
        { label: 'text - 文本', value: 'text' },
        { label: 'number - 数值', value: 'number' }
      ], required: true },
    ]
  },
  monitor: {
    columns: [
      { prop: 'category', label: '分类', width: 140 },
      { prop: 'parameter_name', label: '参数名称', width: 150 },
      { prop: 'parameter_value', label: '参数值', width: 120 },
      { prop: 'unit', label: '单位', width: 80 },
      { prop: 'location', label: '位置', width: 120 },
      { prop: 'status', label: '状态', width: 100 },
    ],
    fields: [
      { prop: 'category', label: '分类', type: 'text', required: true, placeholder: '如: env-temperature' },
      { prop: 'parameter_name', label: '参数名称', type: 'text', required: true },
      { prop: 'parameter_value', label: '参数值', type: 'text', required: true },
      { prop: 'unit', label: '单位', type: 'text' },
      { prop: 'location', label: '位置', type: 'text' },
      { prop: 'status', label: '状态', type: 'select', options: [
        { label: '正常', value: '正常' },
        { label: '异常', value: '异常' },
        { label: '离线', value: '离线' }
      ]},
    ]
  },
  sales: {
    columns: [
      { prop: 'category', label: '分类', width: 140 },
      { prop: 'product_name', label: '产品名称', width: 150 },
      { prop: 'sales_quantity', label: '销量', width: 100 },
      { prop: 'sales_amount', label: '收入', width: 120 },
      { prop: 'region', label: '地区', width: 120 },
      { prop: 'channel', label: '渠道', width: 120 },
      { prop: 'sale_date', label: '销售日期', width: 160 },
    ],
    fields: [
      { prop: 'category', label: '分类', type: 'text', required: true, placeholder: '如: tea-sales-monthly' },
      { prop: 'product_name', label: '产品名称', type: 'text', required: true },
      { prop: 'sales_quantity', label: '销量', type: 'number', required: true },
      { prop: 'sales_amount', label: '收入', type: 'number', required: true },
      { prop: 'region', label: '地区', type: 'text' },
      { prop: 'channel', label: '渠道', type: 'text' },
      { prop: 'sale_date', label: '销售日期', type: 'datetime' },
    ]
  },
  production: {
    columns: [
      { prop: 'category', label: '分类', width: 140 },
      { prop: 'process_step', label: '工艺步骤', width: 120 },
      { prop: 'parameter_name', label: '参数名称', width: 150 },
      { prop: 'parameter_value', label: '参数值', width: 120 },
      { prop: 'unit', label: '单位', width: 80 },
      { prop: 'worker_name', label: '工人姓名', width: 100 },
      { prop: 'batch_number', label: '批次号', width: 120 },
      { prop: 'production_date', label: '生产日期', width: 120 },
    ],
    fields: [
      { prop: 'category', label: '分类', type: 'text', required: true, placeholder: '如: tea-picking' },
      { prop: 'process_step', label: '工艺步骤', type: 'text', required: true },
      { prop: 'parameter_name', label: '参数名称', type: 'text', required: true },
      { prop: 'parameter_value', label: '参数值', type: 'text', required: true },
      { prop: 'unit', label: '单位', type: 'text' },
      { prop: 'worker_name', label: '工人姓名', type: 'text' },
      { prop: 'batch_number', label: '批次号', type: 'text' },
      { prop: 'production_date', label: '生产日期', type: 'date', required: true },
    ]
  }
}

const currentColumns = computed(() => pageConfigs[currentPage.value]?.columns || [])
const currentFields = computed(() => pageConfigs[currentPage.value]?.fields || [])

// 筛选和搜索
const filteredData = computed(() => {
  let data = tableData.value
  
  if (searchText.value) {
    const search = searchText.value.toLowerCase()
    data = data.filter(row => 
      Object.values(row).some(val => 
        String(val).toLowerCase().includes(search)
      )
    )
  }
  
  if (categoryFilter.value) {
    data = data.filter(row => row.category === categoryFilter.value)
  }
  
  return data
})

const paginatedData = computed(() => {
  const start = (pagination.page - 1) * pagination.size
  const end = start + pagination.size
  return filteredData.value.slice(start, end)
})

const uniqueCategories = computed(() => {
  return [...new Set(tableData.value.map(item => item.category))].filter(Boolean)
})

// 新增：将数据按分类分组
const groupedByCategory = computed(() => {
  const groups = {}
  
  // 首先为所有预定义分类创建空数组
  const categorySuggestions = {
    home: homeCategorySuggestions,
    sales: salesCategorySuggestions,
    monitor: monitorCategorySuggestions,
    production: productionCategorySuggestions
  }
  
  const suggestions = categorySuggestions[currentPage.value] || []
  suggestions.forEach(category => {
    groups[category] = []
  })
  
  // 然后将实际数据分组到对应分类中
  filteredData.value.forEach(item => {
    const key = item.category || '未分类'
    if (!groups[key]) groups[key] = []
    groups[key].push(item)
  })
  
  return groups
})

const lastUpdateTime = computed(() => {
  const dates = tableData.value.map(item => item.updated_at || item.created_at).filter(Boolean)
  if (dates.length === 0) return '暂无'
  return new Date(Math.max(...dates.map(d => new Date(d)))).toLocaleString()
})

const formRules = computed(() => {
  const rules = {}
  currentFields.value.forEach(field => {
    if (field.required) {
      rules[field.prop] = [{ required: true, message: `请输入${field.label}`, trigger: 'blur' }]
    }
  })
  return rules
})

// 获取当前页面的分类建议
const getCurrentCategorySuggestions = () => {
  const categorySuggestions = {
    home: homeCategorySuggestions,
    sales: salesCategorySuggestions,
    monitor: monitorCategorySuggestions,
    production: productionCategorySuggestions
  }
  return categorySuggestions[currentPage.value] || []
}

// API 基础路径
const API_BASE = '/api/admin/data'

const fetchData = async () => {
  loading.value = true
  try {
    const response = await axios.get(`${API_BASE}/${currentPage.value}`, {
      params: {
        pageIndex: 0,
        pageSize: 1000 // 获取更多数据用于前端筛选
      }
    })
    tableData.value = response.data || []
    await nextTick()
    computeTableHeight()
  } catch (error) {
    ElMessage.error('获取数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

const onPageChange = () => {
  pagination.page = 1
  searchText.value = ''
  categoryFilter.value = ''
  selectedRows.value = []
  showSelectColumn.value = false
  fetchData()
  nextTick().then(computeTableHeight)
}

const refreshData = () => {
  ElMessage.success('数据已刷新')
  fetchData()
}

const handleSizeChange = (val) => {
  pagination.size = val
  pagination.page = 1
}

const handleCurrentChange = (val) => {
  pagination.page = val
}

const handleSearch = () => {
  pagination.page = 1
}

const handleCategoryFilter = () => {
  pagination.page = 1
}

const showCreateDialog = (presetCategory = null) => {
  dialogMode.value = 'create'
  formData.value = presetCategory ? { category: presetCategory } : {}
  dialogVisible.value = true
}

const editRow = (row) => {
  dialogMode.value = 'edit'
  formData.value = { ...row }
  dialogVisible.value = true
}

const duplicateRow = (row) => {
  dialogMode.value = 'create'
  const { id, created_at, updated_at, ...rowData } = row
  formData.value = { ...rowData, name: `${rowData.name}_副本` }
  dialogVisible.value = true
}

const deleteRow = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除"${row.name || row.id}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    await axios.delete(`${API_BASE}/${currentPage.value}/${row.id}`)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (dialogMode.value === 'create') {
      await axios.post(`${API_BASE}/${currentPage.value}`, formData.value)
      ElNotification.success({
        title: '新增成功',
        message: `数据"${formData.value.name || '新记录'}"已添加`
      })
    } else {
      await axios.put(`${API_BASE}/${currentPage.value}/${formData.value.id}`, formData.value)
      ElNotification.success({
        title: '编辑成功',
        message: `数据"${formData.value.name || '记录'}"已更新`
      })
    }
    
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error(dialogMode.value === 'create' ? '新增失败' : '编辑失败')
    console.error(error)
  } finally {
    submitting.value = false
  }
}

const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

const toggleSelectColumn = () => {
  selectedRows.value = []
}

const batchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selectedRows.value.length} 条数据吗？`, '批量删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    
    const promises = selectedRows.value.map(row => 
      axios.delete(`${API_BASE}/${currentPage.value}/${row.id}`)
    )
    
    await Promise.all(promises)
    ElMessage.success(`成功删除 ${selectedRows.value.length} 条数据`)
    selectedRows.value = []
    showSelectColumn.value = false
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
      console.error(error)
    }
  }
}

// 获取显示名称
const getDisplayName = (row) => {
  // 对于销售数据，优先显示产品名称
  if (row.product_name) {
    return row.product_name
  }
  // 对于其他数据类型，按原有逻辑显示
  return row.title || row.name || row.key || `记录 ${row.id}`
}

// 获取显示值
const getDisplayValue = (row) => {
  // 对于销售数据，显示销售金额或数量
  if (row.sales_amount !== undefined) {
    return `¥${row.sales_amount}`
  }
  if (row.sales_quantity !== undefined) {
    return `${row.sales_quantity}件`
  }
  // 对于其他数据类型，按原有逻辑显示
  return row.value || row.count || row.percentage || row.amount || '-'
}

const handleRowClick = (row) => {
  // 可以添加行点击事件
}

const getCategoryTagType = (category) => {
  const typeMap = {
    'env-health': 'success',
    'tea-indicators': 'primary',
    'tea-sales': 'warning',
    'tea-variety': 'info',
    'tea-age': 'info',
    'tea-harvest': 'success',
    'tea-channels': 'warning',
    'tea-regions': 'primary',
    'tea-inventory': 'danger'
  }
  
  for (const [key, type] of Object.entries(typeMap)) {
    if (category?.includes(key)) return type
  }
  return ''
}

const exportData = () => {
  const dataStr = JSON.stringify(filteredData.value, null, 2)
  const blob = new Blob([dataStr], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${currentPage.value}_data_${new Date().toISOString().slice(0, 10)}.json`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('数据导出成功')
}

const showImportDialog = () => {
  importDialogVisible.value = true
}

const handleFileChange = (file) => {
  importFile.value = file.raw
}

const handleImport = async () => {
  if (!importFile.value) return
  
  try {
    const text = await importFile.value.text()
    const data = JSON.parse(text)
    
    // 简单验证数据格式
    if (!Array.isArray(data) && !data.records) {
      throw new Error('数据格式不正确')
    }
    
    const records = Array.isArray(data) ? data : data.records
    
    for (const record of records) {
      await axios.post(`${API_BASE}/${currentPage.value}`, record)
    }
    
    ElMessage.success(`成功导入 ${records.length} 条数据`)
    importDialogVisible.value = false
    importFile.value = null
    fetchData()
  } catch (error) {
    ElMessage.error('导入失败: ' + error.message)
  }
}

onMounted(() => {
  fetchData()
  nextTick().then(computeTableHeight)
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
})

watch([() => pagination.size, () => filteredData.value.length], () => {
  computeTableHeight()
})
</script>

<style scoped>
.data-management {
  background: #f5f7fa;
  min-height: 100vh;
  width: 100%;
  overflow: hidden; /* 避免双滚动条与破页 */
  display: flex;
  flex-direction: column;
}

/* 固定顶部导航栏 */
.top-navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
}

.navbar-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.navbar-title {
  color: #fff;
  font-size: 20px;
  font-weight: 700;
  margin: 0;
  letter-spacing: 0.5px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.navbar-title i {
  font-size: 18px;
  background: rgba(255,255,255,0.15);
  width: 28px;
  height: 28px;
  border-radius: 8px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}


.navbar-breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.navbar-breadcrumb .current {
  color: white;
  font-weight: 500;
}

.navbar-actions {
  display: flex;
  gap: 12px;
}

/* 可滚动内容区域 */
.scrollable-content {
  padding: 24px;
  padding-top: 104px; /* 只需要顶部导航高度(80) + 间距(24) */
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
  width: 100%;
  box-sizing: border-box;
  height: 100vh; /* 视窗全高，顶部空间通过 padding-top 让出 */
  overflow-y: auto; /* 启用垂直滚动 */
  overflow-x: hidden; /* 禁用水平滚动 */
  overscroll-behavior: contain; /* 防止滚动穿透 */
}



/* 页面选择器卡片 */
.page-selector-card {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  margin-bottom: 24px;
}

.selector-header {
  margin-bottom: 20px;
}

.selector-header h3 {
  margin: 0 0 4px 0;
  color: #303133;
  font-size: 18px;
}

.selector-desc {
  color: #909399;
  font-size: 14px;
}

.page-tabs {
  display: flex;
  gap: 8px;
}

.tab-item {
  flex: 1;
  border-radius: 8px !important;
}

.tab-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 12px;
  text-align: center;
}

.tab-content i {
  font-size: 20px;
  margin-bottom: 8px;
  color: #409eff;
}

.tab-content span {
  font-weight: 500;
  margin-bottom: 4px;
}

.tab-content small {
  color: #909399;
  font-size: 12px;
}

/* 搜索卡片 */
.search-card {
  background: white;
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
  border: 1px solid #eef2f7;
  position: relative; /* 改为相对定位，跟随文档流 */
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.table-card {
  margin-top: 12px;
}

.search-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-left {
  display: flex;
  gap: 16px;
  flex: 1;
}

.search-input {
  width: 300px;
}

.category-filter {
  width: 200px;
}

.search-right {
  display: flex;
  gap: 12px;
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #67c23a);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
}

.stat-content .stat-number {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.stat-content .stat-label {
  color: #909399;
  font-size: 14px;
}

/* 表格卡片 */
.table-card {
  background: white;
  padding: 20px 24px;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;
  overflow: hidden;
  border: 1px solid #eef2f7;
}

.table-header h3 {
  font-weight: 600;
}

:deep(.el-table) {
  border-radius: 12px;
}

:deep(.el-table__row:hover) {
  background: #f6f9ff;
}


.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-header h3 {
  margin: 0;
  color: #303133;
  font-size: 18px;
}

.table-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pagination-wrapper {
  margin-top: 12px;
  display: flex;
  justify-content: center;
  flex: 0 0 auto;
  position: sticky;
  bottom: 0;
  background: white;
  padding-top: 8px;
}

/* 对话框样式 */
.dialog-content {
  max-height: 60vh;
  overflow-y: auto;
}

.form-grid {
  display: grid;
  gap: 20px;
}

.form-item-required :deep(.el-form-item__label) {
  font-weight: 600;
}

.form-item-required :deep(.el-form-item__label::before) {
  content: '*';
  color: #f56c6c;
  margin-right: 4px;
}

.category-suggestions {
  margin-top: 8px;
}

.suggestion-label {
  color: #909399;
  margin-right: 8px;
}

.category-suggestion {
  margin: 2px 4px 2px 0;
  cursor: pointer;
  transition: all 0.3s;
}

.category-suggestion:hover {
  transform: scale(1.05);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 导入样式 */
.import-content {
  text-align: center;
}

.import-preview {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .scrollable-content {
    padding: 16px;
  }
  
  .navbar-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .navbar-left {
    flex-direction: column;
    gap: 8px;
  }
  
  .search-row {
    flex-direction: column;
    gap: 16px;
  }
  
  .search-left {
    flex-direction: column;
    width: 100%;
  }
  
  .search-input,
  .category-filter {
    width: 100%;
  }
  
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .table-header {
    flex-direction: column;
    gap: 12px;
  }
  
  .page-tabs {
    flex-direction: column;
  }
}

/* Element Plus 样式覆盖 */
:deep(.el-table) {
  border-radius: 8px;
  overflow: auto;
  flex: 1 1 auto;
}

.table-card :deep(.el-table) {
  max-height: 100%;
}

.table-card .table-header {
  flex: 0 0 auto;
}

.table-card .pagination-wrapper {
  flex: 0 0 auto;
}

:deep(.el-table__header) {
  background: #f8f9fa;
}

:deep(.el-table__row:hover) {
  background: #f5f7fa;
}

:deep(.el-button-group .el-button) {
  margin: 0;
}

:deep(.el-radio-button__inner) {
  border-radius: 8px;
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  background: #fff;
  transition: all 0.3s;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

:deep(.el-dialog__header) {
  background: #f8f9fa;
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog__footer) {
  background: #f8f9fa;
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
}
.view-mode-toggle {
  margin-left: 8px;
}

/* 新增：分类卡片网格样式 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
  width: 100%;
}

.category-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #eef2f7;
  box-shadow: 0 6px 20px rgba(0,0,0,0.06);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.category-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f2f5;
}

.category-card__title {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.category-card__title span {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.category-card__body {
  padding: 12px 16px;
}

.category-item-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  padding: 6px 0;
  border-bottom: 1px dashed #f0f2f5;
}

.empty-category {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
  color: #909399;
  text-align: center;
}

.empty-category i {
  font-size: 32px;
  margin-bottom: 8px;
  color: #c0c4cc;
}

.empty-category span {
  font-size: 14px;
  margin-bottom: 8px;
}

.category-item-row:last-child {
  border-bottom: none;
}

.category-item-row .name {
  color: #606266;
}

.category-item-row .value {
  color: #303133;
  font-weight: 600;
}

/* 响应式优化 */
@media (max-width: 768px) {
  .category-grid { grid-template-columns: 1fr; }
}
</style>