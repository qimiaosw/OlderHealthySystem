<template>
  <div class="main-layout">
    <!-- 整体布局容器 -->
    <el-container class="layout-container">
      <!-- 侧边栏 -->
      <el-aside
          :width="isCollapsed ? '64px' : '200px'"
          class="sidebar"
      >
        <!-- Logo区域 -->
        <div class="logo" @click="toggleCollapse">
          <div class="logo-icon">
            <el-icon><FirstAidKit /></el-icon>
          </div>
          <transition name="fade">
            <h2 v-show="!isCollapsed" class="logo-text">健康管理系统</h2>
          </transition>
        </div>

        <!-- 侧边菜单 -->
        <el-menu
            :default-active="activeMenu"
            :collapse="isCollapsed"
            :router="true"
            class="sidebar-menu"
            :collapse-transition="false"
        >
          <!-- 老人菜单 -->
          <template v-if="userRole === 'ELDERLY'">
            <el-menu-item index="/elderly/dashboard">
              <el-icon><Odometer /></el-icon>
              <template #title>仪表板</template>
            </el-menu-item>
            <el-menu-item index="/elderly/healthdata">
              <el-icon><Monitor /></el-icon>
              <template #title>健康数据</template>
            </el-menu-item>
            <el-menu-item index="/elderly/healthdata/history">
              <el-icon><Histogram /></el-icon>
              <template #title>数据历史</template>
            </el-menu-item>
            <el-menu-item index="/elderly/healthdata/record">
              <el-icon><Edit /></el-icon>
              <template #title>记录数据</template>
            </el-menu-item>
            <el-menu-item index="/elderly/medication">
              <el-icon><FirstAidKit /></el-icon>
              <template #title>用药管理</template>
            </el-menu-item>
            <el-menu-item index="/elderly/medication/list">
              <el-icon><List /></el-icon>
              <template #title>用药列表</template>
            </el-menu-item>
            <el-menu-item index="/elderly/medication/reminder">
              <el-icon><Bell /></el-icon>
              <template #title>用药提醒</template>
            </el-menu-item>
            <el-menu-item index="/elderly/appointment">
              <el-icon><Calendar /></el-icon>
              <template #title>预约管理</template>
            </el-menu-item>
            <el-menu-item index="/elderly/report">
              <el-icon><Document /></el-icon>
              <template #title>健康报告</template>
            </el-menu-item>
          </template>

          <!-- 医生菜单 -->
          <template v-if="userRole === 'DOCTOR'">
            <el-menu-item index="/doctor/dashboard">
              <el-icon><Odometer /></el-icon>
              <template #title>工作台</template>
            </el-menu-item>
            <el-menu-item index="/doctor/patients">
              <el-icon><User /></el-icon>
              <template #title>患者管理</template>
            </el-menu-item>
            <el-menu-item index="/doctor/schedule">
              <el-icon><Calendar /></el-icon>
              <template #title>日程安排</template>
            </el-menu-item>
            <el-menu-item index="/doctor/reports">
              <el-icon><Document /></el-icon>
              <template #title>报告查看</template>
            </el-menu-item>
          </template>

          <!-- 家属菜单 -->
          <template v-if="userRole === 'FAMILY'">
            <el-menu-item index="/family/dashboard">
              <el-icon><Odometer /></el-icon>
              <template #title>看护台</template>
            </el-menu-item>
            <el-menu-item index="/family/members">
              <el-icon><User /></el-icon>
              <template #title>家庭成员</template>
            </el-menu-item>
            <el-menu-item index="/family/monitoring">
              <el-icon><Monitor /></el-icon>
              <template #title>健康监测</template>
            </el-menu-item>
          </template>

          <!-- 分隔线 -->
          <el-divider v-if="userRole" />

          <!-- 公共菜单 -->
          <el-menu-item :index="profileRoute">
            <el-icon><User /></el-icon>
            <template #title>个人资料</template>
          </el-menu-item>
          <el-menu-item :index="notificationRoute">
            <el-icon><Bell /></el-icon>
            <template #title>消息通知</template>
          </el-menu-item>
        </el-menu>

        <!-- 折叠按钮 -->
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon>
            <Expand v-if="isCollapsed" />
            <Fold v-else />
          </el-icon>
        </div>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="header">
          <div class="header-content">
            <!-- 面包屑 -->
            <div class="breadcrumb">
              <el-breadcrumb separator="/">
                <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
                  <router-link v-if="item.path" :to="item.path">
                    {{ item.title }}
                  </router-link>
                  <span v-else>{{ item.title }}</span>
                </el-breadcrumb-item>
              </el-breadcrumb>
            </div>

            <!-- 右侧功能区 -->
            <div class="header-right">
              <!-- 搜索框 -->
              <div class="search-box">
                <el-input
                    v-model="searchKeyword"
                    placeholder="搜索..."
                    :prefix-icon="Search"
                    size="small"
                    @keyup.enter="handleSearch"
                />
              </div>

              <!-- 消息通知 -->
              <el-badge :value="unreadCount" :max="99" class="notification-badge">
                <el-button
                    :icon="Bell"
                    circle
                    plain
                    @click="goToNotification"
                />
              </el-badge>

              <!-- 用户信息 -->
              <el-dropdown @command="handleUserCommand">
                <div class="user-dropdown">
                  <el-avatar
                      :size="36"
                      :src="userAvatar"
                      class="user-avatar"
                  >
                    {{ userName.charAt(0) }}
                  </el-avatar>
                  <div class="user-info">
                    <div class="user-name">{{ userName }}</div>
                    <div class="user-role">{{ roleText }}</div>
                  </div>
                  <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">
                      <el-icon><User /></el-icon>个人资料
                    </el-dropdown-item>
                    <el-dropdown-item command="settings">
                      <el-icon><Setting /></el-icon>系统设置
                    </el-dropdown-item>
                    <el-dropdown-item divided command="help">
                      <el-icon><QuestionFilled /></el-icon>帮助中心
                    </el-dropdown-item>
                    <el-dropdown-item command="logout">
                      <el-icon><SwitchButton /></el-icon>退出登录
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <!-- 主内容区域 - 关键修复部分 -->
        <el-main class="main-content">
          <!-- 修复：router-view 添加 key 属性 -->
          <router-view v-slot="{ Component, route }">
            <transition name="fade-transform" mode="out-in">
              <!-- 关键修复：添加 :key="route.fullPath" 强制组件重新渲染 -->
              <component
                  :is="Component"
                  :key="route.fullPath"
              />
            </transition>
          </router-view>
        </el-main>

        <!-- 页脚 -->
        <el-footer class="footer" height="auto">
          <div class="footer-content">
            <p>© 2025 老年人健康管理系统 | 关爱老人健康，共享美好生活</p>
            <p>如有问题，请联系管理员：admin@elderlyhealth.com</p>
          </div>
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import {
  Odometer,
  Monitor,
  FirstAidKit,
  Calendar,
  Document,
  User,
  Bell,
  ArrowDown,
  SwitchButton,
  Setting,
  QuestionFilled,
  Search,
  Expand,
  Fold,
  Edit,
  List,
  Histogram
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 状态
const isCollapsed = ref(false)
const searchKeyword = ref('')
const unreadCount = ref(3) // 模拟未读消息数
const componentKey = ref(0) // 添加组件key，用于强制刷新

// 计算属性
const userInfo = computed(() => {
  try {
    return JSON.parse(localStorage.getItem('userInfo') || '{}')
  } catch {
    return {}
  }
})

const userRole = computed(() => localStorage.getItem('userRole') || userInfo.value.role || 'ELDERLY')
const userName = computed(() => userInfo.value.realName || userInfo.value.username || '用户')
const userAvatar = computed(() => userInfo.value.avatar || '')

// 角色文本
const roleText = computed(() => {
  const roleMap = {
    'ELDERLY': '老人',
    'DOCTOR': '医生',
    'FAMILY': '家属'
  }
  return roleMap[userRole.value] || '用户'
})

// 当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 面包屑导航
const breadcrumbs = computed(() => {
  const matched = route.matched
  const crumbs = []

  matched.forEach(item => {
    if (item.meta && item.meta.title) {
      crumbs.push({
        path: item.path,
        title: item.meta.title.replace(' - 老年人健康管理系统', '')
      })
    }
  })

  return crumbs
})

// 个人资料和通知的路由
const profileRoute = computed(() => {
  return `/${userRole.value.toLowerCase()}/profile`
})

const notificationRoute = computed(() => {
  return `/${userRole.value.toLowerCase()}/notification`
})

// 方法
const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    ElMessage.info(`搜索: ${searchKeyword.value}`)
    // 这里可以添加实际的搜索逻辑
  }
}

