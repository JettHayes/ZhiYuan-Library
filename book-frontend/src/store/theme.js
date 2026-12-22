import { defineStore } from 'pinia'
import { computed, nextTick, onScopeDispose, ref } from 'vue'

const STORAGE_KEY = 'theme-preference'
const SYSTEM_DARK_QUERY = '(prefers-color-scheme: dark)'
const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'
const THEMES = ['light', 'dark', 'system']

function readStoredPreference() {
  try {
    return localStorage.getItem(STORAGE_KEY)
  } catch {
    return null
  }
}

function writeStoredPreference(value) {
  try {
    localStorage.setItem(STORAGE_KEY, value)
  } catch {
    // 忽略隐私模式或存储受限异常
  }
}

export const useThemeStore = defineStore('theme', () => {
  const getInitialPreference = () => {
    const saved = readStoredPreference()
    return THEMES.includes(saved) ? saved : 'system'
  }

  const getSystemTheme = () => (
    window.matchMedia?.(SYSTEM_DARK_QUERY).matches ? 'dark' : 'light'
  )

  const themePreference = ref(getInitialPreference())
  const systemTheme = ref(getSystemTheme())
  const theme = computed(() => (themePreference.value === 'system' ? systemTheme.value : themePreference.value))
  const isDark = computed(() => theme.value === 'dark')

  const applyTheme = value => {
    const root = document.documentElement
    root.setAttribute('data-theme', value)
    root.classList.toggle('dark', value === 'dark')
    root.style.colorScheme = value

    const metaThemeColor = document.querySelector('meta[name="theme-color"]')
    if (metaThemeColor) {
      metaThemeColor.content = value === 'dark' ? '#0A1020' : '#EEF4FF'
    }
  }

  // 配色瞬时切换，不再逐元素过渡（逐元素 transition 在重页面会掉帧、卡顿）。
  // 用浏览器原生 View Transition 给整页包一层交叉淡化：它只对切换前后两张整页快照
  // 做一次 GPU cross-fade，开销与页面元素数量无关，图书网格 / 首页等重页面也不卡。
  // 不支持该 API、页面处于后台不可见状态或用户偏好减少动效时，直接瞬时换配色。
  const runThemeTransition = value => {
    const prefersReducedMotion = window.matchMedia?.(REDUCED_MOTION_QUERY).matches

    if (
      prefersReducedMotion ||
      document.visibilityState !== 'visible' ||
      typeof document.startViewTransition !== 'function'
    ) {
      applyTheme(value)
      return
    }

    document.startViewTransition(() => {
      applyTheme(value)
      return nextTick()
    })
  }

  const setThemePreference = value => {
    if (!THEMES.includes(value)) return
    const previousTheme = theme.value
    themePreference.value = value
    writeStoredPreference(value)
    const nextTheme = theme.value

    if (nextTheme === previousTheme) {
      applyTheme(nextTheme)
      return
    }

    runThemeTransition(nextTheme)
  }

  const toggleTheme = () => {
    setThemePreference(isDark.value ? 'light' : 'dark')
  }

  const mediaQuery = window.matchMedia?.(SYSTEM_DARK_QUERY)
  const handleSystemThemeChange = event => {
    const previousTheme = theme.value
    systemTheme.value = event.matches ? 'dark' : 'light'
    if (themePreference.value === 'system') {
      const nextTheme = theme.value

      if (nextTheme === previousTheme) {
        applyTheme(nextTheme)
        return
      }

      runThemeTransition(nextTheme)
    }
  }

  mediaQuery?.addEventListener?.('change', handleSystemThemeChange)
  applyTheme(theme.value)

  onScopeDispose(() => {
    mediaQuery?.removeEventListener?.('change', handleSystemThemeChange)
  })

  return { themePreference, theme, isDark, setThemePreference, toggleTheme }
})
