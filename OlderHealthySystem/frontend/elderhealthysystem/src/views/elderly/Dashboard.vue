<template>
  <div class="dashboard-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">健康仪表盘</h1>
      <p class="page-subtitle">欢迎回来，{{ userName }}！今天是{{ currentDate }}</p>
    </div>

    <!-- 健康概览卡片 -->
    <div class="overview-cards">
      <!-- 今日健康状态 -->
      <el-card class="overview-card health-status" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Monitor /></el-icon>
            <span>今日健康状态</span>
          </div>
        </template>
        <div class="health-indicators">
          <div v-for="item in healthIndicators" :key="item.name" class="indicator-item">
            <div class="indicator-icon">
              <el-icon><component :is="item.icon" /></el-icon>
            </div>
            <div class="indicator-content">
              <div class="indicator-value" :class="getStatusClass(item.status)">
                {{ item.value }}<span class="indicator-unit">{{ item.unit }}</span>
              </div>
              <div class="indicator-label">{{ item.label }}</div>
              <div class="indicator-trend" :class="getTrendClass(item.trend)">
                <el-icon v-if="item.trend === 'up'"><Top /></el-icon>
                <el-icon v-else-if="item.trend === 'down'"><Bottom /></el-icon>
                <span v-else>-</span>
                {{ item.trendText }}
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 用药提醒 -->
      <el-card class="overview-card medication-reminder" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Bell /></el-icon>
            <span>今日用药提醒</span>
            <el-badge v-if="todayMedications.length > 0" :value="todayMedications.length" class="header-badge" />
          </div>
        </template>
        <div class="medication-list">
          <div v-if="todayMedications.length === 0" class="empty-state">
            <el-icon><CircleCheck /></el-icon>
            <p>今日暂无用药安排</p>
          </div>
          <div v-else class="medication-items">
            <div v-for="med in todayMedications" :key="med.id" class="medication-item"
                 :class="{ taken: med.taken }" @click="handleMedicationClick(med)">
              <div class="med-time">
                <div class="time-icon">
                  <el-icon><Clock /></el-icon>
                </div>
                <div class="time-text">{{ med.time }}</div>
              </div>
              <div class="med-info">
                <div class="med-name">{{ med.name }}</div>
                <div class="med-dosage">{{ med.dosage }}</div>
              </div>
              <div class="med-actions">
                <el-button v-if="!med.taken" type="primary" size="large"
                           @click.stop="markAsTaken(med.id)" class="take-btn">
                  <el-icon><Check /></el-icon>
                  已服用
                </el-button>
                <el-tag v-else type="success" size="large" class="taken-tag">
                  <el-icon><Check /></el-icon>
                  已服用
                </el-tag>
              </div>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <el-button type="primary" link @click="goToMedicationReminder" size="large">
            查看全部用药计划
          </el-button>
        </div>
      </el-card>

      <!-- 预约信息 -->
      <el-card class="overview-card appointment-info" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><Calendar /></el-icon>
            <span>近期预约</span>
          </div>
        </template>
        <div class="appointment-list">
          <div v-if="recentAppointments.length === 0" class="empty-state">
            <el-icon><Calendar /></el-icon>
            <p>暂无近期预约</p>
          </div>
          <div v-else class="appointment-items">
            <div v-for="appt in recentAppointments" :key="appt.id" class="appointment-item">
              <div class="appt-time">
                <div class="appt-date">{{ formatDate(appt.appointmentTime) }}</div>
                <div class="appt-period">{{ formatTime(appt.appointmentTime) }}</div>
              </div>
              <div class="appt-details">
                <div class="appt-doctor">医生：{{ appt.doctorName }}</div>
                <div class="appt-department">科室：{{ appt.department }}</div>
                <div class="appt-status">
                  <el-tag :type="getAppointmentStatusType(appt.status)" size="large">
                    {{ appt.statusText }}
                  </el-tag>
                </div>
              </div>
              <div class="appt-actions">
                <el-button v-if="appt.status === 'PENDING'" type="warning" link size="large"
                           @click="cancelAppointment(appt.id)">
                  取消
                </el-button>
                <el-button type="primary" link size="large" @click="viewAppointmentDetail(appt.id)">
                  详情
                </el-button>
              </div>
            </div>
          </div>
        </div>
        <div class="card-footer">
          <el-button type="primary" link @click="goToAppointment" size="large">
            管理预约
          </el-button>
        </div>
      </el-card>

      <!-- 健康数据统计 -->
      <el-card class="overview-card health-stats" shadow="hover">
        <template #header>
          <div class="card-header">
            <el-icon><DataAnalysis /></el-icon>
            <span>健康数据统计</span>
          </div>
        </template>
        <div class="stats-content">
          <div class="stat-item">
            <div class="stat-icon total">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ healthStats.totalRecords }}</div>
              <div class="stat-label">总记录数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon warning">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ healthStats.abnormalCount }}</div>
              <div class="stat-label">异常记录</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon success">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ healthStats.avgCompletion }}%</div>
              <div class="stat-label">记录完成率</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 快捷操作 -->
    <el-card class="quick-actions-card" shadow="never">
      <template #header>
        <div class="card-header">
          <el-icon><Lightning /></el-icon>
          <span>快捷操作</span>
        </div>
      </template>
      <div class="quick-actions">
        <el-button class="action-btn" type="primary" @click="goToHealthData" size="large">
          <div class="action-icon">
            <el-icon><EditPen /></el-icon>
          </div>
          <span class="action-text">记录健康数据</span>
        </el-button>

        <el-button class="action-btn" type="success" @click="goToAppointment" size="large">
          <div class="action-icon">
            <el-icon><Calendar /></el-icon>
          </div>
          <span class="action-text">预约医生</span>
        </el-button>

        <el-button class="action-btn" type="warning" @click="goToMedicationList" size="large">
          <div class="action-icon">
            <el-icon><Document /></el-icon>
          </div>
          <span class="action-text">管理药品</span>
        </el-button>

        <el-button class="action-btn" type="info" @click="goToReport" size="large">
          <div class="action-icon">
            <el-icon><DataAnalysis /></el-icon>
          </div>
          <span class="action-text">生成报告</span>
        </el-button>

        <el-button class="action-btn" type="danger" @click="goToEmergency" size="large">
          <div class="action-icon">
            <el-icon><Phone /></el-icon>
          </div>
          <span class="action-text">紧急联系</span>
        </el-button>
      </div>
    </el-card>

    <!-- 紧急提醒 -->
    <div v-if="showEmergencyAlert" class="emergency-alert">
      <el-alert
          title="重要提醒"
          type="warning"
          description="您有2项健康指标异常，请及时处理"
          show-icon
          closable
          @close="showEmergencyAlert = false"
      >
        <template #action>
          <el-button type="warning" size="large" @click="goToHealthData">查看详情</el-button>
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Monitor,
  Bell,
  Calendar,
  DataAnalysis,
  Lightning,
  EditPen,
  Document,
  Top,
  Bottom,
  CircleCheck,
  Clock,
  Check,
  Warning,
  Phone
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式数据
const userName = ref('张大爷')
const currentDate = ref('')
const todayMedications = ref([])
const recentAppointments = ref([])
const healthStats = ref({
  totalRecords: 0,
  abnormalCount: 0,
  avgCompletion: 0
})
const showEmergencyAlert = ref(true)

