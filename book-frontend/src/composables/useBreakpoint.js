import { computed, readonly, ref } from 'vue'

const MOBILE_QUERY = '(max-width: 767.98px)'
const TABLET_QUERY = '(min-width: 768px) and (max-width: 1279.98px)'
const DESKTOP_QUERY = '(min-width: 1280px)'
const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'

// 模块级单例状态，避免多组件重复注册 matchMedia 监听器
const isMobileState = ref(false)
const isTabletState = ref(false)
const isDesktopState = ref(true)
const prefersReducedMotionState = ref(false)

let initialized = false

function bindMediaQuery(query, stateRef) {
  const mql = window.matchMedia(query)
  stateRef.value = mql.matches

  const handler = event => {
    stateRef.value = event.matches
  }

  if (typeof mql.addEventListener === 'function') {
    mql.addEventListener('change', handler)
  } else if (typeof mql.addListener === 'function') {
    mql.addListener(handler)
  }
}

function initBreakpointListeners() {
  if (initialized || typeof window === 'undefined' || typeof window.matchMedia !== 'function') {
    return
  }
  initialized = true

  bindMediaQuery(MOBILE_QUERY, isMobileState)
  bindMediaQuery(TABLET_QUERY, isTabletState)
  bindMediaQuery(DESKTOP_QUERY, isDesktopState)
  bindMediaQuery(REDUCED_MOTION_QUERY, prefersReducedMotionState)
}

const currentState = computed(() => {
  if (isMobileState.value) return 'mobile'
  if (isTabletState.value) return 'tablet'
  return 'desktop'
})

const readonlyIsMobile = readonly(isMobileState)
const readonlyIsTablet = readonly(isTabletState)
const readonlyIsDesktop = readonly(isDesktopState)
const readonlyPrefersReducedMotion = readonly(prefersReducedMotionState)

/**
 * 响应式断点与减弱动效偏好（全局共享单例 matchMedia 监听）
 * - isMobile:  < 768px
 * - isTablet:  768px - 1279px
 * - isDesktop: >= 1280px
 */
export function useBreakpoint() {
  initBreakpointListeners()

  return {
    isMobile: readonlyIsMobile,
    isTablet: readonlyIsTablet,
    isDesktop: readonlyIsDesktop,
    current: currentState,
    prefersReducedMotion: readonlyPrefersReducedMotion
  }
}
