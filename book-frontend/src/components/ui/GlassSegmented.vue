<template>
  <div
    class="glass-segmented"
    :class="[
      `glass-segmented--${size}`,
      { 'glass-segmented--block': block }
    ]"
    data-lenis-prevent-wheel
  >
    <div
      ref="trackRef"
      class="glass-segmented__track"
      role="tablist"
      :aria-label="ariaLabel"
      @keydown="handleKeydown"
    >
      <LgSurface
        v-if="indicator.visible"
        class="glass-segmented__indicator"
        :class="{ 'glass-segmented__indicator--animated': indicator.ready }"
        preset="indicator"
        aria-hidden="true"
        :style="indicatorStyle"
      />

      <button
        v-for="(option, index) in options"
        :key="option.value"
        :ref="el => setItemRef(el, index)"
        type="button"
        role="tab"
        class="glass-segmented__tab"
        :class="{ 'is-active': isOptionActive(option) }"
        :aria-selected="isOptionActive(option) ? 'true' : 'false'"
        :tabindex="isOptionActive(option) ? 0 : -1"
        @click="selectOption(option)"
      >
        <component
          :is="option.icon"
          v-if="option.icon"
          class="glass-segmented__icon"
          :size="size === 'sm' ? 14 : 16"
          aria-hidden="true"
        />
        <span class="glass-segmented__label">{{ option.label }}</span>
        <span
          v-if="option.count !== undefined && option.count !== null"
          class="glass-segmented__count tabular-nums"
        >
          {{ option.count }}
        </span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import LgSurface from './LgSurface.vue'

