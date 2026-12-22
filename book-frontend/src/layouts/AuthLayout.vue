<template>
  <div ref="layoutRef" class="auth-layout">
    <!-- 整页晴空呼吸极光 + 流动弧光丝带 + 全屏知识星轨粒子 + 鼠标柔和追光 -->
    <div class="auth-ambient" aria-hidden="true">
      <span class="auth-ambient__orb auth-ambient__orb--1" />
      <span class="auth-ambient__orb auth-ambient__orb--2" />
      <span class="auth-ambient__orb auth-ambient__orb--3" />
      <svg
        class="auth-ambient__ribbons"
        viewBox="0 0 1440 900"
        preserveAspectRatio="none"
      >
        <defs>
          <linearGradient id="authRibbonGrad1" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stop-color="#2B6CF6" stop-opacity="0" />
            <stop offset="30%" stop-color="#2B6CF6" stop-opacity="0.22" />
            <stop offset="65%" stop-color="#06B6D4" stop-opacity="0.24" />
            <stop offset="100%" stop-color="#818CF8" stop-opacity="0" />
          </linearGradient>
          <linearGradient id="authRibbonGrad2" x1="0%" y1="0%" x2="100%" y2="0%">
            <stop offset="0%" stop-color="#06B6D4" stop-opacity="0" />
            <stop offset="35%" stop-color="#818CF8" stop-opacity="0.2" />
            <stop offset="70%" stop-color="#2B6CF6" stop-opacity="0.22" />
            <stop offset="100%" stop-color="#06B6D4" stop-opacity="0" />
          </linearGradient>
        </defs>
        <path
          class="auth-ambient__ribbon auth-ambient__ribbon--1"
          d="M-120,120 C260,55 580,195 960,115 C1210,62 1380,155 1580,105"
          fill="none"
          stroke="url(#authRibbonGrad1)"
          stroke-width="2"
        />
        <path
          class="auth-ambient__ribbon auth-ambient__ribbon--2"
          d="M-140,780 C240,845 580,715 960,790 C1220,842 1390,745 1600,795"
          fill="none"
          stroke="url(#authRibbonGrad2)"
          stroke-width="2"
        />
      </svg>
      <canvas ref="ambientCanvasRef" class="auth-ambient__canvas" />
      <span ref="spotlightRef" class="auth-ambient__spotlight" />
    </div>

    <header class="auth-topbar">
      <router-link to="/" class="auth-topbar__back">
        <ArrowLeft :size="17" class="auth-topbar__back-icon" aria-hidden="true" />
        <span>返回首页</span>
      </router-link>

      <ThemeSwitcher>
        <template #trigger="{ open, label, preference, toggle }">
          <button
            type="button"
            class="auth-topbar__theme"
            :class="{ 'is-open': open }"
            :aria-label="label"
            :title="label"
            aria-haspopup="menu"
            :aria-expanded="open ? 'true' : 'false'"
            @click="toggle"
          >
            <Monitor v-if="preference === 'system'" :size="18" aria-hidden="true" />
            <Sun v-else-if="preference === 'light'" :size="18" aria-hidden="true" />
            <Moon v-else :size="18" aria-hidden="true" />
          </button>
        </template>
      </ThemeSwitcher>
    </header>

    <main class="auth-main">
      <div class="auth-stage">
        <aside ref="brandRef" class="auth-brand">
          <div class="auth-brand__glow" aria-hidden="true" />
          <div class="auth-brand__aurora" aria-hidden="true" />
          <div ref="brandPulseRef" class="auth-brand__pulse" aria-hidden="true" />
          <div class="auth-brand__dust" aria-hidden="true">
            <span
              v-for="mote in STARDUST_MOTES"
              :key="mote.id"
              class="auth-brand__mote"
              :style="mote.style"
            />
          </div>

          <div class="auth-brand__inner">
            <div class="auth-brand__header">
              <div class="auth-brand__identity">
                <span class="auth-brand__mark">
                  <img src="/favicon.png" alt="知源" class="auth-brand__logo" />
                </span>
                <span class="auth-brand__short-name">知源</span>
              </div>

              <h1 class="auth-brand__title">ZhiYuan-Library</h1>
              <p class="auth-brand__slogan">
                Spring Boot 3 + Vue 3 全栈脚手架 · 晴空 Arc 液态玻璃组件体系
              </p>
            </div>

            <div class="auth-books" aria-hidden="true">
              <div ref="book1Ref" class="auth-book-slot auth-book-slot--1">
                <div ref="bookFloat1Ref" class="auth-book-float">
                  <div ref="bookCard1Ref" class="auth-book auth-book--1">
                    <span class="auth-book__spine" />
                    <span class="auth-book__tag">馆藏精选</span>
                    <span class="auth-book__title">人文与经典</span>
                    <span class="auth-book__lines">
                      <i />
                      <i />
                    </span>
                  </div>
                </div>
              </div>

              <div ref="book2Ref" class="auth-book-slot auth-book-slot--2">
                <div ref="bookFloat2Ref" class="auth-book-float">
                  <div ref="bookCard2Ref" class="auth-book auth-book--2">
                    <span class="auth-book__spine" />
                    <span class="auth-book__tag">数据洞察</span>
                    <span class="auth-book__title">知源年鉴</span>
                    <span class="auth-book__lines">
                      <i />
                      <i />
                    </span>
                  </div>
                </div>
              </div>

              <div ref="book3Ref" class="auth-book-slot auth-book-slot--3">
                <div ref="bookFloat3Ref" class="auth-book-float">
                  <div ref="bookCard3Ref" class="auth-book auth-book--3">
                    <span class="auth-book__spine" />
                    <span class="auth-book__tag">AI 伴读</span>
                    <span class="auth-book__title">深度问答</span>
                    <span class="auth-book__lines">
                      <i />
                      <i />
                    </span>
                  </div>
                </div>
              </div>
            </div>

            <ul class="auth-brand__capabilities" aria-label="系统核心能力">
              <li class="auth-brand__capability">
                <BookOpen :size="15" aria-hidden="true" />
                <span>海量馆藏检索</span>
              </li>
              <li class="auth-brand__capability">
                <Sparkles :size="15" aria-hidden="true" />
                <span>智能阅读推荐</span>
              </li>
              <li class="auth-brand__capability">
                <BarChart3 :size="15" aria-hidden="true" />
                <span>借阅数据分析</span>
              </li>
              <li class="auth-brand__capability">
                <Bot :size="15" aria-hidden="true" />
                <span>AI 深度伴读</span>
              </li>
            </ul>
          </div>
        </aside>

        <section class="auth-form-pane">
          <div class="auth-form-card">
            <router-view v-slot="{ Component, route }">
              <Transition
                mode="out-in"
                :css="false"
                @enter="onFormEnter"
                @leave="onFormLeave"
              >
                <div :key="route.path" class="auth-form-view">
                  <component :is="Component" />
                </div>
              </Transition>
            </router-view>
          </div>
        </section>
      </div>
    </main>

    <SiteFooter />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ArrowLeft, Monitor, Sun, Moon, BookOpen, Sparkles, BarChart3, Bot } from 'lucide-vue-next'
