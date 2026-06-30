import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

function isLoginRequest(config) {
  return config?.url?.includes('/auth/login')
}

function getServerMessage(error) {
  return error?.response?.data?.message || ''
}

// 请求拦截器：自动携带 JWT
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理错误 + 解包 data
request.interceptors.response.use(
  (response) => {
    const res = response.data
    const loginRequest = isLoginRequest(response.config)

    // 后端业务错误（code !== 200）必须继续向调用方抛出，登录页需要自己结束 loading 并展示提示
    if (res?.code !== 200) {
      const message = res?.message || '请求失败'
      if (!loginRequest) {
        ElMessage.error(message)
      }
      return Promise.reject(new Error(message))
    }

    // 解包：调用方直接拿到 res.data
    return res.data
  },
  (error) => {
    const status = error.response?.status
    const loginRequest = isLoginRequest(error.config || error.response?.config)
    let message = getServerMessage(error)

    if (status === 400) {
      message = message || (loginRequest ? '用户名或密码错误，请重新输入' : '请求参数有误')
      if (!loginRequest) ElMessage.error(message)
    } else if (status === 401) {
      if (loginRequest) {
        message = message || '用户名或密码错误，请重新输入'
      } else {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        if (router.currentRoute.value.path !== '/login') {
          router.push('/login')
        }
        message = '登录已过期，请重新登录'
        ElMessage.error(message)
      }
    } else if (status === 403) {
      message = message || '无权限执行该操作'
      if (!loginRequest) ElMessage.error(message)
    } else if (status >= 500) {
      message = message || '服务器内部错误'
      if (!loginRequest) ElMessage.error(message)
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时，请检查网络'
      if (!loginRequest) ElMessage.error(message)
    } else if (!status) {
      message = '网络错误，请检查后端是否启动'
      if (!loginRequest) ElMessage.error(message)
    } else {
      message = message || '请求失败'
      if (!loginRequest) ElMessage.error(message)
    }

    return Promise.reject(new Error(message || '请求失败'))
  }
)

export default request