const props = defineProps({
  modelValue: {
    type: [String, Number],
    default: ''
  },
  options: {
    type: Array,
    default: () => []
  },
  size: {
    type: String,
    default: 'md',
    validator: value => ['sm', 'md'].includes(value)
  },
  block: {
    type: Boolean,
    default: false
  },
  ariaLabel: {
    type: String,
    default: '分段切换'
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const trackRef = ref(null)
const itemRefs = ref([])

const indicator = reactive({
  left: 0,
  width: 0,
  visible: false,
  ready: false
})

const activeIndex = computed(() => (
  props.options.findIndex(option => option.value === props.modelValue)
))

const indicatorStyle = computed(() => ({
  transform: `translate3d(${indicator.left}px, 0, 0)`,
  width: `${indicator.width}px`
}))

function setItemRef(el, index) {
  if (el) {
    itemRefs.value[index] = el
  }
}

function isOptionActive(option) {
  return option.value === props.modelValue
}

function measureIndicator(shouldScrollIntoView = false) {
  const index = activeIndex.value
  const activeEl = index >= 0 ? itemRefs.value[index] : null

  if (!activeEl) {
    indicator.visible = false
    return
  }

  indicator.left = activeEl.offsetLeft
  indicator.width = activeEl.offsetWidth
  indicator.visible = indicator.width > 0

  if (shouldScrollIntoView && typeof activeEl.scrollIntoView === 'function') {
    const prefersReduced = typeof window !== 'undefined' &&
      window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
    activeEl.scrollIntoView({
      block: 'nearest',
      inline: 'nearest',
      behavior: prefersReduced ? 'auto' : 'smooth'
    })
  }

  if (!indicator.ready && indicator.visible) {
    requestAnimationFrame(() => {
      indicator.ready = true
    })
  }
}

function selectOption(option, { focus = false } = {}) {
  if (!option || option.value === props.modelValue) return
  emit('update:modelValue', option.value)
  emit('change', option.value, option)

  if (focus) {
    const nextIdx = props.options.findIndex(item => item.value === option.value)
    nextTick(() => {
      itemRefs.value[nextIdx]?.focus?.()
    })
  }
}

function handleKeydown(event) {
  const total = props.options.length
  if (total === 0) return

  let nextIndex = -1
  const current = activeIndex.value >= 0 ? activeIndex.value : 0

  if (event.key === 'ArrowRight') {
    nextIndex = (current + 1) % total
  } else if (event.key === 'ArrowLeft') {
    nextIndex = (current - 1 + total) % total
  } else if (event.key === 'Home') {
    nextIndex = 0
  } else if (event.key === 'End') {
    nextIndex = total - 1
  } else {
    return
  }

  event.preventDefault()
  selectOption(props.options[nextIndex], { focus: true })
}

let resizeObserver = null

function syncAfterRender(scrollIntoView = false) {
  nextTick(() => {
    measureIndicator(scrollIntoView)
  })
}

watch(() => props.modelValue, () => {
  syncAfterRender(true)
})

watch(
  () => props.options,
  () => {
    itemRefs.value.length = props.options.length
    syncAfterRender(false)
  },
  { deep: true }
)

onMounted(() => {
  syncAfterRender(false)
  // 从详情返回时，仅横向露出选中的筛选项，避免影响页面纵向滚动恢复。
  nextTick(() => {
    const scroller = trackRef.value?.parentElement
    const active = itemRefs.value[activeIndex.value]
    if (!scroller || !active || scroller.scrollWidth <= scroller.clientWidth) return
    if (active.offsetLeft + active.offsetWidth > scroller.clientWidth) {
      scroller.scrollTo({ left: active.offsetLeft - (scroller.clientWidth - active.offsetWidth) / 2, behavior: 'instant' })
    }
  })

  if (typeof ResizeObserver !== 'undefined' && trackRef.value) {
    resizeObserver = new ResizeObserver(() => {
      measureIndicator(false)
    })
    resizeObserver.observe(trackRef.value)
  }

  if (typeof document !== 'undefined' && document.fonts?.ready) {
    document.fonts.ready.then(() => {
      measureIndicator(false)
    })
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  resizeObserver = null
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.glass-segmented {
  position: relative;
  display: inline-flex;
  max-width: 100%;
  overflow-x: auto;
  overscroll-behavior-x: contain;
  scroll-behavior: smooth;
  scrollbar-width: none;
  border-radius: $radius-full;
  background: rgba(var(--glass-surface-rgb), 0.56);
  backdrop-filter: blur(16px) saturate(1.3);
  -webkit-backdrop-filter: blur(16px) saturate(1.3);
  border: 1px solid var(--glass-border);
  box-shadow: inset 0 1px 2px rgba(var(--color-shadow-rgb), 0.06);

  &::-webkit-scrollbar {
    display: none;
  }

  &--block {
    display: flex;
    width: 100%;

    .glass-segmented__track {
      width: 100%;
    }

    .glass-segmented__tab {
      flex: 1 1 0;
    }
  }

  @include reduced-motion {
    scroll-behavior: auto;
  }
}

.glass-segmented__track {
  position: relative;
  display: inline-flex;
  align-items: center;
  padding: 4px;
  gap: 2px;
  min-width: min-content;
}

.glass-segmented__indicator {
  position: absolute;
  top: 4px;
  bottom: 4px;
  left: 0;
  z-index: 1;
  pointer-events: none;
  will-change: transform, width;

  &--animated {
    transition:
      transform $dur-md $ease-out-expo,
      width $dur-md $ease-out-expo;
  }

  @include reduced-motion {
    transition: none;
  }
}

.glass-segmented__tab {
  position: relative;
  z-index: 2;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 0;
  background: transparent;
  border-radius: $radius-full;
  font-family: $font-family;
  font-weight: 500;
  color: var(--color-text-secondary);
  white-space: nowrap;
  cursor: pointer;
  user-select: none;
  -webkit-tap-highlight-color: transparent;
  transition: color $dur-sm $ease-default;
  @include focus-ring;

  @include hover-only {
    &:hover:not(.is-active) {
      color: var(--color-text-primary);
    }
  }

  &.is-active {
    color: var(--color-text-primary);
    font-weight: 600;
  }

  @include reduced-motion {
    transition: none;
  }
}

.glass-segmented__icon {
  flex-shrink: 0;
}

.glass-segmented__label {
  line-height: 1.2;
}

.glass-segmented__count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 18px;
  padding: 0 6px;
  border-radius: $radius-full;
  background: rgba(var(--color-primary-rgb), 0.1);
  color: var(--color-primary);
  font-size: 11px;
  font-weight: 600;
  line-height: 1;
}

.glass-segmented--sm {
  .glass-segmented__tab {
    min-height: 36px;
    padding: 0 12px;
    font-size: $text-sm;

    @include up($bp-md) {
      min-height: 32px;
      padding: 0 14px;
    }
  }
}

.glass-segmented--md {
  .glass-segmented__tab {
    min-height: 40px;
    padding: 0 16px;
    font-size: $text-base;

    @include up($bp-md) {
      min-height: 38px;
      padding: 0 18px;
    }
  }
}

@media (pointer: coarse) {
  .glass-segmented .glass-segmented__tab {
    min-height: 44px;
    min-width: 44px;
  }
}

html[data-theme='dark'] .glass-segmented__tab.is-active,
html.dark .glass-segmented__tab.is-active {
  color: #ffffff;
}

html[data-theme='dark'] .glass-segmented__count,
html.dark .glass-segmented__count {
  background: rgba(var(--color-primary-rgb), 0.22);
  color: var(--color-primary-light);
}
</style>