const goToNotification = () => {
  router.push(notificationRoute.value)
}

const goToProfile = () => {
  router.push(profileRoute.value)
}

// 强制刷新组件
const forceRefresh = () => {
  componentKey.value += 1
  console.log('强制刷新组件，key:', componentKey.value)
}

const handleUserCommand = (command) => {
  switch (command) {
    case 'profile':
      goToProfile()
      break
    case 'settings':
      ElMessage.info('系统设置功能开发中')
      break
    case 'help':
      ElMessage.info('帮助中心功能开发中')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 清除本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('userRole')
    localStorage.removeItem('rememberedUsername')

    // 跳转到登录页
    router.push('/login')

    ElMessage.success('退出登录成功')

  } catch (error) {
    // 用户取消
  }
}

// 监听路由变化
watch(
    () => route.path,
    (newPath, oldPath) => {
      console.log('路由变化:', oldPath, '->', newPath)

      // 确保DOM更新后执行
      nextTick(() => {
        // 检查主内容区域是否正常显示
        const mainContent = document.querySelector('.main-content')
        if (mainContent) {
          console.log('主内容区域存在')
        } else {
          console.error('主内容区域不存在！')
        }
      })
    },
    { immediate: true }
)

// 监听角色变化
watch(
    () => userRole.value,
    (newRole) => {
      console.log('用户角色变化:', newRole)
    }
)

