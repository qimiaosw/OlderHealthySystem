<template>
  <div class="report-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="header">
      <h1>健康报告</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleGenerateReport">
          <el-icon><Plus /></el-icon>
          生成报告
        </el-button>
        <el-button @click="handleExportAll">
          <el-icon><Download /></el-icon>
          批量导出
        </el-button>
      </div>
    </div>

    <!-- 报告统计 -->
    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" v-for="stat in stats" :key="stat.type">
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

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-card shadow="never">
        <el-form :model="filterForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="6">
              <el-form-item label="报告类型">
                <el-select v-model="filterForm.type" placeholder="全部类型" clearable>
                  <el-option label="日报" value="daily" />
                  <el-option label="周报" value="weekly" />
                  <el-option label="月报" value="monthly" />
                  <el-option label="专项报告" value="special" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="6">
              <el-form-item label="报告状态">
                <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
                  <el-option label="已生成" value="generated" />
                  <el-option label="生成中" value="generating" />
                  <el-option label="已发送" value="sent" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8">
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
              <el-form-item label-width="0">
                <el-button type="primary" @click="handleSearch">搜索</el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-card>
    </div>

    <!-- 报告列表 -->
    <div class="report-list-section">
      <el-card shadow="hover">
        <template #header>
          <div class="list-header">
            <span>报告列表</span>
            <div class="list-actions">
              <el-button type="primary" link @click="handleRefresh">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </div>
        </template>

        <el-table
            :data="pagedReports"
            v-loading="loading"
            style="width: 100%"
            :default-sort="{ prop: 'createTime', order: 'descending' }"
        >
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="title" label="报告标题" width="200" sortable>
            <template #default="{ row }">
              <div class="report-title">
                <div class="title-text">{{ row.title }}</div>
                <div class="report-period">{{ row.period }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="报告类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTag(row.type)" size="small">
                {{ getTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="doctor" label="生成医生" width="120" />
          <el-table-column prop="createTime" label="生成时间" width="180" sortable />
          <el-table-column prop="summary" label="报告摘要" min-width="200" show-overflow-tooltip />
          <el-table-column prop="sendTo" label="发送对象" width="120">
            <template #default="{ row }">
              <div class="send-to">
                <el-tag v-for="recipient in row.sendTo" :key="recipient" size="small" style="margin: 2px">
                  {{ recipient }}
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewReport(row)">
                查看
              </el-button>
              <el-button type="success" link @click="handleDownloadReport(row)">
                下载
              </el-button>
              <el-button type="warning" link @click="handleShareReport(row)">
                分享
              </el-button>
              <el-button type="danger" link @click="handleDeleteReport(row)">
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
          />
        </div>
      </el-card>
    </div>

    <!-- 报告详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="currentReport?.title"
        width="900px"
        top="5vh"
        class="report-detail-dialog"
    >
      <div v-if="currentReport" class="report-detail">
        <!-- 报告头部 -->
        <div class="report-header">
          <div class="header-content">
            <h2>{{ currentReport.title }}</h2>
            <div class="report-meta">
              <span class="meta-item">
                <el-icon><User /></el-icon>
                患者：{{ currentReport.patientName }}
              </span>
              <span class="meta-item">
                <el-icon><User /></el-icon>
                医生：{{ currentReport.doctor }}
              </span>
              <span class="meta-item">
                <el-icon><Calendar /></el-icon>
                生成时间：{{ currentReport.createTime }}
              </span>
              <span class="meta-item">
                <el-icon><Document /></el-icon>
                报告周期：{{ currentReport.period }}
              </span>
            </div>
          </div>
          <div class="header-actions">
            <el-button type="primary" @click="handleDownloadCurrentReport">
              <el-icon><Download /></el-icon>
              下载报告
            </el-button>
            <el-button @click="handlePrintReport">
              <el-icon><Printer /></el-icon>
              打印报告
            </el-button>
          </div>
        </div>

        <!-- 报告内容 -->
        <div class="report-content">
          <!-- 健康概览 -->
          <section class="report-section">
            <h3>健康概览</h3>
            <el-row :gutter="20">
              <el-col :span="6" v-for="item in currentReport.overview" :key="item.type">
                <div class="overview-item">
                  <div class="overview-value" :class="getValueClass(item.status)">
                    {{ item.value }}
                  </div>
                  <div class="overview-label">{{ item.label }}</div>
                  <div class="overview-status">
                    <el-tag :type="getStatusTag(item.status)" size="small">
                      {{ item.statusText }}
                    </el-tag>
                  </div>
                </div>
              </el-col>
            </el-row>
          </section>

          <!-- 趋势分析 -->
          <section class="report-section">
            <h3>健康趋势分析</h3>
            <div class="trend-charts">
              <div ref="trendChart" style="height: 300px;"></div>
            </div>
          </section>

          <!-- 详细数据 -->
          <section class="report-section">
            <h3>详细数据</h3>
            <el-table :data="currentReport.details" style="width: 100%">
              <el-table-column prop="date" label="日期" width="120" />
              <el-table-column prop="type" label="指标类型" width="120" />
              <el-table-column prop="value" label="测量值" width="100" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="getStatusTag(row.status)" size="small">
                    {{ row.statusText }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="trend" label="趋势" width="80">
                <template #default="{ row }">
                  <el-icon v-if="row.trend === 'up'" color="#F56C6C"><Top /></el-icon>
                  <el-icon v-else-if="row.trend === 'down'" color="#67C23A"><Bottom /></el-icon>
                  <el-icon v-else color="#909399"><Minus /></el-icon>
                </template>
              </el-table-column>
              <el-table-column prop="reference" label="参考范围" width="120" />
              <el-table-column prop="notes" label="备注" show-overflow-tooltip />
            </el-table>
          </section>

          <!-- 医生建议 -->
          <section class="report-section">
            <h3>医生建议</h3>
            <div class="doctor-advice">
              <div class="advice-content">
                {{ currentReport.advice }}
              </div>
              <div class="doctor-signature">
                <div class="signature-line"></div>
                <div class="signature-info">
                  <p>医生：{{ currentReport.doctor }}</p>
                  <p>日期：{{ currentReport.createTime.split(' ')[0] }}</p>
                </div>
              </div>
            </div>
          </section>

          <!-- 用药情况 -->
          <section class="report-section" v-if="currentReport.medications">
            <h3>用药情况</h3>
            <el-table :data="currentReport.medications" style="width: 100%">
              <el-table-column prop="name" label="药品名称" width="150" />
              <el-table-column prop="dosage" label="用法用量" width="120" />
              <el-table-column prop="frequency" label="用药频率" width="100" />
              <el-table-column prop="compliance" label="依从性" width="100">
                <template #default="{ row }">
                  <el-progress
                      :percentage="row.compliance"
                      :stroke-width="8"
                      :color="getComplianceColor(row.compliance)"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="notes" label="备注" show-overflow-tooltip />
            </el-table>
          </section>
        </div>
      </div>
    </el-dialog>

    <!-- 生成报告对话框 -->
    <el-dialog
        v-model="showGenerateDialog"
        title="生成健康报告"
        width="500px"
    >
      <el-form :model="generateForm" label-width="100px">
        <el-form-item label="报告类型" required>
          <el-radio-group v-model="generateForm.type">
            <el-radio label="daily">日报</el-radio>
            <el-radio label="weekly">周报</el-radio>
            <el-radio label="monthly">月报</el-radio>
            <el-radio label="special">专项报告</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="报告周期" required>
          <el-date-picker
              v-model="generateForm.period"
              :type="getDatePickerType()"
              :placeholder="getDatePickerPlaceholder()"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="包含数据">
          <el-checkbox-group v-model="generateForm.includes">
            <el-checkbox label="healthData">健康数据</el-checkbox>
            <el-checkbox label="medication">用药记录</el-checkbox>
            <el-checkbox label="appointment">就诊记录</el-checkbox>
            <el-checkbox label="trendAnalysis">趋势分析</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="发送对象">
          <el-checkbox-group v-model="generateForm.recipients">
            <el-checkbox label="patient">患者本人</el-checkbox>
            <el-checkbox label="family">家属</el-checkbox>
            <el-checkbox label="doctor">主治医生</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="报告备注">
          <el-input
              v-model="generateForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入报告备注（可选）"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showGenerateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmGenerate" :loading="generating">
          {{ generating ? '生成中...' : '开始生成' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Download, Refresh, User, Calendar, Document, Printer, Top, Bottom, Minus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 响应式数据
const loading = ref(false)
const generating = ref(false)
const showDetailDialog = ref(false)
const showGenerateDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 图表实例
let trendChartInstance = null

// 数据
const reports = ref([])
const currentReport = ref(null)
const filterForm = ref({
  type: '',
  status: '',
  dateRange: []
})

const generateForm = ref({
  type: 'weekly',
  period: '',
  includes: ['healthData', 'medication', 'trendAnalysis'],
  recipients: ['patient', 'family'],
  notes: ''
})

// 计算属性
const stats = computed(() => [
  {
    type: 'total',
    label: '总报告数',
    value: reports.value.length,
    icon: Document,
    trend: 'up',
    change: '+3'
  },
  {
    type: 'weekly',
    label: '周报数量',
    value: reports.value.filter(r => r.type === 'weekly').length,
    icon: Calendar,
    trend: 'stable',
    change: '0'
  },
  {
    type: 'monthly',
    label: '月报数量',
    value: reports.value.filter(r => r.type === 'monthly').length,
    icon: Calendar,
    trend: 'up',
    change: '+1'
  },
  {
    type: 'sent',
    label: '已发送',
    value: reports.value.filter(r => r.status === 'sent').length,
    icon: User,
    trend: 'up',
    change: '+2'
  }
])

const filteredReports = computed(() => {
  let filtered = reports.value

  if (filterForm.value.type) {
    filtered = filtered.filter(r => r.type === filterForm.value.type)
  }

  if (filterForm.value.status) {
    filtered = filtered.filter(r => r.status === filterForm.value.status)
  }

  if (filterForm.value.dateRange && filterForm.value.dateRange.length === 2) {
    const [start, end] = filterForm.value.dateRange
    filtered = filtered.filter(r => {
      const reportDate = r.createTime.split(' ')[0]
      return reportDate >= start && reportDate <= end
    })
  }

  return filtered
})

const pagedReports = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredReports.value.slice(start, end)
})

// 生命周期
onMounted(() => {
  loadReports()
})

// 方法定义
/**
 * 加载报告数据
 */
const loadReports = () => {
  // 模拟数据
  reports.value = [
    {
      id: 1,
      title: '2024年1月第2周健康报告',
      type: 'weekly',
      typeText: '周报',
      status: 'generated',
      statusText: '已生成',
      patientName: '张大爷',
      doctor: '王医生',
      createTime: '2024-01-15 14:30:00',
      period: '2024-01-08 至 2024-01-14',
      summary: '本周血压控制良好，血糖略有波动，建议继续监测',
      sendTo: ['患者', '家属'],
      overview: [
        { type: 'bloodPressure', label: '平均血压', value: '132/84', status: 'normal', statusText: '正常' },
        { type: 'bloodSugar', label: '平均血糖', value: '6.1', status: 'normal', statusText: '正常' },
        { type: 'heartRate', label: '平均心率', value: '72', status: 'normal', statusText: '正常' },
        { type: 'weight', label: '体重变化', value: '-0.5kg', status: 'normal', statusText: '稳定' }
      ],
      details: [
        { date: '2024-01-08', type: '血压', value: '135/85', status: 'warning', statusText: '偏高', trend: 'up', reference: '90-120/60-80' },
        { date: '2024-01-09', type: '血压', value: '130/82', status: 'normal', statusText: '正常', trend: 'down', reference: '90-120/60-80' },
        { date: '2024-01-10', type: '血压', value: '128/80', status: 'normal', statusText: '正常', trend: 'down', reference: '90-120/60-80' },
        { date: '2024-01-11', type: '血糖', value: '6.2', status: 'normal', statusText: '正常', trend: 'stable', reference: '3.9-6.1' },
        { date: '2024-01-12', type: '血糖', value: '6.0', status: 'normal', statusText: '正常', trend: 'down', reference: '3.9-6.1' }
      ],
      advice: '本周健康状况总体良好，血压控制稳定。建议继续保持当前用药方案，注意饮食控制，适量运动。下周复查血糖。',
      medications: [
        { name: '降压药', dosage: '一次1片', frequency: '每日一次', compliance: 95, notes: '按时服用' },
        { name: '降糖药', dosage: '一次半片', frequency: '每日三次', compliance: 85, notes: '偶有漏服' }
      ]
    },
    {
      id: 2,
      title: '2024年1月健康月报',
      type: 'monthly',
      typeText: '月报',
      status: 'sent',
      statusText: '已发送',
      patientName: '张大爷',
      doctor: '李医生',
      createTime: '2024-01-01 10:00:00',
      period: '2023-12-01 至 2023-12-31',
      summary: '本月健康状况稳定，各项指标控制良好',
      sendTo: ['患者', '家属', '医生'],
      overview: [
        { type: 'bloodPressure', label: '平均血压', value: '130/82', status: 'normal', statusText: '正常' },
        { type: 'bloodSugar', label: '平均血糖', value: '5.9', status: 'normal', statusText: '正常' },
        { type: 'heartRate', label: '平均心率', value: '70', status: 'normal', statusText: '正常' },
        { type: 'weight', label: '体重变化', value: '-1.2kg', status: 'normal', statusText: '稳定' }
      ],
      details: [],
      advice: '本月健康状况良好，继续保持当前生活方式和用药方案。',
      medications: []
    },
    {
      id: 3,
      title: '血压专项报告',
      type: 'special',
      typeText: '专项报告',
      status: 'generated',
      statusText: '已生成',
      patientName: '张大爷',
      doctor: '王医生',
      createTime: '2024-01-10 09:00:00',
      period: '2024-01-01 至 2024-01-10',
      summary: '血压控制良好，有下降趋势',
      sendTo: ['患者', '医生'],
      overview: [
        { type: 'bloodPressure', label: '平均血压', value: '129/81', status: 'normal', statusText: '正常' },
        { type: 'bloodPressure', label: '最高血压', value: '140/90', status: 'warning', statusText: '偏高' },
        { type: 'bloodPressure', label: '最低血压', value: '118/75', status: 'normal', statusText: '正常' }
      ],
      details: [],
      advice: '血压控制良好，继续保持。',
      medications: []
    }
  ]
  total.value = reports.value.length
}

/**
 * 获取类型标签
 */
const getTypeTag = (type) => {
  const tagMap = {
    daily: 'primary',
    weekly: 'success',
    monthly: 'warning',
    special: 'danger'
  }
  return tagMap[type] || 'info'
}

/**
 * 获取类型文本
 */
const getTypeText = (type) => {
  const textMap = {
    daily: '日报',
    weekly: '周报',
    monthly: '月报',
    special: '专项报告'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态标签
 */
const getStatusTag = (status) => {
  const tagMap = {
    generated: 'success',
    generating: 'warning',
    sent: 'info'
  }
  return tagMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    generated: '已生成',
    generating: '生成中',
    sent: '已发送'
  }
  return textMap[status] || '未知'
}

/**
 * 获取数值样式类
 */
const getValueClass = (status) => {
  return `value-${status}`
}

/**
 * 获取依从性颜色
 */
const getComplianceColor = (percentage) => {
  if (percentage >= 90) return '#67C23A'
  if (percentage >= 70) return '#E6A23C'
  return '#F56C6C'
}

/**
 * 获取日期选择器类型
 */
const getDatePickerType = () => {
  const typeMap = {
    daily: 'date',
    weekly: 'week',
    monthly: 'month',
    special: 'date'
  }
  return typeMap[generateForm.value.type] || 'date'
}

/**
 * 获取日期选择器占位符
 */
const getDatePickerPlaceholder = () => {
  const placeholderMap = {
    daily: '选择日期',
    weekly: '选择周',
    monthly: '选择月份',
    special: '选择日期'
  }
  return placeholderMap[generateForm.value.type] || '选择日期'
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
    type: '',
    status: '',
    dateRange: []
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
 * 查看报告
 */
const handleViewReport = (report) => {
  currentReport.value = report
  showDetailDialog.value = true
  nextTick(() => {
    renderTrendChart()
  })
}

/**
 * 下载报告
 */
const handleDownloadReport = async (report) => {
  try {
    loading.value = true
    // 模拟下载过程
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success(`报告"${report.title}"下载成功`)
  } catch (error) {
    ElMessage.error('下载失败')
  } finally {
    loading.value = false
  }
}

/**
 * 分享报告
 */
const handleShareReport = (report) => {
  ElMessage.info(`分享报告"${report.title}"`)
}

/**
 * 删除报告
 */
const handleDeleteReport = async (report) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除报告"${report.title}"吗？此操作不可恢复。`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    reports.value = reports.value.filter(r => r.id !== report.id)
    total.value = reports.value.length
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 生成报告
 */
const handleGenerateReport = () => {
  generateForm.value = {
    type: 'weekly',
    period: new Date().toISOString().split('T')[0],
    includes: ['healthData', 'medication', 'trendAnalysis'],
    recipients: ['patient', 'family'],
    notes: ''
  }
  showGenerateDialog.value = true
}

/**
 * 确认生成报告
 */
const handleConfirmGenerate = async () => {
  if (!generateForm.value.period) {
    ElMessage.warning('请选择报告周期')
    return
  }

  generating.value = true
  try {
    // 模拟生成过程
    await new Promise(resolve => setTimeout(resolve, 2000))

    const newReport = {
      id: Date.now(),
      title: `健康报告-${generateForm.value.period}`,
      type: generateForm.value.type,
      typeText: getTypeText(generateForm.value.type),
      status: 'generated',
      statusText: '已生成',
      patientName: '张大爷',
      doctor: '系统生成',
      createTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
      period: generateForm.value.period,
      summary: '系统自动生成的健康报告',
      sendTo: generateForm.value.recipients.map(r =>
          r === 'patient' ? '患者' : r === 'family' ? '家属' : '医生'
      ),
      overview: [
        { type: 'bloodPressure', label: '平均血压', value: '130/82', status: 'normal', statusText: '正常' },
        { type: 'bloodSugar', label: '平均血糖', value: '6.0', status: 'normal', statusText: '正常' },
        { type: 'heartRate', label: '平均心率', value: '72', status: 'normal', statusText: '正常' },
        { type: 'weight', label: '体重变化', value: '-0.3kg', status: 'normal', statusText: '稳定' }
      ],
      details: [],
      advice: '系统自动分析，建议咨询医生获取详细建议。',
      medications: []
    }

    reports.value.unshift(newReport)
    total.value = reports.value.length
    showGenerateDialog.value = false
    ElMessage.success('报告生成成功')
  } catch (error) {
    ElMessage.error('报告生成失败')
  } finally {
    generating.value = false
  }
}

/**
 * 批量导出
 */
const handleExportAll = () => {
  ElMessage.success('批量导出功能开发中')
}

/**
 * 刷新数据
 */
const handleRefresh = () => {
  loadReports()
  ElMessage.success('数据已刷新')
}

/**
 * 下载当前报告
 */
const handleDownloadCurrentReport = () => {
  if (currentReport.value) {
    handleDownloadReport(currentReport.value)
  }
}

/**
 * 打印报告
 */
const handlePrintReport = () => {
  ElMessage.info('打印功能开发中')
}

/**
 * 渲染趋势图表
 */
const renderTrendChart = () => {
  if (!currentReport.value) return

  const chartDom = document.querySelector('.report-detail-dialog .trend-charts > div')
  if (!chartDom) return

  trendChartInstance = echarts.init(chartDom)

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        let result = `${params[0].axisValue}<br/>`
        params.forEach(param => {
          result += `${param.marker} ${param.seriesName}: ${param.value}<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['收缩压', '舒张压', '血糖'],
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
      data: ['01-08', '01-09', '01-10', '01-11', '01-12', '01-13', '01-14']
    },
    yAxis: [
      {
        type: 'value',
        name: '血压 (mmHg)',
        min: 60,
        max: 180
      },
      {
        type: 'value',
        name: '血糖 (mmol/L)',
        min: 4,
        max: 10,
        axisLine: {
          lineStyle: {
            color: '#9b59b6'
          }
        }
      }
    ],
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: [135, 130, 132, 128, 130, 133, 131],
        smooth: true,
        lineStyle: { color: '#e74c3c', width: 3 },
        itemStyle: { color: '#e74c3c' }
      },
      {
        name: '舒张压',
        type: 'line',
        data: [85, 82, 83, 80, 81, 84, 82],
        smooth: true,
        lineStyle: { color: '#3498db', width: 3 },
        itemStyle: { color: '#3498db' }
      },
      {
        name: '血糖',
        type: 'line',
        yAxisIndex: 1,
        data: [6.2, 6.0, 6.1, 5.9, 6.0, 6.2, 6.1],
        smooth: true,
        lineStyle: { color: '#9b59b6', width: 3 },
        itemStyle: { color: '#9b59b6' }
      }
    ]
  }

  trendChartInstance.setOption(option)
}

// 窗口大小变化时重绘图表
window.addEventListener('resize', () => {
  trendChartInstance?.resize()
})
</script>

<style scoped>
.report-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.report-container.old-age-optimized .header h1 {
  font-size: 28px;
  margin-bottom: 10px;
  color: #303133;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-actions {
  display: flex;
  gap: 10px;
}

.stats-section {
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
  padding: 15px;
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

.stat-card.weekly .stat-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-card.monthly .stat-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-card.sent .stat-icon {
  background: linear-gradient(135deg, #F56C6C, #E65C5C);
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

.filter-section {
  margin-bottom: 20px;
}

.filter-section .el-card {
  border: none;
}

.report-list-section {
  margin-bottom: 20px;
}

.report-list-section .el-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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

.report-title {
  line-height: 1.4;
}

.title-text {
  font-weight: 500;
  color: #303133;
}

.report-period {
  font-size: 12px;
  color: #909399;
}

.send-to {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 报告详情样式 */
.report-detail-dialog .el-dialog__body {
  padding: 0;
}

.report-detail {
  max-height: 70vh;
  overflow-y: auto;
  padding: 20px;
}

.report-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.header-content h2 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 24px;
}

.report-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #606266;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.report-section {
  margin-bottom: 30px;
}

.report-section h3 {
  color: #303133;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409EFF;
}

.overview-item {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  transition: all 0.3s ease;
}

.overview-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.overview-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.overview-value.value-normal {
  color: #67C23A;
}

.overview-value.value-warning {
  color: #E6A23C;
}

.overview-value.value-danger {
  color: #F56C6C;
}

.overview-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.overview-status {
  margin-top: 5px;
}

.trend-charts {
  background: white;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
}

.doctor-advice {
  background: #f0f9ff;
  padding: 20px;
  border-radius: 8px;
  border-left: 4px solid #409EFF;
}

.advice-content {
  line-height: 1.6;
  margin-bottom: 20px;
}

.doctor-signature {
  text-align: right;
  margin-top: 20px;
}

.signature-line {
  width: 200px;
  height: 1px;
  background: #606266;
  margin: 20px 0 10px auto;
}

.signature-info {
  color: #606266;
  font-size: 14px;
}

.signature-info p {
  margin: 5px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .report-container.old-age-optimized {
    padding: 15px;
  }

  .header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .header-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .list-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .list-actions {
    width: 100%;
    justify-content: flex-start;
  }

  .report-header {
    flex-direction: column;
    gap: 15px;
  }

  .header-actions {
    width: 100%;
    justify-content: center;
  }

  .report-meta {
    flex-direction: column;
    gap: 10px;
  }

  .meta-item {
    justify-content: center;
  }
}
</style>