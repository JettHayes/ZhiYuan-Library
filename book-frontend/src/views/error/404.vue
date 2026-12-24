<template>
  <main ref="pageRef" class="nf" aria-labelledby="nf-heading">
    <!-- ── 背景层 ── -->
    <div class="nf__scene" aria-hidden="true">
      <div class="nf__orb nf__orb--1" />
      <div class="nf__orb nf__orb--2" />
      <div class="nf__orb nf__orb--3" />
      <div class="nf__noise" />
      <div class="nf__grid" />
    </div>

    <!-- ── 背景大字 ── -->
    <p class="nf__watermark" aria-hidden="true">404</p>

    <!-- ── 内容卡片（毛玻璃） ── -->
    <div ref="cardRef" class="nf__glass">
      <!-- 左侧：图标 + 状态徽章 -->
      <aside class="nf__visual">
        <div class="nf__icon-wrap">
          <div class="nf__icon-ring nf__icon-ring--outer" />
          <div class="nf__icon-ring nf__icon-ring--inner" />
          <FileX2 class="nf__icon-main" aria-hidden="true" />
        </div>
        <div class="nf__badge">
          <span class="nf__badge-dot" />
          <span>HTTP 404 · NOT FOUND</span>
        </div>
      </aside>

      <!-- 分割线 -->
      <div class="nf__divider" />

      <!-- 右侧：文字 + 操作 -->
      <section class="nf__content" aria-labelledby="nf-heading">
        <div class="nf__meta">
          <span class="nf__meta-tag">ZhiYuan-Library</span>
          <span class="nf__meta-sep">/</span>
          <span class="nf__meta-path">页面丢失</span>
        </div>

        <h1 id="nf-heading" class="nf__title">
          <em class="nf__title-num tabular-nums">404</em>
          <span class="nf__title-text">找不到<br>您的页面</span>
        </h1>

        <div class="nf__explain" role="note">
          <p class="nf__explain-line">请求的地址未在系统路由中注册。</p>
          <p class="nf__explain-line">
            该页面可能已被移动、下线，<wbr />或链接存在拼写错误。
          </p>
        </div>

        <!-- 路径提示 -->
        <div class="nf__path-box">
          <Link2 class="nf__path-icon" :size="15" aria-hidden="true" />
          <code class="nf__path-code">{{ currentPath }}</code>
        </div>

        <div class="nf__cta">
          <GlassButton
            variant="primary"
            size="md"
            :block="isMobile"
            @click="goHome"
          >
            <Home :size="16" aria-hidden="true" />
            <span>返回首页</span>
          </GlassButton>

          <GlassButton
            variant="secondary"
            size="md"
            :block="isMobile"
            @click="goDashboard"
          >
            <LayoutDashboard :size="16" aria-hidden="true" />
            <span>后台工作台</span>
          </GlassButton>
        </div>
      </section>
    </div>

    <!-- 底部角标 -->
    <p class="nf__corner-label" aria-hidden="true">ERR · 404</p>
  </main>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { FileX2, Home, LayoutDashboard, Link2 } from 'lucide-vue-next'
import GlassButton from '@/components/ui/GlassButton.vue'
import { useBreakpoint } from '@/composables/useBreakpoint'
import { gsap } from '@/motion/gsap'
import { useMotionContext } from '@/motion/useMotionContext'

const route = useRoute()
const router = useRouter()
const { isMobile } = useBreakpoint()

const pageRef = ref(null)
const cardRef = ref(null)

const currentPath = computed(() => route?.fullPath ?? window.location.pathname)

const goHome = () => {
  router.push('/')
}

const goDashboard = () => {
  router.push('/back/dashboard')
}

