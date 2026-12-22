<template>
  <component
    :is="tag"
    ref="rootRef"
    class="lg-surface"
    :class="[
      `lg-surface--${preset}`,
      shouldRenderGlass ? 'lg-surface--liquid' : 'lg-surface--fallback',
      {
        'lg-surface--dark': themeStore.isDark,
        'lg-surface--disabled': disabled
      }
    ]"
    :style="rootStyle"
    :data-lg-preset="preset"
    :data-lg-mode="shouldRenderGlass ? 'liquid' : 'fallback'"
  >
    <div class="lg-surface__backdrop" aria-hidden="true">
      <LiquidGlass
        v-if="shouldRenderGlass"
        :displacement-scale="presetConfig.displacementScale"
        :blur-amount="presetConfig.blurAmount"
        :saturation="presetConfig.saturation"
        :aberration-intensity="presetConfig.aberrationIntensity"
        :elasticity="presetConfig.elasticity"
        :corner-radius="resolvedCornerRadius"
        :mode="presetConfig.mode"
        :over-light="overLight"
        padding="0"
        :style="liquidGlassStyle"
      >
        <div class="lg-surface__sizer" :style="sizerStyle" />
      </LiquidGlass>
    </div>

    <div class="lg-surface__content">
      <slot />
    </div>
  </component>
</template>

<script setup>
import { logWarn } from '@/utils/consoleLog'
import { computed, onBeforeUnmount, onMounted, reactive, ref, shallowRef, watch } from 'vue'
import { useThemeStore } from '@/store/theme'

const PRESETS = Object.freeze({
  nav: {
    displacementScale: 48,
    blurAmount: 0.22,
    saturation: 140,
    aberrationIntensity: 1.5,
    elasticity: 0.15,
    cornerRadius: 999,
    mode: 'standard'
  },
  tabbar: {
    displacementScale: 40,
    blurAmount: 0.28,
    saturation: 140,
    aberrationIntensity: 1,
    elasticity: 0.12,
    cornerRadius: 28,
    mode: 'standard'
  },
  button: {
    displacementScale: 56,
    blurAmount: 0.08,
    saturation: 130,
    aberrationIntensity: 2,
    elasticity: 0.35,
    cornerRadius: 999,
    mode: 'standard'
  },
  search: {
    displacementScale: 52,
    blurAmount: 0.18,
    saturation: 135,
    aberrationIntensity: 1.5,
    elasticity: 0.2,
    cornerRadius: 999,
    mode: 'standard'
  },
  indicator: {
    displacementScale: 36,
    blurAmount: 0.05,
    saturation: 130,
    aberrationIntensity: 1,
    elasticity: 0.25,
    cornerRadius: 999,
    mode: 'standard'
  },
  sheet: {
    displacementScale: 32,
    blurAmount: 0.35,
    saturation: 125,
    aberrationIntensity: 0.8,
    elasticity: 0.05,
    cornerRadius: 24,
    mode: 'standard'
  }
})

const props = defineProps({
  preset: {
    type: String,
    default: 'button',
    validator: value => ['nav', 'tabbar', 'button', 'search', 'indicator', 'sheet'].includes(value)
  },
  tag: {
    type: String,
    default: 'div'
  },
  radius: {
    type: [Number, String],
    default: undefined
  },
  forceFallback: {
    type: Boolean,
    default: false
  },
  disabled: {
    type: Boolean,
    default: false
  }
})

const themeStore = useThemeStore()
const rootRef = ref(null)
const isInViewport = ref(false)
const size = reactive({ width: 0, height: 0 })

const prefersReducedMotion = ref(false)
const prefersReducedTransparency = ref(false)
const isCoarsePointer = ref(false)
const isChromiumCapable = ref(false)
const isLowEndCpu = ref(false)

const presetConfig = computed(() => PRESETS[props.preset] || PRESETS.button)
const overLight = computed(() => !themeStore.isDark)

const resolvedCornerRadius = computed(() => {
  if (props.radius === undefined || props.radius === null || props.radius === '') {
    return presetConfig.value.cornerRadius
  }
  const parsed = typeof props.radius === 'number'
    ? props.radius
    : Number.parseFloat(String(props.radius))
  return Number.isFinite(parsed) && parsed >= 0 ? parsed : presetConfig.value.cornerRadius
})

