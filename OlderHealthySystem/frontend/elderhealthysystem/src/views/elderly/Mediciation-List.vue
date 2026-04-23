<template>
  <div class="medication-list-container old-age-optimized">
    <!-- 页面标题 -->
    <div class="header">
      <h1>我的药品</h1>
      <div class="header-actions">
        <el-button type="primary" @click="handleAddMedication">
          <el-icon><Plus /></el-icon>
          添加药品
        </el-button>
        <el-button @click="handleImportMedication">
          <el-icon><Upload /></el-icon>
          导入药品
        </el-button>
      </div>
    </div>

    <!-- 药品统计 -->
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
              <el-form-item label="药品状态">
                <el-select v-model="filterForm.status" placeholder="全部状态" clearable>
                  <el-option label="使用中" value="active" />
                  <el-option label="已停用" value="inactive" />
                  <el-option label="库存不足" value="low" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="6">
              <el-form-item label="药品类型">
                <el-select v-model="filterForm.type" placeholder="全部类型" clearable>
                  <el-option label="处方药" value="prescription" />
                  <el-option label="非处方药" value="otc" />
                  <el-option label="保健品" value="health" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="8">
              <el-form-item label="搜索药品">
                <el-input
                    v-model="filterForm.keyword"
                    placeholder="输入药品名称搜索"
                    clearable
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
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

    <!-- 药品列表 -->
    <div class="medication-list-section">
      <el-card shadow="hover">
        <template #header>
          <div class="list-header">
            <span>药品列表</span>
            <div class="list-actions">
              <el-button type="primary" link @click="handleExportList">
                <el-icon><Download /></el-icon>
                导出列表
              </el-button>
              <el-button type="warning" link @click="handleLowStockAlert" :disabled="lowStockCount === 0">
                <el-icon><Warning /></el-icon>
                库存提醒 ({{ lowStockCount }})
              </el-button>
            </div>
          </div>
        </template>

        <el-table
            :data="pagedMedications"
            v-loading="loading"
            style="width: 100%"
            :default-sort="{ prop: 'name', order: 'ascending' }"
        >
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="name" label="药品名称" width="150" sortable>
            <template #default="{ row }">
              <div class="medication-name">
                <el-avatar :size="40" :src="row.image" :style="{ backgroundColor: row.color }">
                  {{ row.name.charAt(0) }}
                </el-avatar>
                <div class="name-info">
                  <div class="name">{{ row.name }}</div>
                  <div class="generic-name">{{ row.genericName }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTag(row.type)" size="small">
                {{ getTypeText(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="dosage" label="用法用量" width="120" />
          <el-table-column prop="frequency" label="用药频率" width="100" />
          <el-table-column prop="stock" label="库存" width="100">
            <template #default="{ row }">
              <div class="stock-info">
                <div class="stock-value" :class="getStockClass(row.stock)">
                  {{ row.stock }} {{ row.unit }}
                </div>
                <div class="stock-days" v-if="row.dailyUsage > 0">
                  约{{ Math.floor(row.stock / row.dailyUsage) }}天
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)" size="small">
                {{ getStatusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="nextRefill" label="下次补充" width="120">
            <template #default="{ row }">
              <span v-if="row.nextRefill" :class="getRefillClass(row.nextRefill)">
                {{ formatDate(row.nextRefill) }}
              </span>
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="doctor" label="开方医生" width="120" />
          <el-table-column prop="lastTaken" label="最后服用" width="180">
            <template #default="{ row }">
              <span v-if="row.lastTaken">{{ formatDateTime(row.lastTaken) }}</span>
              <span v-else class="text-muted">-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewDetail(row)">
                详情
              </el-button>
              <el-button type="warning" link @click="handleEditMedication(row)">
                编辑
              </el-button>
              <el-button
                  :type="row.status === 'active' ? 'info' : 'success'"
                  link
                  @click="handleToggleStatus(row)"
              >
                {{ row.status === 'active' ? '停用' : '启用' }}
              </el-button>
              <el-button type="danger" link @click="handleDeleteMedication(row)">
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

    <!-- 药品详情对话框 -->
    <el-dialog
        v-model="showDetailDialog"
        :title="`药品详情 - ${currentMedication?.name}`"
        width="700px"
    >
      <div v-if="currentMedication" class="medication-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="药品名称">{{ currentMedication.name }}</el-descriptions-item>
          <el-descriptions-item label="通用名">{{ currentMedication.genericName }}</el-descriptions-item>
          <el-descriptions-item label="药品类型">{{ currentMedication.typeText }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusTag(currentMedication.status)">
              {{ currentMedication.statusText }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="用法用量">{{ currentMedication.dosage }}</el-descriptions-item>
          <el-descriptions-item label="用药频率">{{ currentMedication.frequency }}</el-descriptions-item>
          <el-descriptions-item label="当前库存">
            <span :class="getStockClass(currentMedication.stock)">
              {{ currentMedication.stock }} {{ currentMedication.unit }}
            </span>
          </el-descriptions-item>
          <el-descriptions-item label="每日用量">{{ currentMedication.dailyUsage }} {{ currentMedication.unit }}/天</el-descriptions-item>
          <el-descriptions-item label="剩余天数" :span="2">
            <span v-if="currentMedication.dailyUsage > 0">
              约 {{ Math.floor(currentMedication.stock / currentMedication.dailyUsage) }} 天
            </span>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="开方医生">{{ currentMedication.doctor }}</el-descriptions-item>
          <el-descriptions-item label="医院/药房">{{ currentMedication.pharmacy }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatDate(currentMedication.startDate) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">
            <span v-if="currentMedication.endDate">{{ formatDate(currentMedication.endDate) }}</span>
            <span v-else class="text-muted">长期服用</span>
          </el-descriptions-item>
          <el-descriptions-item label="注意事项" :span="2">
            <div class="precautions">{{ currentMedication.precautions || '无' }}</div>
          </el-descriptions-item>
          <el-descriptions-item label="药品说明" :span="2">
            <div class="description">{{ currentMedication.description || '无' }}</div>
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-actions">
          <el-button type="primary" @click="handleEditMedication(currentMedication)">
            编辑药品
          </el-button>
          <el-button type="success" @click="handleRecordTaken(currentMedication)">
            记录服用
          </el-button>
          <el-button @click="showDetailDialog = false">关闭</el-button>
        </div>
      </div>
    </el-dialog>

    <!-- 添加/编辑药品对话框 -->
    <el-dialog
        v-model="showFormDialog"
        :title="isEditing ? '编辑药品' : '添加药品'"
        width="600px"
    >
      <el-form
          ref="medicationFormRef"
          :model="medicationForm"
          :rules="medicationRules"
          label-width="100px"
      >
        <el-form-item label="药品名称" prop="name">
          <el-input v-model="medicationForm.name" placeholder="请输入药品名称" />
        </el-form-item>

        <el-form-item label="通用名" prop="genericName">
          <el-input v-model="medicationForm.genericName" placeholder="请输入药品通用名" />
        </el-form-item>

        <el-form-item label="药品类型" prop="type">
          <el-radio-group v-model="medicationForm.type">
            <el-radio label="prescription">处方药</el-radio>
            <el-radio label="otc">非处方药</el-radio>
            <el-radio label="health">保健品</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="用法用量" prop="dosage">
          <el-input v-model="medicationForm.dosage" placeholder="如：一次1片，一日3次" />
        </el-form-item>

        <el-form-item label="用药频率" prop="frequency">
          <el-select v-model="medicationForm.frequency" placeholder="请选择用药频率" style="width: 100%">
            <el-option label="每日一次" value="每日一次" />
            <el-option label="每日两次" value="每日两次" />
            <el-option label="每日三次" value="每日三次" />
            <el-option label="每周一次" value="每周一次" />
            <el-option label="按需服用" value="按需服用" />
          </el-select>
        </el-form-item>

        <el-form-item label="当前库存" prop="stock">
          <el-input-number
              v-model="medicationForm.stock"
              :min="0"
              :max="1000"
              controls-position="right"
              style="width: 200px"
          >
            <template #append>
              <el-select v-model="medicationForm.unit" style="width: 80px">
                <el-option label="片" value="片" />
                <el-option label="粒" value="粒" />
                <el-option label="瓶" value="瓶" />
                <el-option label="支" value="支" />
              </el-select>
            </template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="每日用量" prop="dailyUsage">
          <el-input-number
              v-model="medicationForm.dailyUsage"
              :min="0"
              :max="100"
              controls-position="right"
              style="width: 200px"
          >
            <template #append>{{ medicationForm.unit }}/天</template>
          </el-input-number>
        </el-form-item>

        <el-form-item label="开方医生" prop="doctor">
          <el-input v-model="medicationForm.doctor" placeholder="请输入开方医生姓名" />
        </el-form-item>

        <el-form-item label="医院药房" prop="pharmacy">
          <el-input v-model="medicationForm.pharmacy" placeholder="请输入医院或药房名称" />
        </el-form-item>

        <el-form-item label="开始时间" prop="startDate">
          <el-date-picker
              v-model="medicationForm.startDate"
              type="date"
              placeholder="选择开始时间"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束时间" prop="endDate">
          <el-date-picker
              v-model="medicationForm.endDate"
              type="date"
              placeholder="选择结束时间（可选）"
              value-format="YYYY-MM-DD"
              style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="药品状态" prop="status">
          <el-radio-group v-model="medicationForm.status">
            <el-radio label="active">使用中</el-radio>
            <el-radio label="inactive">已停用</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="注意事项" prop="precautions">
          <el-input
              v-model="medicationForm.precautions"
              type="textarea"
              :rows="3"
              placeholder="请输入注意事项"
              maxlength="500"
              show-word-limit
          />
        </el-form-item>

        <el-form-item label="药品说明" prop="description">
          <el-input
              v-model="medicationForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入药品说明"
              maxlength="500"
              show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showFormDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitMedication">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 记录服用对话框 -->
    <el-dialog
        v-model="showRecordDialog"
        title="记录药品服用"
        width="400px"
    >
      <el-form :model="recordForm" label-width="80px">
        <el-form-item label="药品名称">
          <span>{{ recordForm.medicationName }}</span>
        </el-form-item>
        <el-form-item label="服用时间">
          <el-date-picker
              v-model="recordForm.takenTime"
              type="datetime"
              placeholder="选择服用时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="服用剂量">
          <el-input v-model="recordForm.dosageTaken" placeholder="如：1片" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
              v-model="recordForm.notes"
              type="textarea"
              :rows="2"
              placeholder="备注信息（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitTaken">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload, Search, Download, Warning, Top, Bottom, Box, Check, ShoppingCart } from '@element-plus/icons-vue'

// 响应式数据
const loading = ref(false)
const showDetailDialog = ref(false)
const showFormDialog = ref(false)
const showRecordDialog = ref(false)
const isEditing = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 表单引用
const medicationFormRef = ref()

// 数据
const medications = ref([])
const currentMedication = ref(null)
const filterForm = ref({
  status: '',
  type: '',
  keyword: ''
})

const medicationForm = ref({
  id: '',
  name: '',
  genericName: '',
  type: 'prescription',
  dosage: '',
  frequency: '每日一次',
  stock: 0,
  unit: '片',
  dailyUsage: 0,
  doctor: '',
  pharmacy: '',
  startDate: '',
  endDate: '',
  status: 'active',
  precautions: '',
  description: ''
})

const recordForm = ref({
  medicationId: '',
  medicationName: '',
  takenTime: '',
  dosageTaken: '',
  notes: ''
})

// 验证规则
const medicationRules = {
  name: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择药品类型', trigger: 'change' }],
  dosage: [{ required: true, message: '请输入用法用量', trigger: 'blur' }],
  frequency: [{ required: true, message: '请选择用药频率', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }],
  doctor: [{ required: true, message: '请输入开方医生', trigger: 'blur' }]
}

// 计算属性
const stats = computed(() => [
  {
    type: 'total',
    label: '总药品数',
    value: medications.value.length,
    icon: Box,
    trend: 'up',
    change: '+2'
  },
  {
    type: 'active',
    label: '使用中',
    value: medications.value.filter(m => m.status === 'active').length,
    icon: Check,
    trend: 'stable',
    change: '0'
  },
  {
    type: 'low',
    label: '库存不足',
    value: lowStockCount.value,
    icon: Warning,
    trend: 'down',
    change: '-1'
  },
  {
    type: 'refill',
    label: '需补充',
    value: medications.value.filter(m => m.stock < 10).length,
    icon: ShoppingCart,
    trend: 'up',
    change: '+1'
  }
])

const lowStockCount = computed(() => {
  return medications.value.filter(m => m.stock < 7).length
})

const filteredMedications = computed(() => {
  let filtered = medications.value

  if (filterForm.value.status) {
    filtered = filtered.filter(m => m.status === filterForm.value.status)
  }

  if (filterForm.value.type) {
    filtered = filtered.filter(m => m.type === filterForm.value.type)
  }

  if (filterForm.value.keyword) {
    const keyword = filterForm.value.keyword.toLowerCase()
    filtered = filtered.filter(m =>
        m.name.toLowerCase().includes(keyword) ||
        m.genericName.toLowerCase().includes(keyword)
    )
  }

  return filtered
})

const pagedMedications = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredMedications.value.slice(start, end)
})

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
      genericName: '硝苯地平',
      type: 'prescription',
      typeText: '处方药',
      dosage: '一次1片，一日1次',
      frequency: '每日一次',
      stock: 15,
      unit: '片',
      dailyUsage: 1,
      status: 'active',
      statusText: '使用中',
      nextRefill: '2024-01-25',
      doctor: '王医生',
      pharmacy: '市人民医院',
      startDate: '2024-01-01',
      endDate: '',
      lastTaken: '2024-01-15 08:00:00',
      precautions: '避免与葡萄柚同时服用',
      description: '用于治疗高血压',
      image: '',
      color: '#409EFF'
    },
    {
      id: 2,
      name: '降糖药',
      genericName: '二甲双胍',
      type: 'prescription',
      typeText: '处方药',
      dosage: '一次半片，一日3次',
      frequency: '每日三次',
      stock: 5,
      unit: '片',
      dailyUsage: 1.5,
      status: 'active',
      statusText: '使用中',
      nextRefill: '2024-01-20',
      doctor: '李医生',
      pharmacy: '社区医院',
      startDate: '2024-01-01',
      endDate: '',
      lastTaken: '2024-01-15 12:00:00',
      precautions: '餐后服用',
      description: '用于控制血糖',
      image: '',
      color: '#67C23A'
    },
    {
      id: 3,
      name: '维生素C',
      genericName: '维生素C',
      type: 'health',
      typeText: '保健品',
      dosage: '一次1片，一日1次',
      frequency: '每日一次',
      stock: 3,
      unit: '片',
      dailyUsage: 1,
      status: 'active',
      statusText: '使用中',
      nextRefill: '2024-01-18',
      doctor: '',
      pharmacy: '药店',
      startDate: '2024-01-01',
      endDate: '',
      lastTaken: '2024-01-15 09:00:00',
      precautions: '饭后服用',
      description: '补充维生素C',
      image: '',
      color: '#E6A23C'
    }
  ]
  total.value = medications.value.length
}

/**
 * 获取类型标签
 */
const getTypeTag = (type) => {
  const tagMap = {
    prescription: 'danger',
    otc: 'warning',
    health: 'success'
  }
  return tagMap[type] || 'info'
}

/**
 * 获取类型文本
 */
const getTypeText = (type) => {
  const textMap = {
    prescription: '处方药',
    otc: '非处方药',
    health: '保健品'
  }
  return textMap[type] || '未知'
}

/**
 * 获取状态标签
 */
const getStatusTag = (status) => {
  const tagMap = {
    active: 'success',
    inactive: 'info'
  }
  return tagMap[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const textMap = {
    active: '使用中',
    inactive: '已停用'
  }
  return textMap[status] || '未知'
}

/**
 * 获取库存样式类
 */
const getStockClass = (stock) => {
  if (stock < 3) return 'stock-danger'
  if (stock < 7) return 'stock-warning'
  return 'stock-normal'
}

/**
 * 获取补充时间样式类
 */
const getRefillClass = (date) => {
  const refillDate = new Date(date)
  const today = new Date()
  const diffDays = Math.ceil((refillDate - today) / (1000 * 60 * 60 * 24))

  if (diffDays < 3) return 'refill-urgent'
  if (diffDays < 7) return 'refill-warning'
  return 'refill-normal'
}

/**
 * 格式化日期
 */
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString('zh-CN')
}

/**
 * 格式化日期时间
 */
const formatDateTime = (datetime) => {
  if (!datetime) return ''
  return new Date(datetime).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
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
    keyword: ''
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
 * 添加药品
 */
const handleAddMedication = () => {
  isEditing.value = false
  medicationForm.value = {
    id: '',
    name: '',
    genericName: '',
    type: 'prescription',
    dosage: '',
    frequency: '每日一次',
    stock: 0,
    unit: '片',
    dailyUsage: 0,
    doctor: '',
    pharmacy: '',
    startDate: new Date().toISOString().split('T')[0],
    endDate: '',
    status: 'active',
    precautions: '',
    description: ''
  }
  showFormDialog.value = true
}

/**
 * 导入药品
 */
const handleImportMedication = () => {
  ElMessage.info('导入功能开发中')
}

/**
 * 查看详情
 */
const handleViewDetail = (medication) => {
  currentMedication.value = medication
  showDetailDialog.value = true
}

/**
 * 编辑药品
 */
const handleEditMedication = (medication) => {
  isEditing.value = true
  currentMedication.value = medication
  medicationForm.value = { ...medication }
  showFormDialog.value = true
  showDetailDialog.value = false
}

/**
 * 切换状态
 */
const handleToggleStatus = async (medication) => {
  const newStatus = medication.status === 'active' ? 'inactive' : 'active'
  const action = newStatus === 'active' ? '启用' : '停用'

  try {
    await ElMessageBox.confirm(
        `确定要${action}药品"${medication.name}"吗？`,
        `确认${action}`,
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    const index = medications.value.findIndex(m => m.id === medication.id)
    if (index !== -1) {
      medications.value[index].status = newStatus
      medications.value[index].statusText = newStatus === 'active' ? '使用中' : '已停用'
    }

    ElMessage.success(`${action}成功`)
  } catch (error) {
    // 用户取消
  }
}

/**
 * 删除药品
 */
const handleDeleteMedication = async (medication) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除药品"${medication.name}"吗？此操作不可恢复。`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    medications.value = medications.value.filter(m => m.id !== medication.id)
    total.value = medications.value.length
    ElMessage.success('删除成功')
  } catch (error) {
    // 用户取消
  }
}

/**
 * 记录服用
 */
const handleRecordTaken = (medication) => {
  recordForm.value = {
    medicationId: medication.id,
    medicationName: medication.name,
    takenTime: new Date().toISOString().replace('T', ' ').substring(0, 19),
    dosageTaken: medication.dosage.split('，')[0], // 提取剂量部分
    notes: ''
  }
  showRecordDialog.value = true
  showDetailDialog.value = false
}

/**
 * 提交药品表单
 */
const handleSubmitMedication = async () => {
  if (!medicationFormRef.value) return

  try {
    await medicationFormRef.value.validate()

    if (isEditing.value) {
      // 更新药品
      const index = medications.value.findIndex(m => m.id === medicationForm.value.id)
      if (index !== -1) {
        medications.value[index] = {
          ...medications.value[index],
          ...medicationForm.value,
          typeText: getTypeText(medicationForm.value.type),
          statusText: getStatusText(medicationForm.value.status)
        }
      }
      ElMessage.success('更新成功')
    } else {
      // 添加新药品
      const newMedication = {
        ...medicationForm.value,
        id: Date.now(),
        typeText: getTypeText(medicationForm.value.type),
        statusText: getStatusText(medicationForm.value.status),
        lastTaken: '',
        image: '',
        color: getRandomColor()
      }
      medications.value.unshift(newMedication)
      total.value = medications.value.length
      ElMessage.success('添加成功')
    }

    showFormDialog.value = false
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 提交服用记录
 */
const handleSubmitTaken = async () => {
  try {
    // 更新最后服用时间
    const index = medications.value.findIndex(m => m.id === recordForm.value.medicationId)
    if (index !== -1) {
      medications.value[index].lastTaken = recordForm.value.takenTime
      // 减少库存
      const dosageMatch = recordForm.value.dosageTaken.match(/\d+/)
      if (dosageMatch) {
        const takenCount = parseInt(dosageMatch[0])
        medications.value[index].stock = Math.max(0, medications.value[index].stock - takenCount)
      }
    }

    ElMessage.success('服用记录已保存')
    showRecordDialog.value = false
  } catch (error) {
    ElMessage.error('记录保存失败')
  }
}

/**
 * 导出列表
 */
const handleExportList = () => {
  ElMessage.success('导出成功')
}

/**
 * 库存提醒
 */
const handleLowStockAlert = () => {
  const lowStockMeds = medications.value.filter(m => m.stock < 7)
  const medNames = lowStockMeds.map(m => m.name).join('、')
  ElMessage.warning(`以下药品库存不足：${medNames}`)
}

/**
 * 生成随机颜色
 */
const getRandomColor = () => {
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#9b59b6', '#e74c3c', '#3498db']
  return colors[Math.floor(Math.random() * colors.length)]
}
</script>

<style scoped>
.medication-list-container.old-age-optimized {
  font-size: 16px;
  line-height: 1.6;
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.medication-list-container.old-age-optimized .header h1 {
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

.stat-card.active .stat-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.stat-card.low .stat-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.stat-card.refill .stat-icon {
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

.medication-list-section {
  margin-bottom: 20px;
}

.medication-list-section .el-card {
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

.medication-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.name-info {
  line-height: 1.4;
}

.name {
  font-weight: 500;
  color: #303133;
}

.generic-name {
  font-size: 12px;
  color: #909399;
}

.stock-info {
  line-height: 1.4;
}

.stock-value {
  font-weight: 500;
}

.stock-value.stock-normal {
  color: #67C23A;
}

.stock-value.stock-warning {
  color: #E6A23C;
}

.stock-value.stock-danger {
  color: #F56C6C;
}

.stock-days {
  font-size: 12px;
  color: #909399;
}

.refill-urgent {
  color: #F56C6C;
  font-weight: 500;
}

.refill-warning {
  color: #E6A23C;
  font-weight: 500;
}

.refill-normal {
  color: #67C23A;
}

.text-muted {
  color: #909399;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.medication-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.precautions, .description {
  white-space: pre-wrap;
  line-height: 1.6;
  padding: 8px 0;
}

.detail-actions {
  margin-top: 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .medication-list-container.old-age-optimized {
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

  .stat-content {
    flex-direction: column;
    text-align: center;
  }

  .stat-icon {
    margin-right: 0;
    margin-bottom: 10px;
  }

  .medication-name {
    flex-direction: column;
    text-align: center;
    gap: 5px;
  }
}
</style>