<template>
  <div
    class="stat-tile"
    :class="[
      `stat-tile--tone-${tone}`,
      `stat-tile--surface-${surface}`
    ]"
  >
    <div class="stat-tile__head">
      <span class="stat-tile__label">{{ label }}</span>
      <span v-if="icon" class="stat-tile__icon-wrap" aria-hidden="true">
        <component :is="icon" :size="18" :stroke-width="1.9" />
      </span>
    </div>

    <div class="stat-tile__value-row">
      <span ref="valueRef" class="stat-tile__value tabular-nums">
        {{ displayValue }}
      </span>
      <span v-if="suffix" class="stat-tile__suffix">
        {{ suffix }}
      </span>
    </div>

    <p v-if="subtext" class="stat-tile__subtext">
      {{ subtext }}
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useCountUp } from '@/motion/useCountUp'

const props = defineProps({
  label: {
    type: String,
    required: true
  },
  value: {
    type: Number,
    default: 0
  },
  suffix: {
    type: String,
    default: ''
  },
  subtext: {
    type: String,
    default: ''
  },
  icon: {
    type: [Object, Function],
    default: null
  },
  tone: {
    type: String,
    default: 'primary',
    validator: value => ['primary', 'accent', 'success', 'warning', 'lavender'].includes(value)
  },
  surface: {
    type: String,
    default: 'l0',
    validator: value => ['l0', 'plain'].includes(value)
  }
})

const valueRef = ref(null)
const { displayValue } = useCountUp(valueRef, () => props.value)
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.stat-tile {
  --stat-color: var(--color-primary);
  --stat-rgb: var(--color-primary-rgb);

  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 10px;
  min-width: 0;

  &--tone-primary {
    --stat-color: var(--color-primary);
    --stat-rgb: var(--color-primary-rgb);
  }

  &--tone-accent {
    --stat-color: var(--color-accent);
    --stat-rgb: var(--color-accent-rgb);
  }

  &--tone-success {
    --stat-color: var(--color-success);
    --stat-rgb: var(--color-success-rgb);
  }

  &--tone-warning {
    --stat-color: var(--color-warning);
    --stat-rgb: var(--color-warning-rgb);
  }

  &--tone-lavender {
    --stat-color: var(--color-lavender);
    --stat-rgb: var(--color-lavender-rgb);
  }

  &--surface-l0 {
    @include surface-l0($radius-lg);
    padding: 18px 20px;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: $radius-lg;
      right: $radius-lg;
      height: 1px;
      pointer-events: none;
      background: linear-gradient(
        90deg,
        transparent,
        rgba(var(--stat-rgb), 0.36),
        transparent
      );
    }
  }

  &--surface-plain {
    padding: 12px 14px;
    border-radius: $radius-md;
    background: rgba(var(--stat-rgb), 0.05);
    border: 1px solid rgba(var(--stat-rgb), 0.12);
  }

  &__head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
  }

  &__label {
    font-size: $text-sm;
    font-weight: 500;
    color: var(--color-text-secondary);
    line-height: 1.4;
  }

  &__icon-wrap {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 34px;
    height: 34px;
    flex-shrink: 0;
    border-radius: $radius-sm;
    color: var(--stat-color);
    background: rgba(var(--stat-rgb), 0.12);
  }

  &__value-row {
    display: flex;
    align-items: baseline;
    gap: 5px;
    min-width: 0;
  }

  &__value {
    font-family: $font-numeric;
    font-variant-numeric: tabular-nums;
    font-size: clamp(26px, 2.8vw, 34px);
    font-weight: 700;
    line-height: 1.1;
    letter-spacing: -0.02em;
    color: var(--color-text-primary);
  }

  &__suffix {
    font-size: $text-sm;
    font-weight: 600;
    color: var(--color-text-tertiary);
  }

  &__subtext {
    margin: 0;
    font-size: $text-xs;
    line-height: 1.45;
    color: var(--color-text-tertiary);
  }
}
</style>