// 健康指标数据
const healthIndicators = ref([
  {
    name: 'bloodPressure',
    label: '血压',
    value: '135/85',
    unit: 'mmHg',
    status: 'warning',
    trend: 'up',
    trendText: '偏高',
    icon: 'Monitor'
  },
  {
    name: 'bloodSugar',
    label: '血糖',
    value: '6.2',
    unit: 'mmol/L',
    status: 'normal',
    trend: 'stable',
    trendText: '稳定',
    icon: 'DataAnalysis'
  },
  {
    name: 'heartRate',
    label: '心率',
    value: '72',
    unit: '次/分',
    status: 'normal',
    trend: 'stable',
    trendText: '稳定',
    icon: 'Monitor'
  },
  {
    name: 'bloodOxygen',
    label: '血氧',
    value: '98',
    unit: '%',
    status: 'good',
    trend: 'stable',
    trendText: '正常',
    icon: 'Monitor'
  },
  {
    name: 'weight',
    label: '体重',
    value: '65.5',
    unit: 'kg',
    status: 'normal',
    trend: 'stable',
    trendText: '稳定',
    icon: 'DataAnalysis'
  },
  {
    name: 'temperature',
    label: '体温',
    value: '36.5',
    unit: '°C',
    status: 'normal',
    trend: 'stable',
    trendText: '正常',
    icon: 'Monitor'
  }
])

