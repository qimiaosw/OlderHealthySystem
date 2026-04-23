<template>
  <div class="health-data-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="header">
      <h1>健康数据记录</h1>
      <el-button type="primary" size="large" @click="showRecordDialog = true">
        <el-icon><Plus /></el-icon>
        新增记录
      </el-button>
    </div>

    <!-- 今日健康概览 -->
    <div class="today-overview">
      <h2>今日健康概览</h2>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" v-for="item in todayOverview" :key="item.type">
          <div class="overview-item" :class="item.status">
            <div class="overview-icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ item.value }}</div>
              <div class="overview-label">{{ item.label }}</div>
              <div class="overview-status">{{ item.statusText }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 快速记录面板 -->
    <div class="quick-record-panel">
      <el-card header="快速记录" class="quick-record-card">
        <el-form :model="quickRecordForm" label-width="100px" size="large">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="8">
              <el-form-item label="血压">
                <el-input
                    v-model="quickRecordForm.bloodPressure"
                    placeholder="如: 120/80"
                    clearable
                />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8">
              <el-form-item label="血糖">
                <el-input
                    v-model="quickRecordForm.bloodSugar"
                    placeholder="如: 5.8"
                    clearable
                >
                  <template #append>mmol/L</template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8">
              <el-form-item label="心率">
                <el-input
                    v-model="quickRecordForm.heartRate"
                    placeholder="如: 72"
                    clearable
                >
                  <template #append>bpm</template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" @click="handleQuickRecord" size="large">
              <el-icon><Check /></el-icon>
              保存记录
            </el-button>
            <el-button @click="handleQuickRecord" size="large">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 数据趋势图表 -->
    <div class="charts-section">
      <el-card header="健康趋势" class="chart-card">
        <div class="chart-tabs">
          <el-radio-group v-model="chartType" size="large">
            <el-radio-button value="bloodPressure">血压趋势</el-radio-button>
            <el-radio-button value="bloodSugar">血糖趋势</el-radio-button>
            <el-radio-button value="heartRate">心率趋势</el-radio-button>
          </el-radio-group>

          <el-select v-model="timeRange" placeholder="时间范围" style="width: 120px" size="large">
            <el-option label="近7天" value="7days" />
            <el-option label="近30天" value="30days" />
            <el-option label="近3个月" value="3months" />
          </el-select>
        </div>
        <div ref="healthChart" style="height: 400px; margin-top: 20px;"></div>
      </el-card>
    </div>

    <!-- 历史记录列表 -->
    <div class="history-section">
      <el-card header="历史记录" class="history-card">
        <div class="history-filter">
          <el-select v-model="filterType" placeholder="记录类型" clearable size="large">
            <el-option label="血压" value="bloodPressure" />
            <el-option label="血糖" value="bloodSugar" />
            <el-option label="心率" value="heartRate" />
            <el-option label="体重" value="weight" />
          </el-select>

          <el-date-picker
              v-model="filterDate"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              size="large"
          />

          <el-button type="primary" @click="loadHistoryData" size="large">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>

        <el-table
            :data="historyData"
            v-loading="loading"
            style="width: 100%"
            :default-sort="{ prop: 'recordTime', order: 'descending' }"
            size="large"
        >
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="recordTime" label="记录时间" width="180" sortable />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getRecordTypeTag(row.type)" size="large">
                {{ getRecordTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="数值" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span :class="`status-${row.status}`">{{ getStatusText(row.status) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" min-width="200" show-overflow-tooltip />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleEditRecord(row)" size="large">
                编辑
              </el-button>
              <el-button type="danger" link @click="handleDeleteRecord(row)" size="large">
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
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              size="large"
          />
        </div>
      </el-card>
    </div>

    <!-- 新增/编辑记录对话框 -->
    <el-dialog
        v-model="showRecordDialog"
        :title="isEditing ? '编辑记录' : '新增健康记录'"
        width="600px"
        class="record-dialog"
    >
      <el-form
          ref="recordFormRef"
          :model="recordForm"
          :rules="recordRules"
          label-width="100px"
          size="large"
      >
        <el-form-item label="记录类型" prop="type">
          <el-radio-group v-model="recordForm.type">
            <el-radio label="bloodPressure">血压</el-radio>
            <el-radio label="bloodSugar">血糖</el-radio>
            <el-radio label="heartRate">心率</el-radio>
            <el-radio label="weight">体重</el-radio>
            <el-radio label="other">其他</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="记录数值" prop="value">
          <el-input
              v-model="recordForm.value"
              :placeholder="getValuePlaceholder(recordForm.type)"
              clearable
          />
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

        <el-form-item label="备注信息" prop="notes">
          <el-input
              v-model="recordForm.notes"
              type="textarea"
              :rows="4"
              placeholder="请输入备注信息（可选）"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showRecordDialog = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleSubmitRecord" size="large">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Check, Refresh, Search, TrendCharts, DataAnalysis, Monitor } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 响应式数据
const showRecordDialog = ref(false)
const isEditing = ref(false)
const chartType = ref('bloodPressure')
const timeRange = ref('7days')
const filterType = ref('')
const filterDate = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

// 图表实例
let healthChartInstance = null

// 表单引用
const recordFormRef = ref()

// 数据
const todayOverview = ref([])
const historyData = ref([])
const quickRecordForm = ref({
  bloodPressure: '',
  bloodSugar: '',
  heartRate: ''
})

const recordForm = ref({
  id: '',
  type: 'bloodPressure',
  value: '',
  recordTime: '',
  notes: ''
})

// 验证规则
const recordRules = {
  type: [{ required: true, message: '请选择记录类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入记录数值', trigger: 'blur' }],
  recordTime: [{ required: true, message: '请选择记录时间', trigger: 'change' }]
}

// 生命周期
onMounted(() => {
  loadTodayOverview()
  loadHistoryData()
  nextTick(() => {
    initChart()
  })
})

// 监听图表类型变化
watch([chartType, timeRange], () => {
  renderChart()
})

// 方法定义
/**
 * 加载今日概览数据
 */
const loadTodayOverview = () => {
  todayOverview.value = [
    {
      type: 'bloodPressure',
      label: '血压',
      value: '135/85',
      status: 'warning',
      statusText: '偏高',
      icon: TrendCharts
    },
    {
      type: 'bloodSugar',
      label: '血糖',
      value: '6.2',
      status: 'normal',
      statusText: '正常',
      icon: DataAnalysis
    },
    {
      type: 'heartRate',
      label: '心率',
      value: '72',
      status: 'normal',
      statusText: '正常',
      icon: Monitor
    },
    {
      type: 'weight',
      label: '体重',
      value: '65.5',
      status: 'normal',
      statusText: '稳定',
      icon: Monitor
    }
  ]
}

/**
 * 加载历史数据
 */
const loadHistoryData = async () => {
  loading.value = true
  try {
    // 模拟API调用
    setTimeout(() => {
      historyData.value = [
        {
          id: 1,
          recordTime: '2024-01-15 08:30:00',
          type: 'bloodPressure',
          value: '135/85 mmHg',
          status: 'warning',
          notes: '晨起测量'
        },
        {
          id: 2,
          recordTime: '2024-01-15 09:00:00',
          type: 'bloodSugar',
          value: '6.2 mmol/L',
          status: 'normal',
          notes: '早餐前测量'
        },
        {
          id: 3,
          recordTime: '2024-01-14 20:00:00',
          type: 'heartRate',
          value: '72 bpm',
          status: 'normal',
          notes: '睡前测量'
        }
      ]
      total.value = historyData.value.length
      loading.value = false
    }, 500)
  } catch (error) {
    loading.value = false
    ElMessage.error('加载数据失败')
  }
}

/**
 * 初始化图表
 */
const initChart = () => {
  const chartDom = document.querySelector('.health-data-container .chart-card .el-card__body > div:last-child')
  if (chartDom) {
    healthChartInstance = echarts.init(chartDom)
    renderChart()
  }
}

/**
 * 渲染图表
 */
const renderChart = () => {
  if (!healthChartInstance) return

  const dataMap = {
    bloodPressure: {
      title: '血压趋势 (mmHg)',
      data: {
        dates: ['01-09', '01-10', '01-11', '01-12', '01-13', '01-14', '01-15'],
        systolic: [130, 132, 135, 128, 130, 135, 135],
        diastolic: [80, 82, 85, 78, 80, 85, 85]
      }
    },
    bloodSugar: {
      title: '血糖趋势 (mmol/L)',
      data: {
        dates: ['01-09', '01-10', '01-11', '01-12', '01-13', '01-14', '01-15'],
        values: [5.8, 6.0, 6.2, 5.9, 5.8, 6.2, 6.2]
      }
    },
    heartRate: {
      title: '心率趋势 (bpm)',
      data: {
        dates: ['01-09', '01-10', '01-11', '01-12', '01-13', '01-14', '01-15'],
        values: [70, 72, 75, 68, 70, 72, 72]
      }
    }
  }

  const config = dataMap[chartType.value]
  if (!config) return

  let option = {}

  if (chartType.value === 'bloodPressure') {
    option = {
      title: { text: config.title, left: 'center' },
      tooltip: { trigger: 'axis' },
      legend: { data: ['收缩压', '舒张压'], bottom: 10 },
      grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true },
      xAxis: {
        type: 'category',
        data: config.data.dates
      },
      yAxis: {
        type: 'value',
        name: 'mmHg'
      },
      series: [
        {
          name: '收缩压',
          type: 'line',
          data: config.data.systolic,
          smooth: true,
          lineStyle: { color: '#e74c3c', width: 3 },
          itemStyle: { color: '#e74c3c' }
        },
        {
          name: '舒张压',
          type: 'line',
          data: config.data.diastolic,
          smooth: true,
          lineStyle: { color: '#3498db', width: 3 },
          itemStyle: { color: '#3498db' }
        }
      ]
    }
  } else {
    option = {
      title: { text: config.title, left: 'center' },
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: config.data.dates
      },
      yAxis: {
        type: 'value',
        name: chartType.value === 'bloodSugar' ? 'mmol/L' : 'bpm'
      },
      series: [{
        name: config.title.split(' ')[0],
        type: 'line',
        data: config.data.values,
        smooth: true,
        lineStyle: {
          color: chartType.value === 'bloodSugar' ? '#9b59b6' : '#e67e22',
          width: 3
        },
        itemStyle: {
          color: chartType.value === 'bloodSugar' ? '#9b59b6' : '#e67e22'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [{
              offset: 0,
              color: chartType.value === 'bloodSugar' ? 'rgba(155, 89, 182, 0.3)' : 'rgba(230, 126, 34, 0.3)'
            }, {
              offset: 1,
              color: chartType.value === 'bloodSugar' ? 'rgba(155, 89, 182, 0.1)' : 'rgba(230, 126, 34, 0.1)'
            }]
          }
        }
      }]
    }
  }

  healthChartInstance.setOption(option)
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
    other: '请输入数值'
  }
  return placeholders[type] || '请输入数值'
}

/**
 * 获取记录类型标签
 */
const getRecordTypeTag = (type) => {
  const typeMap = {
    bloodPressure: 'danger',
    bloodSugar: 'warning',
    heartRate: 'success',
    weight: 'info',
    other: 'primary'
  }
  return typeMap[type] || 'info'
}

/**
 * 获取记录类型文本
 */
const getRecordTypeText = (type) => {
  const textMap = {
    bloodPressure: '血压',
    bloodSugar: '血糖',
    heartRate: '心率',
    weight: '体重',
    other: '其他'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    normal: '正常',
    warning: '注意',
    danger: '危险'
  }
  return textMap[status] || '正常'
}

/**
 * 快速记录
 */
const handleQuickRecord = async () => {
  const hasData = quickRecordForm.value.bloodPressure ||
      quickRecordForm.value.bloodSugar ||
      quickRecordForm.value.heartRate

  if (!hasData) {
    ElMessage.warning('请至少输入一项健康数据')
    return
  }

  try {
    // 模拟API调用
    ElMessage.success('记录保存成功')

    // 重置表单
    quickRecordForm.value = {
      bloodPressure: '',
      bloodSugar: '',
      heartRate: ''
    }

    // 重新加载数据
    loadTodayOverview()
    loadHistoryData()
  } catch (error) {
    ElMessage.error('记录保存失败')
  }
}

/**
 * 编辑记录
 */
const handleEditRecord = (record) => {
  isEditing.value = true
  recordForm.value = { ...record }
  showRecordDialog.value = true
}

/**
 * 删除记录
 */
const handleDeleteRecord = async (record) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除这条${getRecordTypeText(record.type)}记录吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    ElMessage.success('删除成功')
    loadHistoryData()
  } catch (error) {
    // 用户取消
  }
}

