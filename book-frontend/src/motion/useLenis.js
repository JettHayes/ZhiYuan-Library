import Lenis from 'lenis'
import { routeMotion } from './routeTransition'
import { gsap } from './gsap'

const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'
const POPUP_HIDDEN_CLASS = 'el-popup-parent--hidden'
const PREVENT_SELECTOR = '.el-popper, .el-dialog, .el-drawer, .el-select-dropdown, [data-lenis-prevent]'

let lenis = null
let tick = null
let bodyObserver = null

function syncPopupScrollLock() {
  if (!lenis || typeof document === 'undefined') return
  if (document.body.classList.contains(POPUP_HIDDEN_CLASS)) {
    lenis.stop()
  } else {
    lenis.start()
  }
}

/**
 * Lenis 只为主动回顶、翻页提供平滑过渡。滚轮和触控直接使用原生滚动。
 * 减弱动效偏好下静默跳过并返回 null
 */
export function startLenis() {
  if (typeof window === 'undefined') return null
  if (lenis || window.matchMedia?.(REDUCED_MOTION_QUERY).matches) return lenis

  lenis = new Lenis({
    autoRaf: false,
    smoothWheel: false,
    syncTouch: false,
    lerp: 0.1,
    // 弹层、下拉、对话框、AI 消息区等内部滚动交给原生
    prevent: node => node?.closest?.(PREVENT_SELECTOR) != null
  })

  routeMotion.lenis = lenis

  tick = time => {
    lenis?.raf(time * 1000)
  }
  gsap.ticker.add(tick)
  gsap.ticker.lagSmoothing(0)

  if (typeof MutationObserver !== 'undefined' && document.body) {
    bodyObserver = new MutationObserver(syncPopupScrollLock)
    bodyObserver.observe(document.body, {
      attributes: true,
      attributeFilter: ['class']
    })
    syncPopupScrollLock()
  }

  return lenis
}

/**
 * 销毁 Lenis 实例并清理 ticker 与 body 监听
 */
export function stopLenis() {
  if (bodyObserver) {
    bodyObserver.disconnect()
    bodyObserver = null
  }

  if (tick) {
    gsap.ticker.remove(tick)
    tick = null
  }

  if (lenis) {
    routeMotion.lenis = null
    lenis.destroy()
    lenis = null
  }
}

/**
 * 获取当前 Lenis 单例（未启动或减弱动效时为 null）
 */
export function useLenis() {
  return lenis
}

/**
 * 滚动至页面顶部，Lenis 未启用时回退至原生滚动
 */
export function scrollToTop(immediate = true) {
  if (lenis) {
    lenis.scrollTo(0, { immediate })
    return
  }

  if (typeof window !== 'undefined') {
    window.scrollTo({
      top: 0,
      behavior: immediate ? 'auto' : 'smooth'
    })
  }
}
