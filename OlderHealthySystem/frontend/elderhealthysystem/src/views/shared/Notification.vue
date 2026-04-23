<template>
  <div class="notification-container old-age-optimized">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">消息中心</h1>
      <div class="header-actions">
        <el-button
            type="primary"
            @click="markAllAsRead"
            :disabled="unreadCount === 0"
            size="large"
        >
          <el-icon><Check /></el-icon>
          全部已读
        </el-button>
        <el-button @click="refreshNotifications" size="large">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 通知概览 -->
    <div class="overview-section">
      <el-row :gutter="20">
        <el-col :xs="12" :sm="6">
          <div class="overview-item total">
            <div class="overview-icon">
              <el-icon><Bell /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ totalCount }}</div>
              <div class="overview-label">全部通知</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="overview-item unread">
            <div class="overview-icon">
              <el-icon><Message /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ unreadCount }}</div>
              <div class="overview-label">未读通知</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="overview-item important">
            <div class="overview-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ importantCount }}</div>
              <div class="overview-label">重要通知</div>
            </div>
          </div>
        </el-col>
        <el-col :xs="12" :sm="6">
          <div class="overview-item today">
            <div class="overview-icon">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="overview-content">
              <div class="overview-value">{{ todayCount }}</div>
              <div class="overview-label">今日通知</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 通知列表 -->
    <el-card class="notification-list-card">
      <template #header>
        <div class="list-header">
          <span class="list-title">通知列表</span>
          <div class="list-filters">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索通知内容"
                clearable
                size="large"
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
                size="large"
                style="width: 120px; margin-left: 10px"
            >
              <el-option label="全部" value="" />
              <el-option label="未读" value="unread" />
              <el-option label="已读" value="read" />
            </el-select>
          </div>
        </div>
      </template>

      <!-- 通知项 -->
      <div class="notification-list">
        <div
            v-for="notification in filteredNotifications"
            :key="notification.id"
            class="notification-item"
            :class="{ unread: !notification.read, important: notification.priority === 'important' }"
            @click="handleNotificationClick(notification)"
        >
          <div class="notification-status">
            <div class="status-dot" :class="{ unread: !notification.read }"></div>
          </div>

          <div class="notification-content">
            <div class="notification-header">
              <h3 class="notification-title">{{ notification.title }}</h3>
              <div class="notification-meta">
                <el-tag
                    :type="getTypeTag(notification.type)"
                    size="small"
                >
                  {{ getTypeText(notification.type) }}
                </el-tag>
                <span class="notification-time">{{ formatTime(notification.createTime) }}</span>
              </div>
            </div>

            <p class="notification-desc">{{ notification.content }}</p>

            <div class="notification-actions">
              <el-button
                  v-if="!notification.read"
                  type="success"
                  size="small"
                  @click.stop="markAsRead(notification.id)"
              >
                <el-icon><Check /></el-icon>
                标记已读
              </el-button>
              <el-button
                  type="danger"
                  size="small"
                  text
                  @click.stop="deleteNotification(notification.id)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredNotifications.length === 0" class="empty-state">
          <el-empty description="暂无通知" :image-size="100" />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  Message,
  Warning,
  Calendar,
  Check,
  Refresh,
  Search,
  Delete
} from '@element-plus/icons-vue'

// 响应式数据
const searchKeyword = ref('')
const filterStatus = ref('')

// 模拟通知数据
const notifications = ref([
  {
    id: 1,
    type: 'medication',
    title: '用药提醒',
    content: '您有新的用药需要按时服用：降压药 1片，请在08:00前服用',
    createTime: new Date().toISOString(),
    read: false,
    priority: 'important'
  },
  {
    id: 2,
    type: 'health',
    title: '健康预警',
    content: '您的血压数据异常，请及时关注并联系医生',
    createTime: new Date(Date.now() - 3600000).toISOString(),
    read: false,
    priority: 'important'
  },
  {
    id: 3,
    type: 'appointment',
    title: '预约提醒',
    content: '您明天上午10:00有心血管内科王医生的预约',
    createTime: new Date(Date.now() - 86400000).toISOString(),
    read: true,
    priority: 'normal'
  },
  {
    id: 4,
    type: 'system',
    title: '系统通知',
    content: '系统已完成维护更新，新增用药提醒功能',
    createTime: new Date(Date.now() - 172800000).toISOString(),
    read: true,
    priority: 'normal'
  }
])

// 计算属性
const totalCount = computed(() => notifications.value.length)

const unreadCount = computed(() => {
  return notifications.value.filter(n => !n.read).length
})

const importantCount = computed(() => {
  return notifications.value.filter(n => n.priority === 'important').length
})

const todayCount = computed(() => {
  const today = new Date().toDateString()
  return notifications.value.filter(n =>
      new Date(n.createTime).toDateString() === today
  ).length
})

const filteredNotifications = computed(() => {
  let filtered = notifications.value

  // 搜索筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(n =>
        n.title.toLowerCase().includes(keyword) ||
        n.content.toLowerCase().includes(keyword)
    )
  }

  // 状态筛选
  if (filterStatus.value) {
    if (filterStatus.value === 'unread') {
      filtered = filtered.filter(n => !n.read)
    } else if (filterStatus.value === 'read') {
      filtered = filtered.filter(n => n.read)
    }
  }

  // 按时间倒序排列
  return filtered.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
})

// 方法
const markAllAsRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有通知标记为已读吗？', '确认操作', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    notifications.value.forEach(n => { n.read = true })
    ElMessage.success('全部标记为已读')
  } catch (error) {
    // 用户取消
  }
}