import { useThemeStore } from '@/store/theme'
import ThemeSwitcher from '@/components/layout/ThemeSwitcher.vue'
import { gsap } from '@/motion/gsap'
import { useMotionContext } from '@/motion/useMotionContext'
import { bindMouseParallax } from '@/motion/useParallax'
import SiteFooter from '@/components/layout/SiteFooter.vue'

const currentRoute = useRoute()
const themeStore = useThemeStore()

const layoutRef = ref(null)
const brandRef = ref(null)
const brandPulseRef = ref(null)
const spotlightRef = ref(null)
const ambientCanvasRef = ref(null)
const book1Ref = ref(null)
const book2Ref = ref(null)
const book3Ref = ref(null)
const bookFloat1Ref = ref(null)
const bookFloat2Ref = ref(null)
const bookFloat3Ref = ref(null)
const bookCard1Ref = ref(null)
const bookCard2Ref = ref(null)
const bookCard3Ref = ref(null)

// 左侧品牌卡内细微星尘微粒（错落位置与时长，纯 GPU transform/opacity）
const STARDUST_MOTES = Object.freeze([
  { id: 1, style: { left: '14%', top: '76%', '--mote-size': '4px', '--mote-dur': '9.5s', '--mote-delay': '-1.2s' } },
  { id: 2, style: { left: '32%', top: '84%', '--mote-size': '3px', '--mote-dur': '11.2s', '--mote-delay': '-4.6s' } },
  { id: 3, style: { left: '54%', top: '72%', '--mote-size': '5px', '--mote-dur': '10.4s', '--mote-delay': '-2.8s' } },
  { id: 4, style: { left: '72%', top: '82%', '--mote-size': '3px', '--mote-dur': '12.6s', '--mote-delay': '-6.5s' } },
  { id: 5, style: { left: '84%', top: '64%', '--mote-size': '4px', '--mote-dur': '8.8s', '--mote-delay': '-3.4s' } },
  { id: 6, style: { left: '22%', top: '48%', '--mote-size': '3px', '--mote-dur': '13.4s', '--mote-delay': '-8.1s' } },
  { id: 7, style: { left: '64%', top: '42%', '--mote-size': '4px', '--mote-dur': '10.8s', '--mote-delay': '-5.2s' } }
])

