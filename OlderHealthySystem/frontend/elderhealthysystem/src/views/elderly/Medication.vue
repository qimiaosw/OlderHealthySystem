<template>
  <div class="medication-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="header">
      <h1>用药管理</h1>
      <el-button type="primary" size="large" @click="showAddDialog = true">
        <el-icon><Plus /></el-icon>
        添加药品
      </el-button>
    </div>

    <!-- 今日用药提醒 -->
    <div class="today-reminders" v-if="todayMedications.length > 0">
      <h2>今日用药提醒</h2>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="8" v-for="med in todayMedications" :key="med.id">
          <el-card class="medication-card" :class="getCardStatus(med)">
            <div class="card-content">
              <div class="med-info">
                <h3 class="med-name">{{ med.name }}</h3>
                <p class="med-dosage">{{ med.dosage }}</p>
                <p class="med-time">
                  <el-icon><Clock /></el-icon>
                  {{ med.time }}
                </p>
                <p class="med-status" :class="`status-${med.status}`">
                  {{ getStatusText(med.status) }}
                </p>
              </div>
              <div class="med-actions">
                <el-button
                    type="success"
                    size="large"
                    @click="handleTakeMedication(med)"
                    :disabled="med.status === 'taken'"
                >
                  <el-icon><Check /></el-icon>
                  已服用
                </el-button>
                <el-button
                    type="warning"
                    size="large"
                    @click="handleSkipMedication(med)"
                    :disabled="med.status !== 'pending'"
                >
                  <el-icon><Close /></el-icon>
                  跳过
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 用药统计 -->
    <div class="medication-stats">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6" v-for="stat in stats" :key="stat.type">
          <div class="stat-card">
            <div class="stat-icon" :class="stat.type">
              <el-icon><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ stat.label }}</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 药品列表 -->
    <div class="medication-list">
      <el-card header="我的药品" class="list-card">
        <div class="list-actions">
          <el-input
              v-model="searchKeyword"
              placeholder="搜索药品名称"
              clearable
              size="large"
              style="width: 300px;"
              @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="filterStatus" placeholder="状态筛选" clearable size="large" @change="handleFilter">
            <el-option label="使用中" value="active" />
            <el-option label="已停用" value="inactive" />
            <el-option label="即将用完" value="low" />
          </el-select>
        </div>

        <el-table
            :data="filteredMedications"
            v-loading="loading"
            style="width: 100%"
            size="large"
        >
          <el-table-column type="index" label="序号" width="80" />
          <el-table-column prop="name" label="药品名称" min-width="150" />
          <el-table-column prop="dosage" label="用法用量" width="120" />
          <el-table-column prop="frequency" label="用药频率" width="120" />
          <el-table-column prop="stock" label="库存" width="100">
            <template #default="{ row }">
              <span :class="getStockClass(row.stock)">{{ row.stock }}天</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)" size="large">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="nextTime" label="下次用药" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleEdit(row)" size="large">
                编辑
              </el-button>
              <el-button type="warning" link @click="handleToggleStatus(row)" size="large">
                {{ row.status === 'active' ? '停用' : '启用' }}
              </el-button>
              <el-button type="danger" link @click="handleDelete(row)" size="large">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <!-- 添加/编辑药品对话框 -->
    <el-dialog
        v-model="showAddDialog"
        :title="isEditing ? '编辑药品' : '添加药品'"
        width="600px"
        class="medication-dialog"
    >
      <el-form
          ref="medFormRef"
          :model="medForm"
          :rules="medRules"
          label-width="100px"
          size="large"
      >
        <el-form-item label="药品名称" prop="name">
          <el-input v-model="medForm.name" placeholder="请输入药品名称" />
        </el-form-item>

        <el-form-item label="用法用量" prop="dosage">
          <el-input v-model="medForm.dosage" placeholder="如：一次1片，一日3次" />
        </el-form-item>

        <el-form-item label="用药时间" prop="times">
          <el-checkbox-group v-model="medForm.times">
            <el-checkbox label="morning">早晨</el-checkbox>
            <el-checkbox label="noon">中午</el-checkbox>
            <el-checkbox label="evening">晚上</el-checkbox>
            <el-checkbox label="bedtime">睡前</el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker
              v-model="medForm.startDate"
              type="date"
              placeholder="选择开始日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="库存数量" prop="stock">
          <el-input-number
              v-model="medForm.stock"
              :min="1"
              :max="365"
              controls-position="right"
          >
            <template #append>天</template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="备注" prop="notes">
          <el-input
              v-model="medForm.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入备注信息（可选）"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddDialog = false" size="large">取消</el-button>
          <el-button type="primary" @click="handleSubmit" size="large">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Check, Close, Clock, Calendar, Warning, Bell } from '@element-plus/icons-vue'

