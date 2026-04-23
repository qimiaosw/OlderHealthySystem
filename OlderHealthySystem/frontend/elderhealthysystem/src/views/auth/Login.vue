<template>
  <div class="login-container old-age-optimized">
    <!-- 背景设计 -->
    <div class="login-bg">
      <div class="login-left">
        <div class="system-info">
          <h1 class="system-title">老年人健康管理系统</h1>
          <p class="system-subtitle">关爱老人健康，从科学管理开始</p>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon><Monitor /></el-icon>
              <span>健康数据监测</span>
            </div>
            <div class="feature-item">
              <el-icon><FirstAidKit /></el-icon>
              <span>用药提醒管理</span>
            </div>
            <div class="feature-item">
              <el-icon><Calendar /></el-icon>
              <span>医生在线预约</span>
            </div>
            <div class="feature-item">
              <el-icon><Document /></el-icon>
              <span>健康报告生成</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 登录表单 -->
    <div class="login-form-container">
      <el-card class="login-card" shadow="hover">
        <template #header>
          <div class="login-header">
            <h2 class="login-title">用户登录</h2>
            <p class="login-subtitle">欢迎回来，请登录您的账户</p>
          </div>
        </template>

        <!-- 网络状态提示 -->
        <div v-if="networkError" class="network-error">
          <el-alert
              title="网络连接异常"
              type="warning"
              description="当前无法连接服务器，请检查网络连接"
              show-icon
              :closable="false"
          />
        </div>

        <el-form
            :model="loginForm"
            :rules="loginRules"
            ref="loginFormRef"
            class="login-form"
            size="large"
        >
          <!-- 用户名/手机号输入 -->
          <el-form-item prop="username">
            <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名或手机号"
                :prefix-icon="User"
                class="login-input"
                @keyup.enter="handleLogin"
            />
          </el-form-item>

          <!-- 密码输入 -->
          <el-form-item prop="password">
            <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                show-password
                :prefix-icon="Lock"
                class="login-input"
                @keyup.enter="handleLogin"
            />
          </el-form-item>

          <!-- 角色选择 -->
          <el-form-item prop="role">
            <div class="role-selection">
              <label class="role-label">登录身份：</label>
              <el-radio-group v-model="loginForm.role" class="role-radio-group">
                <el-radio label="ELDERLY" size="large">老年人</el-radio>
                <el-radio label="FAMILY" size="large">家属</el-radio>
                <el-radio label="DOCTOR" size="large">医生</el-radio>
              </el-radio-group>
            </div>
          </el-form-item>

          <!-- 记住我 & 忘记密码 -->
          <div class="login-options">
            <el-checkbox v-model="loginForm.rememberMe" size="large">
              记住我
            </el-checkbox>
            <el-button link type="primary" @click="handleForgetPassword" size="large">
              忘记密码？
            </el-button>
          </div>

          <!-- 登录按钮 -->
          <el-form-item>
            <el-button
                type="primary"
                size="large"
                :loading="loading"
                @click="handleLogin"
                class="login-btn"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 注册引导 -->
        <div class="register-guide">
          <span>还没有账号？</span>
          <el-button link type="primary" @click="$router.push('/register')">
            立即注册
          </el-button>
        </div>

        <!-- 演示账号提示 -->
        <div class="demo-accounts" v-if="showDemoAccounts">
          <el-divider>演示账号</el-divider>
          <div class="account-list">
            <div class="account-item" v-for="account in demoAccounts" :key="account.role">
              <span class="account-role">{{ account.role }}：</span>
              <span class="account-info">{{ account.username }}/{{ account.password }}</span>
              <el-button link size="small" @click="fillDemoAccount(account)">
                一键填充
              </el-button>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User,
  Lock,
  Monitor,
  FirstAidKit,
  Calendar,
  Document
} from '@element-plus/icons-vue'
import { login as apiLogin } from '@/api/user'

const router = useRouter()
const route = useRoute()

