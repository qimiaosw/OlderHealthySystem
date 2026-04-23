<template>
  <div class="patients-container">
    <!-- 页面标题和操作栏 -->
    <div class="header">
      <h1>患者管理</h1>
      <el-button type="primary" @click="handleAddPatient">
        <el-icon><Plus /></el-icon>
        添加患者
      </el-button>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="filter-container">
      <el-input
          v-model="searchQuery"
          placeholder="搜索患者姓名或手机号"
          style="width: 300px"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>

      <el-select v-model="filterStatus" placeholder="健康状态" clearable @change="handleFilter">
        <el-option label="良好" value="良好" />
        <el-option label="关注" value="关注" />
        <el-option label="危险" value="危险" />
      </el-select>
    </div>

    <!-- 患者列表表格 -->
    <el-table
        :data="patientList"
        v-loading="loading"
        style="width: 100%"
        :default-sort="{ prop: 'createTime', order: 'descending' }"
    >
      <el-table-column type="index" label="序号" width="60" />
      <el-table-column prop="name" label="患者姓名" min-width="120" />
      <el-table-column prop="phone" label="手机号" min-width="130" />
      <el-table-column prop="age" label="年龄" width="80" />
      <el-table-column prop="gender" label="性别" width="80">
        <template #default="{ row }">
          <el-tag :type="row.gender === '男' ? 'primary' : 'danger'">
            {{ row.gender }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="healthStatus" label="健康状态" width="100">
        <template #default="{ row }">
          <el-tag
              :type="
              row.healthStatus === '良好'
                ? 'success'
                : row.healthStatus === '关注'
                ? 'warning'
                : 'danger'
            "
          >
            {{ row.healthStatus }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastAppointment" label="最近就诊" min-width="120" />
      <el-table-column prop="nextAppointment" label="下次预约" min-width="120" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleViewDetail(row)">
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button type="warning" link @click="handleEditPatient(row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="danger" link @click="handleDeletePatient(row)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页控件 -->
    <div class="pagination-container">
      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
      />
    </div>

    <!-- 添加/编辑患者对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="500px"
        @close="handleDialogClose"
    >
      <el-form
          ref="patientFormRef"
          :model="patientForm"
          :rules="patientRules"
          label-width="80px"
      >
        <el-form-item label="姓名" prop="name">
          <el-input v-model="patientForm.name" placeholder="请输入患者姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="patientForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="patientForm.age" :min="1" :max="120" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="patientForm.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="健康状态" prop="healthStatus">
          <el-select v-model="patientForm.healthStatus" placeholder="请选择健康状态">
            <el-option label="良好" value="良好" />
            <el-option label="关注" value="关注" />
            <el-option label="危险" value="危险" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitPatient">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, View, Edit, Delete } from '@element-plus/icons-vue'

// 响应式数据
const loading = ref(false)
const searchQuery = ref('')
const filterStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const patientFormRef = ref()

// 患者列表数据
const patientList = ref([])

// 表单数据
const patientForm = ref({
  id: '',
  name: '',
  phone: '',
  age: 60,
  gender: '男',
  healthStatus: '良好'
})

// 表单验证规则
const patientRules = {
  name: [{ required: true, message: '请输入患者姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

// 计算属性
const dialogTitle = computed(() => {
  return isEdit.value ? '编辑患者信息' : '添加新患者'
})

// 生命周期
onMounted(() => {
  loadPatientList()
})

// 方法定义
/**
 * 加载患者列表
 */
const loadPatientList = async () => {
  loading.value = true
  try {
    // 模拟API调用 - 实际项目中替换为真实的API调用
    // const response = await patientApi.getPatients({
    //   page: currentPage.value,
    //   size: pageSize.value,
    //   search: searchQuery.value,
    //   status: filterStatus.value
    // })

    // 模拟数据
    setTimeout(() => {
      patientList.value = [
        {
          id: 1,
          name: '张大爷',
          phone: '13800138001',
          age: 72,
          gender: '男',
          healthStatus: '关注',
          lastAppointment: '2024-01-15',
          nextAppointment: '2024-02-20'
        },
        {
          id: 2,
          name: '李奶奶',
          phone: '13800138002',
          age: 68,
          gender: '女',
          healthStatus: '良好',
          lastAppointment: '2024-01-10',
          nextAppointment: '2024-02-15'
        }
      ]
      total.value = 2
      loading.value = false
    }, 500)
  } catch (error) {
    loading.value = false
    ElMessage.error('加载患者列表失败')
  }
}

/**
 * 处理搜索
 */
const handleSearch = () => {
  currentPage.value = 1
  loadPatientList()
}

/**
 * 处理筛选
 */
const handleFilter = () => {
  currentPage.value = 1
  loadPatientList()
}

/**
 * 处理分页大小变化
 */
const handleSizeChange = (size) => {
  pageSize.value = size
  loadPatientList()
}

/**
 * 处理当前页变化
 */
const handleCurrentChange = (page) => {
  currentPage.value = page
  loadPatientList()
}

/**
 * 添加患者
 */
const handleAddPatient = () => {
  isEdit.value = false
  patientForm.value = {
    id: '',
    name: '',
    phone: '',
    age: 60,
    gender: '男',
    healthStatus: '良好'
  }
  dialogVisible.value = true
}

/**
 * 编辑患者
 */
const handleEditPatient = (patient) => {
  isEdit.value = true
  patientForm.value = { ...patient }
  dialogVisible.value = true
}

/**
 * 查看患者详情
 */
const handleViewDetail = (patient) => {
  // 跳转到患者详情页面或打开详情对话框
  ElMessage.info(`查看患者详情: ${patient.name}`)
}

/**
 * 删除患者
 */
const handleDeletePatient = async (patient) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除患者"${patient.name}"吗？此操作不可恢复。`,
        '确认删除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 模拟API调用
    // await patientApi.deletePatient(patient.id)

    ElMessage.success('删除成功')
    loadPatientList()
  } catch (error) {
    // 用户取消删除
  }
}

/**
 * 提交患者表单
 */
const handleSubmitPatient = async () => {
  if (!patientFormRef.value) return

  try {
    await patientFormRef.value.validate()

    // 模拟API调用
    // if (isEdit.value) {
    //   await patientApi.updatePatient(patientForm.value)
    // } else {
    //   await patientApi.addPatient(patientForm.value)
    // }

    ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
    dialogVisible.value = false
    loadPatientList()
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}

/**
 * 处理对话框关闭
 */
const handleDialogClose = () => {
  patientFormRef.value?.clearValidate()
}
</script>

<style scoped>
.patients-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-container {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>