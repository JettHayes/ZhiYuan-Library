<template>
  <section
    class="bento-tile"
    :class="[
      `bento-tile--surface-${surface}`,
      `bento-tile--pad-${padding}`,
      { 'bento-tile--interactive': interactive }
    ]"
    :style="tileStyle"
    :tabindex="interactive ? 0 : undefined"
  >
    <slot />
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  colSpan: {
    type: Number,
    default: 1,
    validator: value => value >= 1 && value <= 4
  },
  rowSpan: {
    type: Number,
    default: 1,
    validator: value => value >= 1 && value <= 2
  },
  tabletSpan: {
    type: Number,
    default: 1,
    validator: value => value >= 1 && value <= 2
  },
  surface: {
    type: String,
    default: 'l0',
    validator: value => ['l0', 'l1', 'hero'].includes(value)
  },
  padding: {
    type: String,
    default: 'lg',
    validator: value => ['md', 'lg'].includes(value)
  },
  interactive: {
    type: Boolean,
    default: false
  }
})

const tileStyle = computed(() => ({
  '--tile-col-span': String(props.colSpan),
  '--tile-row-span': String(props.rowSpan),
  '--tile-tablet-span': String(props.tabletSpan)
}))
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.bento-tile {
  position: relative;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
  transition:
    transform $dur-md $ease-out-expo,
    box-shadow $dur-md $ease-out-expo,
    border-color $dur-sm $ease-out-expo;

  @include up($bp-md) {
    grid-column: span var(--tile-tablet-span, 1);
  }

  @include up($bp-xl) {
    grid-column: span var(--tile-col-span, 1);
    grid-row: span var(--tile-row-span, 1);
  }

  &--surface-l0 {
    @include surface-l0($radius-xl);

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: $radius-xl;
      right: $radius-xl;
      height: 1px;
      pointer-events: none;
      background: linear-gradient(
        90deg,
        transparent,
        rgba(var(--color-primary-rgb), 0.3),
        rgba(var(--color-accent-rgb), 0.24),
        transparent
      );
    }
  }

  &--surface-l1 {
    @include surface-l1($radius-xl, 0.72);
  }

  &--surface-hero {
    border-radius: $radius-xl;
    background: var(--brand-hero-gradient);
    border: 1px solid rgba(255, 255, 255, 0.2);
    box-shadow: var(--shadow-lg);
    color: #ffffff;

    &::after {
      content: '';
      position: absolute;
      inset: 0;
      pointer-events: none;
      background: radial-gradient(
        circle at 88% 12%,
        rgba(255, 255, 255, 0.22),
        transparent 52%
      );
    }

    :deep(h1),
    :deep(h2),
    :deep(h3),
    :deep(h4) {
      color: #ffffff;
    }

    :deep(p) {
      color: rgba(255, 255, 255, 0.84);
    }
  }

  &--pad-md {
    padding: $space-md;

    @include up($bp-md) {
      padding: 20px;
    }
  }

  &--pad-lg {
    padding: 20px;

    @include up($bp-md) {
      padding: $space-lg;
    }
  }

  &--interactive {
    cursor: pointer;
    @include focus-ring;

    @include hover-only {
      &:hover {
        transform: translateY(-3px);
        box-shadow: var(--shadow-lg);
        border-color: rgba(var(--color-primary-rgb), 0.3);
      }
    }
  }

  @include reduced-motion {
    transition: none;
  }
}
</style>
