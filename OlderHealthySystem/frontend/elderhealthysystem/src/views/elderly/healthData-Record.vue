<template>
  <div class="health-record-container">
    <!-- 页面头部 -->
    <el-page-header @back="handleBack" title="返回" class="page-header">
      <template #content>
        <div class="header-content">
          <h1 class="title">健康数据记录</h1>
          <el-tag type="info" effect="plain" size="large">
            <el-icon><User /></el-icon>
            {{ currentUser.name }}
          </el-tag>
        </div>
      </template>
    </el-page-header>

    <!-- 主表单区域 -->
    <el-card shadow="never" class="record-card">
      <el-form
          ref="recordForm"
          :model="formData"
          :rules="formRules"
          label-width="140px"
          label-position="left"
          status-icon
      >
        <!-- 血压记录 -->
        <el-divider content-position="left">血压数据</el-divider>
        <el-row :gutter="30">
          <el-col :xs="24" :sm="12">
            <el-form-item label="收缩压 (mmHg)" prop="bloodPressure.systolic">
              <el-input-number
                  v-model="formData.bloodPressure.systolic"
                  :min="60"
                  :max="200"
                  :controls="false"
                  placeholder="120"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="舒张压 (mmHg)" prop="bloodPressure.diastolic">
              <el-input-number
                  v-model="formData.bloodPressure.diastolic"
                  :min="40"
                  :max="150"
                  :controls="false"
                  placeholder="80"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 血糖记录 -->
        <el-divider content-position="left">血糖数据</el-divider>
        <el-row :gutter="30">
          <el-col :xs="24" :sm="12">
            <el-form-item label="空腹血糖 (mmol/L)" prop="bloodSugar.fasting">
              <el-input-number
                  v-model="formData.bloodSugar.fasting"
                  :min="2"
                  :max="20"
                  :step="0.1"
                  :controls="false"
                  placeholder="5.6"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="餐后血糖 (mmol/L)" prop="bloodSugar.postprandial">
              <el-input-number
                  v-model="formData.bloodSugar.postprandial"
                  :min="3"
                  :max="25"
                  :step="0.1"
                  :controls="false"
                  placeholder="7.8"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 其他健康指标 -->
        <el-divider content-position="left">其他指标</el-divider>
        <el-row :gutter="30">
          <el-col :xs="24" :sm="12">
            <el-form-item label="心率 (bpm)" prop="heartRate">
              <el-input-number
                  v-model="formData.heartRate"
                  :min="40"
                  :max="200"
                  :controls="false"
                  placeholder="72"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="血氧 (%)" prop="bloodOxygen">
              <el-input-number
                  v-model="formData.bloodOxygen"
                  :min="80"
                  :max="100"
                  :controls="false"
                  placeholder="98"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="体重 (kg)" prop="weight">
              <el-input-number
                  v-model="formData.weight"
                  :min="30"
                  :max="150"
                  :step="0.1"
                  :controls="false"
                  placeholder="65.5"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="12">
            <el-form-item label="体温 (°C)" prop="temperature">
              <el-input-number
                  v-model="formData.temperature"
                  :min="35"
                  :max="42"
                  :step="0.1"
                  :controls="false"
                  placeholder="36.5"
                  class="full-width"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 备注信息 -->
        <el-form-item label="备注信息" prop="notes">
          <el-input
              v-model="formData.notes"
              type="textarea"
              :rows="3"
              placeholder="请输入任何不适症状或其他需要说明的情况"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>

        <!-- 提交按钮 -->
        <el-form-item class="form-actions">
          <el-button
              type="primary"
              @click="submitForm"
              :loading="isSubmitting"
              size="large"
          >
            <el-icon><Upload /></el-icon>
            提交记录
          </el-button>
          <el-button @click="resetForm" size="large">
            <el-icon><Refresh /></el-icon>
            重置表单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 健康状态提示 -->
    <el-dialog
        v-model="showHealthWarning"
        title="健康状态提示"
        width="600px"
        :close-on-click-modal="false"
    >
      <el-alert
          title="您的部分指标超出正常范围"
          type="warning"
          :closable="false"
          show-icon
      >
        <template #default>
          <ul class="warning-list">
            <li v-for="(warning, index) in healthWarnings" :key="index">
              {{ warning }}
            </li>
          </ul>
        </template>
      </el-alert>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showHealthWarning = false">忽略提示</el-button>
          <el-button type="primary" @click="goToEmergency">
            <el-icon><Phone /></el-icon>
            联系医生
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { User, Upload, Refresh, Phone } from '@element-plus/icons-vue'

const router = useRouter()
const recordForm = ref<FormInstance>()

// 当前用户信息（实际应从store获取）
const currentUser = reactive({
  id: 'user-001',
  name: '张大爷',
  age: 72,
  gender: '男'
})

// 表单数据
const formData = reactive({
  bloodPressure: {
    systolic: null as number | null,
    diastolic: null as number | null
  },
  bloodSugar: {
    fasting: null as number | null,
    postprandial: null as number | null
  },
  heartRate: null as number | null,
  bloodOxygen: null as number | null,
  weight: null as number | null,
  temperature: null as number | null,
  notes: ''
})

