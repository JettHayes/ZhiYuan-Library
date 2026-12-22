<template>
  <form
    class="glass-search"
    :class="[
      `glass-search--${size}`,
      {
        'glass-search--loading': loading,
        'glass-search--inline': variant === 'inline',
        'glass-search--no-btn': hideButton
      }
    ]"
    role="search"
    @submit.prevent="handleSubmit"
  >
    <LgSurface
      class="glass-search__surface"
      preset="search"
      :radius="variant === 'inline' ? 16 : undefined"
    >
      <div class="glass-search__inner">
        <span class="glass-search__leading" aria-hidden="true">
          <Loader2
            v-if="loading && (hideButton || variant === 'inline')"
            class="glass-search__spinner"
            :size="iconSize"
          />
          <Search v-else :size="iconSize" />
        </span>

        <input
          ref="inputRef"
          :value="modelValue"
          type="search"
          class="glass-search__input"
          :placeholder="placeholder"
          :maxlength="maxLength"
          :aria-label="placeholder"
          enterkeyhint="search"
          autocomplete="off"
          @input="handleInput"
          @compositionstart="composing = true"
          @compositionend="finishComposition"
        >

        <button
          v-if="clearable && hasValue && !loading"
          type="button"
          class="glass-search__clear"
          aria-label="清空搜索"
          @click="handleClear"
        >
          <X :size="15" aria-hidden="true" />
        </button>

        <button
          v-if="!hideButton"
          type="submit"
          class="glass-search__submit"
          :disabled="loading"
          :aria-busy="loading ? 'true' : undefined"
        >
          <Loader2
            v-if="loading && variant !== 'inline'"
            class="glass-search__spinner"
            :size="15"
            aria-hidden="true"
          />
          <span>{{ buttonText }}</span>
        </button>
      </div>
    </LgSurface>
  </form>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Loader2, Search, X } from 'lucide-vue-next'
import LgSurface from './LgSurface.vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  maxLength: Number,
  placeholder: {
    type: String,
    default: '搜索书名、作者或关键词...'
  },
  variant: {
    type: String,
    default: 'default',
    validator: value => ['default', 'inline'].includes(value)
  },
  size: {
    type: String,
    default: 'md',
    validator: value => ['md', 'lg'].includes(value)
  },
  clearable: {
    type: Boolean,
    default: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  buttonText: {
    type: String,
    default: '搜索'
  },
  hideButton: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'search', 'clear'])

const inputRef = ref(null)
let composing = false

const hasValue = computed(() => String(props.modelValue || '').length > 0)
const iconSize = computed(() => (props.size === 'lg' ? 19 : 17))

function handleInput(event) {
  if (composing || event.isComposing) return
  emit('update:modelValue', event.target.value)
}

function finishComposition(event) {
  composing = false
  emit('update:modelValue', event.target.value)
}

function handleSubmit() {
  if (props.loading || composing) return
  emit('search', props.modelValue)
}

function handleClear() {
  emit('update:modelValue', '')
  emit('clear')
  inputRef.value?.focus?.()
}

function focus() {
  inputRef.value?.focus?.()
}

function blur() {
  inputRef.value?.blur?.()
}