// 响应式数据
const loginFormRef = ref()
const loading = ref(false)
const networkError = ref(false)
const showDemoAccounts = ref(true) // 始终显示演示账号

// 登录表单数据
const loginForm = reactive({
  username: '',
  password: '',
  role: 'ELDERLY',
  rememberMe: false
})

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名或手机号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择登录身份', trigger: 'change' }
  ]
}

// 演示账号数据
const demoAccounts = ref([
  { role: '老人', username: 'zhangsan', password: '123456', roleType: 'ELDERLY' },
  { role: '家属', username: 'wangwu', password: '123456', roleType: 'FAMILY' },
  { role: '医生', username: 'dr_li', password: '123456', roleType: 'DOCTOR' },
  { role: '测试', username: 'test', password: '123456', roleType: 'ELDERLY' }
])

// 主登录方法
const handleLogin = async () => {
  if (!loginFormRef.value) return

  // 表单验证
  try {
    await loginFormRef.value.validate()
  } catch (error) {
    ElMessage.warning('请完善登录信息')
    return
  }

  loading.value = true
  networkError.value = false

  try {
    // 调用登录API
    const response = await apiLogin(loginForm.username, loginForm.password)

    console.log('登录响应:', response) // 调试用

    if (response.code === 200) {
      // 登录成功
      await handleLoginSuccess(response.data)
    } else {
      ElMessage.error(response.msg || '登录失败')
    }
  } catch (error) {
    console.error('登录错误:', error)

    // 更详细的错误处理
    if (error.response) {
      // 服务器响应了错误状态码
      if (error.response.status === 401) {
        ElMessage.error('用户名或密码错误')
      } else if (error.response.status === 404) {
        networkError.value = true
        ElMessage.error('服务器接口不存在，请检查后端是否启动')
      } else {
        ElMessage.error(`服务器错误: ${error.response.status}`)
      }
    } else if (error.request) {
      // 请求发送了但没有收到响应
      networkError.value = true
      ElMessage.error('无法连接到服务器，请检查：\n1. 后端服务是否启动\n2. 网络连接是否正常\n3. 端口8080是否被占用')
    } else {
      // 请求配置出错
      ElMessage.error('请求配置错误: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

// 登录成功处理
const handleLoginSuccess = async (userData) => {
  // 存储用户信息
  const userInfo = {
    id: userData.id,
    username: userData.username,
    realName: userData.realName,
    role: userData.role,
    phone: userData.phone,
    email: userData.email,
    avatar: userData.avatar
  }

  localStorage.setItem('token', 'user-token-' + Date.now())
  localStorage.setItem('userInfo', JSON.stringify(userInfo))
  localStorage.setItem('userRole', loginForm.role)

  // 记住我功能
  if (loginForm.rememberMe) {
    localStorage.setItem('rememberedUsername', loginForm.username)
  } else {
    localStorage.removeItem('rememberedUsername')
  }

  ElMessage.success('登录成功！')

  // 根据角色跳转到不同页面
  const redirectPath = route.query.redirect || getDefaultRoute(loginForm.role)
  await router.push(redirectPath)
}

// 根据角色获取默认路由
const getDefaultRoute = (role) => {
  const routes = {
    'ELDERLY': '/elderly/dashboard',
    'FAMILY': '/family/dashboard',
    'DOCTOR': '/doctor/dashboard'
  }
  return routes[role] || '/dashboard'
}

// 填充演示账号
const fillDemoAccount = (account) => {
  loginForm.username = account.username
  loginForm.password = account.password
  loginForm.role = account.roleType
  ElMessage.success(`已填充${account.role}账号信息`)
}

// 忘记密码处理
const handleForgetPassword = async () => {
  try {
    await ElMessageBox.confirm(
        '忘记密码功能将引导您到密码重置页面，是否继续？',
        '忘记密码',
        {
          confirmButtonText: '前往重置',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )
    router.push('/forgot-password')
  } catch {
    // 用户取消
  }
}

// 监听回车键
const handleKeyPress = (event) => {
  if (event.key === 'Enter' && !loading.value) {
    handleLogin()
  }
}

// 检查是否有记住的账号
const checkRememberedAccount = () => {
  const rememberedUsername = localStorage.getItem('rememberedUsername')
  if (rememberedUsername) {
    loginForm.username = rememberedUsername
    loginForm.rememberMe = true
  }
}

// 生命周期
onMounted(() => {
  document.addEventListener('keypress', handleKeyPress)
  checkRememberedAccount()
})

onUnmounted(() => {
  document.removeEventListener('keypress', handleKeyPress)
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
  'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.old-age-optimized {
  font-size: 16px;
}

.login-bg {
  flex: 1;
  background: url('@/assets/IMG_8545.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
  display: none;
}

.login-bg::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
}

.login-left {
  position: relative;
  z-index: 2;
  color: white;
  padding: 60px 40px;
  height: 100%;
  display: flex;
  align-items: center;
}

.system-info {
  max-width: 500px;
}

.system-title {
  font-size: 36px;
  font-weight: 600;
  margin-bottom: 16px;
  line-height: 1.3;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.system-subtitle {
  font-size: 18px;
  margin-bottom: 40px;
  opacity: 0.9;
  line-height: 1.6;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 16px;
}

.feature-item .el-icon {
  font-size: 20px;
  color: #ffd700;
}

.login-form-container {
  width: 100%;
  max-width: 450px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  background: white;
}

.login-card {
  width: 100%;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.login-card :deep(.el-card__header) {
  padding: 40px 40px 20px;
  border-bottom: none;
  text-align: center;
}

.login-header {
  margin-bottom: 10px;
}

.login-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.login-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.network-error {
  margin: 0 40px 20px;
}

.login-form {
  padding: 0 40px;
}

.login-input :deep(.el-input__wrapper) {
  padding: 12px 16px;
  height: 48px;
}

.login-input :deep(.el-input__inner) {
  font-size: 16px;
}

.role-selection {
  width: 100%;
}

.role-label {
  display: block;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.role-radio-group {
  width: 100%;
  display: flex;
  gap: 20px;
}

.role-radio-group :deep(.el-radio) {
  margin-right: 0;
  flex: 1;
}

.role-radio-group :deep(.el-radio__label) {
  font-size: 14px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 20px 0;
}

.login-options :deep(.el-checkbox__label) {
  font-size: 14px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
}

.register-guide {
  text-align: center;
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
  margin-top: 20px;
  font-size: 14px;
  color: #606266;
}

.demo-accounts {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.demo-accounts :deep(.el-divider__text) {
  font-size: 12px;
  color: #909399;
}

.account-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.account-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  font-size: 12px;
}

.account-role {
  font-weight: 500;
  color: #303133;
  min-width: 50px;
}

.account-info {
  flex: 1;
  color: #606266;
  margin: 0 8px;
  font-family: monospace;
}

/* 响应式设计 */
@media (min-width: 768px) {
  .login-bg {
    display: block;
  }

  .login-form-container {
    width: 450px;
  }
}

@media (max-width: 767px) {
  .login-container {
    background: white;
  }

  .login-form-container {
    max-width: 100%;
    padding: 10px;
  }

  .login-form {
    padding: 0 20px;
  }

  .login-card :deep(.el-card__header) {
    padding: 30px 20px 15px;
  }

  .system-title {
    font-size: 24px;
  }

  .role-radio-group {
    flex-direction: column;
    gap: 12px;
  }

  .network-error {
    margin: 0 20px 15px;
  }
}

/* 老年人优化样式 */
.old-age-optimized .login-input :deep(.el-input__inner) {
  font-size: 18px;
}

.old-age-optimized .login-btn {
  height: 52px;
  font-size: 18px;
}

.old-age-optimized .role-radio-group :deep(.el-radio__label) {
  font-size: 16px;
}
</style>