/**
 * 提交记录表单
 */
const handleSubmitRecord = async () => {
  if (!recordFormRef.value) return

  try {
    await recordFormRef.value.validate()

    if (isEditing.value) {
      ElMessage.success('更新成功')
    } else {
      ElMessage.success('添加成功')
    }

    showRecordDialog.value = false
    loadHistoryData()
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 处理分页大小变化
 */
const handleSizeChange = (size) => {
  pageSize.value = size
  loadHistoryData()
}

/**
 * 处理当前页变化
 */
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadHistoryData()
}

// 窗口大小变化时重绘图表
window.addEventListener('resize', () => {
  healthChartInstance?.resize()
})
</script>

<style scoped>
.health-data-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
}

.health-data-container.old-age-optimized .header h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.health-data-container.old-age-optimized .el-button {
  font-size: 16px;
  padding: 12px 24px;
}

.health-data-container.old-age-optimized .el-form-item__label {
  font-size: 16px;
}

.today-overview {
  margin-bottom: 30px;
}

.today-overview h2 {
  font-size: 22px;
  margin-bottom: 20px;
  color: #303133;
}

.overview-item {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  height: 120px;
}

.overview-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.overview-item.normal {
  border-left: 4px solid #67C23A;
}

.overview-item.warning {
  border-left: 4px solid #E6A23C;
}

