<template>
  <button
    ref="buttonRef"
    :type="nativeType"
    :disabled="isDisabled"
    :aria-label="ariaLabel"
    :aria-busy="loading ? 'true' : undefined"
    class="glass-btn"
    :class="[
      `glass-btn--${variant}`,
      `glass-btn--${size}`,
      {
        'glass-btn--block': block,
        'glass-btn--loading': loading,
        'glass-btn--disabled': isDisabled
      }
    ]"
  >
    <LgSurface
      class="glass-btn__surface"
      preset="button"
      :disabled="isDisabled"
      :force-fallback="variant === 'ghost'"
    >
      <span
        v-if="variant === 'primary'"
        class="glass-btn__tint"
        aria-hidden="true"
      />
      <span class="glass-btn__inner">
        <Loader2
          v-if="loading"
          class="glass-btn__spinner"
          :size="spinnerSize"
          aria-hidden="true"
        />
        <slot />
      </span>
    </LgSurface>
  </button>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Loader2 } from 'lucide-vue-next'
import LgSurface from './LgSurface.vue'
import { useMagnetic } from '@/motion/useMagnetic'

const props = defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: value => ['primary', 'secondary', 'ghost'].includes(value)
  },
  size: {
    type: String,
    default: 'md',
    validator: value => ['sm', 'md', 'lg'].includes(value)
  },
  nativeType: {
    type: String,
    default: 'button',
    validator: value => ['button', 'submit', 'reset'].includes(value)
  },
  disabled: {
    type: Boolean,
    default: false
  },
  loading: {
    type: Boolean,
    default: false
  },
  block: {
    type: Boolean,
    default: false
  },
  magnetic: {
    type: Boolean,
    default: true
  },
  ariaLabel: {
    type: String,
    default: undefined
  }
})

const buttonRef = ref(null)

const isDisabled = computed(() => props.disabled || props.loading)
const magneticEnabled = computed(() => props.magnetic && !isDisabled.value)
const spinnerSize = computed(() => {
  if (props.size === 'sm') return 15
  if (props.size === 'lg') return 19
  return 17
})

useMagnetic(buttonRef, {
  maxDistance: 8,
  enabled: magneticEnabled
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.glass-btn {
  position: relative;
  display: inline-flex;
  align-items: stretch;
  justify-content: center;
  padding: 0;
  border: 0;
  background: transparent;
  border-radius: $radius-full;
  font-family: $font-family;
  font-weight: 600;
  line-height: 1;
  text-decoration: none;
  white-space: nowrap;
  user-select: none;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
  transition: transform $dur-xs $ease-out-expo, opacity $dur-xs $ease-default;
  @include focus-ring;

  &--block {
    display: flex;
    width: 100%;
  }

  &--disabled {
    cursor: not-allowed;
  }

  &:active:not(:disabled) {
    transform: scale(0.97);
  }

  @include reduced-motion {
    transition: none;

    &:active:not(:disabled) {
      transform: none;
    }
  }
}

.glass-btn__surface {
  width: 100%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.glass-btn__tint {
  position: absolute;
  inset: 0;
  z-index: 0;
  border-radius: inherit;
  pointer-events: none;
  background: linear-gradient(
    135deg,
    rgba(79, 139, 255, 0.84) 0%,
    rgba(43, 108, 246, 0.88) 55%,
    rgba(129, 140, 248, 0.8) 130%
  );
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.36);
  transition: filter $dur-sm $ease-default, opacity $dur-sm $ease-default;
}

.glass-btn__inner {
  position: relative;
  z-index: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  letter-spacing: 0.01em;
}

.glass-btn__spinner {
  flex-shrink: 0;
  animation: spin 0.85s linear infinite;

  @include reduced-motion {
    animation: none;
  }
}

// === Sizes (mobile-first, touch targets >= 44px) ===
.glass-btn--sm {
  font-size: $text-sm;

  .glass-btn__inner {
    min-height: 40px;
    padding: 0 16px;
    gap: 6px;

    @include up($bp-md) {
      min-height: 36px;
      padding: 0 14px;
    }
  }
}

.glass-btn--md {
  font-size: $text-base;

  .glass-btn__inner {
    min-height: 44px;
    padding: 0 22px;
  }
}

.glass-btn--lg {
  font-size: $text-md;

  .glass-btn__inner {
    min-height: 48px;
    padding: 0 26px;

    @include up($bp-md) {
      min-height: 52px;
      padding: 0 32px;
    }
  }
}

// === Variants ===
.glass-btn--primary {
  color: #ffffff;

  .glass-btn__surface {
    color: #ffffff;
    border-color: rgba(255, 255, 255, 0.34);
    box-shadow:
      inset 0 1px 0 rgba(255, 255, 255, 0.42),
      0 8px 24px rgba(var(--color-primary-rgb), 0.32);
  }

  @include hover-only {
    &:hover:not(:disabled) {
      .glass-btn__tint {
        filter: brightness(1.07);
      }

      .glass-btn__surface {
        box-shadow:
          inset 0 1px 0 rgba(255, 255, 255, 0.5),
          0 12px 30px rgba(var(--color-primary-rgb), 0.4);
      }
    }
  }
}

.glass-btn--secondary {
  color: var(--color-text-primary);

  .glass-btn__surface {
    color: var(--color-text-primary);
  }

  @include hover-only {
    &:hover:not(:disabled) .glass-btn__surface {
      border-color: rgba(var(--color-primary-rgb), 0.36);
      box-shadow:
        inset 0 1px 0 rgba(255, 255, 255, 0.8),
        0 8px 24px rgba(var(--color-primary-rgb), 0.16);
    }
  }
}

.glass-btn--ghost {
  color: var(--color-text-primary);

  .glass-btn__surface {
    color: var(--color-text-primary);
    background: transparent;
    border-color: transparent;
    box-shadow: none;
    backdrop-filter: none;
    -webkit-backdrop-filter: none;
  }

  @include hover-only {
    &:hover:not(:disabled) .glass-btn__surface {
      background: rgba(var(--glass-surface-rgb), 0.62);
      border-color: var(--glass-border);
      backdrop-filter: blur(14px) saturate(1.3);
      -webkit-backdrop-filter: blur(14px) saturate(1.3);
      box-shadow: var(--shadow-sm);
    }
  }
}

@media (pointer: coarse) {
  .glass-btn--sm .glass-btn__inner {
    min-height: 44px;
  }
}

html[data-theme='dark'] .glass-btn--secondary,
html.dark .glass-btn--secondary,
html[data-theme='dark'] .glass-btn--ghost,
html.dark .glass-btn--ghost {
  color: #ffffff;

  .glass-btn__surface {
    color: #ffffff;
  }
}

html[data-theme='dark'] .glass-btn--primary .glass-btn__tint,
html.dark .glass-btn--primary .glass-btn__tint {
  background: linear-gradient(
    135deg,
    rgba(110, 162, 255, 0.86) 0%,
    rgba(43, 108, 246, 0.9) 55%,
    rgba(129, 140, 248, 0.84) 130%
  );
}
</style>
