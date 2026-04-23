import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

// 公共页面（不需要登录）
const Login = () => import('@/views/auth/Login.vue')
const Register = () => import('@/views/auth/Register.vue')
const NotFound = () => import('@/views/auth/404.vue')

// 老人页面
const ElderlyDashboard = () => import('@/views/elderly/Dashboard.vue')
const ElderlyAppointment = () => import('@/views/elderly/Appointment.vue')
const ElderlyHealthdata = () => import('@/views/elderly/Healthdata.vue')
const ElderlyHealthDataHistory = () => import('@/views/elderly/healthData-History.vue')
const ElderlyHealthDataRecord = () => import('@/views/elderly/healthData-Record.vue')
const ElderlyMedication = () => import('@/views/elderly/Medication.vue')
const ElderlyMedicationList = () => import('@/views/elderly/Mediciation-List.vue')
const ElderlyMedicationReminder = () => import('@/views/elderly/Mediciation-Reminder.vue')
const ElderlyReport = () => import('@/views/elderly/Report.vue')

// 医生页面
const DoctorPatients = () => import('@/views/doctor/Patients.vue')
const DoctorReports = () => import('@/views/doctor/Reports.vue')
const DoctorSchedule = () => import('@/views/doctor/Schedule.vue')

// 家属页面
const FamilyMembers = () => import('@/views/family/Members.vue')
const FamilyMonitoring = () => import('@/views/family/Monitoring.vue')

// 共享页面
const Notification = () => import('@/views/shared/Notification.vue')
const Profile = () => import('@/views/shared/Profile.vue')

// 布局组件
const MainLayout = () => import('@/layouts/MainLayout.vue')

const routes = [
    // 🔵 公共路由（不需要登录）
    {
        path: '/login',
        name: 'Login',
        component: Login,
        meta: {
            title: '登录',
            requiresAuth: false,
            keepAlive: false
        }
    },
    {
        path: '/register',
        name: 'Register',
        component: Register,
        meta: {
            title: '注册',
            requiresAuth: false,
            keepAlive: false
        }
    },
    {
        path: '/404',
        name: 'NotFound',
        component: NotFound,
        meta: {
            title: '页面不存在',
            requiresAuth: false,
            keepAlive: false
        }
    },

    // 根路径重定向
    {
        path: '/',
        redirect: '/login'
    },

    // 🟢 老人路由（ELDERLY角色）
    {
        path: '/elderly',
        component: MainLayout,
        meta: {
            title: '老人首页',
            requiresAuth: true,
            roles: ['ELDERLY']
        },
        children: [
            // 仪表板
            {
                path: 'dashboard',
                name: 'ElderlyDashboard',
                component: ElderlyDashboard,
                meta: {
                    title: '仪表板',
                    keepAlive: true
                }
            },
            // 预约管理
            {
                path: 'appointment',
                name: 'ElderlyAppointment',
                component: ElderlyAppointment,
                meta: {
                    title: '预约管理',
                    keepAlive: true
                }
            },
            // 健康数据相关
            {
                path: 'healthdata',
                name: 'ElderlyHealthdata',
                component: ElderlyHealthdata,
                meta: {
                    title: '健康数据',
                    keepAlive: true
                }
            },
            {
                path: 'healthdata/history',
                name: 'ElderlyHealthDataHistory',
                component: ElderlyHealthDataHistory,
                meta: {
                    title: '数据历史',
                    keepAlive: true
                }
            },
            {
                path: 'healthdata/record',
                name: 'ElderlyHealthDataRecord',
                component: ElderlyHealthDataRecord,
                meta: {
                    title: '记录数据',
                    keepAlive: true
                }
            },
            // 用药管理相关
            {
                path: 'medication',
                name: 'ElderlyMedication',
                component: ElderlyMedication,
                meta: {
                    title: '用药管理',
                    keepAlive: true
                }
            },
            {
                path: 'medication/list',
                name: 'ElderlyMedicationList',
                component: ElderlyMedicationList,
                meta: {
                    title: '用药列表',
                    keepAlive: true
                }
            },
            {
                path: 'medication/reminder',
                name: 'ElderlyMedicationReminder',
                component: ElderlyMedicationReminder,
                meta: {
                    title: '用药提醒',
                    keepAlive: true
                }
            },
            // 健康报告
            {
                path: 'report',
                name: 'ElderlyReport',
                component: ElderlyReport,
                meta: {
                    title: '健康报告',
                    keepAlive: true
                }
            },
            // 共享功能
            {
                path: 'notification',
                name: 'ElderlyNotification',
                component: Notification,
                meta: {
                    title: '消息通知',
                    keepAlive: true
                }
            },
            {
                path: 'profile',
                name: 'ElderlyProfile',
                component: Profile,
                meta: {
                    title: '个人资料',
                    keepAlive: true
                }
            },
            // 默认子路由重定向
            {
                path: '',
                redirect: '/elderly/dashboard'
            }
        ]
    },

    // 🩺 医生路由（DOCTOR角色）
    {
        path: '/doctor',
        component: MainLayout,
        meta: {
            title: '医生首页',
            requiresAuth: true,
            roles: ['DOCTOR']
        },
        children: [
            // 仪表板（医生版）
            {
                path: 'dashboard',
                name: 'DoctorDashboard',
                component: () => import('@/views/doctor/Dashboard.vue'), // 可能需要单独创建
                meta: {
                    title: '工作台',
                    keepAlive: true
                }
            },
            // 患者管理
            {
                path: 'patients',
                name: 'DoctorPatients',
                component: DoctorPatients,
                meta: {
                    title: '患者管理',
                    keepAlive: true
                }
            },
            // 报告查看
            {
                path: 'reports',
                name: 'DoctorReports',
                component: DoctorReports,
                meta: {
                    title: '报告查看',
                    keepAlive: true
                }
            },
            // 日程安排
            {
                path: 'schedule',
                name: 'DoctorSchedule',
                component: DoctorSchedule,
                meta: {
                    title: '日程安排',
                    keepAlive: true
                }
            },
            // 共享功能
            {
                path: 'notification',
                name: 'DoctorNotification',
                component: Notification,
                meta: {
                    title: '消息通知',
                    keepAlive: true
                }
            },
            {
                path: 'profile',
                name: 'DoctorProfile',
                component: Profile,
                meta: {
                    title: '个人资料',
                    keepAlive: true
                }
            },
            // 默认子路由重定向
            {
                path: '',
                redirect: '/doctor/dashboard'
            }
        ]
    },

    // 👨‍👩‍👧 家属路由（FAMILY角色）
    {
        path: '/family',
        component: MainLayout,
        meta: {
            title: '家属首页',
            requiresAuth: true,
            roles: ['FAMILY']
        },
        children: [
            // 仪表板（家属版）
            {
                path: 'dashboard',
                name: 'FamilyDashboard',
                component: () => import('@/views/family/Dashboard.vue'), // 可能需要单独创建
                meta: {
                    title: '看护台',
                    keepAlive: true
                }
            },
            // 家庭成员
            {
                path: 'members',
                name: 'FamilyMembers',
                component: FamilyMembers,
                meta: {
                    title: '家庭成员',
                    keepAlive: true
                }
            },
            // 健康监测
            {
                path: 'monitoring',
                name: 'FamilyMonitoring',
                component: FamilyMonitoring,
                meta: {
                    title: '健康监测',
                    keepAlive: true
                }
            },
            // 共享功能
            {
                path: 'notification',
                name: 'FamilyNotification',
                component: Notification,
                meta: {
                    title: '消息通知',
                    keepAlive: true
                }
            },
            {
                path: 'profile',
                name: 'FamilyProfile',
                component: Profile,
                meta: {
                    title: '个人资料',
                    keepAlive: true
                }
            },
            // 默认子路由重定向
            {
                path: '',
                redirect: '/family/dashboard'
            }
        ]
    },

    // 404 页面 - 放在最后
    {
        path: '/:pathMatch(.*)*',
        redirect: '/404'
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes,
    // 路由切换时滚动到顶部
    scrollBehavior(to, from, savedPosition) {
        if (savedPosition) {
            return savedPosition
        } else {
            return { top: 0 }
        }
    }
})