// 生命周期
onMounted(() => {
  console.log('MainLayout 已加载，用户角色:', userRole.value)
  console.log('当前路由:', route.path)
  console.log('用户信息:', userInfo.value)
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
  width: 100vw;
  overflow: hidden;
}

.layout-container {
  height: 100%;
}

/* 侧边栏样式 */
.sidebar {
  background: linear-gradient(180deg, #304156 0%, #263445 100%);
  color: #fff;
  transition: width 0.3s ease;
  position: relative;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
  gap: 12px;
}

.logo:hover {
  background: rgba(255, 255, 255, 0.05);
}

.logo-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: #1890ff;
  border-radius: 6px;
}

.logo-icon .el-icon {
  color: white;
  font-size: 20px;
}

.logo-text {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: white;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 侧边菜单样式 */
.sidebar-menu {
  border-right: none;
  background: transparent;
  height: calc(100vh - 120px);
  overflow-y: auto;
  overflow-x: hidden;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 200px;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  margin: 4px 0;
  border-radius: 0 25px 25px 0;
  color: rgba(255, 255, 255, 0.8);
  transition: all 0.3s;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.sidebar-menu .el-menu-item.is-active {
  background: #1890ff;
  color: #fff;
  border-right: 3px solid #52c41a;
}

.sidebar-menu .el-icon {
  font-size: 20px;
  margin-right: 12px;
}

/* 折叠按钮 */
.collapse-btn {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.1);
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

.collapse-btn .el-icon {
  color: rgba(255, 255, 255, 0.8);
  font-size: 20px;
}

/* 顶部导航栏 */
.header {
  height: 60px;
  background: white;
  border-bottom: 1px solid #e8e8e8;
  padding: 0 20px;
  display: flex;
  align-items: center;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.breadcrumb {
  flex: 1;
}

.breadcrumb .el-breadcrumb__inner a,
.breadcrumb .el-breadcrumb__inner.is-link {
  font-weight: normal;
  color: #666;
}

.breadcrumb .el-breadcrumb__inner a:hover {
  color: #1890ff;
}

.breadcrumb .el-breadcrumb__item:last-child .el-breadcrumb__inner {
  color: #1890ff;
  font-weight: 500;
}

/* 右侧功能区 */
.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.search-box {
  width: 200px;
}

.notification-badge {
  margin-right: 8px;
}

/* 用户下拉菜单 */
.user-dropdown {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: #f5f5f5;
}

.user-avatar {
  background: #1890ff;
  color: white;
  font-weight: bold;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  line-height: 1.2;
}

.user-role {
  font-size: 12px;
  color: #999;
  line-height: 1.2;
}

.dropdown-icon {
  color: #999;
  font-size: 12px;
}

/* 主内容区域 - 修复空白问题 */
.main-content {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
  overflow-y: auto;
  position: relative;
}

/* 添加加载提示 */
.main-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

.main-content.loading::before {
  content: '加载中...';
  opacity: 1;
  color: #666;
  font-size: 16px;
}

/* 页脚 */
.footer {
  background: white;
  border-top: 1px solid #e8e8e8;
  padding: 15px 20px;
  text-align: center;
}

.footer-content {
  color: #999;
  font-size: 12px;
  line-height: 1.6;
}

.footer-content p {
  margin: 4px 0;
}

/* 动画效果 - 增强过渡效果 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s cubic-bezier(0.55, 0.085, 0.68, 0.53);
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

/* 滚动条样式 */
.sidebar-menu::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 0 !important;
  }

  .logo-text {
    display: none;
  }

  .search-box {
    display: none;
  }

  .user-info {
    display: none;
  }

  .dropdown-icon {
    display: none;
  }

  .main-content {
    padding: 10px;
  }
}

/* 调试样式 - 确保组件有内容 */
.main-content > * {
  min-height: 200px; /* 确保有最小高度 */
}

/* 确保路由组件有内容 */
.main-content .router-view-container {
  min-height: 400px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
}
</style>