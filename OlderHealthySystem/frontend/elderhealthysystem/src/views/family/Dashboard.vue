<template>
  <div class="family-dashboard">
    <h1>家属看护台</h1>
    <p>欢迎回来，{{ userName }}</p>
    <div class="quick-actions">
      <el-button type="primary" @click="$router.push('/family/members')">查看家人</el-button>
      <el-button @click="$router.push('/family/monitoring')">健康监测</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const userName = computed(() => userInfo.realName || userInfo.username || '家属')
</script>

<style scoped>
.family-dashboard {
  padding: 20px;
}
.quick-actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>