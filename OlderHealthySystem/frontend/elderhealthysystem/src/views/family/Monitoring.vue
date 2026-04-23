<template>
  <div class="monitoring-container">
    <!-- 页面标题和成员选择 -->
    <div class="header">
      <h1>健康监测</h1>
      <div class="member-selector">
        <el-select v-model="selectedMemberId" placeholder="选择监测成员" @change="handleMemberChange">
          <el-option
              v-for="member in memberOptions"
              :key="member.id"
              :label="member.name"
              :value="member.id"
          />
        </el-select>
      </div>
    </div>

    <!-- 健康概览 -->
    <div class="health-overview" v-if="selectedMember">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="overview-card">
            <div class="card-content">
              <div class="card-icon blood-pressure">
                <el-icon><TrendCharts /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ selectedMember.bloodPressure }}</div>
                <div class="card-label">血压</div>
                <div class="card-status" :class="getStatusClass(selectedMember.bloodPressureStatus)">
                  {{ getStatusText(selectedMember.bloodPressureStatus) }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="overview-card">
            <div class="card-content">
              <div class="card-icon blood-sugar">
                <el-icon><DataAnalysis /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ selectedMember.bloodSugar }}</div>
                <div class="card-label">血糖</div>
                <div class="card-status" :class="getStatusClass(selectedMember.bloodSugarStatus)">
                  {{ getStatusText(selectedMember.bloodSugarStatus) }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="overview-card">
            <div class="card-content">
              <div class="card-icon heart-rate">
                <el-icon><Monitor /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ selectedMember.heartRate }}</div>
                <div class="card-label">心率</div>
                <div class="card-status" :class="getStatusClass(selectedMember.heartRateStatus)">
                  {{ getStatusText(selectedMember.heartRateStatus) }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="overview-card">
            <div class="card-content">
              <div class="card-icon health-score">
                <el-icon><Star /></el-icon>
              </div>
              <div class="card-info">
                <div class="card-value">{{ selectedMember.healthScore }}</div>
                <div class="card-label">健康评分</div>
                <div class="card-trend" :class="getTrendClass(selectedMember.healthTrend)">
                  <el-icon v-if="selectedMember.healthTrend === 'up'"><Top /></el-icon>
                  <el-icon v-else-if="selectedMember.healthTrend === 'down'"><Bottom /></el-icon>
                  <span v-else>-</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section" v-if="selectedMember">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card header="血压趋势" class="chart-card">
            <div ref="bloodPressureChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card header="血糖趋势" class="chart-card">
            <div ref="bloodSugarChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card header="心率趋势" class="chart-card">
            <div ref="heartRateChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card header="用药记录" class="chart-card">
            <div ref="medicationChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 异常提醒 -->
    <div class="alerts-section" v-if="selectedMember && alerts.length > 0">
      <el-card header="异常提醒" class="alerts-card">
        <el-alert
            v-for="alert in alerts"
            :key="alert.id"
            :title="alert.title"
            :type="alert.type"
            :description="alert.description"
            :closable="false"
            show-icon
            style="margin-bottom: 10px;"
        />
      </el-card>
    </div>

    <!-- 最近记录 -->
    <div class="recent-records" v-if="selectedMember">
      <el-card header="最近健康记录">
        <el-table :data="recentRecords" style="width: 100%" v-loading="tableLoading">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="recordTime" label="记录时间" width="180" />
          <el-table-column prop="type" label="记录类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getRecordTypeTag(row.type)">{{ row.type }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="数值" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <span :class="getStatusClass(row.status)">{{ getStatusText(row.status) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="notes" label="备注" show-overflow-tooltip />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewRecord(row)">
                详情
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 空状态 -->
    <el-empty
        v-if="!selectedMember"
        description="请选择要监测的家庭成员"
        :image-size="200"
    />
  </div>
</template>

<script setup>
import {ref, onMounted, nextTick, computed, watch, onUnmounted} from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { TrendCharts, DataAnalysis, Monitor, Star, Top, Bottom } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

// 响应式数据
const selectedMemberId = ref('')
const memberOptions = ref([])
const alerts = ref([])
const recentRecords = ref([])
const tableLoading = ref(false)

// 图表引用
const bloodPressureChart = ref()
const bloodSugarChart = ref()
const heartRateChart = ref()
const medicationChart = ref()

// 图表实例
let bpChartInstance = null
let bsChartInstance = null
let hrChartInstance = null
let medChartInstance = null

// 计算属性
const selectedMember = computed(() => {
  return memberOptions.value.find(member => member.id === selectedMemberId.value) || null
})

// 监听选中的成员变化
watch(selectedMemberId, (newVal) => {
  if (newVal) {
    loadMemberData(newVal)
  }
})

// 生命周期
onMounted(() => {
  loadMemberOptions()

  // 默认选择第一个成员
  if (memberOptions.value.length > 0) {
    selectedMemberId.value = memberOptions.value[0].id
  }
})

// 窗口大小变化时重绘图表
const handleResize = () => {
  bpChartInstance?.resize()
  bsChartInstance?.resize()
  hrChartInstance?.resize()
  medChartInstance?.resize()
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

// 方法定义
/**
 * 加载成员选项
 */
const loadMemberOptions = () => {
  // 模拟数据
  memberOptions.value = [
    {
      id: 1,
      name: '张大爷',
      bloodPressure: '135/85 mmHg',
      bloodPressureStatus: 'warning',
      bloodSugar: '6.2 mmol/L',
      bloodSugarStatus: 'normal',
      heartRate: '72 bpm',
      heartRateStatus: 'normal',
      healthScore: 85,
      healthTrend: 'up'
    },
    {
      id: 2,
      name: '李奶奶',
      bloodPressure: '120/80 mmHg',
      bloodPressureStatus: 'normal',
      bloodSugar: '5.8 mmol/L',
      bloodSugarStatus: 'normal',
      heartRate: '68 bpm',
      heartRateStatus: 'normal',
      healthScore: 92,
      healthTrend: 'stable'
    }
  ]
}

/**
 * 加载成员数据
 */
const loadMemberData = async (memberId) => {
  tableLoading.value = true
  try {
    // 模拟加载数据
    await new Promise(resolve => setTimeout(resolve, 500))

    loadAlerts(memberId)
    loadRecentRecords(memberId)

    // 初始化图表
    nextTick(() => {
      initCharts()
      loadChartsData(memberId)
    })
  } catch (error) {
    ElMessage.error('加载成员数据失败')
  } finally {
    tableLoading.value = false
  }
}

/**
 * 加载异常提醒
 */
const loadAlerts = (memberId) => {
  // 根据成员ID加载对应的提醒数据
  alerts.value = [
    {
      id: 1,
      type: 'warning',
      title: '血压偏高提醒',
      description: '最近一次测量血压135/85mmHg，略高于正常范围，建议关注'
    },
    {
      id: 2,
      type: 'info',
      title: '用药提醒',
      description: '今日降压药尚未服用，建议及时服药'
    }
  ].filter(alert => alert.memberId === memberId)
}

/**
 * 加载最近记录
 */
const loadRecentRecords = (memberId) => {
  // 模拟数据，根据成员ID筛选
  recentRecords.value = [
    {
      id: 1,
      recordTime: '2024-01-15 08:30:00',
      type: '血压',
      value: '135/85 mmHg',
      status: 'warning',
      notes: '晨起测量',
      memberId: 1
    },
    {
      id: 2,
      recordTime: '2024-01-15 09:00:00',
      type: '血糖',
      value: '6.2 mmol/L',
      status: 'normal',
      notes: '早餐前测量',
      memberId: 1
    },
    {
      id: 3,
      recordTime: '2024-01-14 20:00:00',
      type: '心率',
      value: '72 bpm',
      status: 'normal',
      notes: '睡前测量',
      memberId: 1
    }
  ].filter(record => record.memberId === memberId)
}

/**
 * 初始化图表
 */
const initCharts = () => {
  if (bloodPressureChart.value && !bpChartInstance) {
    bpChartInstance = echarts.init(bloodPressureChart.value)
  }

  if (bloodSugarChart.value && !bsChartInstance) {
    bsChartInstance = echarts.init(bloodSugarChart.value)
  }

  if (heartRateChart.value && !hrChartInstance) {
    hrChartInstance = echarts.init(heartRateChart.value)
  }

  if (medicationChart.value && !medChartInstance) {
    medChartInstance = echarts.init(medicationChart.value)
  }
}

/**
 * 加载图表数据
 */
const loadChartsData = (memberId) => {
  // 根据成员ID加载对应的图表数据
  renderBloodPressureChart(memberId)
  renderBloodSugarChart(memberId)
  renderHeartRateChart(memberId)
  renderMedicationChart(memberId)
}

/**
 * 渲染血压图表
 */
const renderBloodPressureChart = (memberId) => {
  if (!bpChartInstance) return

  // 根据成员ID获取对应的数据
  const data = memberId === 1 ? {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    systolic: [130, 132, 135, 128, 130, 135, 133],
    diastolic: [80, 82, 85, 78, 80, 85, 83]
  } : {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    systolic: [120, 118, 122, 119, 121, 120, 119],
    diastolic: [75, 76, 78, 74, 76, 75, 74]
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        return `${params[0].axisValue}<br/>${params[0].marker} ${params[0].seriesName}: ${params[0].value} mmHg<br/>${params[1].marker} ${params[1].seriesName}: ${params[1].value} mmHg`
      }
    },
    legend: {
      data: ['收缩压', '舒张压'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.dates
    },
    yAxis: {
      type: 'value',
      name: 'mmHg',
      min: 50,
      max: 180
    },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: data.systolic,
        smooth: true,
        lineStyle: {
          color: '#e74c3c',
          width: 3
        },
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: {
          color: '#e74c3c'
        }
      },
      {
        name: '舒张压',
        type: 'line',
        data: data.diastolic,
        smooth: true,
        lineStyle: {
          color: '#3498db',
          width: 3
        },
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: {
          color: '#3498db'
        }
      }
    ]
  }

  bpChartInstance.setOption(option)
}

/**
 * 渲染血糖图表
 */
const renderBloodSugarChart = (memberId) => {
  if (!bsChartInstance) return

  const data = memberId === 1 ? {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    values: [5.8, 6.0, 6.2, 5.9, 5.8, 6.2, 6.1]
  } : {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    values: [5.6, 5.7, 5.8, 5.5, 5.6, 5.8, 5.7]
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>{a}: {c} mmol/L'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.dates
    },
    yAxis: {
      type: 'value',
      name: 'mmol/L',
      min: 4,
      max: 10
    },
    series: [
      {
        name: '血糖',
        type: 'line',
        data: data.values,
        smooth: true,
        lineStyle: {
          color: '#9b59b6',
          width: 3
        },
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: {
          color: '#9b59b6'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0,
              color: 'rgba(155, 89, 182, 0.3)'
            }, {
              offset: 1,
              color: 'rgba(155, 89, 182, 0.1)'
            }]
          }
        }
      }
    ]
  }

  bsChartInstance.setOption(option)
}