useMotionContext(pageRef, ({ isMobile: mobile, reduce }) => {
  if (reduce || !cardRef.value) return
  gsap.fromTo(
    cardRef.value,
    { opacity: 0, y: mobile ? 18 : 28, scale: 0.975 },
    {
      opacity: 1,
      y: 0,
      scale: 1,
      duration: 0.65,
      ease: 'expo.out',
      clearProps: 'transform,opacity'
    }
  )
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

/* ────────────────────────────────────────────────
   基础变量
──────────────────────────────────────────────── */
$glass-bg     : var(--glass-bg);
$glass-border : var(--glass-border);
$glass-shadow : var(--shadow-xl);
$glass-blur   : blur(28px) saturate(180%);

$orb-primary  : rgba(var(--color-primary-rgb), 0.22);
$orb-accent   : rgba(var(--color-accent-rgb), 0.14);
$orb-sky      : rgba(var(--color-lavender-rgb), 0.16);

/* ────────────────────────────────────────────────
   整页容器（移动优先）
──────────────────────────────────────────────── */
.nf {
  position: relative;
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: clamp(24px, 5vw, 64px) clamp(16px, 4vw, 48px);
  color: var(--color-text-primary);
  font-family: $font-family;
  overflow-x: hidden;
  overflow-y: auto;
}

/* ────────────────────────────────────────────────
   背景层
──────────────────────────────────────────────── */
.nf__scene {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.nf__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  will-change: transform;
}

.nf__orb--1 {
  width: min(65vw, 620px);
  height: min(65vw, 620px);
  top: -18%;
  right: -12%;
  background: radial-gradient(circle, $orb-primary 0%, transparent 70%);
  animation: nfOrbDrift 18s ease-in-out infinite alternate;
}

.nf__orb--2 {
  width: min(48vw, 420px);
  height: min(48vw, 420px);
  bottom: -12%;
  left: -8%;
  background: radial-gradient(circle, $orb-accent 0%, transparent 70%);
  animation: nfOrbDrift 22s ease-in-out infinite alternate-reverse;
}

.nf__orb--3 {
  width: min(35vw, 280px);
  height: min(35vw, 280px);
  top: 40%;
  left: 25%;
  background: radial-gradient(circle, $orb-sky 0%, transparent 70%);
  animation: nfOrbDrift 15s ease-in-out infinite alternate;
}

@keyframes nfOrbDrift {
  from { transform: translate(0, 0) scale(1); }
  to   { transform: translate(24px, -20px) scale(1.06); }
}

.nf__noise {
  position: absolute;
  inset: 0;
  opacity: 0.028;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='n'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23n)'/%3E%3C/svg%3E");
  background-size: 180px 180px;
}

.nf__grid {
  position: absolute;
  inset: -10%;
  opacity: 0.22;
  background-image:
    linear-gradient(rgba(var(--color-primary-rgb), 0.08) 1px, transparent 1px),
    linear-gradient(90deg, rgba(var(--color-primary-rgb), 0.08) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: radial-gradient(ellipse 70% 60% at 55% 48%, black 10%, transparent 72%);
}

/* ────────────────────────────────────────────────
   背景水印大字（修正 clamp 下限 < 上限）
──────────────────────────────────────────────── */
.nf__watermark {
  position: absolute;
  z-index: 0;
  left: 50%;
  top: 28%;
  transform: translate(-54%, -50%);
  margin: 0;
  font-family: var(--font-numeric);
  font-size: clamp(140px, 46vw, 280px);
  font-weight: 900;
  letter-spacing: -0.06em;
  line-height: 1;
  user-select: none;
  pointer-events: none;

  background: linear-gradient(
    160deg,
    rgba(var(--color-primary-rgb), 0.07) 0%,
    rgba(var(--color-primary-rgb), 0.04) 40%,
    rgba(var(--color-accent-rgb), 0.04) 100%
  );
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;

  @include up($bp-md) {
    top: 42%;
    font-size: clamp(220px, 34vw, 380px);
  }

  @include up($bp-lg) {
    top: 44%;
    transform: translate(-56%, -50%);
    font-size: clamp(280px, 32vw, 460px);
  }
}

/* ────────────────────────────────────────────────
   毛玻璃主卡片（移动竖排 → 768px 横排 → 1024px 舒展）
──────────────────────────────────────────────── */
.nf__glass {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  width: min(100%, 540px);
  background: $glass-bg;
  border: 1px solid $glass-border;
  border-radius: 24px;
  box-shadow: $glass-shadow;
  backdrop-filter: $glass-blur;
  -webkit-backdrop-filter: $glass-blur;
  overflow: hidden;

  @include up($bp-md) {
    flex-direction: row;
    width: min(100%, 760px);
    min-height: 320px;
  }

  @include up($bp-lg) {
    width: min(100%, 960px);
    min-height: 360px;
  }

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: inherit;
    padding: 1.5px;
    background: linear-gradient(
      120deg,
      rgba(var(--color-primary-rgb), 0.55) 0%,
      rgba(var(--color-accent-rgb), 0.38) 50%,
      rgba(var(--color-primary-rgb), 0.22) 100%
    );
    -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
    -webkit-mask-composite: xor;
    mask-composite: exclude;
    pointer-events: none;
  }

  &::after {
    content: '';
    position: absolute;
    top: 0;
    left: 10%;
    right: 10%;
    height: 1px;
    background: linear-gradient(
      90deg,
      transparent,
      rgba(255, 255, 255, 0.72) 30%,
      rgba(255, 255, 255, 0.72) 70%,
      transparent
    );
  }
}

/* ────────────────────────────────────────────────
   视觉区
──────────────────────────────────────────────── */
.nf__visual {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  gap: 18px;
  padding: 22px 24px 18px;

  background: linear-gradient(
    145deg,
    rgba(var(--color-primary-rgb), 0.055) 0%,
    rgba(var(--color-primary-rgb), 0.025) 60%,
    transparent 100%
  );

  @include up($bp-md) {
    flex-direction: column;
    justify-content: center;
    gap: 22px;
    min-width: 210px;
    padding: 36px 28px;
  }

  @include up($bp-lg) {
    gap: 28px;
    min-width: 256px;
    padding: 48px 44px;
  }
}

.nf__icon-wrap {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 68px;
  height: 68px;
  flex-shrink: 0;

  @include up($bp-md) {
    width: 100px;
    height: 100px;
  }

  @include up($bp-lg) {
    width: 120px;
    height: 120px;
  }
}

.nf__icon-ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(var(--color-primary-rgb), 0.18);
}

