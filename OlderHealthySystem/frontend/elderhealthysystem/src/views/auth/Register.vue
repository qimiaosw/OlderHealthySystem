<template>
  <div class="register-container old-age-optimized">
    <!-- 背景设计 -->
    <div class="register-bg">
      <div class="register-left">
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

    <!-- 注册表单 -->
    <div class="register-form-container">
      <el-card class="register-card" shadow="hover">
        <template #header>
          <div class="register-header">
            <h2 class="register-title">用户注册</h2>
            <p class="register-subtitle">创建您的账户，开启健康管理之旅</p>
          </div>
        </template>

        <el-form
            :model="registerForm"
            :rules="registerRules"
            ref="registerFormRef"
            class="register-form"
            size="large"
            label-width="120px"
        >
          <!-- 角色选择 -->
          <el-form-item label="注册身份" prop="role">
            <el-radio-group v-model="registerForm.role" class="role-radio-group">
              <el-radio label="ELDERLY" size="large">老年人</el-radio>
              <el-radio label="FAMILY" size="large">家属</el-radio>
              <el-radio label="DOCTOR" size="large">医生</el-radio>
            </el-radio-group>
          </el-form-item>

          <!-- 通用字段 -->
          <el-form-item label="用户名" prop="username">
            <el-input
                v-model="registerForm.username"
                placeholder="请设置用户名（3-20字符）"
                :prefix-icon="User"
                class="register-input"
            />
          </el-form-item>

          <el-form-item label="手机号" prop="phone">
            <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                :prefix-icon="Phone"
                class="register-input"
                maxlength="11"
                show-word-limit
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请设置密码（6-20字符，包含字母和数字）"
                show-password
                :prefix-icon="Lock"
                class="register-input"
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                show-password
                :prefix-icon="Lock"
                class="register-input"
            />
          </el-form-item>

          <!-- 老年人特有字段 -->
          <template v-if="registerForm.role === 'ELDERLY'">
            <el-form-item label="姓名" prop="name">
              <el-input
                  v-model="registerForm.name"
                  placeholder="请输入真实姓名"
                  :prefix-icon="Avatar"
                  class="register-input"
              />
            </el-form-item>

            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="registerForm.gender">
                <el-radio label="MALE">男</el-radio>
                <el-radio label="FEMALE">女</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="出生日期" prop="birthDate">
              <el-date-picker
                  v-model="registerForm.birthDate"
                  type="date"
                  placeholder="请选择出生日期"
                  class="register-date"
                  value-format="YYYY-MM-DD"
                  :max-date="new Date()"
              />
            </el-form-item>

            <el-form-item label="身份证号" prop="idCard">
              <el-input
                  v-model="registerForm.idCard"
                  placeholder="请输入身份证号"
                  :prefix-icon="DocumentChecked"
                  class="register-input"
                  maxlength="18"
                  show-word-limit
              />
            </el-form-item>
          </template>

          <!-- 家属特有字段 -->
          <template v-if="registerForm.role === 'FAMILY'">
            <el-form-item label="姓名" prop="name">
              <el-input
                  v-model="registerForm.name"
                  placeholder="请输入真实姓名"
                  :prefix-icon="Avatar"
                  class="register-input"
              />
            </el-form-item>

            <el-form-item label="与老人关系" prop="relationship">
              <el-select v-model="registerForm.relationship" placeholder="请选择与老人的关系" class="register-select">
                <el-option label="子女" value="CHILD" />
                <el-option label="配偶" value="SPOUSE" />
                <el-option label="父母" value="PARENT" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>

            <el-form-item label="关联老人ID" prop="elderlyId">
              <el-input
                  v-model="registerForm.elderlyId"
                  placeholder="请输入要关联的老人用户ID"
                  :prefix-icon="Link"
                  class="register-input"
              />
            </el-form-item>
          </template>

          <!-- 医生特有字段 -->
          <template v-if="registerForm.role === 'DOCTOR'">
            <el-form-item label="姓名" prop="name">
              <el-input
                  v-model="registerForm.name"
                  placeholder="请输入真实姓名"
                  :prefix-icon="Avatar"
                  class="register-input"
              />
            </el-form-item>

            <el-form-item label="医院" prop="hospital">
              <el-input
                  v-model="registerForm.hospital"
                  placeholder="请输入医院名称"

                  class="register-input"
              />
            </el-form-item>

            <el-form-item label="科室" prop="department">
              <el-input
                  v-model="registerForm.department"
                  placeholder="请输入科室名称"
                  :prefix-icon="OfficeBuilding"
                  class="register-input"
              />
            </el-form-item>

            <el-form-item label="职称" prop="title">
              <el-select v-model="registerForm.title" placeholder="请选择职称" class="register-select">
                <el-option label="住院医师" value="RESIDENT" />
                <el-option label="主治医师" value="ATTENDING" />
                <el-option label="副主任医师" value="ASSOCIATE" />
                <el-option label="主任医师" value="CHIEF" />
              </el-select>
            </el-form-item>
          </template>

          <!-- 验证码 -->
          <el-form-item label="验证码" prop="verificationCode">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-input
                    v-model="registerForm.verificationCode"
                    placeholder="请输入验证码"

                    class="register-input"
                    maxlength="6"
                    show-word-limit
                />
              </el-col>
              <el-col :span="8">
                <el-button
                    type="primary"
                    plain
                    class="send-code-btn"
                    :disabled="countdown > 0"
                    @click="sendVerificationCode"
                >
                  {{ countdown > 0 ? `${countdown}秒后重发` : '发送验证码' }}
                </el-button>
              </el-col>
            </el-row>
          </el-form-item>

          <!-- 同意协议 -->
          <el-form-item>
            <el-checkbox v-model="registerForm.agreedToTerms" size="large">
              我已阅读并同意
              <el-button type="text" @click.stop="showTerms">《用户服务协议》</el-button>
              和
              <el-button type="text" @click.stop="showPrivacy">《隐私政策》</el-button>
            </el-checkbox>
          </el-form-item>

          <!-- 注册按钮 -->
          <el-form-item>
            <el-button
                type="primary"
                size="large"
                :loading="loading"
                @click="handleRegister"
                class="register-btn"
            >
              立即注册
            </el-button>
            <div class="register-tip">
              已有账号？<el-button type="text" @click="goToLogin">立即登录</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 协议弹窗 -->
    <el-dialog
        v-model="termsDialogVisible"
        title="用户服务协议"
        width="70%"
        :before-close="handleDialogClose"
    >
      <div class="terms-content">
        <h3>用户服务协议</h3>
        <p>欢迎使用老年人健康管理系统，在您注册前，请仔细阅读本协议条款。</p>
        <!-- 协议内容简化版 -->
        <div class="terms-text">
          <p>1. 注册条件：您必须年满18周岁，具有完全民事行为能力。</p>
          <p>2. 用户信息：您应当提供真实、准确、完整的个人资料。</p>
          <p>3. 账号安全：您应妥善保管账号密码，不得转借他人使用。</p>
          <p>4. 服务内容：我们提供健康数据监测、用药提醒等服务。</p>
          <p>5. 隐私保护：我们重视您的隐私，将依法保护您的个人信息。</p>
          <p>6. 协议变更：我们有权在必要时修改本协议条款。</p>
          <p>7. 法律适用：本协议适用中华人民共和国法律。</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleDialogClose">我已阅读</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog
        v-model="privacyDialogVisible"
        title="隐私政策"
        width="70%"
        :before-close="handleDialogClose"
    >
      <div class="terms-content">
        <h3>隐私政策</h3>
        <p>保护您的隐私是我们的责任，本政策说明了我们如何收集和使用您的信息。</p>
        <!-- 隐私政策简化版 -->
        <div class="terms-text">
          <p>1. 信息收集：我们收集您提供的个人信息以及使用服务产生的信息。</p>
          <p>2. 信息使用：用于提供服务、改进服务质量、保障账号安全等。</p>
          <p>3. 信息共享：未经您同意，我们不会向第三方共享您的个人信息。</p>
          <p>4. 信息保护：我们采取技术措施保护您的信息安全。</p>
          <p>5. Cookie使用：我们使用Cookie优化您的使用体验。</p>
          <p>6. 未成年人保护：我们不收集未成年人的个人信息。</p>
          <p>7. 政策变更：我们可能会更新本隐私政策。</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleDialogClose">我已阅读</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import {
  User, Lock, Phone, Avatar, DocumentChecked,
  Link, OfficeBuilding,
  Monitor, FirstAidKit, Calendar, Document
} from '@element-plus/icons-vue'
import {ElMessage} from "element-plus";