.overview-item.danger {
  border-left: 4px solid #F56C6C;
}

.overview-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 28px;
  color: white;
}

.overview-item.normal .overview-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.overview-item.warning .overview-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.overview-item.danger .overview-icon {
  background: linear-gradient(135deg, #F56C6C, #E65C5C);
}

.overview-content {
  flex: 1;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.overview-label {
  font-size: 16px;
  color: #606266;
  margin-bottom: 5px;
}

.overview-status {
  font-size: 14px;
  padding: 2px 8px;
  border-radius: 10px;
  display: inline-block;
}

.overview-item.normal .overview-status {
  background: #f0f9ff;
  color: #67C23A;
}

.overview-item.warning .overview-status {
  background: #fdf6ec;
  color: #E6A23C;
}

.overview-item.danger .overview-status {
  background: #fef0f0;
  color: #F56C6C;
}

.quick-record-panel {
  margin-bottom: 30px;
}

.quick-record-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.quick-record-card .el-card__header {
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  font-size: 18px;
  font-weight: 600;
}

.charts-section {
  margin-bottom: 30px;
}

.chart-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-tabs {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.history-section {
  margin-bottom: 30px;
}

.history-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.history-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.status-normal {
  color: #67C23A;
  font-weight: 500;
}

.status-warning {
  color: #E6A23C;
  font-weight: 500;
}

.status-danger {
  color: #F56C6C;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .health-data-container.old-age-optimized {
    padding: 15px;
  }

  .header {
    flex-direction: column;
    gap: 15px;
  }

  .history-filter {
    flex-direction: column;
  }

  .chart-tabs {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .overview-item {
    margin-bottom: 15px;
  }
}
</style>