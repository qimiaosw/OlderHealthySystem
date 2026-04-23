<template>
  <div class="medication-reminder-container old-age-optimized">
    <!-- 页面头部 -->
    <el-page-header @back="goBack" title="返回" class="page-header">
      <template #content>
        <div class="header-content">
          <h1 class="title">用药提醒</h1>
          <div class="header-actions">
            <el-button type="primary" @click="showAddDialog = true" plain>
              <el-icon><Plus /></el-icon>
              添加提醒
            </el-button>
            <el-button @click="refreshReminders" :loading="isRefreshing">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>
    </el-page-header>

    <!-- 今日用药概览 -->
    <div class="today-overview">
      <el-row :gutter="20">
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover" class="overview-card pending">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ pendingCount }}</div>
                <div class="overview-label">待服用</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover" class="overview-card taken">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><Check /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ takenCount }}</div>
                <div class="overview-label">已服用</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :xs="24" :sm="8">
          <el-card shadow="hover" class="overview-card missed">
            <div class="overview-content">
              <div class="overview-icon">
                <el-icon><Close /></el-icon>
              </div>
              <div class="overview-info">
                <div class="overview-value">{{ missedCount }}</div>
                <div class="overview-label">已错过</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 今日提醒时间轴 -->
    <el-card shadow="never" class="timeline-card">
      <template #header>
        <div class="card-header">
          <span>今日用药提醒</span>
          <el-button type="primary" link @click="handleViewAll">
            查看全部
          </el-button>
        </div>
      </template>

      <el-timeline>
        <el-timeline-item
            v-for="reminder in todayReminders"
            :key="reminder.id"
            :timestamp="formatTime(reminder.nextReminderTime)"
            :type="getTimelineType(reminder.status)"
            :color="getTimelineColor(reminder.status)"
        >
          <el-card class="reminder-item" :class="reminder.status">
            <div class="reminder-content">
              <div class="medication-info">
                <div class="medicine-name">{{ reminder.medicineName }}</div>
                <div class="medicine-dosage">{{ reminder.dosage }}</div>
                <div class="medicine-frequency">
                  <el-tag :type="getFrequencyTag(reminder.frequency)" size="small">
                    {{ reminder.frequency }}
                  </el-tag>
                </div>
              </div>
              <div class="reminder-actions">
                <el-button
                    v-if="reminder.status === 'pending'"
                    type="success"
                    size="small"
                    @click="markAsTaken(reminder.id)"
                    :loading="reminder.loading"
                >
                  <el-icon><Check /></el-icon>
                  已服用
                </el-button>
                <el-button
                    v-if="reminder.status === 'pending'"
                    type="warning"
                    size="small"
                    @click="markAsSkipped(reminder.id)"
                >
                  <el-icon><Close /></el-icon>
                  跳过
                </el-button>
                <el-tag
                    v-if="reminder.status !== 'pending'"
                    :type="getStatusTag(reminder.status)"
                    size="large"
                >
                  {{ getStatusText(reminder.status) }}
                </el-tag>
              </div>
            </div>
          </el-card>
        </el-timeline-item>

        <el-empty
            v-if="todayReminders.length === 0"
            description="今日暂无用药提醒"
            :image-size="100"
        />
      </el-timeline>
    </el-card>

    <!-- 全部提醒列表 -->
    <el-card shadow="never" class="list-card">
      <template #header>
        <div class="list-header">
          <span>全部用药提醒</span>
          <div class="list-actions">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索药品名称"
                clearable
                style="width: 200px"
                @clear="handleSearchClear"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-select
                v-model="filterStatus"
                placeholder="全部状态"
                clearable
                style="width: 120px; margin-left: 10px"
            >
              <el-option label="待服用" value="pending" />
              <el-option label="已服用" value="taken" />
              <el-option label="已跳过" value="skipped" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table
          :data="filteredReminders"
          v-loading="isLoading"
          style="width: 100%"
          :default-sort="{ prop: 'nextReminderTime', order: 'ascending' }"
      >
        <el-table-column prop="medicineName" label="药品名称" width="180">
          <template #default="{ row }">
            <div class="medicine-info">
              <el-avatar :size="36" :src="row.medicineImage" class="medicine-avatar">
                {{ row.medicineName.charAt(0) }}
              </el-avatar>
              <span class="medicine-name">{{ row.medicineName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="dosage" label="用法用量" width="120" />

        <el-table-column prop="frequency" label="用药频率" width="120">
          <template #default="{ row }">
            <el-tag :type="getFrequencyTag(row.frequency)" size="small">
              {{ row.frequency }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="nextReminderTime" label="下次提醒时间" width="180" sortable>
          <template #default="{ row }">
            <div class="reminder-time">
              <el-icon><Clock /></el-icon>
              {{ formatDateTime(row.nextReminderTime) }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)" effect="light" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button-group>
              <el-button
                  v-if="row.status === 'pending'"
                  type="success"
                  size="small"
                  @click="markAsTaken(row.id)"
                  :loading="row.loading"
              >
                <el-icon><Check /></el-icon>
              </el-button>

              <el-button
                  v-if="row.status === 'pending'"
                  type="warning"
                  size="small"
                  @click="markAsSkipped(row.id)"
              >
                <el-icon><Close /></el-icon>
              </el-button>

              <el-button
                  type="danger"
                  size="small"
                  @click="deleteReminder(row.id)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="totalReminders"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加提醒对话框 -->
    <el-dialog
        v-model="showAddDialog"
        title="添加用药提醒"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-form
          ref="addFormRef"
          :model="newReminder"
          :rules="reminderRules"
          label-width="100px"
      >
        <el-form-item label="药品名称" prop="medicineName">
          <el-select
              v-model="newReminder.medicineId"
              placeholder="请选择药品"
              style="width: 100%"
              filterable
          >
            <el-option
                v-for="medicine in medicines"
                :key="medicine.id"
                :label="medicine.name"
                :value="medicine.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="用法用量" prop="dosage">
          <el-input
              v-model="newReminder.dosage"
              placeholder="例如：1片/次"
              clearable
          />
        </el-form-item>

        <el-form-item label="用药频率" prop="frequency">
          <el-select
              v-model="newReminder.frequency"
              placeholder="请选择用药频率"
              style="width: 100%"
          >
            <el-option label="每日一次" value="每日一次" />
            <el-option label="每日两次" value="每日两次" />
            <el-option label="每日三次" value="每日三次" />
            <el-option label="每周一次" value="每周一次" />
            <el-option label="按需服用" value="按需服用" />
          </el-select>
        </el-form-item>

        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
              v-model="newReminder.startTime"
              type="datetime"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束时间">
          <el-date-picker
              v-model="newReminder.endTime"
              type="datetime"
              placeholder="选择结束时间（可选）"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="提醒方式" prop="notificationTypes">
          <el-checkbox-group v-model="newReminder.notificationTypes">
            <el-checkbox label="sound">声音提醒</el-checkbox>
            <el-checkbox label="vibration">震动提醒</el-checkbox>
            <el-checkbox label="popup">弹窗提醒</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="提前提醒" prop="advanceMinutes">
          <el-input-number
              v-model="newReminder.advanceMinutes"
              :min="0"
              :max="60"
              controls-position="right"
          >
            <template #append>分钟</template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="备注信息">
          <el-input
              v-model="newReminder.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息（可选）"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addNewReminder" :loading="isAdding">
          确认添加
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Refresh,
  Search,
  Check,
  Close,
  Delete,
  Clock
} from '@element-plus/icons-vue'

const router = useRouter()

// 响应式数据
const isLoading = ref(false)
const isRefreshing = ref(false)
const isAdding = ref(false)
const showAddDialog = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const filterStatus = ref('')

// 药品数据
const medicines = ref([
  { id: 1, name: '降压药' },
  { id: 2, name: '降糖药' },
  { id: 3, name: '维生素C' },
  { id: 4, name: '钙片' },
  { id: 5, name: '鱼油' }
])

// 提醒数据
const reminders = ref([
  {
    id: 1,
    medicineId: 1,
    medicineName: '降压药',
    medicineImage: '',
    dosage: '一次1片',
    frequency: '每日三次',
    startTime: '2024-01-01 08:00:00',
    endTime: '',
    nextReminderTime: new Date().toISOString(),
    status: 'pending',
    notificationTypes: ['sound', 'popup'],
    advanceMinutes: 5,
    notes: '饭后服用',
    loading: false
  },
  {
    id: 2,
    medicineId: 2,
    medicineName: '降糖药',
    medicineImage: '',
    dosage: '一次半片',
    frequency: '每日两次',
    startTime: '2024-01-01 12:00:00',
    endTime: '',
    nextReminderTime: new Date(Date.now() + 3600000).toISOString(),
    status: 'pending',
    notificationTypes: ['sound'],
    advanceMinutes: 10,
    notes: '餐前服用',
    loading: false
  },
  {
    id: 3,
    medicineId: 3,
    medicineName: '维生素C',
    medicineImage: '',
    dosage: '1粒',
    frequency: '每日一次',
    startTime: '2024-01-01 09:00:00',
    endTime: '',
    nextReminderTime: new Date(Date.now() + 86400000).toISOString(),
    status: 'taken',
    notificationTypes: ['popup'],
    advanceMinutes: 0,
    notes: '',
    loading: false
  }
])

// 新提醒表单
const newReminder = reactive({
  medicineId: '',
  dosage: '',
  frequency: '',
  startTime: '',
  endTime: '',
  notificationTypes: ['sound'],
  advanceMinutes: 5,
  notes: ''
})

// 表单验证规则
const reminderRules = reactive({
  medicineId: [
    { required: true, message: '请选择药品', trigger: 'change' }
  ],
  dosage: [
    { required: true, message: '请输入用法用量', trigger: 'blur' }
  ],
  frequency: [
    { required: true, message: '请选择用药频率', trigger: 'change' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  notificationTypes: [
    { required: true, message: '请至少选择一种提醒方式', trigger: 'change' }
  ]
})

// 计算属性
const pendingCount = computed(() => {
  return todayReminders.value.filter(r => r.status === 'pending').length
})

const takenCount = computed(() => {
  return todayReminders.value.filter(r => r.status === 'taken').length
})

const missedCount = computed(() => {
  return todayReminders.value.filter(r => r.status === 'skipped').length
})

const todayReminders = computed(() => {
  const today = new Date().toISOString().split('T')[0]
  return reminders.value
      .filter(r => r.nextReminderTime.includes(today))
      .sort((a, b) => new Date(a.nextReminderTime) - new Date(b.nextReminderTime))
})

const filteredReminders = computed(() => {
  let filtered = reminders.value

  if (searchKeyword.value) {
    filtered = filtered.filter(r =>
        r.medicineName.includes(searchKeyword.value)
    )
  }

  if (filterStatus.value) {
    filtered = filtered.filter(r => r.status === filterStatus.value)
  }

  return filtered
})

const totalReminders = computed(() => {
  return filteredReminders.value.length
})

// 方法
const goBack = () => {
  router.go(-1)
}

const refreshReminders = async () => {
  isRefreshing.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))
    ElMessage.success('刷新成功')
  } catch (error) {
    ElMessage.error('刷新失败')
  } finally {
    isRefreshing.value = false
  }
}

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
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

const getTimelineType = (status) => {
  const typeMap = {
    pending: 'primary',
    taken: 'success',
    skipped: 'info'
  }
  return typeMap[status] || 'primary'
}

const getTimelineColor = (status) => {
  const colorMap = {
    pending: '#409EFF',
    taken: '#67C23A',
    skipped: '#909399'
  }
  return colorMap[status] || '#409EFF'
}

const getStatusTag = (status) => {
  const tagMap = {
    pending: 'warning',
    taken: 'success',
    skipped: 'info'
  }
  return tagMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    pending: '待服用',
    taken: '已服用',
    skipped: '已跳过'
  }
  return textMap[status] || '未知'
}