.nf__icon-ring--outer {
  inset: 0;
  animation: nfRingPulse 3.2s ease-in-out infinite;
}

.nf__icon-ring--inner {
  inset: 10px;
  border-color: rgba(var(--color-primary-rgb), 0.28);
  animation: nfRingPulse 3.2s ease-in-out 0.8s infinite;

  @include up($bp-md) {
    inset: 14px;
  }
}

@keyframes nfRingPulse {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50%       { opacity: 1;   transform: scale(1.04); }
}

.nf__icon-main {
  width: 28px;
  height: 28px;
  color: var(--color-primary);
  filter: drop-shadow(0 4px 12px rgba(var(--color-primary-rgb), 0.3));
  animation: floatSlow 4s ease-in-out infinite;

  @include up($bp-md) {
    width: 38px;
    height: 38px;
  }

  @include up($bp-lg) {
    width: 44px;
    height: 44px;
  }
}

.nf__badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 6px 13px;
  background: rgba(var(--color-primary-rgb), 0.08);
  border: 1px solid rgba(var(--color-primary-rgb), 0.18);
  border-radius: 999px;
  font-family: $font-mono;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: var(--color-primary);
  white-space: nowrap;
}

.nf__badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--color-primary);
  flex-shrink: 0;
  animation: nfDotBlink 2s ease-in-out infinite;
}

@keyframes nfDotBlink {
  0%, 100% { opacity: 1; }
  50%       { opacity: 0.3; }
}

/* ────────────────────────────────────────────────
   分割线（小屏水平 → 768px 垂直）
──────────────────────────────────────────────── */
.nf__divider {
  width: auto;
  height: 1px;
  flex-shrink: 0;
  background: linear-gradient(
    to right,
    transparent 5%,
    rgba(var(--color-primary-rgb), 0.14) 25%,
    rgba(var(--color-primary-rgb), 0.14) 75%,
    transparent 95%
  );

  @include up($bp-md) {
    width: 1px;
    height: auto;
    align-self: stretch;
    background: linear-gradient(
      to bottom,
      transparent 5%,
      rgba(var(--color-primary-rgb), 0.14) 25%,
      rgba(var(--color-primary-rgb), 0.14) 75%,
      transparent 95%
    );
  }
}

