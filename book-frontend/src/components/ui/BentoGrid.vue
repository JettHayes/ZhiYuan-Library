<template>
  <div class="bento-grid" :style="gridStyle">
    <slot />
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  cols: {
    type: Number,
    default: 4,
    validator: value => value >= 1 && value <= 6
  },
  gap: {
    type: [String, Number],
    default: '20px'
  }
})

const gridStyle = computed(() => {
  const normalizedGap = typeof props.gap === 'number' ? `${props.gap}px` : props.gap
  return {
    '--bento-cols': String(props.cols),
    '--bento-gap': normalizedGap
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.bento-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  grid-auto-flow: dense;
  gap: var(--bento-gap, 20px);

  @include up($bp-md) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  @include up($bp-xl) {
    grid-template-columns: repeat(var(--bento-cols, 4), minmax(0, 1fr));
  }
}
</style>
