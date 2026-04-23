<template>
  <div class="health-history-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="header">
      <h1>健康数据历史</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleExportData">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
        <el-button @click="handlePrintReport">
          <el-icon><Printer /></el-icon>
          打印报告
        </el-button>
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-card shadow="never" class="filter-card">
        <el-form :model="filterForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="6">
              <el-form-item label="数据类型">
                <el-select v-model="filterForm.dataType" placeholder="全部类型" clearable>
                  <el-option label="血压" value="bloodPressure" />
                  <el-option label="血糖" value="bloodSugar" />
                  <el-option label="心率" value="heartRate" />
                  <el-option label="体重" value="weight" />
                  <el-option label="体温" value="temperature" />
                  <el-option label="血氧" value="oxygen" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="10">
              <el-form-item label="时间范围">
                <el-date-picker
                    v-model="filterForm.dateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="4">
              <el-form-item label="状态">
                <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
                  <el-option label="正常" value="normal" />
                  <el-option label="异常" value="abnormal" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="4">
              <el-form-item label-width="0">
                <el-button type="primary" @click="handleSearch">搜索</el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>

    <!-- 数据概览 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="4" v-for="stat in overviewStats" :key="stat.type">
          <el-card shadow="hover" class="stat-card" :class="stat.type">
            <div class="stat-content">
              <div class="stat-icon">
                <el-icon><component :is="stat.icon" /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stat.value }}</div>
                <div class="stat-label">{{ stat.label }}</div>
                <div class="stat-trend" :class="stat.trend">
                  <el-icon v-if="stat.trend === 'up'"><Top /></el-icon>
                  <el-icon v-else-if="stat.trend === 'down'"><Bottom /></el-icon>
                  <span v-else>-</span>
                  {{ stat.change }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表展示 -->
    <div class="chart-section">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>健康趋势分析</span>
            <div class="chart-controls">
              <el-select v-model="chartType" placeholder="选择图表类型" style="width: 120px">
                <el-option label="折线图" value="line" />
                <el-option label="柱状图" value="bar" />
                <el-option label="面积图" value="area" />
              </el-select>
              <el-select v-model="timeRange" placeholder="时间范围" style="width: 120px">
                <el-option label="近7天" value="7days" />
                <el-option label="近30天" value="30days" />
                <el-option label="近3个月" value="3months" />
                <el-option label="近1年" value="1year" />
              </el-select>
            </div>
          </div>
        </template>

        <div class="chart-tabs">
          <el-radio-group v-model="currentDataType" size="large">
            <el-radio-button value="bloodPressure">血压趋势</el-radio-button>
            <el-radio-button value="bloodSugar">血糖趋势</el-radio-button>
            <el-radio-button value="heartRate">心率趋势</el-radio-button>
            <el-radio-button value="weight">体重变化</el-radio-button>
          </el-radio-group>
        </div>

        <div ref="chartContainer" style="height: 400px; margin-top: 20px;"></div>
      </el-card>
    </div>

    <!-- 数据列表 -->
    <div class="data-list-section">
      <el-card shadow="hover" class="list-card">
        <template #header>
          <div class="list-header">
            <span>详细记录</span>
            <div class="list-actions">
              <el-button type="primary" link @click="handleAddRecord">
                <el-icon><Plus /></el-icon>
                添加记录
              </el-button>
              <el-button type="danger" link @click="handleBatchDelete" :disabled="selectedRows.length === 0">
                <el-icon><Delete /></el-icon>
                批量删除
              </el-button>
            </div>
          </div>
        </template>

        <el-table
            :data="pagedData"
            v-loading="loading"
            @selection-change="handleSelectionChange"
            style="width: 100%"
            :default-sort="{ prop: 'recordTime', order: 'descending' }"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="recordTime" label="记录时间" width="180" sortable>
            <template #default="{ row }">
              <div class="record-time">
                <div class="date">{{ formatDate(row.recordTime) }}</div>
                <div class="time">{{ formatTime(row.recordTime) }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="dataType" label="数据类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getDataTypeTag(row.dataType)" size="large">
                {{ getDataTypeText(row.dataType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="测量数值" width="120">
            <template #default="{ row }">
              <span :class="getValueClass(row)">
                {{ row.value }} {{ row.unit }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)" size="large">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="referenceRange" label="参考范围" width="150">
            <template #default="{ row }">
              <span class="reference-range">{{ row.referenceRange }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" min-width="200" show-overflow-tooltip />
          <el-table-column prop="source" label="数据来源" width="120">
            <template #default="{ row }">
              <el-tag :type="getSourceTag(row.source)" size="small">
                {{ getSourceText(row.source) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewDetail(row)">
                详情
              </el-button>
              <el-button type="warning" link @click="handleEditRecord(row)">
                编辑
              </el-button>
              <el-button type="danger" link @click="handleDeleteRecord(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <!-- 记录详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="`健康记录详情 - ${currentRecord?.dataTypeText}`"
        width="600px"
    >
      <div v-if="currentRecord" class="record-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="记录时间">{{ currentRecord.recordTime }}</el-descriptions-item>
          <el-descriptions-item label="数据类型">{{ currentRecord.dataTypeText }}</el-descriptions-item>
          <el-descriptions-item label="测量数值">
            <span :class="getValueClass(currentRecord)">
              {{ currentRecord.value }} {{ currentRecord.unit }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="健康状态">
            <el-tag :type="getStatusTag(currentRecord.status)" size="large">
              {{ currentRecord.statusText }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="参考范围">{{ currentRecord.referenceRange }}</el-descriptions-item>
          <el-descriptions-item label="数据来源">{{ currentRecord.sourceText }}</el-descriptions-item>
          <el-descriptions-item label="记录设备" :span="2">{{ currentRecord.device || '手动记录' }}</el-descriptions-item>
          <el-descriptions-item label="备注信息" :span="2">
            <div class="notes-content">{{ currentRecord.notes || '无备注' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentRecord.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentRecord.updateTime }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-actions" v-if="currentRecord">
          <el-button type="primary" @click="handleEditRecord(currentRecord)">
            编辑记录
          </el-button>
          <el-button @click="showDetailDialog = false">关闭</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 添加/编辑记录对话框 -->
    <el-dialog
        v-model="showFormDialog"
        :title="isEditing ? '编辑健康记录' : '添加健康记录'"
        width="500px"
    >
      <el-form
          ref="recordFormRef"
          :model="recordForm"
          :rules="recordRules"
          label-width="100px"
      >
        <el-form-item label="数据类型" prop="dataType">
          <el-select v-model="recordForm.dataType" placeholder="请选择数据类型" style="width: 100%">
            <el-option label="血压" value="bloodPressure" />
            <el-option label="血糖" value="bloodSugar" />
            <el-option label="心率" value="heartRate" />
            <el-option label="体重" value="weight" />
            <el-option label="体温" value="temperature" />
            <el-option label="血氧" value="oxygen" />
          </el-select>
        </el-form-item>

        <el-form-item label="测量数值" prop="value">
          <el-input v-model="recordForm.value" :placeholder="getValuePlaceholder(recordForm.dataType)" />
        </el-form-item>

        <el-form-item label="记录时间" prop="recordTime">
          <el-date-picker
              v-model="recordForm.recordTime"
              type="datetime"
              placeholder="选择记录时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="数据来源" prop="source">
          <el-radio-group v-model="recordForm.source">
            <el-radio label="manual">手动记录</el-radio>
            <el-radio label="device">设备同步</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="记录设备" prop="device" v-if="recordForm.source === 'device'">
          <el-input v-model="recordForm.device" placeholder="请输入设备名称" />
        </el-form-item>

        <el-form-item label="备注" prop="notes">
          <el-input
              v-model="recordForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息（可选）"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showFormDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRecord">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Printer, Plus, Delete, Top, Bottom, TrendCharts, DataAnalysis, Monitor, Scale } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 响应式数据
const loading = ref(false)
const showDetailDialog = ref(false)
const showFormDialog = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRows = ref([])
const chartType = ref('line')
const timeRange = ref('30days')
const currentDataType = ref('bloodPressure')

// 图表实例
let chartInstance = null

// 表单引用
const recordFormRef = ref()

// 数据
const healthData = ref([])
const currentRecord = ref(null)
const filterForm = ref({
  dataType: '',
  dateRange: [],
  status: ''
})

const recordForm = ref({
  id: '',
  dataType: 'bloodPressure',
  value: '',
  recordTime: '',
  source: 'manual',
  device: '',
  notes: ''
})

// 验证规则
const recordRules = {
  dataType: [{ required: true, message: '请选择数据类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入测量数值', trigger: 'blur' }],
  recordTime: [{ required: true, message: '请选择记录时间', trigger: 'change' }]
}

// 计算属性
const overviewStats = computed(() => [
  {
    type: 'total',
    label: '总记录数',
    value: healthData.value.length,
    icon: TrendCharts,
    trend: 'up',
    change: '+12'
  },
  {
    type: 'normal',
    label: '正常记录',
    value: healthData.value.filter(d => d.status === 'normal').length,
    icon: Monitor,
    trend: 'stable',
    change: '0'
  },
  {
    type: 'abnormal',
    label: '异常记录',
    value: healthData.value.filter(d => d.status === 'abnormal').length,
    icon: DataAnalysis,
    trend: 'down',
    change: '-3'
  },
  {
    type: 'recent',
    label: '今日记录',
    value: healthData.value.filter(d => isToday(d.recordTime)).length,
    icon: Scale,
    trend: 'up',
    change: '+2'
  }
])

const filteredData = computed(() => {
  let filtered = healthData.value

  if (filterForm.value.dataType) {
    filtered = filtered.filter(d => d.dataType === filterForm.value.dataType)
  }

  if (filterForm.value.status) {
    filtered = filtered.filter(d => d.status === filterForm.value.status)
  }

  if (filterForm.value.dateRange && filterForm.value.dateRange.length === 2) {
    const [start, end] = filterForm.value.dateRange
    filtered = filtered.filter(d => {
      const recordDate = d.recordTime.split(' ')[0]
      return recordDate >= start && recordDate <= end
    })
  }

  return filtered
})

const pagedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredData.value.slice(start, end)
})

// 生命周期
onMounted(() => {
  loadHealthData()
  nextTick(() => {
    initChart()
  })
})

// 监听器
watch([currentDataType, timeRange, chartType], () => {
  renderChart()
})

// 方法定义
/**
 * 加载健康数据
 */
const loadHealthData = () => {
  // 模拟数据
  healthData.value = [
    {
      id: 1,
      dataType: 'bloodPressure',
      dataTypeText: '血压',
      value: '135/85',
      unit: 'mmHg',
      recordTime: '2024-01-15 08:30:00',
      status: 'warning',
      statusText: '偏高',
      referenceRange: '90-120/60-80 mmHg',
      source: 'manual',
      sourceText: '手动记录',
      device: '',
      notes: '晨起测量',
      createTime: '2024-01-15 08:30:00',
      updateTime: '2024-01-15 08:30:00'
    },
    {
      id: 2,
      dataType: 'bloodSugar',
      dataTypeText: '血糖',
      value: '6.2',
      unit: 'mmol/L',
      recordTime: '2024-01-15 09:00:00',
      status: 'normal',
      statusText: '正常',
      referenceRange: '3.9-6.1 mmol/L',
      source: 'device',
      sourceText: '设备同步',
      device: '血糖仪',
      notes: '早餐前测量',
      createTime: '2024-01-15 09:00:00',
      updateTime: '2024-01-15 09:00:00'
    },
    {
      id: 3,
      dataType: 'heartRate',
      dataTypeText: '心率',
      value: '72',
      unit: 'bpm',
      recordTime: '2024-01-14 20:00:00',
      status: 'normal',
      statusText: '正常',
      referenceRange: '60-100 bpm',
      source: 'device',
      sourceText: '设备同步',
      device: '智能手环',
      notes: '睡前测量',
      createTime: '2024-01-14 20:00:00',
      updateTime: '2024-01-14 20:00:00'
    }
  ]
  total.value = healthData.value.length
}

/**
 * 初始化图表
 */
const initChart = () => {
  const chartDom = document.querySelector('.chart-section .el-card__body > div:last-child')
  if (chartDom) {
    chartInstance = echarts.init(chartDom)
    renderChart()
  }
}

/**
 * 渲染图表
 */
const renderChart = () => {
  if (!chartInstance) return

  const data = generateChartData()
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return `${params[0].axisValue}<br/>${params[0].marker} ${params[0].seriesName}: ${params[0].value}`
      }
    },
    legend: {
      data: data.series.map(s => s.name),
      bottom: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.dates
    },
    yAxis: {
      type: 'value',
      name: data.unit
    },
    series: data.series.map(series => ({
      name: series.name,
      type: chartType.value,
      data: series.data,
      smooth: true,
      lineStyle: { width: 3 },
      areaStyle: chartType.value === 'area' ? {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: series.color + '40' },
          { offset: 1, color: series.color + '10' }
        ])
      } : undefined
    }))
  }

  chartInstance.setOption(option)
}

/**
 * 生成图表数据
 */
const generateChartData = () => {
  const config = {
    bloodPressure: {
      unit: 'mmHg',
      series: [
        { name: '收缩压', color: '#e74c3c' },
        { name: '舒张压', color: '#3498db' }
      ]
    },
    bloodSugar: {
      unit: 'mmol/L',
      series: [
        { name: '血糖', color: '#9b59b6' }
      ]
    },
    heartRate: {
      unit: 'bpm',
      series: [
        { name: '心率', color: '#e67e22' }
      ]
    },
    weight: {
      unit: 'kg',
      series: [
        { name: '体重', color: '#2ecc71' }
      ]
    }
  }

  const currentConfig = config[currentDataType.value]
  if (!currentConfig) return { dates: [], series: [], unit: '' }

  // 生成模拟数据
  const dates = generateDates()
  const series = currentConfig.series.map(s => ({
    ...s,
    data: Array.from({ length: dates.length }, (_, i) =>
        Math.round(Math.random() * 20 + (currentDataType.value === 'bloodPressure' ? 100 : 60))
    )
  }))

  return { dates, series, unit: currentConfig.unit }
}

/**
 * 生成日期数据
 */
const generateDates = () => {
  const count = timeRange.value === '7days' ? 7 :
      timeRange.value === '30days' ? 30 :
          timeRange.value === '3months' ? 90 : 365

  const dates = []
  const today = new Date()

  for (let i = count - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    dates.push(date.toISOString().split('T')[0].substring(5))
  }

  return dates
}

/**
 * 获取数据类型标签
 */
const getDataTypeTag = (type) => {
  const tagMap = {
    bloodPressure: 'danger',
    bloodSugar: 'warning',
    heartRate: 'success',
    weight: 'info',
    temperature: 'primary',
    oxygen: 'success'
  }
  return tagMap[type] || 'info'
}

/**
 * 获取数据类型文本
 */
const getDataTypeText = (type) => {
  const textMap = {
    bloodPressure: '血压',
    bloodSugar: '血糖',
    heartRate: '心率',
    weight: '体重',
    temperature: '体温',
    oxygen: '血氧'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态标签
 */
const getStatusTag = (status) => {
  const tagMap = {
    normal: 'success',
    warning: 'warning',
    danger: 'danger'
  }
  return tagMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    normal: '正常',
    warning: '偏高',
    danger: '危险'
  }
  return textMap[status] || '未知'
}

/**
 * 获取来源标签
 */
const getSourceTag = (source) => {
  const tagMap = {
    manual: 'primary',
    device: 'success'
  }
  return tagMap[source] || 'info'
}

/**
 * 获取来源文本
 */
const getSourceText = (source) => {
  const textMap = {
    manual: '手动记录',
    device: '设备同步'
  }
  return textMap[source] || '未知'
}

/**
 * 获取数值样式类
 */
const getValueClass = (record) => {
  return `value-${record.status}`
}

/**
 * 获取数值占位符
 */
const getValuePlaceholder = (type) => {
  const placeholders = {
    bloodPressure: '如: 120/80',
    bloodSugar: '如: 5.8',
    heartRate: '如: 72',
    weight: '如: 65.5',
    temperature: '如: 36.5',
    oxygen: '如: 98'
  }
  return placeholders[type] || '请输入数值'
}

/**
 * 格式化日期
 */
const formatDate = (datetime) => {
  return datetime.split(' ')[0]
}

/**
 * 格式化时间
 */
const formatTime = (datetime) => {
  return datetime.split(' ')[1].substring(0, 5)
}

/**
 * 判断是否为今天
 */
const isToday = (datetime) => {
  const today = new Date().toISOString().split('T')[0]
  return datetime.startsWith(today)
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  currentPage.value = 1
}

/**
 * 处理重置
 */
const handleReset = () => {
  filterForm.value = {
    dataType: '',
    dateRange: [],
    status: ''
  }
  currentPage.value = 1
}

/**
 * 处理分页大小变化
 */
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

/**
 * 处理当前页变化
 */
const handleCurrentChange = (page) => {
  currentPage.value = page
}

/**
 * 处理选择变化
 */
const handleSelectionChange = (selection) => {
  selectedRows.value = selection
}

/**
 * 查看详情
 */
const handleViewDetail = (record) => {
  currentRecord.value = record
  showDetailDialog.value = true
}

/**
 * 添加记录
 */
const handleAddRecord = () => {
  isEditing.value = false
  recordForm.value = {
    id: '',
    dataType: 'bloodPressure',
    value: '',
    recordTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
    source: 'manual',
    device: '',
    notes: ''
  }
  showFormDialog.value = true
}

/**
 * 编辑记录
 */
const handleEditRecord = (record) => {
  isEditing.value = true
  currentRecord.value = record
  recordForm.value = { ...record }
  showFormDialog.value = true
  showDetailDialog.value = false
}

/**
 * 删除记录
 */
const handleDeleteRecord = async (record) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除这条${record.dataTypeText}记录吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    healthData.value = healthData.value.filter(d => d.id !== record.id)
    total.value = healthData.value.length
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 批量删除
 */
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return

  try {
    await ElMessageBox.confirm(
        `确定要删除选中的${selectedRows.value.length}条记录吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    const ids = selectedRows.value.map(row => row.id)
    healthData.value = healthData.value.filter(d => !ids.includes(d.id))
    selectedRows.value = []
    total.value = healthData.value.length
    ElMessage.success(`成功删除${ids.length}条记录`)
  } catch (error) {
    // 用户取消
  }
}

/**
 * 提交记录
 */
const handleSubmitRecord = async () => {
  if (!recordFormRef.value) return

  try {
    await recordFormRef.value.validate()

    if (isEditing.value) {
      // 更新记录
      const index = healthData.value.findIndex(d => d.id === recordForm.value.id)
      if (index !== -1) {
        healthData.value[index] = {
          ...healthData.value[index],
          ...recordForm.value,
          updateTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
        }
      }
      ElMessage.success('更新成功')
    } else {
      // 新增记录
      const newRecord = {
        ...recordForm.value,
        id: Date.now(),
        dataTypeText: getDataTypeText(recordForm.value.dataType),
        unit: getUnit(recordForm.value.dataType),
        status: 'normal',
        statusText: '正常',
        referenceRange: getReferenceRange(recordForm.value.dataType),
        sourceText: getSourceText(recordForm.value.source),
        createTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
        updateTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
      }
      healthData.value.unshift(newRecord)
      total.value = healthData.value.length
      ElMessage.success('添加成功')
    }

    showFormDialog.value = false
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 获取单位
 */
const getUnit = (type) => {
  const unitMap = {
    bloodPressure: 'mmHg',
    bloodSugar: 'mmol/L',
    heartRate: 'bpm',
    weight: 'kg',
    temperature: '°C',
    oxygen: '%'
  }
  return unitMap[type] || ''
}

/**
 * 获取参考范围
 */
const getReferenceRange = (type) => {
  const rangeMap = {
    bloodPressure: '90-120/60-80 mmHg',
    bloodSugar: '3.9-6.1 mmol/L',
    heartRate: '60-100 bpm',
    weight: '根据身高年龄计算',
    temperature: '36.0-37.2°C',
    oxygen: '95-100%'
  }
  return rangeMap[type] || ''
}

/**
 * 导出数据
 */
const handleExportData = async () => {
  try {
    loading.value = true
    // 模拟导出过程
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('数据导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    loading.value = false
  }
}

/**
 * 打印报告
 */
const handlePrintReport = () => {
  ElMessage.info('打印功能开发中')
}

// 窗口大小变化时重绘图表
window.addEventListener('resize', () => {
  chartInstance?.resize()
})
</script>

<style scoped>
.health-history-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
}

.health-history-container.old-age-optimized .header h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.filter-section {
  margin-bottom: 20px;
}

.filter-card {
  border: none;
}

.overview-section {
  margin-bottom: 20px;
}

.stat-card {
  border: none;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-card.total .stat-icon {
  background: linear-gradient(135deg, #409EFF, #3375B9);
}

.stat-card.normal .stat-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-card.abnormal .stat-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-card.recent .stat-icon {
  background: linear-gradient(135deg, #909399, #7B7D82);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.stat-trend.up {
  color: #F56C6C;
}

.stat-trend.down {
  color: #67C23A;
}

.stat-trend.stable {
  color: #909399;
}

.chart-section {
  margin-bottom: 20px;
}

.chart-card {
  border: none;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-controls {
  display: flex;
  gap: 10px;
}

.chart-tabs {
  margin-bottom: 20px;
}

.data-list-section {
  margin-bottom: 20px;
}

.list-card {
  border: none;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.list-actions {
  display: flex;
  gap: 10px;
}

.record-time {
  line-height: 1.4;
}

.record-time .date {
  font-weight: 500;
}

.record-time .time {
  font-size: 12px;
  color: #909399;
}

.value-normal {
  color: #67C23A;
  font-weight: 500;
}

.value-warning {
  color: #E6A23C;
  font-weight: 500;
}

.value-danger {
  color: #F56C6C;
  font-weight: 500;
}

.reference-range {
  font-size: 12px;
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.record-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.notes-content {
  white-space: pre-wrap;
  line-height: 1.6;
}

.detail-actions {
  margin-top: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .health-history-container.old-age-optimized {
    padding: 15px;
  }

  .header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .chart-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .chart-controls {
    width: 100%;
    justify-content: space-between;
  }

  .list-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }
}
</style>