// 路由跳转方法
const goToHealthData = () => {
  router.push('/healthdata')
}

const goToAppointment = () => {
  router.push('/appointment')
}

const goToMedicationList = () => {
  router.push('/medication')
}

const goToMedicationReminder = () => {
  router.push('/medication/reminder')
}

const goToReport = () => {
  router.push('/report')
}

const goToEmergency = () => {
  router.push('/emergency')
}

// 方法
const getStatusClass = (status) => {
  const classMap = {
    good: 'status-good',
    normal: 'status-normal',
    warning: 'status-warning',
    danger: 'status-danger'
  }
  return classMap[status] || 'status-normal'
}

const getTrendClass = (trend) => {
  const classMap = {
    up: 'trend-up',
    down: 'trend-down',
    stable: 'trend-stable'
  }
  return classMap[trend] || 'trend-stable'
}

const getAppointmentStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'CONFIRMED': 'primary',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit'
  })
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 模拟数据加载
const loadData = () => {
  // 设置当前日期
  const now = new Date()
  currentDate.value = now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })

  // 模拟用药数据
  todayMedications.value = [
    {
      id: 1,
      name: '降压药',
      dosage: '一次1片',
      time: '08:00',
      taken: false
    },
    {
      id: 2,
      name: '降糖药',
      dosage: '一次半片',
      time: '12:00',
      taken: true
    },
    {
      id: 3,
      name: '维生素',
      dosage: '一次1粒',
      time: '18:00',
      taken: false
    }
  ]

  // 模拟预约数据
  recentAppointments.value = [
    {
      id: 1,
      appointmentTime: new Date(Date.now() + 86400000).toISOString(),
      doctorName: '王医生',
      department: '心血管内科',
      status: 'PENDING',
      statusText: '待确认'
    },
    {
      id: 2,
      appointmentTime: new Date(Date.now() + 172800000).toISOString(),
      doctorName: '李医生',
      department: '内分泌科',
      status: 'CONFIRMED',
      statusText: '已确认'
    }
  ]

  // 模拟统计数据
  healthStats.value = {
    totalRecords: 156,
    abnormalCount: 12,
    avgCompletion: 85
  }
}

const markAsTaken = async (medicationId) => {
  const medication = todayMedications.value.find(m => m.id === medicationId)
  if (medication) {
    try {
      await ElMessageBox.confirm(
          `确认服用 ${medication.name} 吗？`,
          '确认用药',
          {
            confirmButtonText: '确认服用',
            cancelButtonText: '取消',
            type: 'warning'
          }
      )
      medication.taken = true
      ElMessage.success(`已记录服用 ${medication.name}`)
    } catch (error) {
      // 用户取消
    }
  }
}

const handleMedicationClick = (medication) => {
  goToMedicationReminder()
}

const cancelAppointment = async (appointmentId) => {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '取消预约', {
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想',
      type: 'warning'
    })
    ElMessage.success('预约已取消')
    loadData() // 重新加载数据
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消预约失败')
    }
  }
}

