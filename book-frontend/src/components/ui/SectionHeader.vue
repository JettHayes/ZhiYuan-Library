<template>
  <header class="section-header">
    <div class="section-header__lead">
      <p v-if="eyebrow" class="section-header__eyebrow">
        {{ eyebrow }}
      </p>
      <h2 class="section-header__title">
        {{ title }}
      </h2>
      <p v-if="subtitle" class="section-header__subtitle">
        {{ subtitle }}
      </p>
    </div>

    <div v-if="$slots.action || actionText" class="section-header__action">
      <slot name="action">
        <router-link
          v-if="to"
          :to="to"
          class="section-header__link"
        >
          <span>{{ actionText }}</span>
          <ArrowRight class="section-header__arrow" :size="16" aria-hidden="true" />
        </router-link>

        <button
          v-else
          type="button"
          class="section-header__link"
          @click="emit('action')"
        >
          <span>{{ actionText }}</span>
          <ArrowRight class="section-header__arrow" :size="16" aria-hidden="true" />
        </button>
      </slot>
    </div>
  </header>
</template>

<script setup>
import { ArrowRight } from 'lucide-vue-next'

defineProps({
  eyebrow: {
    type: String,
    default: ''
  },
  title: {
    type: String,
    required: true
  },
  subtitle: {
    type: String,
    default: ''
  },
  actionText: {
    type: String,
    default: ''
  },
  to: {
    type: [String, Object],
    default: null
  }
})

const emit = defineEmits(['action'])
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.section-header {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px 24px;
  margin-bottom: $space-lg;

  @include up($bp-sm) {
    flex-direction: row;
    align-items: flex-end;
  }

  &__lead {
    display: flex;
    flex-direction: column;
    gap: 6px;
    min-width: 0;
  }

  &__eyebrow {
    margin: 0;
    @include eyebrow;
  }

  &__title {
    margin: 0;
    @include display-title;
    font-size: $fs-h2;
  }

  &__subtitle {
    margin: 2px 0 0;
    font-size: $text-base;
    line-height: 1.6;
    color: var(--color-text-secondary);
    max-width: 56ch;

    @include up($bp-lg) {
      font-size: 15px;
    }
  }

  &__action {
    flex-shrink: 0;
  }

  &__link {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    min-height: 44px;
    padding: 8px 14px;
    border: 1px solid transparent;
    border-radius: $radius-full;
    background: transparent;
    color: var(--color-primary);
    font-size: $text-base;
    font-weight: 600;
    cursor: pointer;
    text-decoration: none;
    transition:
      background-color $dur-sm $ease-out-expo,
      border-color $dur-sm $ease-out-expo,
      color $dur-sm $ease-out-expo;
    @include focus-ring;

    @include hover-only {
      &:hover {
        background: rgba(var(--color-primary-rgb), 0.08);
        border-color: rgba(var(--color-primary-rgb), 0.16);

        .section-header__arrow {
          transform: translateX(4px);
        }
      }
    }

    &:active {
      background: rgba(var(--color-primary-rgb), 0.14);
    }
  }

  &__arrow {
    flex-shrink: 0;
    transition: transform $dur-sm $ease-out-expo;
  }

  @include reduced-motion {
    &__link,
    &__arrow {
      transition: none;
    }
  }
}
</style>