// 表单验证规则
const formRules = reactive<FormRules>({
  'bloodPressure.systolic': [
    { required: true, message: '请输入收缩压', trigger: 'blur' },
    { validator: validateBloodPressure, trigger: 'blur' }
  ],
  'bloodPressure.diastolic': [
    { required: true, message: '请输入舒张压', trigger: 'blur' },
    { validator: validateBloodPressure, trigger: 'blur' }
  ],
  'bloodSugar.fasting': [
    { required: true, message: '请输入空腹血糖', trigger: 'blur' },
    { validator: validateBloodSugar, trigger: 'blur' }
  ],
  heartRate: [
    { required: true, message: '请输入心率', trigger: 'blur' },
    { validator: validateHeartRate, trigger: 'blur' }
  ]
})

// 自定义验证方法
function validateBloodPressure(rule: any, value: number | null, callback: any) {
  if (value === null) {
    callback(new Error('请输入血压值'))
    return
  }

  const systolic = formData.bloodPressure.systolic
  const diastolic = formData.bloodPressure.diastolic

  if (systolic && diastolic && systolic <= diastolic) {
    callback(new Error('收缩压必须大于舒张压'))
  } else {
    callback()
  }
}

function validateBloodSugar(rule: any, value: number | null, callback: any) {
  if (value === null) {
    callback(new Error('请输入血糖值'))
    return
  }

  if (value < 2 || value > 20) {
    callback(new Error('血糖值应在2-20mmol/L之间'))
  } else {
    callback()
  }
}

function validateHeartRate(rule: any, value: number | null, callback: any) {
  if (value === null) {
    callback(new Error('请输入心率'))
    return
  }

  if (value < 40 || value > 200) {
    callback(new Error('心率应在40-200bpm之间'))
  } else {
    callback()
  }
}

// 提交状态
const isSubmitting = ref(false)
const showHealthWarning = ref(false)
const healthWarnings = ref<string[]>([])

// 健康状态评估
const healthStatus = computed(() => {
  const warnings: string[] = []

  // 血压评估
  if (formData.bloodPressure.systolic && formData.bloodPressure.diastolic) {
    if (formData.bloodPressure.systolic > 140 || formData.bloodPressure.diastolic > 90) {
      warnings.push(`高血压警告 (${formData.bloodPressure.systolic}/${formData.bloodPressure.diastolic} mmHg)`)
    } else if (formData.bloodPressure.systolic < 90 || formData.bloodPressure.diastolic < 60) {
      warnings.push(`低血压警告 (${formData.bloodPressure.systolic}/${formData.bloodPressure.diastolic} mmHg)`)
    }
  }

  // 血糖评估
  if (formData.bloodSugar.fasting) {
    if (formData.bloodSugar.fasting > 7.0) {
      warnings.push(`空腹血糖偏高 (${formData.bloodSugar.fasting} mmol/L)`)
    } else if (formData.bloodSugar.fasting < 3.9) {
      warnings.push(`空腹血糖偏低 (${formData.bloodSugar.fasting} mmol/L)`)
    }
  }

  // 心率评估
  if (formData.heartRate) {
    if (formData.heartRate > 100) {
      warnings.push(`心动过速 (${formData.heartRate} bpm)`)
    } else if (formData.heartRate < 60) {
      warnings.push(`心动过缓 (${formData.heartRate} bpm)`)
    }
  }

  return warnings
})

// 表单提交
const submitForm = () => {
  recordForm.value?.validate(async (valid) => {
    if (!valid) {
      ElMessage.error('请完善表单信息')
      return
    }

    isSubmitting.value = true

    try {
      // 模拟API调用
      await new Promise(resolve => setTimeout(resolve, 1000))

      // 检查健康状态
      if (healthStatus.value.length > 0) {
        healthWarnings.value = healthStatus.value
        showHealthWarning.value = true
      } else {
        ElMessage.success('健康数据记录成功')
        router.push('/healthdata/history')
      }
    } catch (error) {
      ElMessage.error('提交失败，请稍后重试')
      console.error('提交错误:', error)
    } finally {
      isSubmitting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  recordForm.value?.resetFields()
}

// 返回上一页
const handleBack = () => {
  router.go(-1)
}

// 紧急联系
const goToEmergency = () => {
  showHealthWarning.value = false
  router.push('/emergency')
}
</script>

<style scoped>
.health-record-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 20px;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title {
  margin: 0;
  font-size: 1.8rem;
  color: #303133;
}

.record-card {
  border-radius: 8px;
  margin-bottom: 20px;
}

.full-width {
  width: 100%;
}

.form-actions {
  margin-top: 30px;
  text-align: center;
}

.warning-list {
  margin: 10px 0 0 20px;
  padding: 0;
  color: #e6a23c;
}

.warning-list li {
  margin-bottom: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .title {
    font-size: 1.5rem;
  }

  :deep(.el-form-item__label) {
    width: 120px !important;
  }
}

@media (max-width: 480px) {
  .health-record-container {
    padding: 15px;
  }

  .title {
    font-size: 1.3rem;
  }

  :deep(.el-form-item__content) {
    margin-left: 0 !important;
  }

  :deep(.el-form-item__label) {
    text-align: left;
    margin-bottom: 8px;
  }
}
</style>