const isReducedMotion = () =>
  typeof window !== 'undefined' &&
  window.matchMedia?.('(prefers-reduced-motion: reduce)').matches

useMotionContext(layoutRef, ({ isMobile, reduce }) => {
  if (reduce) return

  const cleanups = []

  // 1) 三本书封错落入场
  const books = [book1Ref.value, book2Ref.value, book3Ref.value].filter(Boolean)
  if (books.length) {
    gsap.from(books, {
      y: 22,
      opacity: 0,
      duration: 0.75,
      stagger: 0.1,
      ease: 'expo.out',
      clearProps: 'y,opacity'
    })
  }

  // 2) 书册错落相位失重漂浮（挂在中间层 .auth-book-float，与鼠标视差及基础倾角互不冲突）
  const floatSpecs = [
    { el: bookFloat1Ref.value, y: -7, rotation: -1.4, duration: 4.3, delay: 0.1 },
    { el: bookFloat2Ref.value, y: -9, rotation: 1.2, duration: 4.9, delay: 0.55 },
    { el: bookFloat3Ref.value, y: -6, rotation: 1.5, duration: 5.4, delay: 1.0 }
  ]
  floatSpecs.forEach(({ el, y, rotation, duration, delay }) => {
    if (!el) return
    gsap.to(el, {
      y,
      rotation,
      duration,
      delay,
      ease: 'sine.inOut',
      repeat: -1,
      yoyo: true
    })
  })

  // 3) 全屏知识星轨微粒动画（Canvas 2D，全屏流动 + 邻近连线 + 品牌四芒星点缀 + 鼠标轻柔交互）
  const canvasEl = ambientCanvasRef.value
  if (canvasEl && typeof window !== 'undefined') {
    const ctx = canvasEl.getContext('2d')
    if (ctx) {
      let width = 0
      let height = 0
      let dpr = 1
      let rafId = 0
      let particles = []
      const pointer = { x: -9999, y: -9999, active: false }

      const createParticles = (w, h) => {
        const count = w < 768 ? 22 : (w < 1440 ? 44 : 58)
        const palette = [
          { r: 43, g: 108, b: 246 },   // 晴空蓝
          { r: 6, g: 182, b: 212 },    // 冰青
          { r: 129, g: 140, b: 248 }   // 浅靛
        ]
        return Array.from({ length: count }, (_, idx) => {
          const angle = Math.random() * Math.PI * 2
          const speed = 0.28 + Math.random() * 0.44
          const color = palette[idx % palette.length]
          return {
            x: Math.random() * w,
            y: Math.random() * h,
            vx: Math.cos(angle) * speed,
            vy: Math.sin(angle) * speed,
            radius: idx % 7 === 0 ? 3.2 : (1.7 + Math.random() * 1.9),
            isStar: idx % 7 === 0,
            phase: Math.random() * Math.PI * 2,
            color
          }
        })
      }

      const resizeCanvas = () => {
        dpr = Math.min(window.devicePixelRatio || 1, 2)
        width = window.innerWidth
        height = window.innerHeight
        canvasEl.width = Math.round(width * dpr)
        canvasEl.height = Math.round(height * dpr)
        canvasEl.style.width = `${width}px`
        canvasEl.style.height = `${height}px`
        ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
        particles = createParticles(width, height)
      }

      const drawSparkle = (x, y, size, alpha, color) => {
        ctx.save()
        ctx.translate(x, y)
        ctx.beginPath()
        const inner = size * 0.34
        for (let i = 0; i < 8; i++) {
          const r = i % 2 === 0 ? size : inner
          const a = (i * Math.PI) / 4
          if (i === 0) ctx.moveTo(Math.cos(a) * r, Math.sin(a) * r)
          else ctx.lineTo(Math.cos(a) * r, Math.sin(a) * r)
        }
        ctx.closePath()
        ctx.fillStyle = `rgba(${color.r}, ${color.g}, ${color.b}, ${alpha})`
        ctx.fill()
        ctx.restore()
      }

      const renderFrame = (now) => {
        if (document.hidden) {
          rafId = 0
          return
        }

        ctx.clearRect(0, 0, width, height)
        const dark = themeStore.isDark
        const linkDist = width < 768 ? 115 : 155
        const mouseDist = 185
        const time = now * 0.0014

        // 更新位置并绕屏流动
        for (let i = 0; i < particles.length; i++) {
          const p = particles[i]
          p.x += p.vx
          p.y += p.vy

          if (pointer.active) {
            const dx = p.x - pointer.x
            const dy = p.y - pointer.y
            const distSq = dx * dx + dy * dy
            if (distSq > 4 && distSq < 120 * 120) {
              const dist = Math.sqrt(distSq)
              const push = (1 - dist / 120) * 0.08
              p.x += (dx / dist) * push * 5
              p.y += (dy / dist) * push * 5
            }
          }

          if (p.x < -24) p.x = width + 24
          else if (p.x > width + 24) p.x = -24
          if (p.y < -24) p.y = height + 24
          else if (p.y > height + 24) p.y = -24
        }

        // 邻近粒子知识连线
        ctx.lineWidth = 1
        for (let i = 0; i < particles.length; i++) {
          const a = particles[i]
          for (let j = i + 1; j < particles.length; j++) {
            const b = particles[j]
            const dx = a.x - b.x
            const dy = a.y - b.y
            const dist = Math.hypot(dx, dy)
            if (dist < linkDist) {
              const alpha = (1 - dist / linkDist) * (dark ? 0.24 : 0.2)
              ctx.strokeStyle = `rgba(${a.color.r}, ${a.color.g}, ${a.color.b}, ${alpha.toFixed(3)})`
              ctx.beginPath()
              ctx.moveTo(a.x, a.y)
              ctx.lineTo(b.x, b.y)
              ctx.stroke()
            }
          }

          // 鼠标与附近粒子的柔和引力光丝
          if (pointer.active) {
            const md = Math.hypot(a.x - pointer.x, a.y - pointer.y)
            if (md < mouseDist) {
              const mAlpha = (1 - md / mouseDist) * (dark ? 0.34 : 0.28)
              ctx.strokeStyle = `rgba(43, 108, 246, ${mAlpha.toFixed(3)})`
              ctx.beginPath()
              ctx.moveTo(a.x, a.y)
              ctx.lineTo(pointer.x, pointer.y)
              ctx.stroke()
            }
          }
        }

        // 绘制微粒与品牌四芒星
        for (let i = 0; i < particles.length; i++) {
          const p = particles[i]
          const twinkle = 0.62 + 0.38 * Math.sin(time + p.phase)
          const alpha = twinkle * (dark ? 0.62 : 0.48)

          if (p.isStar) {
            drawSparkle(p.x, p.y, p.radius * 2.1, alpha * 1.05, p.color)
          } else {
            ctx.beginPath()
            ctx.arc(p.x, p.y, p.radius, 0, Math.PI * 2)
            ctx.fillStyle = `rgba(${p.color.r}, ${p.color.g}, ${p.color.b}, ${alpha.toFixed(3)})`
            ctx.fill()
          }
        }

        rafId = requestAnimationFrame(renderFrame)
      }

      const startLoop = () => {
        if (!rafId && !document.hidden) {
          rafId = requestAnimationFrame(renderFrame)
        }
      }

      const onVisibilityChange = () => {
        if (document.hidden && rafId) {
          cancelAnimationFrame(rafId)
          rafId = 0
        } else {
          startLoop()
        }
      }

      const onCanvasPointerMove = (event) => {
        pointer.x = event.clientX
        pointer.y = event.clientY
        pointer.active = true
      }

      const onCanvasPointerLeave = () => {
        pointer.active = false
      }

      resizeCanvas()
      startLoop()

      window.addEventListener('resize', resizeCanvas, { passive: true })
      document.addEventListener('visibilitychange', onVisibilityChange)
      window.addEventListener('pointermove', onCanvasPointerMove, { passive: true })
      window.addEventListener('pointerleave', onCanvasPointerLeave, { passive: true })

      cleanups.push(() => {
        if (rafId) cancelAnimationFrame(rafId)
        window.removeEventListener('resize', resizeCanvas)
        document.removeEventListener('visibilitychange', onVisibilityChange)
        window.removeEventListener('pointermove', onCanvasPointerMove)
        window.removeEventListener('pointerleave', onCanvasPointerLeave)
        ctx.clearRect(0, 0, width, height)
      })
    }
  }

  // 4) 桌面端：左侧书封鼠标视差 + 整页外围晴空柔和追光
  if (!isMobile) {
    if (brandRef.value) {
      const cleanupParallax = bindMouseParallax(
        brandRef.value,
        [
          { el: book1Ref.value, depth: 0.7 },
          { el: book2Ref.value, depth: 1 },
          { el: book3Ref.value, depth: 0.55 }
        ],
        { maxOffset: 18 }
      )
      if (cleanupParallax) cleanups.push(cleanupParallax)
    }

    const layoutEl = layoutRef.value
    const spotEl = spotlightRef.value
    const isFinePointer = typeof window !== 'undefined' &&
      window.matchMedia?.('(hover: hover) and (pointer: fine)').matches

    if (layoutEl && spotEl && isFinePointer) {
      const moveX = gsap.quickTo(spotEl, 'x', { duration: 0.72, ease: 'power3.out' })
      const moveY = gsap.quickTo(spotEl, 'y', { duration: 0.72, ease: 'power3.out' })
      let spotVisible = false

      const onPointerMove = (event) => {
        moveX(event.clientX)
        moveY(event.clientY)
        if (!spotVisible) {
          spotVisible = true
          gsap.to(spotEl, { opacity: 1, duration: 0.45, ease: 'power2.out', overwrite: 'auto' })
        }
      }

      const onPointerLeave = () => {
        if (!spotVisible) return
        spotVisible = false
        gsap.to(spotEl, { opacity: 0, duration: 0.6, ease: 'power2.out', overwrite: 'auto' })
      }

      layoutEl.addEventListener('pointermove', onPointerMove, { passive: true })
      layoutEl.addEventListener('pointerleave', onPointerLeave, { passive: true })
      cleanups.push(() => {
        layoutEl.removeEventListener('pointermove', onPointerMove)
        layoutEl.removeEventListener('pointerleave', onPointerLeave)
      })
    }
  }

  return () => {
    while (cleanups.length) {
      const fn = cleanups.pop()
      fn?.()
    }
  }
})

