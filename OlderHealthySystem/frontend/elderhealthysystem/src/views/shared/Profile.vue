<!-- src/views/shared/Profile-debug.vue -->
<template>
  <div style="padding: 20px;">
    <h1 style="color: red;">个人资料（调试版）</h1>
    <button @click="testClick">测试点击</button>
    <div>{{ message }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const message = ref('组件加载成功！')

const testClick = () => {
  message.value = '点击：' + new Date().toLocaleString()
  alert('点击成功！')
}
</script>