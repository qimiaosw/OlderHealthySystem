<template>
  <div class="schedule-container">
    <!-- 页面标题 -->
    <div class="header">
      <h1>我的排班</h1>
      <el-button type="primary" @click="handleAddSchedule">
        <el-icon><Plus /></el-icon>
        添加排班
      </el-button>
    </div>

    <!-- 日期导航和视图切换 -->
    <div class="view-controls">
      <div class="date-navigation">
        <el-button @click="prevWeek">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <span class="current-date-range">{{ currentDateRange }}</span>
        <el-button @click="nextWeek">
          <el-icon><ArrowRight /></el-icon>
        </el-button>
        <el-button @click="goToToday">今天</el-button>
      </div>

      <div class="view-switcher">
        <el-radio-group v-model="currentView" size="small">
          <el-radio-button label="day">日视图</el-radio-button>
          <el-radio-button label="week">周视图</el-radio-button>
          <el-radio-button label="month">月视图</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 周视图排班表 -->
    <div class="schedule-table" v-if="currentView === 'week'">
      <div class="time-header">
        <div class="time-label">时间</div>
        <div
            v-for="day in weekDays"
            :key="day.date"
            :class="['day-header', { today: day.isToday }]"
        >
          <div class="weekday">{{ day.weekday }}</div>
          <div class="date">{{ day.date }}</div>
        </div>
      </div>

      <div class="time-slots">
        <div
            v-for="timeSlot in timeSlots"
            :key="timeSlot.time"
            class="time-row"
        >
          <div class="time-label">{{ timeSlot.label }}</div>
          <div
              v-for="day in weekDays"
              :key="day.date"
              class="time-cell"
              @click="handleCellClick(day.date, timeSlot.time)"
          >
            <div
                v-for="schedule in getSchedulesForSlot(day.date, timeSlot.time)"
                :key="schedule.id"
                class="schedule-item"
                :class="getScheduleStatusClass(schedule.status)"
                @click.stop="handleViewSchedule(schedule)"
            >
              <div class="schedule-time">{{ schedule.time }}</div>
              <div class="schedule-patient">{{ schedule.patientName }}</div>
              <div class="schedule-type">{{ schedule.type }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 日视图 -->
    <div class="day-view" v-else-if="currentView === 'day'">
      <div class="day-schedule">
        <h3>{{ currentDay }}</h3>
        <el-timeline>
          <el-timeline-item
              v-for="schedule in daySchedules"
              :key="schedule.id"
              :timestamp="schedule.time"
              :type="getTimelineType(schedule.status)"
          >
            <el-card>
              <div class="schedule-content">
                <div class="schedule-info">
                  <span class="patient-name">{{ schedule.patientName }}</span>
                  <el-tag :type="getStatusTagType(schedule.status)" size="small">
                    {{ getStatusText(schedule.status) }}
                  </el-tag>
                </div>
                <div class="schedule-type">{{ schedule.type }}</div>
                <div class="schedule-notes" v-if="schedule.notes">
                  {{ schedule.notes }}
                </div>
              </div>
              <div class="schedule-actions">
                <el-button type="primary" link @click="handleEditSchedule(schedule)">
                  编辑
                </el-button>
                <el-button type="danger" link @click="handleDeleteSchedule(schedule)">
                  删除
                </el-button>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>

    <!-- 添加/编辑排班对话框 -->
    <el-dialog
        v-model="scheduleDialogVisible"
        :title="isEditSchedule ? '编辑排班' : '添加排班'"
        width="500px"
    >
      <el-form
          ref="scheduleFormRef"
          :model="scheduleForm"
          :rules="scheduleRules"
          label-width="80px"
      >
        <el-form-item label="日期" prop="date">
          <el-date-picker
              v-model="scheduleForm.date"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="时间" prop="time">
          <el-time-select
              v-model="scheduleForm.time"
              start="08:00"
              step="00:30"
              end="18:00"
              placeholder="选择时间"
          />
        </el-form-item>
        <el-form-item label="患者" prop="patientId">
          <el-select v-model="scheduleForm.patientId" placeholder="选择患者">
            <el-option
                v-for="patient in patientOptions"
                :key="patient.id"
                :label="patient.name"
                :value="patient.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="scheduleForm.type" placeholder="选择预约类型">
            <el-option label="常规检查" value="常规检查" />
            <el-option label="复诊" value="复诊" />
            <el-option label="急诊" value="急诊" />
            <el-option label="咨询" value="咨询" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="notes">
          <el-input
              v-model="scheduleForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="scheduleDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitSchedule">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

// 响应式数据
const currentView = ref('week')
const currentDate = ref(new Date())
const scheduleDialogVisible = ref(false)
const isEditSchedule = ref(false)
const scheduleFormRef = ref()

// 表单数据
const scheduleForm = ref({
  id: '',
  date: '',
  time: '',
  patientId: '',
  type: '常规检查',
  notes: ''
})

// 验证规则
const scheduleRules = {
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  time: [{ required: true, message: '请选择时间', trigger: 'change' }],
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

// 模拟数据
const schedules = ref([])
const patientOptions = ref([])

// 计算属性
const currentDateRange = computed(() => {
  const start = new Date(currentDate.value)
  start.setDate(start.getDate() - start.getDay() + 1) // 周一开始
  const end = new Date(start)
  end.setDate(end.getDate() + 6) // 周日结束

  return `${formatDate(start)} - ${formatDate(end)}`
})

const weekDays = computed(() => {
  const start = new Date(currentDate.value)
  start.setDate(start.getDate() - start.getDay() + 1) // 周一开始

  const days = []
  for (let i = 0; i < 7; i++) {
    const date = new Date(start)
    date.setDate(date.getDate() + i)

    days.push({
      date: formatDate(date),
      weekday: getWeekday(date.getDay()),
      isToday: isToday(date)
    })
  }
  return days
})

const timeSlots = computed(() => {
  const slots = []
  for (let hour = 8; hour <= 17; hour++) {
    slots.push({
      time: `${hour.toString().padStart(2, '0')}:00`,
      label: `${hour}:00`
    })
  }
  return slots
})

const currentDay = computed(() => {
  return formatDate(currentDate.value)
})

const daySchedules = computed(() => {
  return schedules.value.filter(schedule =>
      schedule.date === currentDay.value
  ).sort((a, b) => a.time.localeCompare(b.time))
})

// 生命周期
onMounted(() => {
  loadSchedules()
  loadPatientOptions()
})

// 方法定义
/**
 * 加载排班数据
 */
const loadSchedules = () => {
  // 模拟数据
  schedules.value = [
    {
      id: 1,
      date: formatDate(new Date()),
      time: '09:00',
      patientName: '张大爷',
      type: '常规检查',
      status: 'CONFIRMED',
      notes: '血压复查'
    },
    {
      id: 2,
      date: formatDate(new Date()),
      time: '14:30',
      patientName: '李奶奶',
      type: '复诊',
      status: 'PENDING',
      notes: '血糖控制情况复查'
    }
  ]
}

/**
 * 加载患者选项
 */
const loadPatientOptions = () => {
  patientOptions.value = [
    { id: 1, name: '张大爷' },
    { id: 2, name: '李奶奶' }
  ]
}

/**
 * 格式化日期
 */
const formatDate = (date) => {
  return date.toISOString().split('T')[0]
}

/**
 * 获取星期几
 */
const getWeekday = (day) => {
  const weekdays = ['日', '一', '二', '三', '四', '五', '六']
  return `周${weekdays[day]}`
}

/**
 * 判断是否为今天
 */
const isToday = (date) => {
  const today = new Date()
  return date.toDateString() === today.toDateString()
}

/**
 * 获取指定时间段的排班
 */
const getSchedulesForSlot = (date, time) => {
  return schedules.value.filter(schedule =>
      schedule.date === date && schedule.time === time
  )
}

/**
 * 获取排班状态样式
 */
const getScheduleStatusClass = (status) => {
  const statusMap = {
    PENDING: 'pending',
    CONFIRMED: 'confirmed',
    COMPLETED: 'completed',
    CANCELLED: 'cancelled'
  }
  return statusMap[status] || 'pending'
}

/**
 * 获取时间线类型
 */
const getTimelineType = (status) => {
  const typeMap = {
    PENDING: 'primary',
    CONFIRMED: 'success',
    COMPLETED: 'info',
    CANCELLED: 'danger'
  }
  return typeMap[status] || 'primary'
}

/**
 * 获取状态标签类型
 */
const getStatusTagType = (status) => {
  const typeMap = {
    PENDING: 'warning',
    CONFIRMED: 'success',
    COMPLETED: 'info',
    CANCELLED: 'danger'
  }
  return typeMap[status] || 'primary'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return textMap[status] || '未知'
}

/**
 * 导航到上一周
 */
const prevWeek = () => {
  currentDate.value.setDate(currentDate.value.getDate() - 7)
  loadSchedules()
}

/**
 * 导航到下一周
 */
const nextWeek = () => {
  currentDate.value.setDate(currentDate.value.getDate() + 7)
  loadSchedules()
}

/**
 * 跳转到今天
 */
const goToToday = () => {
  currentDate.value = new Date()
  loadSchedules()
}

/**
 * 处理单元格点击
 */
const handleCellClick = (date, time) => {
  scheduleForm.value = {
    id: '',
    date,
    time,
    patientId: '',
    type: '常规检查',
    notes: ''
  }
  isEditSchedule.value = false
  scheduleDialogVisible.value = true
}

/**
 * 查看排班
 */
const handleViewSchedule = (schedule) => {
  ElMessage.info(`查看排班: ${schedule.patientName} - ${schedule.time}`)
}

/**
 * 添加排班
 */
const handleAddSchedule = () => {
  scheduleForm.value = {
    id: '',
    date: formatDate(new Date()),
    time: '09:00',
    patientId: '',
    type: '常规检查',
    notes: ''
  }
  isEditSchedule.value = false
  scheduleDialogVisible.value = true
}

/**
 * 编辑排班
 */
const handleEditSchedule = (schedule) => {
  scheduleForm.value = { ...schedule }
  isEditSchedule.value = true
  scheduleDialogVisible.value = true
}

/**
 * 删除排班
 */
const handleDeleteSchedule = async (schedule) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除"${schedule.patientName}"的排班吗？`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    ElMessage.success('删除成功')
    loadSchedules()
  } catch (error) {
    // 用户取消删除
  }
}

/**
 * 提交排班表单
 */
const handleSubmitSchedule = async () => {
  if (!scheduleFormRef.value) return

  try {
    await scheduleFormRef.value.validate()

    if (isEditSchedule.value) {
      // 更新排班
      ElMessage.success('更新成功')
    } else {
      // 添加排班
      ElMessage.success('添加成功')
    }

    scheduleDialogVisible.value = false
    loadSchedules()
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}
</script>

<style scoped>
.schedule-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.view-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.date-navigation {
  display: flex;
  align-items: center;
  gap: 10px;
}

.current-date-range {
  font-weight: bold;
  margin: 0 10px;
}

/* 周视图样式 */
.schedule-table {
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.time-header {
  display: flex;
  background-color: #f5f7fa;
  border-bottom: 1px solid #e0e0e0;
}

.time-label {
  width: 80px;
  padding: 10px;
  text-align: center;
  font-weight: bold;
  border-right: 1px solid #e0e0e0;
}

.day-header {
  flex: 1;
  padding: 10px;
  text-align: center;
  border-right: 1px solid #e0e0e0;
}

.day-header:last-child {
  border-right: none;
}

.day-header.today {
  background-color: #e6f7ff;
}

.weekday {
  font-weight: bold;
  margin-bottom: 5px;
}

.date {
  color: #666;
  font-size: 12px;
}

.time-slots {
  max-height: 600px;
  overflow-y: auto;
}

.time-row {
  display: flex;
  border-bottom: 1px solid #f0f0f0;
}

.time-row:last-child {
  border-bottom: none;
}

.time-cell {
  flex: 1;
  min-height: 80px;
  padding: 5px;
  border-right: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.time-cell:last-child {
  border-right: none;
}

.time-cell:hover {
  background-color: #f8f9fa;
}

.schedule-item {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  border-radius: 4px;
  padding: 5px;
  margin-bottom: 2px;
  font-size: 12px;
  cursor: pointer;
}

.schedule-item.pending {
  background-color: #fff7e6;
  border-color: #ffd591;
}

.schedule-item.confirmed {
  background-color: #f6ffed;
  border-color: #b7eb8f;
}

.schedule-item.completed {
  background-color: #f0f0f0;
  border-color: #d9d9d9;
}

.schedule-item.cancelled {
  background-color: #fff2f0;
  border-color: #ffccc7;
}

.schedule-time {
  font-weight: bold;
}

.schedule-patient {
  margin: 2px 0;
}

/* 日视图样式 */
.day-view {
  margin-top: 20px;
}

.schedule-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.schedule-info {
  flex: 1;
}

.patient-name {
  font-weight: bold;
  margin-right: 10px;
}

.schedule-actions {
  margin-top: 10px;
  text-align: right;
}
</style>