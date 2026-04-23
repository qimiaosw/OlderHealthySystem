<template>
  <div class="members-container">
    <!-- 页面标题 -->
    <div class="header">
      <h1>家庭成员管理</h1>
      <el-button type="primary" @click="handleAddMember">
        <el-icon><Plus /></el-icon>
        添加成员
      </el-button>
    </div>

    <!-- 成员列表 -->
    <div class="members-grid">
      <el-card
          v-for="member in memberList"
          :key="member.id"
          class="member-card"
          :body-style="{ padding: '20px' }"
      >
        <div class="member-header">
          <div class="member-avatar">
            <el-avatar :size="60" :src="member.avatar" :style="{ backgroundColor: member.avatarColor }">
              {{ member.name.charAt(0) }}
            </el-avatar>
          </div>
          <div class="member-info">
            <h3 class="member-name">{{ member.name }}</h3>
            <p class="member-relation">
              <el-tag :type="getRelationTagType(member.relation)" size="small">
                {{ member.relation }}
              </el-tag>
            </p>
            <p class="member-age-gender">
              {{ member.age }}岁 / {{ member.gender }}
            </p>
          </div>
        </div>

        <div class="member-stats">
          <div class="stat-item">
            <div class="stat-value">{{ member.healthScore }}</div>
            <div class="stat-label">健康评分</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ member.medicationCount }}</div>
            <div class="stat-label">用药数量</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ member.appointmentCount }}</div>
            <div class="stat-label">本月预约</div>
          </div>
        </div>

        <div class="health-status">
          <div class="status-item">
            <span class="status-label">血压:</span>
            <span
                class="status-value"
                :class="getHealthStatusClass(member.bloodPressureStatus)"
            >
              {{ member.bloodPressure }}
            </span>
          </div>
          <div class="status-item">
            <span class="status-label">血糖:</span>
            <span
                class="status-value"
                :class="getHealthStatusClass(member.bloodSugarStatus)"
            >
              {{ member.bloodSugar }}
            </span>
          </div>
          <div class="status-item">
            <span class="status-label">心率:</span>
            <span
                class="status-value"
                :class="getHealthStatusClass(member.heartRateStatus)"
            >
              {{ member.heartRate }}
            </span>
          </div>
        </div>

        <div class="recent-activity">
          <div class="activity-title">最近活动</div>
          <div class="activity-item" v-if="member.lastMedicationTime">
            <el-icon><AlarmClock /></el-icon>
            用药: {{ formatTime(member.lastMedicationTime) }}
          </div>
          <div class="activity-item" v-if="member.lastHealthRecordTime">
            <el-icon><DataLine /></el-icon>
            记录: {{ formatTime(member.lastHealthRecordTime) }}
          </div>
          <div class="activity-item" v-if="member.nextAppointment">
            <el-icon><Calendar /></el-icon>
            预约: {{ formatTime(member.nextAppointment) }}
          </div>
        </div>

        <div class="member-actions">
          <el-button type="primary" link @click="handleViewDetail(member)">
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button type="warning" link @click="handleEditMember(member)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button type="danger" link @click="handleRemoveMember(member)">
            <el-icon><Delete /></el-icon>
            移除
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 添加空状态 -->
    <el-empty
        v-if="memberList.length === 0"
        description="暂无家庭成员"
        :image-size="200"
    >
      <el-button type="primary" @click="handleAddMember">添加第一个成员</el-button>
    </el-empty>

    <!-- 添加/编辑成员对话框 -->
    <el-dialog
        v-model="memberDialogVisible"
        :title="isEditMember ? '编辑成员信息' : '添加家庭成员'"
        width="500px"
    >
      <el-form
          ref="memberFormRef"
          :model="memberForm"
          :rules="memberRules"
          label-width="80px"
      >
        <el-form-item label="姓名" prop="name">
          <el-input v-model="memberForm.name" placeholder="请输入成员姓名" />
        </el-form-item>
        <el-form-item label="关系" prop="relation">
          <el-select v-model="memberForm.relation" placeholder="请选择关系">
            <el-option label="父亲" value="父亲" />
            <el-option label="母亲" value="母亲" />
            <el-option label="祖父" value="祖父" />
            <el-option label="祖母" value="祖母" />
            <el-option label="外祖父" value="外祖父" />
            <el-option label="外祖母" value="外祖母" />
            <el-option label="其他亲属" value="其他亲属" />
          </el-select>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number
              v-model="memberForm.age"
              :min="1"
              :max="120"
              controls-position="right"
          />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="memberForm.gender">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="memberForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="健康状况" prop="healthCondition">
          <el-input
              v-model="memberForm.healthCondition"
              type="textarea"
              :rows="3"
              placeholder="请输入成员的健康状况描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="memberDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitMember">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, View, Edit, Delete, AlarmClock, DataLine, Calendar } from '@element-plus/icons-vue'

// 响应式数据
const memberDialogVisible = ref(false)
const isEditMember = ref(false)
const memberFormRef = ref()

// 成员列表数据
const memberList = ref([])

// 表单数据
const memberForm = ref({
  id: '',
  name: '',
  relation: '父亲',
  age: 60,
  gender: '男',
  phone: '',
  healthCondition: ''
})

