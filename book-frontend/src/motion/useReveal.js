import { gsap, ScrollTrigger } from './gsap'

const REDUCED_MOTION_QUERY = '(prefers-reduced-motion: reduce)'

/**
 * 基于 ScrollTrigger.batch 的分层入场动画
 * 推荐在 useMotionContext 的 setup 回调内调用，以由 matchMedia context 自动清理
 *
 * @param {gsap.TweenTarget} targets
 * @param {object} [options]
 * @param {number} [options.y] - 入场纵向位移；未指定时手机端 12px，非手机端 24px
 * @param {boolean} [options.isMobile=false]
 * @param {boolean} [options.reduce]
 * @param {number} [options.stagger=0.06]
 * @param {string} [options.start='top 88%']
 * @param {number} [options.duration=0.55]
 * @param {number} [options.maxTotalDuration=0.8] - 单屏批量入场（含 stagger）总时长上限
 * @param {Element|Window} [options.scroller] - 自定义滚动容器（如后台 .content-container）
 */
export function revealBatch(targets, options = {}) {
  const {
    y,
    isMobile = false,
    reduce,
    stagger = 0.06,
    start = 'top 88%',
    duration = 0.55,
    maxTotalDuration = 0.8,
    scroller
  } = options

  const elements = gsap.utils.toArray(targets)
  if (!elements.length) return []

  const shouldReduce = reduce ?? (
    typeof window !== 'undefined' &&
    Boolean(window.matchMedia?.(REDUCED_MOTION_QUERY).matches)
  )

  if (shouldReduce) {
    gsap.set(elements, {
      opacity: 1,
      y: 0,
      clearProps: 'transform,opacity'
    })
    return []
  }

  const offsetY = typeof y === 'number' ? y : (isMobile ? 12 : 24)
  gsap.set(elements, { opacity: 0, y: offsetY })

  const batchConfig = {
    start,
    once: true,
    onEnter: batch => {
      const maxStaggerSpan = Math.max(0, maxTotalDuration - duration)
      const effectiveStagger = batch.length > 1
        ? Math.min(stagger, maxStaggerSpan / (batch.length - 1))
        : 0

      gsap.to(batch, {
        opacity: 1,
        y: 0,
        duration,
        stagger: effectiveStagger,
        ease: 'expo.out',
        overwrite: true,
        clearProps: 'transform'
      })
    }
  }

  if (scroller) {
    batchConfig.scroller = scroller
  }

  return ScrollTrigger.batch(elements, batchConfig)
}
