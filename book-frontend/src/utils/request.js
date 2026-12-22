/**
 * 封装的 Axios 请求工具（脚手架精简版）
 * 统一处理 /api 前缀、JWT token 注入、标准 Result<T> 解包、401 清理与轻提示
 */
import axios from 'axios'
import toast from '@/utils/toast'
import { logWarn } from '@/utils/consoleLog'

const rawBase = import.meta.env.VITE_BASE_API
const baseURL = (typeof rawBase === 'string' ? rawBase.trim() : '') || '/api'

const service = axios.create({
  baseURL,
  withCredentials: true,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

/** 读取本地缓存的访问令牌 */
export function getStoredToken() {
  try {
    return localStorage.getItem('token') || sessionStorage.getItem('token') || ''
  } catch {
    return ''
  }
}

/** 清理客户端登录态缓存 */
export function clearClientAuthStorage() {
  try {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
  } catch {
    // 忽略存储受限异常
  }
}

// 请求拦截器：自动附加 token 请求头
service.interceptors.request.use(config => {
  const token = getStoredToken()
  if (token && !config.skipAuth) {
    config.headers = config.headers || {}
    config.headers.token = token
  }
  return config
})

// 响应拦截器：解包后端 Result<T> 并统一处理 401 与业务失败
service.interceptors.response.use(
  response => {
    const res = response.data
    const config = response.config || {}
    if (res && typeof res === 'object' && 'code' in res) {
      if (String(res.code) === '200') {
        if (config.successMsg) toast.success(config.successMsg)
        return res.data
      }
      if (String(res.code) === '401') {
        clearClientAuthStorage()
        window.dispatchEvent(new CustomEvent('auth-expired'))
      }
      const message = res.msg || '操作失败，请稍后重试'
      if (config.showDefaultMsg !== false) toast.error(message)
      return Promise.reject(new Error(message))
    }
    return res
  },
  error => {
    const config = error?.config || {}
    const status = error?.response?.status
    if (status === 401) {
      clearClientAuthStorage()
      window.dispatchEvent(new CustomEvent('auth-expired'))
    }
    const message = error?.response?.data?.msg || (status ? `请求失败 (${status})` : '网络连接异常，请检查后端服务')
    logWarn('【请求异常】', { url: config.url, status, message })
    if (config.showDefaultMsg !== false) toast.error(message)
    return Promise.reject(new Error(message))
  }
)

export default {
  get(url, params, config = {}) {
    return service.get(url, { params, ...config })
  },
  post(url, data, config = {}) {
    return service.post(url, data, config)
  },
  put(url, data, config = {}) {
    return service.put(url, data, config)
  },
  delete(url, config = {}) {
    return service.delete(url, config)
  }
}
