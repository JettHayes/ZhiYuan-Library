<template>
  <header
    class="page-hero"
    :class="`page-hero--align-${align}`"
  >
    <div class="page-hero__main">
      <div class="page-hero__copy">
        <p v-if="eyebrow" class="page-hero__eyebrow">
          {{ eyebrow }}
        </p>

        <div class="page-hero__title-row">
          <h1 class="page-hero__title">
            {{ title }}
          </h1>

          <span
            v-if="hasCount"
            class="page-hero__count"
            :aria-label="`共 ${count} ${countLabel}`"
          >
            <span class="page-hero__count-value tabular-nums">{{ count }}</span>
            <span v-if="countLabel" class="page-hero__count-label">{{ countLabel }}</span>
          </span>
        </div>

        <p v-if="subtitle" class="page-hero__subtitle">
          {{ subtitle }}
        </p>
      </div>

      <div v-if="$slots.actions" class="page-hero__actions">
        <slot name="actions" />
      </div>
    </div>

    <div v-if="$slots.extra" class="page-hero__extra">
      <slot name="extra" />
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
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
  count: {
    type: [Number, String],
    default: null
  },
  countLabel: {
    type: String,
    default: '条'
  },
  align: {
    type: String,
    default: 'left',
    validator: value => ['left', 'center'].includes(value)
  }
})

const hasCount = computed(() => (
  props.count !== null && props.count !== undefined && props.count !== ''
))
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.page-hero {
  position: relative;
  padding-bottom: $space-lg;
  margin-bottom: $space-lg;

  // 底部晴空弧光细线分隔
  &::after {
    content: '';
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    height: 1px;
    background: linear-gradient(
      90deg,
      rgba(var(--color-primary-rgb), 0.28) 0%,
      rgba(var(--color-accent-rgb), 0.22) 38%,
      var(--color-border-light) 75%,
      transparent 100%
    );
  }

  &__main {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    justify-content: space-between;
    gap: 16px 28px;

    @include up($bp-md) {
      flex-direction: row;
      align-items: flex-end;
    }
  }

  &__copy {
    display: flex;
    flex-direction: column;
    gap: 8px;
    min-width: 0;
  }

  &__eyebrow {
    margin: 0;
    @include eyebrow;
  }

  &__title-row {
    display: flex;
    flex-wrap: wrap;
    align-items: baseline;
    gap: 10px 14px;
  }

  &__title {
    margin: 0;
    @include display-title;
    font-size: $fs-h1;
  }

  &__count {
    display: inline-flex;
    align-items: baseline;
    gap: 3px;
    padding: 4px 12px;
    border-radius: $radius-full;
    background: rgba(var(--color-primary-rgb), 0.1);
    border: 1px solid rgba(var(--color-primary-rgb), 0.18);
    color: var(--color-primary);
    font-size: $text-sm;
    font-weight: 600;
    line-height: 1.4;
    transform: translateY(-2px);
  }

  &__count-value {
    font-weight: 700;
  }

  &__count-label {
    font-size: $text-xs;
    opacity: 0.85;
  }

  &__subtitle {
    margin: 2px 0 0;
    max-width: 60ch;
    font-size: 15px;
    line-height: 1.68;
    color: var(--color-text-secondary);

    @include up($bp-lg) {
      font-size: 16px;
    }
  }

  &__actions {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 10px;
    flex-shrink: 0;
  }

  &__extra {
    margin-top: 20px;
  }

  // 居中模式
  &--align-center {
    text-align: center;

    &::after {
      background: linear-gradient(
        90deg,
        transparent 0%,
        rgba(var(--color-primary-rgb), 0.26) 35%,
        rgba(var(--color-accent-rgb), 0.24) 65%,
        transparent 100%
      );
    }

    .page-hero__main {
      flex-direction: column;
      align-items: center;
    }

    .page-hero__copy {
      align-items: center;
    }

    .page-hero__title-row {
      justify-content: center;
    }

    .page-hero__actions {
      justify-content: center;
    }

    .page-hero__extra {
      display: flex;
      justify-content: center;
    }
  }
}
</style>