const viewAppointmentDetail = (appointmentId) => {
  router.push(`/appointment/detail?id=${appointmentId}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-container.old-age-optimized {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  font-size: 16px;
  line-height: 1.6;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 30px;
  text-align: center;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 32px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.page-subtitle {
  font-size: 18px;
  color: #606266;
  margin: 0;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
}

.overview-card {
  height: 100%;
  border: none;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.overview-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 18px;
  padding: 20px 20px 0;
}

.card-header .el-icon {
  font-size: 20px;
  color: #409EFF;
}

.header-badge {
  margin-left: auto;
}

/* 健康指标样式 */
.health-indicators {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 20px;
}

.indicator-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.indicator-item:hover {
  background: #e9ecef;
  transform: translateY(-1px);
}

.indicator-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
  background: linear-gradient(135deg, #409EFF, #3375B9);
}

.indicator-content {
  flex: 1;
}

.indicator-value {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 4px;
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.indicator-unit {
  font-size: 14px;
  font-weight: normal;
  color: #606266;
  margin-left: 2px;
}

.indicator-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 4px;
}

.indicator-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.status-good { color: #67C23A; }
.status-normal { color: #409EFF; }
.status-warning { color: #E6A23C; }
.status-danger { color: #F56C6C; }

.trend-up { color: #F56C6C; }
.trend-down { color: #67C23A; }
.trend-stable { color: #909399; }

/* 用药提醒样式 */
.medication-list, .appointment-list {
  min-height: 200px;
  padding: 0 20px;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-state .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
  color: #DCDFE6;
}

.medication-items, .appointment-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.medication-item, .appointment-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  border: 1px solid #E4E7ED;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
}

.medication-item:hover, .appointment-item:hover {
  border-color: #409EFF;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.medication-item.taken {
  background: #f0f9ff;
  opacity: 0.8;
}

.med-time {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 80px;
}

.time-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #f0f9ff;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409EFF;
}

.time-text {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.med-info {
  flex: 1;
}

.med-name {
  font-weight: 600;
  font-size: 16px;
  margin-bottom: 4px;
  color: #303133;
}

.med-dosage {
  font-size: 14px;
  color: #606266;
}

.med-actions {
  min-width: 100px;
}

.take-btn, .taken-tag {
  min-width: 100px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}

/* 预约信息样式 */
.appt-time {
  text-align: center;
  min-width: 80px;
}

.appt-date {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.appt-period {
  font-size: 12px;
  color: #909399;
}

.appt-details {
  flex: 1;
}

.appt-doctor {
  font-weight: 500;
  font-size: 16px;
  margin-bottom: 4px;
  color: #303133;
}

.appt-department {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.appt-actions {
  display: flex;
  gap: 10px;
}

/* 统计信息样式 */
.stats-content {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #409EFF, #3375B9);
}

.stat-icon.warning {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-icon.success {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

/* 快捷操作样式 */
.quick-actions-card {
  margin-bottom: 30px;
  border: none;
  border-radius: 12px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  padding: 20px;
}

.action-btn {
  height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 16px;
  padding: 20px;
  border-radius: 8px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  cursor: pointer;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-icon {
  font-size: 32px;
}

.action-text {
  font-weight: 500;
}

/* 紧急提醒样式 */
.emergency-alert {
  margin-bottom: 20px;
}

.emergency-alert .el-alert {
  border-radius: 8px;
  font-size: 16px;
}

.card-footer {
  padding: 15px 20px;
  border-top: 1px solid #E4E7ED;
  text-align: center;
}

.card-footer .el-button {
  font-size: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .dashboard-container.old-age-optimized {
    padding: 15px;
  }

  .overview-cards {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .health-indicators {
    grid-template-columns: 1fr;
  }

  .quick-actions {
    grid-template-columns: 1fr;
  }

  .medication-item, .appointment-item {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }

  .med-time, .appt-time {
    justify-content: center;
    text-align: center;
  }

  .appt-actions {
    justify-content: center;
  }

  .page-title {
    font-size: 24px;
  }

  .page-subtitle {
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }

  .health-indicators {
    grid-template-columns: 1fr;
  }

  .action-btn {
    height: 80px;
    flex-direction: row;
    justify-content: flex-start;
  }

  .action-icon {
    font-size: 24px;
  }
}
</style>