const refreshNotifications = () => {
  ElMessage.success('刷新成功')
}

const markAsRead = (id) => {
  const notification = notifications.value.find(n => n.id === id)
  if (notification) {
    notification.read = true
    ElMessage.success('标记为已读')
  }
}

const deleteNotification = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个通知吗？', '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    notifications.value = notifications.value.filter(n => n.id !== id)
    ElMessage.success('删除成功')
  } catch {
    // 用户取消
  }
}

const handleNotificationClick = (notification) => {
  if (!notification.read) {
    markAsRead(notification.id)
  }
}

const handleSearchClear = () => {
  searchKeyword.value = ''
}

const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getTypeTag = (type) => {
  const tagMap = {
    system: 'info',
    medication: 'success',
    health: 'danger',
    appointment: 'warning'
  }
  return tagMap[type] || 'info'
}

const getTypeText = (type) => {
  const textMap = {
    system: '系统',
    medication: '用药',
    health: '健康',
    appointment: '预约'
  }
  return textMap[type] || '通知'
}

// 初始化
onMounted(() => {
  console.log('Notification component mounted')
})
</script>

<style scoped>
.notification-container.old-age-optimized {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-size: 16px;
  line-height: 1.6;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 20px;
}

.page-title {
  margin: 0;
  font-size: 28px;
  color: #303133;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 概览区域 */
.overview-section {
  margin-bottom: 30px;
}

.overview-item {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  height: 100%;
}

.overview-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.overview-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.overview-item.total .overview-icon {
  background: linear-gradient(135deg, #409EFF, #3375B9);
}

.overview-item.unread .overview-icon {
  background: linear-gradient(135deg, #E6A23C, #D19A2F);
}

.overview-item.important .overview-icon {
  background: linear-gradient(135deg, #F56C6C, #E65C5C);
}

.overview-item.today .overview-icon {
  background: linear-gradient(135deg, #67C23A, #5DAF34);
}

.overview-content {
  flex: 1;
}

.overview-value {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 5px;
}

.overview-item.total .overview-value {
  color: #409EFF;
}

.overview-item.unread .overview-value {
  color: #E6A23C;
}

.overview-item.important .overview-value {
  color: #F56C6C;
}

.overview-item.today .overview-value {
  color: #67C23A;
}

.overview-label {
  font-size: 14px;
  color: #606266;
}

/* 通知列表 */
.notification-list-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.list-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.list-filters {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-list {
  padding: 10px 0;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 15px;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item:hover {
  background-color: #f8f9fa;
}

.notification-item.unread {
  background-color: #fef6e6;
  border-left: 4px solid #E6A23C;
}

.notification-item.important {
  background-color: #fef0f0;
  border-left: 4px solid #F56C6C;
}

.notification-status {
  padding-top: 4px;
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #67C23A;
}

.status-dot.unread {
  background-color: #E6A23C;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

.notification-content {
  flex: 1;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
  flex-wrap: wrap;
  gap: 10px;
}

.notification-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.notification-item.unread .notification-title {
  color: #E6A23C;
}

.notification-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-time {
  font-size: 14px;
  color: #909399;
  white-space: nowrap;
}

.notification-desc {
  margin: 0 0 15px 0;
  color: #606266;
  line-height: 1.5;
  font-size: 15px;
}

.notification-actions {
  display: flex;
  gap: 10px;
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .notification-container.old-age-optimized {
    padding: 15px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }

  .page-title {
    font-size: 24px;
  }

  .list-header {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }

  .list-filters {
    flex-direction: column;
    width: 100%;
  }

  .list-filters .el-input,
  .list-filters .el-select {
    width: 100% !important;
    margin-left: 0 !important;
  }

  .notification-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .notification-meta {
    width: 100%;
    justify-content: space-between;
  }

  .overview-item {
    padding: 15px;
  }

  .overview-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }

  .overview-value {
    font-size: 28px;
  }
}

@media (max-width: 480px) {
  .notification-container.old-age-optimized {
    padding: 10px;
  }

  .page-title {
    font-size: 22px;
  }

  .notification-item {
    padding: 15px;
    flex-direction: column;
  }

  .notification-status {
    align-self: flex-start;
  }

  .overview-value {
    font-size: 24px;
  }

  .notification-title {
    font-size: 16px;
  }

  .notification-desc {
    font-size: 14px;
  }
}

/* 减少动画模式 */
@media (prefers-reduced-motion: reduce) {
  .overview-item,
  .notification-item {
    transition: none;
  }

  .overview-item:hover,
  .notification-item:hover {
    transform: none;
  }

  .status-dot {
    animation: none;
  }
}

/* 高对比度模式 */
@media (prefers-contrast: high) {
  .notification-container.old-age-optimized {
    background: white;
    color: black;
  }

  .notification-item {
    border: 2px solid #000;
  }

  .notification-item.unread {
    border-left: 4px solid #000;
    background: #ffff00;
  }
}

/* 确保可访问性 */
.notification-item:focus {
  outline: 2px solid #409EFF;
  outline-offset: 2px;
}

/* 大字体支持 */
@media (min-width: 1200px) {
  .notification-container.old-age-optimized {
    font-size: 18px;
  }

  .page-title {
    font-size: 32px;
  }

  .notification-title {
    font-size: 20px;
  }
}

/* 打印样式 */
@media print {
  .header-actions,
  .list-filters,
  .notification-actions {
    display: none !important;
  }

  .notification-container.old-age-optimized {
    background: white;
    padding: 0;
  }

  .notification-item {
    break-inside: avoid;
    page-break-inside: avoid;
  }
}
</style>