// 登录 / 注册 / 找回密码切换时的左侧微交互彩蛋（书封轻盈律动 + 光晕轻亮）
const playRouteSwitchAccent = () => {
  if (isReducedMotion()) return

  const pulseEl = brandPulseRef.value
  if (pulseEl) {
    gsap.killTweensOf(pulseEl)
    gsap.fromTo(
      pulseEl,
      { opacity: 0, scale: 0.88 },
      {
        opacity: 0.9,
        scale: 1.06,
        duration: 0.34,
        ease: 'power2.out',
        onComplete: () => {
          gsap.to(pulseEl, {
            opacity: 0,
            scale: 1.14,
            duration: 0.56,
            ease: 'power2.inOut'
          })
        }
      }
    )
  }

  const cards = [bookCard1Ref.value, bookCard2Ref.value, bookCard3Ref.value].filter(Boolean)
  if (cards.length) {
    gsap.fromTo(
      cards,
      { y: 0, scale: 1 },
      {
        y: -9,
        scale: 1.035,
        duration: 0.24,
        stagger: 0.055,
        ease: 'power2.out',
        yoyo: true,
        repeat: 1,
        overwrite: 'auto',
        clearProps: 'y,scale'
      }
    )
  }
}

watch(
  () => currentRoute.path,
  (nextPath, prevPath) => {
    if (prevPath && nextPath !== prevPath) {
      playRouteSwitchAccent()
    }
  }
)