const resolvedCssRadius = computed(() => {
  if (props.radius === undefined || props.radius === null || props.radius === '') {
    return `${presetConfig.value.cornerRadius}px`
  }
  if (typeof props.radius === 'number') {
    return `${props.radius}px`
  }
  const trimmed = String(props.radius).trim()
  return /^\d+(\.\d+)?$/.test(trimmed) ? `${trimmed}px` : trimmed
})

const rootStyle = computed(() => ({
  '--lg-radius': resolvedCssRadius.value
}))

const liquidGlassStyle = Object.freeze({
  position: 'absolute',
  top: '50%',
  left: '50%'
})

const sizerStyle = computed(() => ({
  width: `${size.width}px`,
  height: `${size.height}px`
}))

const isFallback = computed(() => {
  if (props.forceFallback || props.disabled) return true
  if (!isChromiumCapable.value) return true
  if (prefersReducedMotion.value || prefersReducedTransparency.value) return true
  if (isLowEndCpu.value && isCoarsePointer.value) return true
  return false
})

const LiquidGlass = shallowRef(null)
const eligible = computed(() => (
  !isFallback.value &&
  isInViewport.value &&
  size.width > 0 &&
  size.height > 0
))

const shouldRenderGlass = computed(() => eligible.value && Boolean(LiquidGlass.value))

// 仅可见且支持折射的设备加载滤镜。分包未就绪或请求失败时继续显示磨砂层。
watch(eligible, async enabled => {
  if (!enabled || LiquidGlass.value) return
  try {
    const glass = await import('@wxperia/liquid-glass-vue')
    LiquidGlass.value = glass.LiquidGlass
  } catch (error) {
    logWarn('液态玻璃加载失败，保留磨砂效果', { error, message: error?.message })
  }
})

let resizeObserver = null
let intersectionObserver = null
const mediaCleanups = []

function checkChromiumCapability() {
  if (typeof window === 'undefined' || typeof navigator === 'undefined') return false
  const supportsUrlFilter = typeof CSS !== 'undefined' &&
    typeof CSS.supports === 'function' &&
    CSS.supports('backdrop-filter', 'url(#a)')
  const ua = navigator.userAgent || ''
  const isChromiumUa = ua.includes('Chrome/') || ua.includes('Edg/')
  return supportsUrlFilter && isChromiumUa
}

function bindMediaQuery(query, targetRef) {
  if (typeof window === 'undefined' || typeof window.matchMedia !== 'function') return
  const mql = window.matchMedia(query)
  targetRef.value = mql.matches
  const handler = event => {
    targetRef.value = event.matches
  }
  if (typeof mql.addEventListener === 'function') {
    mql.addEventListener('change', handler)
    mediaCleanups.push(() => mql.removeEventListener('change', handler))
  } else if (typeof mql.addListener === 'function') {
    mql.addListener(handler)
    mediaCleanups.push(() => mql.removeListener(handler))
  }
}

function updateSize(el) {
  if (!el) return
  const rect = el.getBoundingClientRect()
  const nextWidth = Math.round(rect.width)
  const nextHeight = Math.round(rect.height)
  if (nextWidth !== size.width) size.width = nextWidth
  if (nextHeight !== size.height) size.height = nextHeight
}

