import { isRef, onMounted, onUnmounted } from 'vue'
import { gsap, ScrollTrigger } from './gsap'

const MOTION_QUERIES = {
  isDesktop: '(min-width: 1280px)',
  isTablet: '(min-width: 768px) and (max-width: 1279px)',
  isMobile: '(max-width: 767px)',
  reduce: '(prefers-reduced-motion: reduce)'
}

function resolveScope(rootRef) {
  const raw = typeof rootRef === 'function'
    ? rootRef()
    : (isRef(rootRef) ? rootRef.value : rootRef)
  return raw?.$el ?? raw ?? undefined
}

/**
 * 组件级 gsap.matchMedia 封装
 * 在 onMounted 初始化、onUnmounted 自动 revert，统一管理断点与减弱动效条件
 *
 * @param {import('vue').Ref | (() => Element | null) | Element | null} rootRef
 * @param {(conditions: { isDesktop: boolean, isTablet: boolean, isMobile: boolean, reduce: boolean }, context: gsap.Context) => (void | (() => void))} setup
 */
export function useMotionContext(rootRef, setup) {
  let mm = null

  const revert = () => {
    if (mm) {
      mm.revert()
      mm = null
    }
  }

  const refresh = () => {
    ScrollTrigger.refresh()
  }

  onMounted(() => {
    if (typeof setup !== 'function') return
    const scope = resolveScope(rootRef)
    mm = gsap.matchMedia()
    mm.add(
      MOTION_QUERIES,
      context => setup(context.conditions, context),
      scope
    )
  })

  onUnmounted(() => {
    revert()
  })

  return { refresh, revert }
}
