import { isRef, onMounted, onUnmounted, toValue, watch } from 'vue'
import { gsap } from './gsap'

const FINE_HOVER_QUERY = '(hover: hover) and (pointer: fine)'
const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'
const HARD_MAX_DISTANCE = 10

function resolveElement(targetRef) {
  const raw = isRef(targetRef) ? targetRef.value : toValue(targetRef)
  return raw?.$el ?? raw ?? null
}

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function canUseMagnetic() {
  if (typeof window === 'undefined' || !window.matchMedia) return false
  return (
    window.matchMedia(FINE_HOVER_QUERY).matches &&
    !window.matchMedia(REDUCED_MOTION_QUERY).matches
  )
}

/**
 * 磁吸按钮交互（仅精确指针且非减弱动效设备生效）
 * pointermove 时向指针方向轻微拉动（最大 10px），离开时以弹性曲线回弹归零
 *
 * @param {import('vue').Ref | (() => Element | null)} targetRef
 * @param {{ maxDistance?: number, enabled?: boolean | import('vue').Ref<boolean> }} [options]
 */
export function useMagnetic(targetRef, options = {}) {
  const { maxDistance = HARD_MAX_DISTANCE, enabled = true } = options
  const limit = Math.min(Math.max(0, maxDistance), HARD_MAX_DISTANCE)

  let activeEl = null
  let cleanupListener = null

  const reset = () => {
    if (!activeEl) return
    gsap.killTweensOf(activeEl)
    gsap.set(activeEl, { clearProps: 'x,y' })
  }

  const detach = () => {
    if (cleanupListener) {
      cleanupListener()
      cleanupListener = null
    }
    reset()
    activeEl = null
  }

  const attach = () => {
    detach()
    if (!toValue(enabled) || !canUseMagnetic()) return

    const el = resolveElement(targetRef)
    if (!el || typeof el.addEventListener !== 'function') return

    activeEl = el

    const handlePointerMove = event => {
      const rect = el.getBoundingClientRect()
      if (!rect.width || !rect.height) return

      const offsetX = ((event.clientX - (rect.left + rect.width / 2)) / (rect.width / 2)) * limit
      const offsetY = ((event.clientY - (rect.top + rect.height / 2)) / (rect.height / 2)) * limit

      gsap.to(el, {
        x: clamp(offsetX, -limit, limit),
        y: clamp(offsetY, -limit, limit),
        duration: 0.3,
        ease: 'power3.out',
        overwrite: 'auto'
      })
    }

    const handlePointerLeave = () => {
      gsap.to(el, {
        x: 0,
        y: 0,
        duration: 0.65,
        ease: 'elastic.out(1, 0.4)',
        overwrite: 'auto'
      })
    }

    el.addEventListener('pointermove', handlePointerMove, { passive: true })
    el.addEventListener('pointerleave', handlePointerLeave)

    cleanupListener = () => {
      el.removeEventListener('pointermove', handlePointerMove)
      el.removeEventListener('pointerleave', handlePointerLeave)
    }
  }

  onMounted(() => {
    attach()
  })

  watch(
    () => [resolveElement(targetRef), Boolean(toValue(enabled))],
    () => {
      attach()
    }
  )

  onUnmounted(() => {
    detach()
  })

  return {
    reset,
    destroy: detach
  }
}
