import { isRef, onMounted, onUnmounted, ref, toValue, watch } from 'vue'
import { gsap, ScrollTrigger } from './gsap'

const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'

function resolveElement(elRef) {
  const raw = isRef(elRef) ? elRef.value : toValue(elRef)
  return raw?.$el ?? raw ?? null
}

function getDecimalPlaces(num) {
  if (!Number.isFinite(num) || Number.isInteger(num)) return 0
  const str = String(num)
  const dotIndex = str.indexOf('.')
  return dotIndex === -1 ? 0 : Math.min(str.length - dotIndex - 1, 2)
}

function isReducedMotion() {
  if (typeof window === 'undefined' || !window.matchMedia) return false
  return window.matchMedia(REDUCED_MOTION_QUERY).matches
}

/**
 * 数字滚动动画：进入视口时以 GSAP 补间数值，减弱动效偏好下直接显示终值
 *
 * @param {import('vue').Ref<Element | null>} elRef
 * @param {import('vue').MaybeRefOrGetter<number>} targetValueRef
 * @param {{ duration?: number, formatter?: (value: number) => string }} [options]
 */
export function useCountUp(elRef, targetValueRef, options = {}) {
  const { duration = 1.2, formatter } = options

  const counter = { value: 0 }
  const displayValue = ref('0')

  let hasEntered = false
  let activeTween = null
  let trigger = null

  const getTargetNumber = () => {
    const raw = Number(toValue(targetValueRef))
    return Number.isFinite(raw) ? raw : 0
  }

  const formatNumber = (value, target) => {
    if (typeof formatter === 'function') {
      return String(formatter(value))
    }
    const decimals = getDecimalPlaces(target)
    if (decimals > 0) {
      return value.toFixed(decimals)
    }
    return Math.round(value).toLocaleString()
  }

  const writeDisplay = (value, target) => {
    const formatted = formatNumber(value, target)
    displayValue.value = formatted
    const el = resolveElement(elRef)
    if (el) {
      el.textContent = formatted
    }
  }

  const animateTo = target => {
    if (activeTween) {
      activeTween.kill()
      activeTween = null
    }

    if (isReducedMotion()) {
      counter.value = target
      writeDisplay(target, target)
      return
    }

    activeTween = gsap.to(counter, {
      value: target,
      duration,
      ease: 'expo.out',
      overwrite: true,
      onUpdate: () => {
        writeDisplay(counter.value, target)
      },
      onComplete: () => {
        counter.value = target
        writeDisplay(target, target)
        activeTween = null
      }
    })
  }

  const cleanup = () => {
    if (activeTween) {
      activeTween.kill()
      activeTween = null
    }
    if (trigger) {
      trigger.kill()
      trigger = null
    }
  }

  onMounted(() => {
    const target = getTargetNumber()
    const el = resolveElement(elRef)

    if (isReducedMotion()) {
      hasEntered = true
      counter.value = target
      writeDisplay(target, target)
      return
    }

    if (!el) {
      hasEntered = true
      animateTo(target)
      return
    }

    writeDisplay(0, target)

    trigger = ScrollTrigger.create({
      trigger: el,
      start: 'top 90%',
      once: true,
      onEnter: () => {
        hasEntered = true
        animateTo(getTargetNumber())
      }
    })
  })

  watch(
    () => getTargetNumber(),
    nextTarget => {
      if (isReducedMotion()) {
        counter.value = nextTarget
        writeDisplay(nextTarget, nextTarget)
        return
      }
      if (hasEntered) {
        animateTo(nextTarget)
      }
    }
  )

  onUnmounted(() => {
    cleanup()
  })

  return { displayValue }
}