onMounted(() => {
  isChromiumCapable.value = checkChromiumCapability()
  isLowEndCpu.value =
    typeof navigator !== 'undefined' &&
    typeof navigator.hardwareConcurrency === 'number' &&
    navigator.hardwareConcurrency <= 4

  bindMediaQuery('(prefers-reduced-motion: reduce)', prefersReducedMotion)
  bindMediaQuery('(prefers-reduced-transparency: reduce)', prefersReducedTransparency)
  bindMediaQuery('(pointer: coarse)', isCoarsePointer)

  const el = rootRef.value
  if (!el) return

  updateSize(el)

  if (typeof ResizeObserver !== 'undefined') {
    resizeObserver = new ResizeObserver(entries => {
      const entry = entries[0]
      if (!entry) return
      const borderBox = Array.isArray(entry.borderBoxSize)
        ? entry.borderBoxSize[0]
        : entry.borderBoxSize
      if (borderBox && borderBox.inlineSize && borderBox.blockSize) {
        const nextWidth = Math.round(borderBox.inlineSize)
        const nextHeight = Math.round(borderBox.blockSize)
        if (nextWidth !== size.width) size.width = nextWidth
        if (nextHeight !== size.height) size.height = nextHeight
      } else {
        updateSize(el)
      }
    })
    resizeObserver.observe(el)
  }

  if (typeof IntersectionObserver !== 'undefined') {
    intersectionObserver = new IntersectionObserver(
      entries => {
        const entry = entries[0]
        if (entry) {
          isInViewport.value = entry.isIntersecting
        }
      },
      { rootMargin: '200px 0px' }
    )
    intersectionObserver.observe(el)
  } else {
    isInViewport.value = true
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  resizeObserver = null
  intersectionObserver?.disconnect()
  intersectionObserver = null
  while (mediaCleanups.length) {
    const cleanup = mediaCleanups.pop()
    cleanup?.()
  }
})

defineExpose({
  rootRef,
  isFallback,
  shouldRenderGlass
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.lg-surface {
  --lg-radius: #{$radius-full};
  --lg-fg: var(--color-text-primary);
  --lg-highlight-top: rgba(255, 255, 255, 0.72);
  --lg-highlight-edge: rgba(255, 255, 255, 0.56);
  --lg-fallback-bg: rgba(var(--glass-surface-rgb), 0.76);
  --lg-liquid-tint: rgba(var(--glass-surface-rgb), 0.28);

  position: relative;
  isolation: isolate;
  border-radius: var(--lg-radius);
  color: var(--lg-fg);
  border: 1px solid var(--lg-highlight-edge);
  box-shadow:
    inset 0 1px 0 var(--lg-highlight-top),
    inset 0 -1px 0 rgba(var(--color-primary-rgb), 0.08),
    var(--shadow-md);
  transition:
    box-shadow $dur-sm $ease-out-expo,
    border-color $dur-sm $ease-default,
    background-color $dur-sm $ease-default;

  &.lg-surface--dark {
    --lg-fg: #ffffff;
    --lg-highlight-top: rgba(255, 255, 255, 0.2);
    --lg-highlight-edge: rgba(148, 178, 230, 0.24);
    --lg-fallback-bg: rgba(var(--glass-surface-rgb), 0.72);
    --lg-liquid-tint: rgba(var(--glass-surface-rgb), 0.24);
  }

  &.lg-surface--fallback {
    background: var(--lg-fallback-bg);
    backdrop-filter: blur(18px) saturate(1.4);
    -webkit-backdrop-filter: blur(18px) saturate(1.4);
  }

  &.lg-surface--liquid {
    background: var(--lg-liquid-tint);
  }

  &.lg-surface--nav {
    box-shadow:
      inset 0 1px 0 var(--lg-highlight-top),
      0 10px 32px rgba(var(--color-shadow-rgb), 0.12);
  }

  &.lg-surface--tabbar,
  &.lg-surface--sheet {
    box-shadow:
      inset 0 1px 0 var(--lg-highlight-top),
      0 12px 36px rgba(var(--color-shadow-rgb), 0.16);
  }

  &.lg-surface--indicator {
    --lg-fallback-bg: rgba(var(--glass-surface-rgb), 0.92);
    --lg-liquid-tint: rgba(var(--glass-surface-rgb), 0.48);
    box-shadow:
      inset 0 1px 0 var(--lg-highlight-top),
      0 3px 10px rgba(var(--color-shadow-rgb), 0.1);

    &.lg-surface--dark {
      --lg-fallback-bg: rgba(var(--color-primary-rgb), 0.26);
      --lg-liquid-tint: rgba(var(--color-primary-rgb), 0.2);
    }
  }

  &.lg-surface--disabled {
    opacity: 0.6;
  }

  @include reduced-motion {
    transition: none;
  }
}

.lg-surface__backdrop {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
  border-radius: inherit;
  overflow: hidden;
}

.lg-surface__sizer {
  display: block;
  pointer-events: none;
}

.lg-surface__content {
  position: relative;
  z-index: 2;
  width: 100%;
  height: 100%;
  border-radius: inherit;
}
</style>
