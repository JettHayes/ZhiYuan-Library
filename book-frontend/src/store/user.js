/**
 * 用户认证状态管理（Pinia 脚手架精简版）
 * 维护登录态、用户信息、角色判断与本地持久化
 */
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import request, { clearClientAuthStorage } from '@/utils/request'

function readInitialAuth() {
  try {
    const token = localStorage.getItem('token') || sessionStorage.getItem('token') || ''
    const raw = localStorage.getItem('userInfo') || sessionStorage.getItem('userInfo')
    return {
      token,
      userInfo: raw ? JSON.parse(raw) : {}
    }
  } catch {
    return { token: '', userInfo: {} }
  }
}

export const useUserStore = defineStore('user', () => {
  const initial = readInitialAuth()
  const token = ref(initial.token)
  const userInfo = ref(initial.userInfo)

  const isLoggedIn = computed(() => Boolean(token.value))
  const roleType = computed(() => userInfo.value?.roleType || '')

  /** 写入登录信息并按 remember 策略持久化（未传入 remember 时沿用当前存储介质） */
  function setUserInfo(data, remember) {
    const nextToken = data?.token || token.value
    const useLocal = typeof remember === 'boolean'
      ? remember
      : Boolean(localStorage.getItem('token') || !sessionStorage.getItem('token'))
    userInfo.value = { ...data, ...(nextToken ? { token: nextToken } : {}) }
    token.value = nextToken
    clearClientAuthStorage()
    const storage = useLocal ? localStorage : sessionStorage
    try {
      if (token.value) storage.setItem('token', token.value)
      storage.setItem('userInfo', JSON.stringify(userInfo.value))
    } catch {
      // 忽略存储受限异常
    }
  }

  /** 清空客户端登录态 */
  function clearUserInfo() {
    token.value = ''
    userInfo.value = {}
    clearClientAuthStorage()
  }

  /** 主动退出登录（通知后端吊销令牌，成功后再清空本地状态） */
  async function logout() {
    if (token.value) {
      await request.post('/auth/logout', null)
    }
    clearUserInfo()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    roleType,
    setUserInfo,
    clearUserInfo,
    logout
  }
})