const onFormLeave = (el, done) => {
  if (isReducedMotion()) {
    done()
    return
  }

  gsap.killTweensOf(el)
  gsap.to(el, {
    x: -24,
    opacity: 0,
    duration: 0.22,
    ease: 'power2.in',
    onComplete: done
  })
}

const onFormEnter = (el, done) => {
  if (isReducedMotion()) {
    gsap.set(el, { clearProps: 'transform,opacity' })
    done()
    return
  }

  gsap.killTweensOf(el)
  gsap.fromTo(
    el,
    { x: 24, opacity: 0 },
    {
      x: 0,
      opacity: 1,
      duration: 0.34,
      ease: 'expo.out',
      clearProps: 'transform,opacity',
      onComplete: done
    }
  )
}
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.auth-layout {
  position: relative;
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
  isolation: isolate;

  :deep(.site-footer) {
    position: relative;
    z-index: 1;
  }
}

// ─── 整页晴空呼吸极光 + 鼠标追光背景层 ────────────────────
.auth-ambient {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  overflow: hidden;
}

.auth-ambient__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(68px);
  will-change: transform;

  &--1 {
    top: -12%;
    left: -6%;
    width: clamp(360px, 46vw, 660px);
    height: clamp(360px, 46vw, 660px);
    background: radial-gradient(
      circle,
      rgba(var(--color-primary-rgb), 0.34) 0%,
      rgba(var(--color-primary-rgb), 0.1) 48%,
      transparent 72%
    );
    animation: authOrbDriftA 14s ease-in-out infinite alternate;
  }

  &--2 {
    top: 8%;
    right: -8%;
    width: clamp(340px, 42vw, 600px);
    height: clamp(340px, 42vw, 600px);
    background: radial-gradient(
      circle,
      rgba(var(--color-accent-rgb), 0.32) 0%,
      rgba(var(--color-accent-rgb), 0.08) 50%,
      transparent 74%
    );
    animation: authOrbDriftB 17s ease-in-out infinite alternate;
  }

  &--3 {
    bottom: -16%;
    left: 24%;
    width: clamp(380px, 48vw, 680px);
    height: clamp(300px, 40vw, 560px);
    background: radial-gradient(
      circle,
      rgba(var(--color-lavender-rgb), 0.32) 0%,
      rgba(var(--color-primary-rgb), 0.08) 50%,
      transparent 74%
    );
    animation: authOrbDriftC 19s ease-in-out infinite alternate;
  }
}