/**
 * 渲染心率图表
 */
const renderHeartRateChart = (memberId) => {
  if (!hrChartInstance) return

  const data = memberId === 1 ? {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    values: [70, 72, 75, 68, 70, 72, 71]
  } : {
    dates: ['01-10', '01-11', '01-12', '01-13', '01-14', '01-15', '01-16'],
    values: [65, 67, 68, 66, 65, 67, 66]
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>{a}: {c} bpm'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.dates
    },
    yAxis: {
      type: 'value',
      name: 'bpm',
      min: 50,
      max: 100
    },
    series: [
      {
        name: '心率',
        type: 'line',
        data: data.values,
        smooth: true,
        lineStyle: {
          color: '#e67e22',
          width: 3
        },
        symbol: 'circle',
        symbolSize: 6,
        itemStyle: {
          color: '#e67e22'
        }
      }
    ]
  }

  hrChartInstance.setOption(option)
}

/**
 * 渲染用药图表
 */
const renderMedicationChart = (memberId) => {
  if (!medChartInstance) return

  const data = memberId === 1 ? {
    days: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    onTime: [3, 3, 3, 3, 3, 2, 3],
    missed: [0, 0, 0, 0, 0, 1, 0]
  } : {
    days: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
    onTime: [2, 2, 2, 2, 2, 2, 2],
    missed: [0, 0, 0, 0, 0, 0, 0]
  }

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['按时服药', '漏服次数'],
      bottom: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: data.days
    },
    yAxis: {
      type: 'value',
      max: 4
    },
    series: [
      {
        name: '按时服药',
        type: 'bar',
        data: data.onTime,
        color: '#2ecc71',
        barWidth: '30%'
      },
      {
        name: '漏服次数',
        type: 'bar',
        data: data.missed,
        color: '#e74c3c',
        barWidth: '30%'
      }
    ]
  }

  medChartInstance.setOption(option)
}