// 🔐 路由守卫
router.beforeEach((to, from, next) => {
    console.log('路由切换:', from.path, '->', to.path)

    // 设置页面标题
    if (to.meta.title) {
        document.title = `${to.meta.title} - 老年人健康管理系统`
    }

    // 获取用户信息
    const token = localStorage.getItem('token')
    const userInfoStr = localStorage.getItem('userInfo')
    let userRole = ''
    let userInfo = {}

    try {
        if (userInfoStr) {
            userInfo = JSON.parse(userInfoStr)
            userRole = userInfo.role || localStorage.getItem('userRole') || ''
        }
    } catch (error) {
        console.error('解析用户信息失败:', error)
        // 清除无效的用户信息
        localStorage.removeItem('userInfo')
        localStorage.removeItem('token')
        localStorage.removeItem('userRole')
    }

    // 1. 检查是否需要登录
    if (to.meta.requiresAuth && !token) {
        console.log('需要登录，跳转到登录页')
        next({
            path: '/login',
            query: { redirect: to.fullPath }
        })
        return
    }

    // 2. 已登录用户访问登录/注册页，跳转到首页
    if (token && (to.path === '/login' || to.path === '/register')) {
        console.log('已登录用户访问登录页，跳转到首页')
        const defaultRoute = getDefaultRoute(userRole)
        next(defaultRoute)
        return
    }

    // 3. 检查角色权限
    if (to.meta.roles && to.meta.roles.length > 0) {
        if (!userRole || !to.meta.roles.includes(userRole)) {
            console.warn(`用户角色${userRole}无权访问${to.path}`)
            ElMessage.warning('您没有权限访问此页面')

            const defaultRoute = getDefaultRoute(userRole)
            if (defaultRoute) {
                next(defaultRoute)
            } else {
                // 没有默认路由，跳转到登录页
                next('/login')
            }
            return
        }
    }

    // 4. 特殊处理：访问角色根路径
    if (to.path === '/elderly' || to.path === '/doctor' || to.path === '/family') {
        const defaultRoute = getDefaultRoute(userRole)
        if (defaultRoute) {
            next(defaultRoute)
            return
        }
    }

    // 5. 允许访问
    next()
})

// 路由后置钩子
router.afterEach((to, from) => {
    console.log('路由切换完成')
    // 可以在这里添加页面统计等
})

// 路由错误处理
router.onError((error) => {
    console.error('路由错误:', error)
    const pattern = /Loading chunk (\w)+ failed/g
    const isChunkLoadFailed = error.message.match(pattern)
    if (isChunkLoadFailed) {
        // 重新加载页面
        location.reload()
    }
})

// 🔧 工具函数：根据角色获取默认路由
function getDefaultRoute(role) {
    const routeMap = {
        'ELDERLY': '/elderly/dashboard',
        'DOCTOR': '/doctor/dashboard',
        'FAMILY': '/family/dashboard'
    }
    return routeMap[role] || '/login'
}

// 导出路由实例
export default router