.auth-ambient__ribbons {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  overflow: visible;
}

.auth-ambient__ribbon {
  will-change: transform;

  &--1 {
    animation: authRibbonWaveA 12s ease-in-out infinite alternate;
  }

  &--2 {
    animation: authRibbonWaveB 15s ease-in-out infinite alternate;
  }
}

.auth-ambient__canvas {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  display: block;
}

.auth-ambient__spotlight {
  display: none;

  @include up($bp-lg) {
    display: block;
    position: fixed;
    top: -260px;
    left: -260px;
    width: 520px;
    height: 520px;
    border-radius: 50%;
    opacity: 0;
    will-change: transform, opacity;
    background: radial-gradient(
      circle,
      rgba(var(--color-primary-rgb), 0.14) 0%,
      rgba(var(--color-accent-rgb), 0.07) 38%,
      transparent 70%
    );
  }
}

@keyframes authOrbDriftA {
  0% {
    transform: translate3d(0, 0, 0) scale(1);
  }
  50% {
    transform: translate3d(12vw, 8vh, 0) scale(1.12);
  }
  100% {
    transform: translate3d(-3vw, 15vh, 0) scale(0.95);
  }
}

@keyframes authOrbDriftB {
  0% {
    transform: translate3d(0, 0, 0) scale(1);
  }
  50% {
    transform: translate3d(-13vw, 10vh, 0) scale(1.14);
  }
  100% {
    transform: translate3d(-5vw, -6vh, 0) scale(0.92);
  }
}

@keyframes authOrbDriftC {
  0% {
    transform: translate3d(0, 0, 0) scale(1);
  }
  50% {
    transform: translate3d(-10vw, -9vh, 0) scale(1.1);
  }
  100% {
    transform: translate3d(13vw, -4vh, 0) scale(0.95);
  }
}

@keyframes authRibbonWaveA {
  0% {
    transform: translate3d(-2.5%, -8px, 0);
  }
  100% {
    transform: translate3d(2.5%, 10px, 0);
  }
}

@keyframes authRibbonWaveB {
  0% {
    transform: translate3d(2.5%, 8px, 0);
  }
  100% {
    transform: translate3d(-2.5%, -10px, 0);
  }
}

.auth-topbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: $z-nav;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: calc(12px + env(safe-area-inset-top, 0px)) clamp(16px, 4vw, 32px) 0;
  pointer-events: none;
}

.auth-topbar__back,
.auth-topbar__theme {
  pointer-events: auto;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  color: var(--color-text-primary);
  @include surface-l1($radius-full, 0.82);
  @include focus-ring;
  transition:
    transform $dur-sm $ease-out-expo,
    color $dur-sm $ease-default,
    border-color $dur-sm $ease-default,
    box-shadow $dur-sm $ease-default;

  @include reduced-motion {
    transition: none;
  }
}

.auth-topbar__back {
  gap: 6px;
  padding: 0 16px;
  font-size: $text-base;
  font-weight: 500;
  text-decoration: none;

  @include hover-only {
    &:hover {
      color: var(--color-primary);
      border-color: rgba(var(--color-primary-rgb), 0.28);
      transform: translateX(-2px);
      box-shadow: var(--shadow-lg);
    }
  }

  &:active {
    transform: translateX(0);
  }
}

.auth-topbar__back-icon {
  flex-shrink: 0;
}

.auth-topbar__theme {
  width: 44px;
  padding: 0;
  cursor: pointer;

  @include hover-only {
    &:hover {
      color: var(--color-primary);
      border-color: rgba(var(--color-primary-rgb), 0.28);
      transform: translateY(-1px);
      box-shadow: var(--shadow-lg);
    }
  }

  &:active {
    transform: scale(0.96);
  }
}

.auth-main {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  width: 100%;
  padding: calc(68px + env(safe-area-inset-top, 0px)) 0 $space-lg;

  @include up($bp-md) {
    align-items: center;
    padding: calc(76px + env(safe-area-inset-top, 0px)) $space-lg $space-xl;
  }

  @include up($bp-lg) {
    padding: calc(80px + env(safe-area-inset-top, 0px)) $space-xl $space-xl;
  }
}