// 响应式数据
const showAddDialog = ref(false)
const isEditing = ref(false)
const searchKeyword = ref('')
const filterStatus = ref('')
const loading = ref(false)

// 表单引用
const medFormRef = ref()

// 数据
const medications = ref([])
const medForm = ref({
  id: '',
  name: '',
  dosage: '',
  times: [],
  startDate: '',
  stock: 30,
  notes: ''
})

// 验证规则
const medRules = {
  name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  dosage: [{ required: true, message: '请输入用法用量', trigger: 'blur' }],
  times: [{ required: true, message: '请选择用药时间', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

// 计算属性
const todayMedications = computed(() => {
  return medications.value.filter(med =>
      med.status === 'active' &&
      med.todayReminders &&
      med.todayReminders.length > 0
  ).flatMap(med =>
      med.todayReminders.map(reminder => ({
        ...med,
        ...reminder
      }))
  )
})

const filteredMedications = computed(() => {
  let filtered = medications.value

  if (searchKeyword.value) {
    filtered = filtered.filter(med =>
        med.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
    )
  }

  if (filterStatus.value) {
    filtered = filtered.filter(med => {
      if (filterStatus.value === 'low') {
        return med.stock < 7
      }
      return med.status === filterStatus.value
    })
  }

  return filtered
})

const stats = computed(() => [
  {
    type: 'total',
    label: '总药品数',
    value: medications.value.length,
    icon: Calendar
  },
  {
    type: 'active',
    label: '使用中',
    value: medications.value.filter(m => m.status === 'active').length,
    icon: Bell
  },
  {
    type: 'today',
    label: '今日用药',
    value: todayMedications.value.length,
    icon: Clock
  },
  {
    type: 'low',
    label: '库存不足',
    value: medications.value.filter(m => m.stock < 7).length,
    icon: Warning
  }
])

// 生命周期
onMounted(() => {
  loadMedications()
})

// 方法定义
/**
 * 加载药品数据
 */
const loadMedications = () => {
  // 模拟数据
  medications.value = [
    {
      id: 1,
      name: '降压药',
      dosage: '一次1片，一日1次',
      frequency: '每日早晨',
      stock: 15,
      status: 'active',
      nextTime: '2024-01-16 08:00',
      todayReminders: [
        { time: '08:00', status: 'pending' }
      ]
    },
    {
      id: 2,
      name: '降糖药',
      dosage: '一次半片，一日3次',
      frequency: '每日三次',
      stock: 5,
      status: 'active',
      nextTime: '2024-01-16 12:00',
      todayReminders: [
        { time: '08:00', status: 'taken' },
        { time: '12:00', status: 'pending' },
        { time: '18:00', status: 'pending' }
      ]
    },
    {
      id: 3,
      name: '维生素',
      dosage: '一次1粒，一日1次',
      frequency: '每日晚上',
      stock: 30,
      status: 'active',
      nextTime: '2024-01-16 20:00',
      todayReminders: [
        { time: '20:00', status: 'pending' }
      ]
    }
  ]
}

/**
 * 获取卡片状态
 */
const getCardStatus = (med) => {
  return `status-${med.status}`
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const statusMap = {
    pending: '待服用',
    taken: '已服用',
    skipped: '已跳过',
    active: '使用中',
    inactive: '已停用'
  }
  return statusMap[status] || '未知'
}

/**
 * 获取状态标签
 */
const getStatusTag = (status) => {
  const tagMap = {
    pending: 'warning',
    taken: 'success',
    skipped: 'info',
    active: 'success',
    inactive: 'danger'
  }
  return tagMap[status] || 'info'
}

/**
 * 获取库存样式
 */
const getStockClass = (stock) => {
  if (stock < 3) return 'stock-danger'
  if (stock < 7) return 'stock-warning'
  return 'stock-normal'
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  // 搜索逻辑已在计算属性中处理
}

/**
 * 处理筛选
 */
const handleFilter = () => {
  // 筛选逻辑已在计算属性中处理
}

/**
 * 处理服用药品
 */
const handleTakeMedication = async (med) => {
  try {
    // 模拟API调用
    ElMessage.success(`已记录服用 ${med.name}`)

    // 更新状态
    const medication = medications.value.find(m => m.id === med.id)
    if (medication && medication.todayReminders) {
      const reminder = medication.todayReminders.find(r => r.time === med.time)
      if (reminder) {
        reminder.status = 'taken'
      }
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

/**
 * 处理跳过用药
 */
const handleSkipMedication = async (med) => {
  try {
    await ElMessageBox.confirm(
        `确定要跳过本次${med.name}的服用吗？`,
        '确认跳过',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    ElMessage.info(`已跳过 ${med.name}`)

    // 更新状态
    const medication = medications.value.find(m => m.id === med.id)
    if (medication && medication.todayReminders) {
      const reminder = medication.todayReminders.find(r => r.time === med.time)
      if (reminder) {
        reminder.status = 'skipped'
      }
    }
  } catch (error) {
    // 用户取消
  }
}

/**
 * 编辑药品
 */
const handleEdit = (med) => {
  isEditing.value = true
  medForm.value = { ...med }
  showAddDialog.value = true
}

/**
 * 切换状态
 */
const handleToggleStatus = async (med) => {
  const newStatus = med.status === 'active' ? 'inactive' : 'active'
  const action = newStatus === 'active' ? '启用' : '停用'

  try {
    await ElMessageBox.confirm(
        `确定要${action}药品"${med.name}"吗？`,
        `确认${action}`,
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 更新状态
    const medication = medications.value.find(m => m.id === med.id)
    if (medication) {
      medication.status = newStatus
    }

    ElMessage.success(`${action}成功`)
  } catch (error) {
    // 用户取消
  }
}

/**
 * 删除药品
 */
const handleDelete = async (med) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除药品"${med.name}"吗？此操作不可恢复。`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    medications.value = medications.value.filter(m => m.id !== med.id)
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  if (!medFormRef.value) return

  try {
    await medFormRef.value.validate()

    if (isEditing.value) {
      // 更新药品
      const index = medications.value.findIndex(m => m.id === medForm.value.id)
      if (index !== -1) {
        medications.value[index] = { ...medForm.value }
      }
      ElMessage.success('更新成功')
    } else {
      // 添加新药品
      const newMed = {
        ...medForm.value,
        id: Date.now(),
        status: 'active',
        nextTime: new Date().toISOString().split('T')[0] + ' 08:00'
      }
      medications.value.push(newMed)
      ElMessage.success('添加成功')
    }

    showAddDialog.value = false
    resetForm()
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  medForm.value = {
    id: '',
    name: '',
    dosage: '',
    times: [],
    startDate: '',
    stock: 30,
    notes: ''
  }
  isEditing.value = false
}
</script>

<style scoped>
.medication-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
}

.medication-container.old-age-optimized .header h1 {
  font-size: 28px;
  margin-bottom: 10px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.today-reminders {
  margin-bottom: 30px;
}

.today-reminders h2 {
  font-size: 22px;
  margin-bottom: 20px;
  color: #303133;
}

.medication-card {
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.medication-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.medication-card.status-pending {
  border-left: 4px solid #E6A23C;
}

.medication-card.status-taken {
  border-left: 4px solid #67C23A;
}

.medication-card.status-skipped {
  border-left: 4px solid #909399;
}

.card-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.med-info {
  flex: 1;
}

.med-name {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #303133;
}

.med-dosage {
  font-size: 14px;
  color: #606266;
  margin: 0 0 8px 0;
}

.med-time {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 14px;
  color: #909399;
  margin: 0 0 8px 0;
}

.med-status {
  font-size: 14px;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
}

.status-pending {
  background: #fdf6ec;
  color: #E6A23C;
}

.status-taken {
  background: #f0f9ff;
  color: #67C23A;
}

.status-skipped {
  background: #f4f4f5;
  color: #909399;
}

.med-actions {
  display: flex;
  gap: 10px;
}

.medication-stats {
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: 100px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 24px;
  color: white;
}

.stat-icon.total {
  background: linear-gradient(135deg, #409EFF, #3375B9);
}

.stat-icon.active {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-icon.today {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-icon.low {
  background: linear-gradient(135deg, #F56C6C, #E65C5C);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.medication-list {
  margin-bottom: 30px;
}

.list-card {
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.list-actions {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stock-danger {
  color: #F56C6C;
  font-weight: 500;
}

.stock-warning {
  color: #E6A23C;
  font-weight: 500;
}

.stock-normal {
  color: #67C23A;
  font-weight: 500;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-content {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }

  .med-actions {
    width: 100%;
    justify-content: center;
  }

  .list-actions {
    flex-direction: column;
  }
}
</style>