// 表单验证规则
const memberRules = {
  name: [{ required: true, message: '请输入成员姓名', trigger: 'blur' }],
  relation: [{ required: true, message: '请选择关系', trigger: 'change' }],
  age: [{ required: true, message: '请输入年龄', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

// 生命周期
onMounted(() => {
  loadMemberList()
})

// 方法定义
/**
 * 加载成员列表
 */
const loadMemberList = () => {
  // 模拟数据
  memberList.value = [
    {
      id: 1,
      name: '张大爷',
      relation: '父亲',
      age: 72,
      gender: '男',
      avatar: '',
      avatarColor: '#409EFF',
      healthScore: 85,
      medicationCount: 3,
      appointmentCount: 2,
      bloodPressure: '135/85 mmHg',
      bloodPressureStatus: 'warning',
      bloodSugar: '6.2 mmol/L',
      bloodSugarStatus: 'normal',
      heartRate: '72 bpm',
      heartRateStatus: 'normal',
      lastMedicationTime: '2024-01-15 08:30:00',
      lastHealthRecordTime: '2024-01-15 09:00:00',
      nextAppointment: '2024-01-20 14:30:00'
    },
    {
      id: 2,
      name: '李奶奶',
      relation: '母亲',
      age: 68,
      gender: '女',
      avatar: '',
      avatarColor: '#F56C6C',
      healthScore: 92,
      medicationCount: 2,
      appointmentCount: 1,
      bloodPressure: '120/80 mmHg',
      bloodPressureStatus: 'normal',
      bloodSugar: '5.8 mmol/L',
      bloodSugarStatus: 'normal',
      heartRate: '68 bpm',
      heartRateStatus: 'normal',
      lastMedicationTime: '2024-01-15 09:00:00',
      lastHealthRecordTime: '2024-01-15 10:00:00',
      nextAppointment: '2024-01-18 10:00:00'
    }
  ]
}

/**
 * 获取关系标签类型
 */
const getRelationTagType = (relation) => {
  const typeMap = {
    '父亲': 'primary',
    '母亲': 'danger',
    '祖父': 'success',
    '祖母': 'warning',
    '外祖父': 'info',
    '外祖母': 'success',
    '其他亲属': 'info'
  }
  return typeMap[relation] || 'info'
}

/**
 * 获取健康状态样式
 */
const getHealthStatusClass = (status) => {
  const classMap = {
    normal: 'status-normal',
    warning: 'status-warning',
    danger: 'status-danger'
  }
  return classMap[status] || 'status-normal'
}

/**
 * 格式化时间显示
 */
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return date.toLocaleDateString('zh-CN')
}

/**
 * 添加成员
 */
const handleAddMember = () => {
  isEditMember.value = false
  memberForm.value = {
    id: '',
    name: '',
    relation: '父亲',
    age: 60,
    gender: '男',
    phone: '',
    healthCondition: ''
  }
  memberDialogVisible.value = true
}

/**
 * 编辑成员
 */
const handleEditMember = (member) => {
  isEditMember.value = true
  memberForm.value = { ...member }
  memberDialogVisible.value = true
}

/**
 * 查看成员详情
 */
const handleViewDetail = (member) => {
  ElMessage.info(`查看成员详情: ${member.name}`)
  // 实际项目中这里可以跳转到成员详情页面
}

/**
 * 移除成员
 */
const handleRemoveMember = async (member) => {
  try {
    await ElMessageBox.confirm(
        `确定要移除家庭成员"${member.name}"吗？移除后将无法查看其健康信息。`,
        '确认移除',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    // 模拟API调用
    ElMessage.success('移除成功')
    loadMemberList()
  } catch (error) {
    // 用户取消删除
  }
}

/**
 * 提交成员表单
 */
const handleSubmitMember = async () => {
  if (!memberFormRef.value) return

  try {
    await memberFormRef.value.validate()

    if (isEditMember.value) {
      // 更新成员信息
      ElMessage.success('更新成功')
    } else {
      // 添加新成员
      ElMessage.success('添加成功')
    }

    memberDialogVisible.value = false
    loadMemberList()
  } catch (error) {
    ElMessage.error('表单验证失败')
  }
}
</script>

<style scoped>
.members-container {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.members-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.member-card {
  transition: transform 0.2s, box-shadow 0.2s;
}

.member-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.member-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.member-info {
  margin-left: 15px;
  flex: 1;
}

.member-name {
  margin: 0 0 5px 0;
  font-size: 18px;
  font-weight: bold;
}

.member-relation {
  margin: 5px 0;
}

.member-age-gender {
  margin: 5px 0 0 0;
  color: #666;
  font-size: 14px;
}

.member-stats {
  display: flex;
  justify-content: space-around;
  margin: 15px 0;
  padding: 15px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.stat-label {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.health-status {
  margin: 15px 0;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
}

.status-label {
  color: #666;
}

.status-value {
  font-weight: bold;
}

.status-normal {
  color: #67C23A;
}

.status-warning {
  color: #E6A23C;
}

.status-danger {
  color: #F56C6C;
}

.recent-activity {
  margin: 15px 0;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.activity-title {
  font-weight: bold;
  margin-bottom: 10px;
  font-size: 14px;
}

.activity-item {
  display: flex;
  align-items: center;
  font-size: 12px;
  color: #666;
  margin-bottom: 5px;
}

.activity-item .el-icon {
  margin-right: 5px;
}

.member-actions {
  display: flex;
  justify-content: space-around;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}
</style>