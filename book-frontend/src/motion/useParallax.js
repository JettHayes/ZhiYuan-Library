import { isRef } from 'vue'
import { gsap } from './gsap'

const FINE_HOVER_QUERY = '(hover: hover) and (pointer: fine)'
const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'
const HARD_MAX_OFFSET = 24

function resolveElement(target) {
  const raw = isRef(target) ? target.value : target
  return raw?.$el ?? raw ?? null
}

function clamp(value, min, max) {
  return Math.min(Math.max(value, min), max)
}

function canUseMouseParallax() {
  if (typeof window === 'undefined' || !window.matchMedia) return false
  return (
    window.matchMedia(FINE_HOVER_QUERY).matches &&
    !window.matchMedia(REDUCED_MOTION_QUERY).matches
  )
}

function normalizeParallaxItems(items) {
  const list = Array.isArray(items) ? items : gsap.utils.toArray(items)
  return list
    .map(item => {
      if (!item) return null
      if (item instanceof Element) {
        const attrDepth = Number(item.dataset?.parallaxDepth)
        return {
          el: item,
          depth: Number.isFinite(attrDepth) && attrDepth !== 0 ? attrDepth : 1
        }
      }
      const el = resolveElement(item.el ?? item.target)
      if (!el) return null
      return {
        el,
        depth: typeof item.depth === 'number' ? item.depth : 1
      }
    })
    .filter(Boolean)
}

/**
 * 鼠标视差（仅精确指针且支持 hover 的设备生效，位移严格限制 ≤ 24px）
 *
 * @param {Element | import('vue').Ref} containerEl
 * @param {Array<Element | { el?: Element, target?: Element, depth?: number }>} items
 * @param {{ maxOffset?: number, enabled?: boolean }} [options]
 * @returns {() => void} 清理函数
 */
export function bindMouseParallax(containerEl, items, options = {}) {
  const { maxOffset = 20, enabled = true } = options
  const container = resolveElement(containerEl)
  if (!enabled || !container || !canUseMouseParallax()) {
    return () => {}
  }

  const normalized = normalizeParallaxItems(items)
  if (!normalized.length) {
    return () => {}
  }

  const limit = Math.min(Math.max(0, maxOffset), HARD_MAX_OFFSET)
  const controllers = normalized.map(({ el, depth }) => ({
    el,
    depth,
    xTo: gsap.quickTo(el, 'x', { duration: 0.6, ease: 'expo.out' }),
    yTo: gsap.quickTo(el, 'y', { duration: 0.6, ease: 'expo.out' })
  }))

  const handlePointerMove = event => {
    const rect = container.getBoundingClientRect()
    if (!rect.width || !rect.height) return

    const normX = clamp(((event.clientX - rect.left) / rect.width) * 2 - 1, -1, 1)
    const normY = clamp(((event.clientY - rect.top) / rect.height) * 2 - 1, -1, 1)

    for (const item of controllers) {
      item.xTo(clamp(normX * limit * item.depth, -limit, limit))
      item.yTo(clamp(normY * limit * item.depth, -limit, limit))
    }
  }

  const handlePointerLeave = () => {
    for (const item of controllers) {
      item.xTo(0)
      item.yTo(0)
    }
  }

  container.addEventListener('pointermove', handlePointerMove, { passive: true })
  container.addEventListener('pointerleave', handlePointerLeave)

  return () => {
    container.removeEventListener('pointermove', handlePointerMove)
    container.removeEventListener('pointerleave', handlePointerLeave)
    for (const item of controllers) {
      gsap.killTweensOf(item.el)
      gsap.set(item.el, { clearProps: 'x,y' })
    }
  }
}

/**
 * 基于 ScrollTrigger scrub 的滚动视差
 *
 * @param {gsap.TweenTarget | import('vue').Ref} target
 * @param {{ trigger?: Element | string | import('vue').Ref, y?: number, scrub?: boolean | number, start?: string, end?: string, enabled?: boolean }} [options]
 * @returns {() => void} 清理函数
 */
export function bindScrollParallax(target, options = {}) {
  const {
    trigger,
    y = -20,
    scrub = true,
    start = 'top bottom',
    end = 'bottom top',
    enabled = true
  } = options

  if (
    !enabled ||
    (typeof window !== 'undefined' && window.matchMedia?.(REDUCED_MOTION_QUERY).matches)
  ) {
    return () => {}
  }

  const resolvedTarget = isRef(target) ? resolveElement(target) : target
  const elements = gsap.utils.toArray(resolvedTarget)
  if (!elements.length) {
    return () => {}
  }

  const triggerEl = trigger ? (isRef(trigger) ? resolveElement(trigger) : trigger) : elements[0]

  const tween = gsap.to(elements, {
    y,
    ease: 'none',
    scrollTrigger: {
      trigger: triggerEl,
      start,
      end,
      scrub
    }
  })

  return () => {
    tween.scrollTrigger?.kill()
    tween.kill()
  }
}
