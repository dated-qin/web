import { defineStore } from 'pinia'
import { ref } from 'vue'
import { post, get, put } from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(Number(localStorage.getItem('role')) || 0)
  const userId = ref(null)
  const username = ref('')
  const realName = ref(localStorage.getItem('realName') || '')
  const phone = ref('')

  // 从 JWT token 解析 userId
  function parseUserId() {
    try {
      const payload = JSON.parse(atob(token.value.split('.')[1]))
      userId.value = Number(payload.sub)
    } catch (e) {
      userId.value = null
    }
  }
  if (token.value) parseUserId()

  // 登录
  async function login(loginData) {
    const res = await post('/user/login', loginData)
    token.value = res.data.token
    role.value = res.data.role
    realName.value = res.data.realName
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('role', res.data.role)
    localStorage.setItem('realName', res.data.realName)
    parseUserId()
    return res
  }

  // 注册
  async function register(registerData) {
    return await post('/user/register', registerData)
  }

  // 获取个人信息
  async function fetchUserInfo() {
    const res = await get('/user/info')
    username.value = res.data.username
    realName.value = res.data.realName
    phone.value = res.data.phone
    role.value = res.data.role
    return res.data
  }

  // 退出登录
  function logout() {
    token.value = ''
    role.value = 0
    userId.value = null
    username.value = ''
    realName.value = ''
    phone.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('realName')
  }

  // 检查是否已登录
  function isLoggedIn() {
    return !!token.value
  }

  // 是否为管理员
  function isAdmin() {
    return role.value === 1
  }

  return {
    token, role, userId, username, realName, phone,
    login, register, fetchUserInfo, logout, isLoggedIn, isAdmin
  }
})