/**
 * 获取状态样式类
 */
const getStatusClass = (status) => {
  const classMap = {
    normal: 'status-normal',
    warning: 'status-warning',
    danger: 'status-danger'
  }
  return classMap[status] || 'status-normal'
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
 * 获取趋势样式类
 */
const getTrendClass = (trend) => {
  const classMap = {
    up: 'trend-up',
    down: 'trend-down',
    stable: 'trend-stable'
  }
  return classMap[trend] || 'trend-stable'
}

/**
 * 获取记录类型标签
 */
const getRecordTypeTag = (type) => {
  const typeMap = {
    '血压': 'danger',
    '血糖': 'warning',
    '心率': 'success'
  }
  return typeMap[type] || 'info'
}

/**
 * 处理成员变化
 */
const handleMemberChange = (memberId) => {
  if (memberId) {
    loadMemberData(memberId)
  }
}

/**
 * 查看记录详情
 */
const handleViewRecord = (record) => {
  ElMessageBox.alert(`
    <div>
      <p><strong>记录时间:</strong> ${record.recordTime}</p>
      <p><strong>记录类型:</strong> ${record.type}</p>
      <p><strong>数值:</strong> ${record.value}</p>
      <p><strong>状态:</strong> <span class="${getStatusClass(record.status)}">${getStatusText(record.status)}</span></p>
      <p><strong>备注:</strong> ${record.notes}</p>
    </div>
  `, '记录详情', {
    dangerouslyUseHTMLString: true,
    customClass: 'record-detail-dialog'
  })
}

// 组件卸载时清理
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  bpChartInstance?.dispose()
  bsChartInstance?.dispose()
  hrChartInstance?.dispose()
  medChartInstance?.dispose()
})
</script>

