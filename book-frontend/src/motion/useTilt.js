import { isRef, onMounted, onUnmounted, toValue, watch } from 'vue'
import { gsap } from './gsap'

const FINE_HOVER_QUERY = '(hover: hover) and (pointer: fine)'
const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'
const HARD_MAX_ANGLE = 8

function resolveElement(targetRef) {
  const raw = isRef(targetRef) ? targetRef.value : toValue(targetRef)
  return raw?.$el ?? raw ?? null
}

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function canUseTilt() {
  if (typeof window === 'undefined' || !window.matchMedia) return false
  return (
    window.matchMedia(FINE_HOVER_QUERY).matches &&
    !window.matchMedia(REDUCED_MOTION_QUERY).matches
  )
}

/**
 * 卡片 3D 倾斜交互（仅精确指针且非减弱动效设备生效）
 * 严格限制 rotateX / rotateY ≤ 8°，同步更新 --tilt-glare-x / --tilt-glare-y 供高光层使用
 *
 * @param {import('vue').Ref | (() => Element | null)} targetRef
 * @param {{ maxAngle?: number, perspective?: number, enabled?: boolean | import('vue').Ref<boolean> }} [options]
 */
export function useTilt(targetRef, options = {}) {
  const { maxAngle = HARD_MAX_ANGLE, perspective = 900, enabled = true } = options
  const angleLimit = Math.min(Math.max(0, maxAngle), HARD_MAX_ANGLE)

  let activeEl = null
  let cleanupListener = null

  const reset = () => {
    if (!activeEl) return
    gsap.killTweensOf(activeEl)
    gsap.set(activeEl, { clearProps: 'transform' })
    activeEl.style.removeProperty('--tilt-glare-x')
    activeEl.style.removeProperty('--tilt-glare-y')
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
    if (!toValue(enabled) || !canUseTilt()) return

    const el = resolveElement(targetRef)
    if (!el || typeof el.addEventListener !== 'function') return

    activeEl = el
    el.style.setProperty('--tilt-glare-x', '50%')
    el.style.setProperty('--tilt-glare-y', '50%')

    const handlePointerMove = event => {
      const rect = el.getBoundingClientRect()
      if (!rect.width || !rect.height) return

      const px = clamp((event.clientX - rect.left) / rect.width, 0, 1)
      const py = clamp((event.clientY - rect.top) / rect.height, 0, 1)

      const rotateY = (px - 0.5) * 2 * angleLimit
      const rotateX = (0.5 - py) * 2 * angleLimit

      el.style.setProperty('--tilt-glare-x', `${(px * 100).toFixed(1)}%`)
      el.style.setProperty('--tilt-glare-y', `${(py * 100).toFixed(1)}%`)

      gsap.to(el, {
        rotateX,
        rotateY,
        transformPerspective: perspective,
        duration: 0.35,
        ease: 'power2.out',
        overwrite: 'auto'
      })
    }

    const handlePointerLeave = () => {
      el.style.setProperty('--tilt-glare-x', '50%')
      el.style.setProperty('--tilt-glare-y', '50%')

      gsap.to(el, {
        rotateX: 0,
        rotateY: 0,
        transformPerspective: perspective,
        duration: 0.5,
        ease: 'expo.out',
        overwrite: 'auto',
        clearProps: 'transform'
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
