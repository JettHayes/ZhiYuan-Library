<template>
  <el-drawer
    v-model="visible"
    direction="btt"
    :size="size"
    :with-header="false"
    append-to-body
    :class="['app-bottom-sheet', { 'app-bottom-sheet--auto': size === 'auto' }]"
    modal-class="app-bottom-sheet-overlay"
    :style="{ '--sheet-max-height': maxHeight }"
    @close="handleClose"
  >
    <div class="bottom-sheet">
      <div class="bottom-sheet__handle" aria-hidden="true">
        <span class="bottom-sheet__handle-bar" />
      </div>

      <header
        v-if="title || showClose || $slots.header"
        class="bottom-sheet__header"
      >
        <div class="bottom-sheet__title-wrap">
          <slot name="header">
            <h3 v-if="title" class="bottom-sheet__title">{{ title }}</h3>
          </slot>
        </div>

        <button
          v-if="showClose"
          type="button"
          class="bottom-sheet__close"
          aria-label="关闭抽屉"
          @click="closeSheet"
        >
          <X :size="18" aria-hidden="true" />
        </button>
      </header>

      <div
        class="bottom-sheet__body"
        :class="{ 'bottom-sheet__body--safe-end': !$slots.footer }"
        data-lenis-prevent
      >
        <slot />
      </div>

      <footer v-if="$slots.footer" class="bottom-sheet__footer">
        <slot name="footer" />
      </footer>
    </div>
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'
import { X } from 'lucide-vue-next'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: ''
  },
  size: {
    type: String,
    default: 'auto'
  },
  maxHeight: {
    type: String,
    default: '82vh'
  },
  showClose: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'close'])

const visible = computed({
  get: () => props.modelValue,
  set: value => emit('update:modelValue', value)
})

function closeSheet() {
  visible.value = false
}

function handleClose() {
  emit('close')
}
</script>

<style lang="scss">
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.app-bottom-sheet-overlay {
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
}

.app-bottom-sheet.el-drawer.btt {
  max-height: var(--sheet-max-height, 82vh);
  border-radius: $radius-xl $radius-xl 0 0;
  background: rgba(var(--glass-surface-rgb), 0.88);
  backdrop-filter: blur(22px) saturate(1.4);
  -webkit-backdrop-filter: blur(22px) saturate(1.4);
  border: 1px solid var(--glass-border);
  border-bottom: 0;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.72),
    0 -12px 40px rgba(var(--color-shadow-rgb), 0.18);
  overflow: hidden;

  &.app-bottom-sheet--auto {
    height: auto !important;
  }

  @include up($bp-md) {
    max-width: 640px;
    margin: 0 auto;
  }

  .el-drawer__body {
    padding: 0;
    display: flex;
    flex-direction: column;
    max-height: inherit;
    overflow: hidden;
  }
}

html[data-theme='dark'] .app-bottom-sheet.el-drawer.btt,
html.dark .app-bottom-sheet.el-drawer.btt {
  background: rgba(var(--glass-surface-rgb), 0.86);
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.16),
    0 -12px 44px rgba(0, 0, 0, 0.48);
}
</style>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.bottom-sheet {
  display: flex;
  flex-direction: column;
  width: 100%;
  max-height: var(--sheet-max-height, 82vh);
  min-height: 0;
}

.bottom-sheet__handle {
  display: flex;
  justify-content: center;
  padding: 10px 0 6px;
  flex-shrink: 0;
}

.bottom-sheet__handle-bar {
  width: 40px;
  height: 4px;
  border-radius: $radius-full;
  background: rgba(var(--color-text-tertiary-rgb), 0.45);
}

.bottom-sheet__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-md;
  padding: 6px $space-md 12px;
  border-bottom: 1px solid var(--color-border-light);
  flex-shrink: 0;

  @include up($bp-md) {
    padding: 8px $space-lg 14px;
  }
}

.bottom-sheet__title-wrap {
  min-width: 0;
  flex: 1 1 auto;
}

.bottom-sheet__title {
  margin: 0;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.3;
}

.bottom-sheet__close {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--color-text-tertiary-rgb), 0.14);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: background-color $dur-xs $ease-default, color $dur-xs $ease-default;
  @include focus-ring;

  @include hover-only {
    &:hover {
      background: rgba(var(--color-text-tertiary-rgb), 0.24);
      color: var(--color-text-primary);
    }
  }

  @include reduced-motion {
    transition: none;
  }
}

.bottom-sheet__body {
  flex: 1 1 auto;
  min-height: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
  padding: $space-md;
  @include custom-scrollbar(4px);

  @include up($bp-md) {
    padding: $space-lg;
  }

  &--safe-end {
    @include safe-bottom($space-lg);
  }
}

.bottom-sheet__footer {
  flex-shrink: 0;
  padding: 12px $space-md 0;
  border-top: 1px solid var(--color-border-light);
  background: rgba(var(--glass-surface-rgb), 0.56);
  @include safe-bottom($space-md);

  @include up($bp-md) {
    padding-left: $space-lg;
    padding-right: $space-lg;
  }
}
</style>
