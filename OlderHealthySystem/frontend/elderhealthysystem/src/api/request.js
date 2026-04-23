// src/api/request.js
import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const request = axios.create({
  baseURL: 'http://localhost:8080/api', // 后端API地址
  timeout: 15000, // 15秒超时
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
    config => {
      // 从localStorage获取token
      const token = localStorage.getItem('token')
      if (token) {
        config.headers.Authorization = token
      }

      // 如果是GET请求，确保params正确传递
      if (config.method === 'get' || config.method === 'GET') {
        config.params = config.params || {}
      }

      return config
    },
    error => {
      console.error('请求配置错误:', error)
      return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    response => {
      // 直接返回后端的数据结构
      return response.data
    },
    error => {
      console.error('API请求错误:', error)

      if (error.code === 'ECONNABORTED') {
        ElMessage.error('请求超时，请检查网络连接')
      } else if (error.response) {
        // 服务器返回了错误状态码
        const status = error.response.status
        const data = error.response.data

        switch (status) {
          case 400:
            ElMessage.error(data.message || '请求参数错误')
            break
          case 401:
            ElMessage.error('未授权，请重新登录')
            localStorage.removeItem('token')
            localStorage.removeItem('userInfo')
            window.location.href = '/login'
            break
          case 403:
            ElMessage.error('权限不足，无法访问')
            break
          case 404:
            ElMessage.error('请求的资源不存在')
            break
          case 500:
            ElMessage.error('服务器内部错误')
            break
          default:
            ElMessage.error(data.message || `请求失败: ${status}`)
        }
      } else if (error.request) {
        // 请求已发送但没有收到响应
        ElMessage.error('无法连接到服务器，请检查：\n1. 后端服务是否启动\n2. 网络连接是否正常')
      } else {
        // 请求配置出错
        ElMessage.error('请求配置错误: ' + error.message)
      }

      return Promise.reject(error)
    }
)

export default request