.auth-stage {
  width: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  @include surface-l0(0);
  border-left: 0;
  border-right: 0;

  @include up($bp-md) {
    max-width: 680px;
    border-radius: $radius-xl;
    border-left: 1px solid var(--color-border-light);
    border-right: 1px solid var(--color-border-light);
    box-shadow: var(--shadow-xl);
  }

  @include up($bp-lg) {
    max-width: 1080px;
    min-height: 620px;
    display: grid;
    grid-template-columns: repeat(12, minmax(0, 1fr));
  }
}

.auth-brand {
  position: relative;
  min-height: 120px;
  padding: 18px 20px;
  display: flex;
  align-items: center;
  background: var(--brand-hero-gradient);
  color: #ffffff;
  overflow: hidden;

  @include up($bp-md) {
    min-height: 220px;
    padding: $space-lg $space-xl;
    justify-content: center;
  }

  @include up($bp-lg) {
    grid-column: span 5;
    min-height: 100%;
    padding: $space-xl 36px;
    align-items: stretch;
  }
}

.auth-brand__glow {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background:
    radial-gradient(280px 220px at 90% 10%, rgba(186, 230, 253, 0.24), transparent 72%),
    radial-gradient(260px 260px at 10% 95%, rgba(129, 140, 248, 0.2), transparent 72%);
}

// 斜向流动极光光带
.auth-brand__aurora {
  position: absolute;
  inset: -45%;
  pointer-events: none;
  background: linear-gradient(
    118deg,
    transparent 26%,
    rgba(186, 230, 253, 0.16) 44%,
    rgba(255, 255, 255, 0.14) 50%,
    rgba(129, 140, 248, 0.14) 58%,
    transparent 74%
  );
  will-change: transform;
  animation: authAuroraSweep 16s ease-in-out infinite alternate;
}

// 表单路由切换时的微亮脉冲光晕
.auth-brand__pulse {
  position: absolute;
  inset: -12%;
  pointer-events: none;
  opacity: 0;
  will-change: transform, opacity;
  background: radial-gradient(
    circle at 50% 48%,
    rgba(255, 255, 255, 0.28) 0%,
    rgba(186, 230, 253, 0.14) 36%,
    transparent 68%
  );
}

// 细微星尘光粒缓慢上升
.auth-brand__dust {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.auth-brand__mote {
  position: absolute;
  width: var(--mote-size, 4px);
  height: var(--mote-size, 4px);
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.88);
  box-shadow: 0 0 10px rgba(186, 230, 253, 0.9);
  opacity: 0;
  will-change: transform, opacity;
  animation: authDustRise var(--mote-dur, 10s) linear var(--mote-delay, 0s) infinite;
}

@keyframes authAuroraSweep {
  0% {
    transform: translate3d(-14%, -6%, 0) rotate(-6deg);
  }
  100% {
    transform: translate3d(14%, 8%, 0) rotate(6deg);
  }
}

@keyframes authDustRise {
  0% {
    transform: translate3d(0, 18px, 0) scale(0.7);
    opacity: 0;
  }
  18% {
    opacity: 0.72;
  }
  78% {
    opacity: 0.45;
  }
  100% {
    transform: translate3d(14px, -110px, 0) scale(1.1);
    opacity: 0;
  }
}

.auth-brand__inner {
  position: relative;
  z-index: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: $space-xs;

  @include up($bp-md) {
    align-items: center;
    text-align: center;
    gap: $space-md;
  }

  @include up($bp-lg) {
    align-items: flex-start;
    text-align: left;
    justify-content: space-between;
    gap: $space-lg;
  }
}

.auth-brand__header {
  display: flex;
  flex-direction: column;
  gap: 6px;

  @include up($bp-md) {
    align-items: center;
    gap: 10px;
  }

  @include up($bp-lg) {
    align-items: flex-start;
    gap: 12px;
  }
}

.auth-brand__identity {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.auth-brand__mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.9);
  box-shadow:
    0 6px 18px rgba(10, 22, 60, 0.18),
    inset 0 1px 0 rgba(255, 255, 255, 1);
  flex-shrink: 0;
}

.auth-brand__logo {
  width: 26px;
  height: 26px;
  object-fit: contain;
  border-radius: 6px;
}

.auth-brand__short-name {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: #ffffff;
}

