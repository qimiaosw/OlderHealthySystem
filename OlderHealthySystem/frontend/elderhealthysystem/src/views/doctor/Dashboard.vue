<template>
  <div class="doctor-dashboard">
    <h1>医生工作台</h1>
    <p>欢迎回来，医生 {{ userName }}</p>
    <div class="quick-actions">
      <el-button type="primary" @click="$router.push('/doctor/patients')">查看患者</el-button>
      <el-button @click="$router.push('/doctor/schedule')">日程安排</el-button>
      <el-button @click="$router.push('/doctor/reports')">查看报告</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userName = computed(() => userInfo.realName || userInfo.username || '医生')
</script>

<style scoped>
.doctor-dashboard {
  padding: 20px;
}
.quick-actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>