const getFrequencyTag = (frequency) => {
  const tagMap = {
    '每日一次': '',
    '每日两次': 'info',
    '每日三次': 'warning',
    '每周一次': 'success'
  }
  return tagMap[frequency] || ''
}

const markAsTaken = async (id) => {
  const reminder = reminders.value.find(r => r.id === id)
  if (reminder) {
    reminder.loading = true
    try {
      // 模拟API调用
      await new Promise(resolve => setTimeout(resolve, 500))
      reminder.status = 'taken'
      ElMessage.success('已记录服用')
    } catch (error) {
      ElMessage.error('操作失败')
    } finally {
      reminder.loading = false
    }
  }
}

const markAsSkipped = async (id) => {
  try {
    await ElMessageBox.confirm('确定要跳过这次用药吗？', '跳过确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const reminder = reminders.value.find(r => r.id === id)
    if (reminder) {
      reminder.status = 'skipped'
      ElMessage.warning('已跳过本次用药')
    }
  } catch {
    // 用户取消
  }
}

const deleteReminder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个用药提醒吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    reminders.value = reminders.value.filter(r => r.id !== id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const addNewReminder = async () => {
  try {
    // 验证表单
    // ...

    isAdding.value = true
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 800))

    const newId = Math.max(...reminders.value.map(r => r.id)) + 1
    const medicine = medicines.value.find(m => m.id === newReminder.medicineId)

    reminders.value.push({
      id: newId,
      medicineId: newReminder.medicineId,
      medicineName: medicine?.name || '未知药品',
      medicineImage: '',
      dosage: newReminder.dosage,
      frequency: newReminder.frequency,
      startTime: newReminder.startTime,
      endTime: newReminder.endTime,
      nextReminderTime: newReminder.startTime,
      status: 'pending',
      notificationTypes: newReminder.notificationTypes,
      advanceMinutes: newReminder.advanceMinutes,
      notes: newReminder.notes,
      loading: false
    })

    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetNewReminderForm()
  } catch (error) {
    ElMessage.error('添加失败')
  } finally {
    isAdding.value = false
  }
}