/* ────────────────────────────────────────────────
   右侧内容区
──────────────────────────────────────────────── */
.nf__content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 24px 24px 28px;
  min-width: 0;

  @include up($bp-md) {
    padding: 36px 34px;
  }

  @include up($bp-lg) {
    padding: 48px 52px;
  }
}

.nf__meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 13px;
  color: var(--color-text-tertiary);
  font-weight: 500;

  @include up($bp-lg) {
    margin-bottom: 22px;
  }
}

.nf__meta-tag {
  color: var(--color-primary);
  font-weight: 600;
}

.nf__meta-sep {
  opacity: 0.4;
}

.nf__title {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  margin: 0 0 18px;
  line-height: 1.08;

  @include up($bp-md) {
    flex-direction: row;
    align-items: baseline;
    gap: 14px;
  }

  @include up($bp-lg) {
    margin-bottom: 22px;
  }
}

.nf__title-num {
  font-style: normal;
  font-size: clamp(48px, 9vw, 68px);
  font-weight: 900;
  letter-spacing: -0.04em;
  color: var(--color-primary);
  flex-shrink: 0;

  background: linear-gradient(140deg, var(--color-primary-light) 10%, var(--color-primary) 60%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;

  @include up($bp-lg) {
    font-size: clamp(68px, 6.5vw, 88px);
  }
}

.nf__title-text {
  font-family: var(--font-display);
  font-size: clamp(22px, 4vw, 28px);
  font-weight: 700;
  letter-spacing: -0.02em;
  color: var(--color-text-primary);
  line-height: 1.24;

  @include up($bp-lg) {
    font-size: clamp(28px, 2.8vw, 36px);
  }
}

.nf__explain {
  margin: 0 0 18px;
  max-width: 46ch;

  @include up($bp-lg) {
    margin-bottom: 24px;
  }
}

.nf__explain-line {
  margin: 0;
  font-size: 14px;
  line-height: 1.76;
  color: var(--color-text-secondary);
  letter-spacing: 0.01em;

  @include up($bp-md) {
    font-size: 15px;
  }

  @include up($bp-lg) {
    font-size: 16px;
  }
}

.nf__explain-line + .nf__explain-line {
  margin-top: 0.65em;
  padding-top: 0.65em;
  border-top: 1px solid rgba(var(--color-primary-rgb), 0.08);
}

.nf__path-box {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  margin-bottom: 22px;
  background: rgba(var(--color-primary-rgb), 0.055);
  border: 1px solid rgba(var(--color-primary-rgb), 0.14);
  border-radius: $radius-md;
  max-width: 100%;

  @include up($bp-lg) {
    padding: 9px 16px;
    margin-bottom: 28px;
  }
}

.nf__path-icon {
  color: var(--color-text-tertiary);
  flex-shrink: 0;
}

.nf__path-code {
  font-family: $font-mono;
  font-size: 13px;
  color: var(--color-text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nf__cta {
  display: flex;
  flex-direction: column;
  gap: 12px;

  @include up($bp-md) {
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
  }
}

/* ────────────────────────────────────────────────
   右下角装饰标签
──────────────────────────────────────────────── */
.nf__corner-label {
  position: fixed;
  right: 20px;
  bottom: 16px;
  margin: 0;
  font-family: $font-mono;
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.18em;
  color: rgba(var(--color-primary-rgb), 0.38);
  user-select: none;
  pointer-events: none;
  z-index: 3;
  text-shadow: 0 1px 0 rgba(var(--glass-surface-rgb), 0.75);

  @include up($bp-lg) {
    right: 24px;
    bottom: 20px;
  }
}

/* 减弱动效模式 */
@include reduced-motion {
  .nf__orb--1,
  .nf__orb--2,
  .nf__orb--3,
  .nf__icon-main,
  .nf__icon-ring--outer,
  .nf__icon-ring--inner,
  .nf__badge-dot {
    animation: none;
    opacity: 1;
    transform: none;
  }
}
</style>
