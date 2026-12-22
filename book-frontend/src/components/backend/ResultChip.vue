<template>
  <div
    class="result-chip"
    :class="{ 'result-chip--filtered': filtered }"
    role="status"
    aria-live="polite"
  >
    <span class="result-chip__dot" aria-hidden="true" />
    <span class="result-chip__content">
      <slot>
        <span v-if="label" class="result-chip__label">{{ label }}</span>
        <strong class="result-chip__value tabular-nums">{{ total }}</strong>
        <span v-if="unit" class="result-chip__unit">{{ unit }}</span>
      </slot>
    </span>
  </div>
</template>

<script setup>
defineProps({
  total: {
    type: [Number, String],
    default: 0
  },
  label: {
    type: String,
    default: '共'
  },
  unit: {
    type: String,
    default: '条记录'
  },
  filtered: {
    type: Boolean,
    default: false
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.result-chip {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  min-height: 30px;
  padding: 4px 12px;
  border-radius: $radius-full;
  background: rgba(var(--color-primary-rgb), 0.08);
  border: 1px solid rgba(var(--color-primary-rgb), 0.18);
  color: var(--color-text-secondary);
  font-size: $text-sm;
  line-height: 1.4;
  transition:
    background-color $dur-xs $ease-default,
    border-color $dur-xs $ease-default,
    color $dur-xs $ease-default;

  &__dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: var(--color-primary);
    opacity: 0.72;
    flex-shrink: 0;
  }

  &__content {
    display: inline-flex;
    align-items: baseline;
    gap: 4px;
  }

  &__value {
    font-weight: 700;
    color: var(--color-primary);
  }

  &__label,
  &__unit {
    color: inherit;
  }

  &--filtered {
    background: rgba(var(--color-primary-rgb), 0.13);
    border-color: rgba(var(--color-primary-rgb), 0.34);
    color: var(--color-text-primary);

    .result-chip__dot {
      background: var(--color-accent);
      opacity: 1;
      box-shadow: 0 0 0 3px rgba(var(--color-accent-rgb), 0.2);
    }
  }

  @include reduced-motion {
    transition: none;
  }
}
</style>