defineExpose({
  focus,
  blur,
  inputRef
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.glass-search {
  width: 100%;
}

.glass-search__surface {
  width: 100%;
  transition:
    box-shadow $dur-sm $ease-out-expo,
    border-color $dur-sm $ease-default;

  &:focus-within {
    border-color: rgba(var(--color-primary-rgb), 0.56);
    box-shadow:
      0 0 0 3px rgba(var(--color-primary-rgb), 0.2),
      var(--shadow-md);
  }

  @include reduced-motion {
    transition: none;
  }
}

.glass-search__inner {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  min-height: 46px;
  padding: 5px 6px 5px 16px;
}

.glass-search--no-btn .glass-search__inner {
  padding-right: 12px;
}

.glass-search--lg .glass-search__inner {
  min-height: 52px;
  padding: 6px 7px 6px 20px;

  @include up($bp-md) {
    min-height: 56px;
    padding: 6px 8px 6px 22px;
  }
}

.glass-search--lg.glass-search--no-btn .glass-search__inner {
  padding-right: 16px;
}

.glass-search__leading {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: var(--color-text-secondary);
}

.glass-search__input {
  flex: 1 1 auto;
  min-width: 0;
  height: 100%;
  border: 0;
  outline: none;
  background: transparent;
  font-family: $font-family;
  font-size: 15px;
  color: var(--color-text-primary);
  caret-color: var(--color-primary);

  &::placeholder {
    color: var(--color-text-tertiary);
  }

  &::-webkit-search-cancel-button,
  &::-webkit-search-decoration {
    -webkit-appearance: none;
    appearance: none;
  }

  @include up($bp-md) {
    font-size: $text-base;
  }
}

.glass-search--lg .glass-search__input {
  font-size: 15px;

  @include up($bp-md) {
    font-size: $text-md;
  }
}

.glass-search__clear {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 32px;
  height: 32px;
  border: 0;
  border-radius: 50%;
  background: rgba(var(--color-text-tertiary-rgb), 0.16);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: background-color $dur-xs $ease-default, color $dur-xs $ease-default;
  @include focus-ring;

  @include hover-only {
    &:hover {
      background: rgba(var(--color-text-tertiary-rgb), 0.28);
      color: var(--color-text-primary);
    }
  }

  @include reduced-motion {
    transition: none;
  }
}

.glass-search__submit {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  gap: 6px;
  min-height: 36px;
  padding: 0 18px;
  border: 0;
  border-radius: $radius-full;
  background: var(--brand-gradient);
  color: #ffffff;
  font-family: $font-family;
  font-size: $text-base;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(var(--color-primary-rgb), 0.28);
  transition:
    filter $dur-xs $ease-default,
    transform $dur-xs $ease-out-expo,
    box-shadow $dur-xs $ease-default;
  @include focus-ring;

  @include hover-only {
    &:hover:not(:disabled) {
      filter: brightness(1.07);
      box-shadow: 0 6px 18px rgba(var(--color-primary-rgb), 0.36);
    }
  }

  &:active:not(:disabled) {
    transform: scale(0.97);
  }

  &:disabled {
    opacity: 0.72;
    cursor: not-allowed;
  }

  @include reduced-motion {
    transition: none;

    &:active:not(:disabled) {
      transform: none;
    }
  }
}

.glass-search--lg .glass-search__submit {
  min-height: 40px;
  padding: 0 22px;

  @include up($bp-md) {
    min-height: 44px;
    padding: 0 26px;
  }
}

.glass-search--inline {
  .glass-search__surface {
    border-color: rgba(var(--color-primary-rgb), 0.16);
    box-shadow: inset 0 1px 0 var(--lg-highlight-top), var(--shadow-sm);

    &:focus-within {
      border-color: rgba(var(--color-primary-rgb), 0.52);
      box-shadow: 0 0 0 3px rgba(var(--color-primary-rgb), 0.1);
    }
  }

  .glass-search__inner {
    padding: 4px 5px 4px 16px;
    gap: 10px;
  }

  .glass-search__input {
    padding: 0;
    font-size: $text-md;

    @include up($bp-md) {
      font-size: 15px;
    }

    &::placeholder {
      color: var(--color-text-secondary);
      opacity: 0.8;
    }
  }

  .glass-search__leading {
    color: var(--color-primary);
  }

  .glass-search__submit {
    position: relative;
    padding: 0 16px;
    border-radius: $radius-sm;
    color: var(--color-primary);
    background: transparent;
    box-shadow: none;

    &::before {
      content: '';
      position: absolute;
      left: -5px;
      width: 1px;
      height: 18px;
      background: rgba(var(--color-primary-rgb), 0.2);
    }

    @include hover-only {
      &:hover:not(:disabled) {
        background: rgba(var(--color-primary-rgb), 0.09);
        box-shadow: none;
        filter: none;
      }
    }
  }
}

.glass-search__spinner {
  flex-shrink: 0;
  animation: spin 0.85s linear infinite;

  @include reduced-motion {
    animation: none;
  }
}

html[data-theme='dark'] .glass-search__input,
html.dark .glass-search__input {
  color: #ffffff;
}

html[data-theme='dark'] .glass-search__leading,
html.dark .glass-search__leading {
  color: var(--color-text-secondary);
}

@media (pointer: coarse) {
  .glass-search__clear {
    position: relative;

    &::after {
      content: '';
      position: absolute;
      inset: -6px;
    }
  }

  .glass-search .glass-search__submit {
    min-height: 44px;
  }
}
</style>