export default {
  name: 'Register',
  computed: {
    OfficeBuilding() {
      return OfficeBuilding
    },
    Avatar() {
      return Avatar
    },
    Link() {
      return Link
    },
    DocumentChecked() {
      return DocumentChecked
    }
  },
  components: {
    User,
    Lock,
    Phone,
    Avatar,
    DocumentChecked,
    Link,

    OfficeBuilding,

    Monitor,
    FirstAidKit,
    Calendar,
    Document
  },
  setup() {
    const router = useRouter()
    const registerFormRef = ref(null)
    const loading = ref(false)
    const countdown = ref(0)
    const termsDialogVisible = ref(false)
    const privacyDialogVisible = ref(false)

    // 注册表单
    const registerForm = reactive({
      role: 'ELDERLY', // 默认选择老年人
      username: '',
      phone: '',
      password: '',
      confirmPassword: '',
      // 通用字段
      name: '',
      // 老年人字段
      gender: 'MALE',
      birthDate: '',
      idCard: '',
      // 家属字段
      relationship: '',
      elderlyId: '',
      // 医生字段
      hospital: '',
      department: '',
      title: '',
      // 其他
      verificationCode: '',
      agreedToTerms: false
    })

    // 表单验证规则
    const registerRules = {
      role: [
        { required: true, message: '请选择注册身份', trigger: 'change' }
      ],
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度应为3-20个字符', trigger: 'blur' }
      ],
      phone: [
        { required: true, message: '请输入手机号', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度应为6-20个字符', trigger: 'blur' },
        { pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{6,20}$/, message: '密码必须包含字母和数字', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== registerForm.password) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ],
      name: [
        { required: true, message: '请输入姓名', trigger: 'blur' }
      ],
      gender: [
        { required: true, message: '请选择性别', trigger: 'change' }
      ],
      birthDate: [
        { required: true, message: '请选择出生日期', trigger: 'change' }
      ],
      idCard: [
        { required: true, message: '请输入身份证号', trigger: 'blur' },
        { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/, message: '请输入正确的身份证号格式', trigger: 'blur' }
      ],
      relationship: [
        { required: true, message: '请选择与老人关系', trigger: 'change' }
      ],
      elderlyId: [
        { required: true, message: '请输入关联老人ID', trigger: 'blur' }
      ],
      hospital: [
        { required: true, message: '请输入医院名称', trigger: 'blur' }
      ],
      department: [
        { required: true, message: '请输入科室名称', trigger: 'blur' }
      ],
      title: [
        { required: true, message: '请选择职称', trigger: 'change' }
      ],
      verificationCode: [
        { required: true, message: '请输入验证码', trigger: 'blur' },
        { pattern: /^\d{6}$/, message: '请输入6位数字验证码', trigger: 'blur' }
      ],
      agreedToTerms: [
        {
          validator: (rule, value, callback) => {
            if (!value) {
              callback(new Error('请阅读并同意用户服务协议和隐私政策'))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }
      ]
    }

    // 发送验证码
    const sendVerificationCode = () => {
      // 验证手机号
      registerFormRef.value.validateField('phone', (errorMsg) => {
        if (!errorMsg) {
          // 开始倒计时
          countdown.value = 60
          const timer = setInterval(() => {
            countdown.value--
            if (countdown.value <= 0) {
              clearInterval(timer)
            }
          }, 1000)

          // 调用发送验证码API
          // 这里使用模拟数据，实际应替换为真实API调用
          console.log('发送验证码到手机号:', registerForm.phone)

          /* 实际API调用示例：
          axios.post('/api/send-verification-code', {
            phone: registerForm.phone
          }).then(res => {
            ElMessage.success('验证码已发送')
          }).catch(err => {
            ElMessage.error('发送失败，请稍后重试')
            clearInterval(timer)
            countdown.value = 0
          })
          */
        }
      })
    }

    // 处理注册
    const handleRegister = () => {
      registerFormRef.value.validate((valid) => {
        if (valid) {
          loading.value = true

          // 准备注册数据
          const registerData = { ...registerForm }
          // 删除不必要的字段
          delete registerData.confirmPassword
          delete registerData.agreedToTerms

          console.log('注册数据:', registerData)

          // 模拟注册成功
          setTimeout(() => {
            loading.value = false
            // 注册成功后跳转到登录页
            router.push('/login')
            // 显示成功提示
            console.log('注册成功，请登录')
            axios.post('/api/register', registerData)
              .then(res => {
                loading.value = false
                if (res.data.success) {
                  ElMessage.success('注册成功，请登录')
                  router.push('/login')
                } else {
                  ElMessage.error(res.data.message || '注册失败，请稍后重试')
                }
              })
              .catch(err => {
                loading.value = false
                ElMessage.error('注册失败，请稍后重试')
              })

          }, 1500)
        }
      })
    }

    // 跳转到登录页
    const goToLogin = () => {
      router.push('/login')
    }

    // 显示协议
    const showTerms = () => {
      termsDialogVisible.value = true
    }

    // 显示隐私政策
    const showPrivacy = () => {
      privacyDialogVisible.value = true
    }

    // 关闭弹窗
    const handleDialogClose = () => {
      termsDialogVisible.value = false
      privacyDialogVisible.value = false
    }

    return {
      registerFormRef,
      registerForm,
      registerRules,
      loading,
      countdown,
      termsDialogVisible,
      privacyDialogVisible,
      sendVerificationCode,
      handleRegister,
      goToLogin,
      showTerms,
      showPrivacy,
      handleDialogClose
    }
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  position: relative;
}

.register-bg {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  z-index: 0;
}

.register-left {
  position: absolute;
  left: 5%;
  top: 50%;
  transform: translateY(-50%);
  color: white;
  max-width: 400px;
  z-index: 1;
}

.system-info .system-title {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  font-weight: bold;
}

.system-info .system-subtitle {
  font-size: 1.2rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.feature-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 0.8rem;
}

.feature-item .el-icon {
  font-size: 1.5rem;
}

.register-form-container {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 500px;
  padding: 2rem;
}

.register-card {
  border-radius: 12px;
  overflow: hidden;
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.register-header {
  text-align: center;
  margin-bottom: 1rem;
}

.register-title {
  font-size: 1.8rem;
  color: #333;
  margin-bottom: 0.5rem;
}

.register-subtitle {
  font-size: 1rem;
  color: #666;
}

.register-form {
  padding: 0 2rem 2rem;
}

.register-input,
.register-select,
.register-date {
  width: 100%;
}

.role-radio-group {
  display: flex;
  gap: 1rem;
}

.send-code-btn {
  width: 100%;
}

.register-btn {
  width: 100%;
  padding: 0.8rem;
  font-size: 1.1rem;
}

.register-tip {
  text-align: center;
  margin-top: 1rem;
  color: #666;
}

.terms-content {
  max-height: 400px;
  overflow-y: auto;
}

.terms-text p {
  margin-bottom: 0.8rem;
  text-align: justify;
  line-height: 1.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-bg {
    display: none; /* 移动端隐藏背景 */
  }

  .register-left {
    display: none;
  }

  .register-form-container {
    padding: 1rem;
  }

  .register-card {
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }

  .role-radio-group {
    flex-direction: column;
    gap: 0.5rem;
  }
}

/* 适配老年人的大字体和高对比度设计 */
.old-age-optimized {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.old-age-optimized .el-form-item__label {
  font-size: 1rem;
  font-weight: 500;
}

.old-age-optimized .el-input__inner,
.old-age-optimized .el-select__input,
.old-age-optimized .el-radio,
.old-age-optimized .el-checkbox,
.old-age-optimized .el-button {
  font-size: 1rem;
}

.old-age-optimized .el-input__prefix {
  left: 0.75rem;
}

.old-age-optimized .el-input__inner {
  padding-left: 2.5rem;
  padding-right: 1rem;
  height: 2.5rem;
  line-height: 2.5rem;
}
</style>