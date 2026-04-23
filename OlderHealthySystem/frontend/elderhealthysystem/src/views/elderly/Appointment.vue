<template>
  <div class="appointment-container">
    <!-- 页面标题 -->
    <div class="header">
      <h1>预约管理</h1>
      <el-button type="primary" @click="handleCreateAppointment">
        <el-icon><Plus /></el-icon>
        新建预约
      </el-button>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-section">
      <el-card shadow="never">
        <el-form :model="filterForm" label-width="80px">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="6">
              <el-form-item label="预约状态">
                <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
                  <el-option label="待确认" value="pending" />
                  <el-option label="已确认" value="confirmed" />
                  <el-option label="已完成" value="completed" />
                  <el-option label="已取消" value="cancelled" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="6">
              <el-form-item label="预约类型">
                <el-select v-model="filterForm.type" placeholder="全部类型" clearable>
                  <el-option label="常规检查" value="checkup" />
                  <el-option label="复诊" value="followup" />
                  <el-option label="急诊" value="emergency" />
                  <el-option label="咨询" value="consultation" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8">
              <el-form-item label="预约时间">
                <el-date-picker
                    v-model="filterForm.dateRange"
                    type="daterange"
                    range-separator="至"
                    start-placeholder="开始日期"
                    end-placeholder="结束日期"
                    value-format="YYYY-MM-DD"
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

    <!-- 统计卡片 -->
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
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 预约列表 -->
    <div class="appointment-list">
      <el-card shadow="never">
        <template #header>
          <div class="list-header">
            <span>预约列表</span>
            <div class="header-actions">
              <el-button :type="viewMode === 'list' ? 'primary' : ''" @click="viewMode = 'list'">
                <el-icon><List /></el-icon>
                列表视图
              </el-button>
              <el-button :type="viewMode === 'calendar' ? 'primary' : ''" @click="viewMode = 'calendar'">
                <el-icon><Calendar /></el-icon>
                日历视图
              </el-button>
            </div>
          </div>
        </template>

        <!-- 列表视图 -->
        <div v-if="viewMode === 'list'">
          <el-table
              :data="pagedAppointments"
              v-loading="loading"
              style="width: 100%"
              :default-sort="{ prop: 'appointmentTime', order: 'descending' }"
          >
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="doctorName" label="医生" width="120" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTag(row.type)" size="small">
                  {{ getTypeText(row.type) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="appointmentTime" label="预约时间" width="180" sortable />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="symptoms" label="症状描述" min-width="200" show-overflow-tooltip />
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleViewDetail(row)">
                  详情
                </el-button>
                <el-button
                    v-if="row.status === 'pending'"
                    type="warning"
                    link
                    @click="handleCancelAppointment(row)"
                >
                  取消
                </el-button>
                <el-button
                    v-if="row.status === 'confirmed'"
                    type="success"
                    link
                    @click="handleCompleteAppointment(row)"
                >
                  完成
                </el-button>
                <el-button type="danger" link @click="handleDeleteAppointment(row)">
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
        </div>

        <!-- 日历视图 -->
        <div v-else class="calendar-view">
          <div class="calendar-header">
            <el-button @click="prevMonth">
              <el-icon><ArrowLeft /></el-icon>
            </el-button>
            <span class="current-month">{{ currentMonth }}</span>
            <el-button @click="nextMonth">
              <el-icon><ArrowRight /></el-icon>
            </el-button>
            <el-button @click="goToToday">今天</el-button>
          </div>

          <div class="calendar-grid">
            <div class="calendar-weekdays">
              <div v-for="day in ['日', '一', '二', '三', '四', '五', '六']" :key="day" class="weekday">
                {{ day }}
              </div>
            </div>
            <div class="calendar-days">
              <div
                  v-for="day in calendarDays"
                  :key="day.date"
                  :class="['calendar-day', {
                  'today': day.isToday,
                  'other-month': !day.isCurrentMonth
                }]"
              >
                <div class="day-header">
                  <span class="day-number">{{ day.day }}</span>
                </div>
                <div class="day-appointments">
                  <div
                      v-for="appointment in day.appointments"
                      :key="appointment.id"
                      :class="['appointment-item', appointment.status]"
                      @click="handleViewDetail(appointment)"
                  >
                    <div class="appointment-time">{{ formatTime(appointment.appointmentTime) }}</div>
                    <div class="appointment-doctor">{{ appointment.doctorName }}</div>
                    <div class="appointment-type">{{ getTypeText(appointment.type) }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 预约详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="`预约详情 - ${currentAppointment?.typeText}`"
        width="600px"
    >
      <div v-if="currentAppointment" class="appointment-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约医生">{{ currentAppointment.doctorName }}</el-descriptions-item>
          <el-descriptions-item label="预约类型">{{ currentAppointment.typeText }}</el-descriptions-item>
          <el-descriptions-item label="预约时间">{{ currentAppointment.appointmentTime }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusTag(currentAppointment.status)">
              {{ currentAppointment.statusText }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="症状描述" :span="2">
            {{ currentAppointment.symptoms }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentAppointment.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ currentAppointment.updateTime }}</el-descriptions-item>
          <el-descriptions-item label="医生备注" :span="2" v-if="currentAppointment.doctorNotes">
            {{ currentAppointment.doctorNotes }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-actions" v-if="currentAppointment.status === 'pending'">
          <el-button type="primary" @click="handleEditAppointment(currentAppointment)">
            编辑预约
          </el-button>
          <el-button type="warning" @click="handleCancelAppointment(currentAppointment)">
            取消预约
          </el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 创建/编辑预约对话框 -->
    <el-dialog
        v-model="showFormDialog"
        :title="isEditing ? '编辑预约' : '新建预约'"
        width="500px"
    >
      <el-form
          ref="appointmentFormRef"
          :model="appointmentForm"
          :rules="appointmentRules"
          label-width="100px"
      >
        <el-form-item label="选择医生" prop="doctorId">
          <el-select v-model="appointmentForm.doctorId" placeholder="请选择医生" style="width: 100%">
            <el-option
                v-for="doctor in doctors"
                :key="doctor.id"
                :label="doctor.name"
                :value="doctor.id"
                :disabled="!doctor.available"
            >
              <span style="float: left">{{ doctor.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px">
                {{ doctor.department }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="预约类型" prop="type">
          <el-select v-model="appointmentForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="常规检查" value="checkup" />
            <el-option label="复诊" value="followup" />
            <el-option label="急诊" value="emergency" />
            <el-option label="咨询" value="consultation" />
          </el-select>
        </el-form-item>

        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker
              v-model="appointmentForm.appointmentTime"
              type="datetime"
              placeholder="选择预约时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
              :disabled-date="disabledDate"
              :shortcuts="timeShortcuts"
          />
        </el-form-item>

        <el-form-item label="症状描述" prop="symptoms">
          <el-input
              v-model="appointmentForm.symptoms"
              type="textarea"
              :rows="4"
              placeholder="请详细描述您的症状或需求"
              maxlength="500"
              show-word-limit
          />
        </el-form-item>

        <el-form-item label="紧急程度" prop="urgency">
          <el-radio-group v-model="appointmentForm.urgency">
            <el-radio label="low">普通</el-radio>
            <el-radio label="medium">重要</el-radio>
            <el-radio label="high">紧急</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showFormDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAppointment">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, List, Calendar, ArrowLeft, ArrowRight, Clock, Check } from '@element-plus/icons-vue'

// 响应式数据
const viewMode = ref('list')
const loading = ref(false)
const showDetailDialog = ref(false)
const showFormDialog = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentDate = ref(new Date())

// 表单引用
const appointmentFormRef = ref()

// 数据
const appointments = ref([])
const currentAppointment = ref(null)
const doctors = ref([])
const filterForm = ref({
  status: '',
  type: '',
  dateRange: []
})

const appointmentForm = ref({
  id: '',
  doctorId: '',
  type: 'checkup',
  appointmentTime: '',
  symptoms: '',
  urgency: 'medium'
})

// 验证规则
const appointmentRules = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  type: [{ required: true, message: '请选择预约类型', trigger: 'change' }],
  appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
  symptoms: [{ required: true, message: '请输入症状描述', trigger: 'blur' }]
}

// 时间快捷选项
const timeShortcuts = [
  {
    text: '今天',
    value: new Date()
  },
  {
    text: '明天',
    value: (() => {
      const date = new Date()
      date.setTime(date.getTime() + 3600 * 1000 * 24)
      return date
    })()
  },
  {
    text: '一周后',
    value: (() => {
      const date = new Date()
      date.setTime(date.getTime() + 3600 * 1000 * 24 * 7)
      return date
    })()
  }
]

// 计算属性
const stats = computed(() => [
  {
    type: 'total',
    label: '总预约数',
    value: appointments.value.length,
    icon: List
  },
  {
    type: 'pending',
    label: '待确认',
    value: appointments.value.filter(a => a.status === 'pending').length,
    icon: Clock
  },
  {
    type: 'confirmed',
    label: '已确认',
    value: appointments.value.filter(a => a.status === 'confirmed').length,
    icon: Check
  },
  {
    type: 'completed',
    label: '已完成',
    value: appointments.value.filter(a => a.status === 'completed').length,
    icon: Check
  }
])

const filteredAppointments = computed(() => {
  let filtered = appointments.value

  if (filterForm.value.status) {
    filtered = filtered.filter(a => a.status === filterForm.value.status)
  }

  if (filterForm.value.type) {
    filtered = filtered.filter(a => a.type === filterForm.value.type)
  }

  if (filterForm.value.dateRange && filterForm.value.dateRange.length === 2) {
    const [start, end] = filterForm.value.dateRange
    filtered = filtered.filter(a => {
      const appointmentDate = a.appointmentTime.split(' ')[0]
      return appointmentDate >= start && appointmentDate <= end
    })
  }

  return filtered
})

const pagedAppointments = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredAppointments.value.slice(start, end)
})

const currentMonth = computed(() => {
  return currentDate.value.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long'
  })
})

const calendarDays = computed(() => {
  const year = currentDate.value.getFullYear()
  const month = currentDate.value.getMonth()
  const today = new Date()

  // 获取当月第一天和最后一天
  const firstDay = new Date(year, month, 1)
  const lastDay = new Date(year, month + 1, 0)

  // 获取日历开始日期（上个月的最后几天）
  const startDay = new Date(firstDay)
  startDay.setDate(startDay.getDate() - firstDay.getDay())

  const days = []
  const currentDateObj = new Date(startDay)

  // 生成42天的日历（6周）
  for (let i = 0; i < 42; i++) {
    const date = new Date(currentDateObj)
    const dateStr = date.toISOString().split('T')[0]
    const isToday = date.toDateString() === today.toDateString()
    const isCurrentMonth = date.getMonth() === month

    days.push({
      date: dateStr,
      day: date.getDate(),
      isToday,
      isCurrentMonth,
      appointments: appointments.value.filter(a =>
          a.appointmentTime.startsWith(dateStr)
      )
    })

    currentDateObj.setDate(currentDateObj.getDate() + 1)
  }

  return days
})

// 生命周期
onMounted(() => {
  loadAppointments()
  loadDoctors()
})

// 方法定义
/**
 * 加载预约数据
 */
const loadAppointments = () => {
  // 模拟数据
  appointments.value = [
    {
      id: 1,
      doctorId: 1,
      doctorName: '王医生',
      type: 'checkup',
      typeText: '常规检查',
      appointmentTime: '2024-01-20 09:00:00',
      status: 'confirmed',
      statusText: '已确认',
      symptoms: '血压偏高，需要复查',
      urgency: 'medium',
      createTime: '2024-01-15 10:30:00',
      updateTime: '2024-01-16 14:20:00',
      doctorNotes: '请按时前来就诊'
    },
    {
      id: 2,
      doctorId: 2,
      doctorName: '李医生',
      type: 'followup',
      typeText: '复诊',
      appointmentTime: '2024-01-18 14:30:00',
      status: 'pending',
      statusText: '待确认',
      symptoms: '血糖控制情况复查',
      urgency: 'low',
      createTime: '2024-01-15 11:20:00',
      updateTime: '2024-01-15 11:20:00'
    }
  ]
  total.value = appointments.value.length
}

/**
 * 加载医生列表
 */
const loadDoctors = () => {
  doctors.value = [
    { id: 1, name: '王医生', department: '内科', available: true },
    { id: 2, name: '李医生', department: '内分泌科', available: true },
    { id: 3, name: '张医生', department: '心血管科', available: false }
  ]
}

/**
 * 获取类型标签
 */
const getTypeTag = (type) => {
  const tagMap = {
    checkup: 'primary',
    followup: 'success',
    emergency: 'danger',
    consultation: 'warning'
  }
  return tagMap[type] || 'info'
}

/**
 * 获取类型文本
 */
const getTypeText = (type) => {
  const textMap = {
    checkup: '常规检查',
    followup: '复诊',
    emergency: '急诊',
    consultation: '咨询'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态标签
 */
const getStatusTag = (status) => {
  const tagMap = {
    pending: 'warning',
    confirmed: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return tagMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    pending: '待确认',
    confirmed: '已确认',
    completed: '已完成',
    cancelled: '已取消'
  }
  return textMap[status] || '未知'
}

/**
 * 格式化时间
 */
const formatTime = (datetime) => {
  return datetime.split(' ')[1].substring(0, 5)
}

/**
 * 禁用过去的日期
 */
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 24 * 60 * 60 * 1000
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
    status: '',
    type: '',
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
 * 创建预约
 */
const handleCreateAppointment = () => {
  isEditing.value = false
  appointmentForm.value = {
    id: '',
    doctorId: '',
    type: 'checkup',
    appointmentTime: '',
    symptoms: '',
    urgency: 'medium'
  }
  showFormDialog.value = true
}

/**
 * 查看详情
 */
const handleViewDetail = (appointment) => {
  currentAppointment.value = appointment
  showDetailDialog.value = true
}

/**
 * 编辑预约
 */
const handleEditAppointment = (appointment) => {
  isEditing.value = true
  currentAppointment.value = appointment
  appointmentForm.value = { ...appointment }
  showFormDialog.value = true
  showDetailDialog.value = false
}

/**
 * 取消预约
 */
const handleCancelAppointment = async (appointment) => {
  try {
    await ElMessageBox.confirm(
        '确定要取消这个预约吗？',
        '确认取消',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 更新状态
    const index = appointments.value.findIndex(a => a.id === appointment.id)
    if (index !== -1) {
      appointments.value[index].status = 'cancelled'
      appointments.value[index].statusText = '已取消'
      appointments.value[index].updateTime = new Date().toISOString().replace('T', ' ').substring(0, 19)
    }

    ElMessage.success('预约已取消')
    showDetailDialog.value = false
  } catch (error) {
    // 用户取消
  }
}

/**
 * 完成预约
 */
const handleCompleteAppointment = async (appointment) => {
  try {
    await ElMessageBox.confirm(
        '确认已完成这个预约吗？',
        '确认完成',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 更新状态
    const index = appointments.value.findIndex(a => a.id === appointment.id)
    if (index !== -1) {
      appointments.value[index].status = 'completed'
      appointments.value[index].statusText = '已完成'
      appointments.value[index].updateTime = new Date().toISOString().replace('T', ' ').substring(0, 19)
    }

    ElMessage.success('预约已完成')
    showDetailDialog.value = false
  } catch (error) {
    // 用户取消
  }
}

/**
 * 删除预约
 */
const handleDeleteAppointment = async (appointment) => {
  try {
    await ElMessageBox.confirm(
        '确定要删除这个预约吗？此操作不可恢复。',
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    appointments.value = appointments.value.filter(a => a.id !== appointment.id)
    total.value = appointments.value.length
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 提交预约表单
 */
const handleSubmitAppointment = async () => {
  if (!appointmentFormRef.value) return

  try {
    await appointmentFormRef.value.validate()

    if (isEditing.value) {
      // 更新预约
      const index = appointments.value.findIndex(a => a.id === appointmentForm.value.id)
      if (index !== -1) {
        appointments.value[index] = {
          ...appointments.value[index],
          ...appointmentForm.value,
          updateTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
        }
      }
      ElMessage.success('更新成功')
    } else {
      // 新增预约
      const newAppointment = {
        ...appointmentForm.value,
        id: Date.now(),
        doctorName: doctors.value.find(d => d.id === appointmentForm.value.doctorId)?.name || '未知医生',
        typeText: getTypeText(appointmentForm.value.type),
        status: 'pending',
        statusText: '待确认',
        createTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
        updateTime: new Date().toISOString().replace('T', ' ').substring(0, 19)
      }
      appointments.value.unshift(newAppointment)
      total.value = appointments.value.length
      ElMessage.success('创建成功')
    }

    showFormDialog.value = false
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 上个月
 */
const prevMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() - 1, 1)
}

/**
 * 下个月
 */
const nextMonth = () => {
  currentDate.value = new Date(currentDate.value.getFullYear(), currentDate.value.getMonth() + 1, 1)
}

/**
 * 回到今天
 */
const goToToday = () => {
  currentDate.value = new Date()
}
</script>

<style scoped>
.appointment-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h1 {
  margin: 0;
  color: #303133;
  font-size: 24px;
  font-weight: 600;
}

.filter-section {
  margin-bottom: 20px;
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
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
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

.stat-card.pending .stat-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-card.confirmed .stat-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-card.completed .stat-icon {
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
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 日历视图 */
.calendar-view {
  margin-top: 20px;
}

.calendar-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 20px;
  margin-bottom: 20px;
}

.current-month {
  font-size: 18px;
  font-weight: 600;
  min-width: 200px;
  text-align: center;
}

.calendar-grid {
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  background: #f5f7fa;
}

.weekday {
  padding: 10px;
  text-align: center;
  font-weight: 600;
  color: #606266;
  border-right: 1px solid #e0e0e0;
}

.weekday:last-child {
  border-right: none;
}

.calendar-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
}

.calendar-day {
  min-height: 120px;
  border-right: 1px solid #e0e0e0;
  border-bottom: 1px solid #e0e0e0;
  padding: 5px;
}

.calendar-day:nth-child(7n) {
  border-right: none;
}

.calendar-day.other-month {
  background-color: #fafafa;
  color: #c0c4cc;
}

.calendar-day.today {
  background-color: #f0f9ff;
}

.calendar-day.today .day-number {
  background: #409EFF;
  color: white;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.day-header {
  margin-bottom: 5px;
}

.day-number {
  font-size: 14px;
  font-weight: 500;
}

.day-appointments {
  max-height: 90px;
  overflow-y: auto;
}

.appointment-item {
  font-size: 12px;
  padding: 2px 4px;
  margin-bottom: 2px;
  border-radius: 2px;
  cursor: pointer;
  transition: all 0.2s;
}

.appointment-item:hover {
  opacity: 0.8;
  transform: scale(1.02);
}

.appointment-item.pending {
  background: #fdf6ec;
  color: #E6A23C;
  border-left: 2px solid #E6A23C;
}

.appointment-item.confirmed {
  background: #f0f9ff;
  color: #409EFF;
  border-left: 2px solid #409EFF;
}

.appointment-item.completed {
  background: #f0f9f0;
  color: #67C23A;
  border-left: 2px solid #67C23A;
}

.appointment-item.cancelled {
  background: #fef0f0;
  color: #F56C6C;
  border-left: 2px solid #F56C6C;
}

.appointment-time {
  font-weight: 600;
}

.appointment-doctor {
  font-size: 11px;
  opacity: 0.8;
}

.appointment-type {
  font-size: 11px;
  opacity: 0.6;
}

/* 详情对话框 */
.appointment-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-actions {
  margin-top: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .appointment-container {
    padding: 15px;
  }

  .header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .list-header {
    flex-direction: column;
    gap: 15px;
    align-items: flex-start;
  }

  .calendar-day {
    min-height: 80px;
  }

  .appointment-item {
    font-size: 10px;
    padding: 1px 2px;
  }
}
</style>