const resetNewReminderForm = () => {
  Object.assign(newReminder, {
    medicineId: '',
    dosage: '',
    frequency: '',
    startTime: '',
    endTime: '',
    notificationTypes: ['sound'],
    advanceMinutes: 5,
    notes: ''
  })
}

const handleViewAll = () => {
  currentPage.value = 1
  searchKeyword.value = ''
  filterStatus.value = ''
}

const handleSearchClear = () => {
  searchKeyword.value = ''
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
}

const handleCurrentChange = (page) => {
  currentPage.value = page
}

// 初始化加载
onMounted(() => {
  // 可以在这里添加初始化数据加载逻辑
})
</script>

<style scoped>
.medication-reminder-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.title {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.today-overview {
  margin-bottom: 20px;
}

.overview-card {
  border: none;
  transition: all 0.3s ease;
}

.overview-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.overview-content {
  display: flex;
  align-items: center;
  padding: 15px;
}

.overview-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 20px;
  color: white;
}

.overview-card.pending .overview-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.overview-card.taken .overview-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.overview-card.missed .overview-icon {
  background: linear-gradient(135deg, #F56C6C, #E65C5C);
}

.overview-info {
  flex: 1;
}

.overview-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-card.pending .overview-value {
  color: #E6A23C;
}

.overview-card.taken .overview-value {
  color: #67C23A;
}

.overview-card.missed .overview-value {
  color: #F56C6C;
}

.overview-label {
  font-size: 14px;
  color: #606266;
}

.timeline-card,
.list-card {
  margin-bottom: 20px;
  border: none;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header,
.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #e6e6e6;
}

.list-actions {
  display: flex;
  gap: 10px;
}

.reminder-item {
  margin: 10px 0;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.reminder-item.pending {
  border-left: 4px solid #E6A23C;
}

.reminder-item.taken {
  border-left: 4px solid #67C23A;
}

.reminder-item.skipped {
  border-left: 4px solid #909399;
}

.reminder-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
}

.medication-info {
  flex: 1;
}

.medicine-name {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.medicine-dosage {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px 0;
}

.medicine-frequency {
  margin-top: 5px;
}

.reminder-actions {
  display: flex;
  gap: 10px;
}

.medicine-info-table {
  display: flex;
  align-items: center;
  gap: 10px;
}

.medicine-avatar {
  background: #409EFF;
  color: white;
  font-weight: bold;
}

.medicine-name-table {
  font-weight: 500;
}

.reminder-time {
  display: flex;
  align-items: center;
  gap: 5px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .title {
    font-size: 20px;
  }

  .list-actions {
    flex-direction: column;
    width: 100%;
    gap: 10px;
  }

  .list-actions .el-input,
  .list-actions .el-select {
    width: 100%;
    margin-left: 0 !important;
  }
}

@media (max-width: 480px) {
  .medication-reminder-container.old-age-optimized {
    padding: 15px;
  }

  .title {
    font-size: 18px;
  }

  .overview-value {
    font-size: 24px;
  }

  .overview-icon {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }

  :deep(.el-table td) {
    padding: 8px 0;
  }

  :deep(.el-button-group .el-button) {
    padding: 5px 8px;
  }
}
</style>