import { ElMessage } from 'element-plus'

const AUTH_PATHS = new Set(['/login', '/register', '/forget'])

/** 后台和登录页贴近顶部；前台避开悬浮导航或移动顶栏 */
export function resolveToastOffset(
  pathname = typeof window !== 'undefined' ? window.location.pathname : '/',
  width = typeof window !== 'undefined' ? window.innerWidth : 1280
) {
  if (pathname.startsWith('/back') || AUTH_PATHS.has(pathname)) {
    return 20
  }
  return width <= 767.98 ? 68 : 84
}

/** 路由切换后，把已经显示的提示条挪到当前页面该在的高度 */
export function syncVisibleToastOffset() {
  if (typeof document === 'undefined') return
  const offset = resolveToastOffset()
  let top = offset
  document.querySelectorAll('.el-message').forEach((el) => {
    el.style.top = `${top}px`
    top += el.getBoundingClientRect().height + 16
  })
}

const BASE_OPTIONS = Object.freeze({
  customClass: 'app-toast',
  grouping: true,
  placement: 'top'
})

const TYPE_OPTIONS = Object.freeze({
  success: { duration: 1800, showClose: false },
  info: { duration: 2000, showClose: false },
  warning: { duration: 2600, showClose: true },
  error: { duration: 3000, showClose: true }
})

function normalizeOptions(input, type) {
  if (input && typeof input === 'object' && !Array.isArray(input)) {
    return { ...input, type: input.type || type }
  }
  return { message: input, type }
}

function show(input, type) {
  const options = normalizeOptions(input, type)
  const resolvedType = options.type || type || 'info'
  return ElMessage({
    ...BASE_OPTIONS,
    ...(TYPE_OPTIONS[resolvedType] || TYPE_OPTIONS.info),
    ...options,
    offset: options.offset ?? resolveToastOffset(),
    customClass: ['app-toast', options.customClass].filter(Boolean).join(' ')
  })
}

const TECHNICAL_MESSAGE = /^(Request failed with status code \d+|Network Error|timeout of .+ exceeded|canceled|AbortError)$/i

function pickUserMessage(value) {
  if (typeof value !== 'string') return ''
  const text = value.trim()
  if (!text || TECHNICAL_MESSAGE.test(text)) return ''
  return text
}

/** 优先取后端或请求层已经整理好的中文原因，过滤 axios 英文兜底 */
export function getErrorMessage(error, fallback = '操作失败，请稍后重试') {
  if (typeof error === 'string') {
    return pickUserMessage(error) || fallback
  }

  return pickUserMessage(error?.message)
    || pickUserMessage(error?.data?.msg)
    || pickUserMessage(error?.response?.data?.msg)
    || fallback
}

export const toast = Object.assign(
  (input) => show(input, typeof input === 'object' ? input?.type : 'info'),
  {
    success: (input) => show(input, 'success'),
    warning: (input) => show(input, 'warning'),
    info: (input) => show(input, 'info'),
    error: (input) => show(input, 'error'),
    closeAll: () => ElMessage.closeAll()
  }
)

export default toast
