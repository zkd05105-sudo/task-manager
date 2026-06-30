import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getMe } from '@/api/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  // State
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  // Getters
  const isLoggedIn = computed(() => !!token.value)
  const isMentor = computed(() => user.value?.role === 'MENTOR')
  const isIntern = computed(() => user.value?.role === 'INTERN')
  const currentUser = computed(() => user.value)

  // 从 localStorage 恢复（页面刷新用）
  function loadFromStorage() {
    token.value = localStorage.getItem('token') || ''
    user.value = JSON.parse(localStorage.getItem('user') || 'null')
  }

  // 登录
  async function login(username, password) {
    const data = await loginApi(username, password)
    if (!data?.token || !data?.user) {
      throw new Error('登录返回数据异常，请稍后重试')
    }
    token.value = data.token
    user.value = data.user
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    return data
  }

  // 注册
  async function register(formData) {
    const data = await registerApi(formData)
    token.value = data.token
    user.value = data.user
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    router.push('/dashboard')
  }

  // 清除本地认证数据
  function clearAuth() {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  // 退出
  function logout() {
    clearAuth()
    router.push('/login')
  }

  // 获取当前用户信息
  async function fetchMe() {
    try {
      const data = await getMe()
      user.value = data
      localStorage.setItem('user', JSON.stringify(data))
    } catch {
      logout()
    }
  }

  return {
    token, user,
    isLoggedIn, isMentor, isIntern, currentUser,
    loadFromStorage, login, register, logout, clearAuth, fetchMe
  }
})