<style scoped>
.monitoring-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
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

.header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.member-selector {
  width: 200px;
}

.health-overview {
  margin-bottom: 20px;
}

.overview-card {
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.overview-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.card-icon.blood-pressure {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
}

.card-icon.blood-sugar {
  background: linear-gradient(135deg, #9b59b6, #8e44ad);
}

.card-icon.heart-rate {
  background: linear-gradient(135deg, #e67e22, #d35400);
}

.card-icon.health-score {
  background: linear-gradient(135deg, #2ecc71, #27ae60);
}

.card-info {
  flex: 1;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.card-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.card-status {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  display: inline-block;
}

.status-normal {
  background-color: #f0f9ff;
  color: #67C23A;
}

.status-warning {
  background-color: #fdf6ec;
  color: #E6A23C;
}

.status-danger {
  background-color: #fef0f0;
  color: #F56C6C;
}

.card-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.trend-up {
  color: #F56C6C;
}

.trend-down {
  color: #67C23A;
}

.trend-stable {
  color: #909399;
}

.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.alerts-section {
  margin-bottom: 20px;
}

.alerts-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.recent-records {
  margin-bottom: 20px;
}

.recent-records .el-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .health-overview .el-col {
    margin-bottom: 20px;
  }

  .charts-section .el-col {
    margin-bottom: 20px;
  }
}

@media (max-width: 768px) {
  .header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .member-selector {
    width: 100%;
  }

  .card-content {
    flex-direction: column;
    text-align: center;
  }

  .card-icon {
    margin-right: 0;
    margin-bottom: 10px;
  }
}
</style>

<style>
.record-detail-dialog .el-message-box__message p {
  margin: 8px 0;
  line-height: 1.6;
}

.record-detail-dialog .el-message-box__message strong {
  color: #303133;
  min-width: 80px;
  display: inline-block;
}
</style>