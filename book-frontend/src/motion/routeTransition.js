import { nextTick } from 'vue'

const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'

// 路由入口不提前加载动画库。实例由对应模块在启用时注册。
export const routeMotion = { lenis: null, refresh: null }

/**
 * 在 Vue Router 上安装基于原生 View Transitions API 的路由转场
 * 转场结束后自动刷新 ScrollTrigger
 *
 * @param {import('vue-router').Router} router
 * @returns {() => void} 移除守卫函数
 */
export function installRouteTransitions(router) {
  let finishPendingNav = null

  const settlePendingNav = () => {
    if (finishPendingNav) {
      const fn = finishPendingNav
      finishPendingNav = null
      fn()
    }
  }

  const removeAfter = router.afterEach(() => {
    settlePendingNav()
  })

  const removeError = router.onError(() => {
    settlePendingNav()
  })

  const removeBeforeResolve = router.beforeResolve(async (to, from) => {
    settlePendingNav()
    if (!from.matched.length || to.path === from.path ||
        typeof document === 'undefined' || !document.startViewTransition ||
        window.matchMedia?.(REDUCED_MOTION_QUERY).matches) {
      return
    }

    return new Promise(resolveGuard => {
      let guardResolved = false
      const safeResolveGuard = () => {
        if (!guardResolved) {
          guardResolved = true
          resolveGuard()
        }
      }

      let transition
      let commit
      try {
        // 注意：startViewTransition 回调执行期间浏览器会暂停渲染，严禁在回调内等待 requestAnimationFrame，
        // 否则会与浏览器渲染挂起互锁，触发 4 秒超时卡顿。这里改为等待 router.afterEach + nextTick。
        transition = document.startViewTransition(async () => {
          const navigationCommitted = new Promise(commitResolve => {
            const onCommit = () => {
              clearTimeout(fallbackTimer)
              commitResolve()
            }
            const fallbackTimer = setTimeout(() => {
              if (finishPendingNav === onCommit) {
                finishPendingNav = null
              }
              commitResolve()
            }, 300)

            commit = onCommit
            finishPendingNav = onCommit
          })

          safeResolveGuard()
          await navigationCommitted
          await nextTick()
        })
      } catch {
        safeResolveGuard()
        return
      }

      // 用户已经开始滚动时立即显示可交互的新页面，不让转场快照遮住滚动反馈。
      const skipOnWheel = event => {
        if (!event.ctrlKey && event.deltaY) transition.skipTransition()
      }
      window.addEventListener('wheel', skipOnWheel, { passive: true })
      transition.ready.catch(() => {}) // 主动跳过转场时 ready 会被拒绝

      transition.updateCallbackDone.catch(() => {
        safeResolveGuard()
        if (finishPendingNav === commit) settlePendingNav()
      })

      transition.finished
        .catch(() => {
          // 忽略快速连续跳转或标签页失焦导致的转场中止
        })
        .finally(() => {
          window.removeEventListener('wheel', skipOnWheel)
          safeResolveGuard()
          if (finishPendingNav === commit) settlePendingNav()
          routeMotion.refresh?.()
        })
    })
  })

  return () => {
    settlePendingNav()
    removeBeforeResolve()
    removeAfter()
    removeError()
  }
}