.auth-brand__title {
  display: none;
  margin: 0;
  font-family: var(--font-display);
  font-size: clamp(26px, 2.8vw, 34px);
  font-weight: 700;
  line-height: 1.2;
  letter-spacing: 0.02em;
  color: #ffffff;

  @include up($bp-md) {
    display: block;
  }
}

.auth-brand__slogan {
  margin: 0;
  font-size: $text-sm;
  line-height: 1.55;
  color: rgba(255, 255, 255, 0.88);
  max-width: 36ch;

  @include up($bp-md) {
    font-size: $text-base;
    max-width: 42ch;
  }

  @include up($bp-lg) {
    max-width: 30ch;
  }
}

.auth-books {
  display: none;

  @include up($bp-lg) {
    display: block;
    position: relative;
    width: 100%;
    height: 230px;
    margin: $space-xs 0;
  }
}

.auth-book-slot {
  position: absolute;
  will-change: transform;

  &--1 {
    top: 18px;
    left: 4%;
    z-index: 2;
  }

  &--2 {
    top: 4px;
    left: 50%;
    margin-left: -62px;
    z-index: 3;
  }

  &--3 {
    bottom: 10px;
    right: 4%;
    z-index: 1;
  }
}

.auth-book-float {
  will-change: transform;
}

.auth-book {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 16px 14px 16px 20px;
  border-radius: 6px 12px 12px 6px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  box-shadow: 0 18px 36px rgba(10, 22, 60, 0.22);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  color: #ffffff;

  &--1 {
    width: 118px;
    height: 168px;
    transform: rotate(-10deg);
    background: linear-gradient(155deg, rgba(255, 255, 255, 0.28), rgba(186, 230, 253, 0.1));
  }

  &--2 {
    width: 128px;
    height: 184px;
    transform: rotate(3deg);
    background: linear-gradient(155deg, rgba(255, 255, 255, 0.34), rgba(129, 140, 248, 0.14));
  }

  &--3 {
    width: 112px;
    height: 158px;
    transform: rotate(12deg);
    background: linear-gradient(155deg, rgba(186, 230, 253, 0.24), rgba(255, 255, 255, 0.08));
  }
}

.auth-book__spine {
  position: absolute;
  top: 10px;
  bottom: 10px;
  left: 10px;
  width: 2px;
  border-radius: $radius-full;
  background: rgba(255, 255, 255, 0.45);
}

.auth-book__tag {
  font-family: var(--font-numeric);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.1em;
  color: rgba(255, 255, 255, 0.78);
}

.auth-book__title {
  font-family: var(--font-display);
  font-size: 15px;
  font-weight: 700;
  line-height: 1.3;
  letter-spacing: 0.04em;
}

.auth-book__lines {
  display: flex;
  flex-direction: column;
  gap: 5px;

  i {
    display: block;
    height: 2px;
    border-radius: $radius-full;
    background: rgba(255, 255, 255, 0.42);

    &:first-child {
      width: 72%;
    }

    &:last-child {
      width: 44%;
    }
  }
}

.auth-brand__capabilities {
  display: none;
  margin: 0;
  padding: 0;
  list-style: none;
  width: 100%;

  @include up($bp-md) {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: 8px;
  }

  @include up($bp-lg) {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 10px;
  }
}

.auth-brand__capability {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 8px 13px;
  border-radius: $radius-full;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.24);
  font-size: $text-xs;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.96);
  white-space: nowrap;
}

.auth-form-pane {
  width: 100%;
  background-color: var(--color-bg-card);
  padding: $space-lg $space-md $space-xl;
  display: flex;
  align-items: center;
  justify-content: center;

  @include up($bp-md) {
    padding: $space-xl $space-lg;
  }

  @include up($bp-lg) {
    grid-column: span 7;
    padding: $space-xl 44px;
  }
}

.auth-form-card {
  width: 100%;
  max-width: 440px;
  margin: 0 auto;
}

.auth-form-view {
  width: 100%;
}

// 深色模式下柔和克制外围光斑亮度，保持通透静谧
html[data-theme='dark'] .auth-ambient__orb,
html.dark .auth-ambient__orb {
  opacity: 0.72;
}

html[data-theme='dark'] .auth-ambient__spotlight,
html.dark .auth-ambient__spotlight {
  background: radial-gradient(
    circle,
    rgba(var(--color-primary-rgb), 0.16) 0%,
    rgba(var(--color-accent-rgb), 0.08) 40%,
    transparent 72%
  );
}

@include reduced-motion {
  .auth-ambient__orb,
  .auth-ambient__ribbon,
  .auth-brand__aurora,
  .auth-brand__mote {
    animation: none;
  }

  .auth-ambient__canvas,
  .auth-ambient__spotlight,
  .auth-brand__mote {
    display: none;
  }
}
</style>
