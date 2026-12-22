<template>
  <div
    class="sticky-action-bar"
    role="region"
    :aria-label="ariaLabel"
  >
    <LgSurface
      class="sticky-action-bar__surface"
      preset="sheet"
    >
      <div class="sticky-action-bar__inner">
        <div v-if="$slots.left" class="sticky-action-bar__left">
          <slot name="left" />
        </div>

        <div v-if="$slots.default" class="sticky-action-bar__main">
          <slot />
        </div>

        <div v-if="$slots.right" class="sticky-action-bar__right">
          <slot name="right" />
        </div>
      </div>
    </LgSurface>
  </div>
</template>

<script setup>
import LgSurface from './LgSurface.vue'

defineProps({
  ariaLabel: {
    type: String,
    default: '底部操作栏'
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.sticky-action-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: $z-tabbar;
  display: flex;
  justify-content: center;
  padding-top: 8px;
  padding-left: 12px;
  padding-right: 12px;
  pointer-events: none;
  @include safe-bottom(12px);

  @include up($bp-sm) {
    padding-left: 16px;
    padding-right: 16px;
  }
}

.sticky-action-bar__surface {
  width: 100%;
  max-width: 540px;
  pointer-events: auto;
}

.sticky-action-bar__inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  min-height: 58px;
  padding: 8px 12px;

  @include up($bp-sm) {
    gap: 12px;
    padding: 10px 14px;
  }
}

.sticky-action-bar__left,
.sticky-action-bar__right {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.sticky-action-bar__main {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  flex: 1 1 auto;
  min-width: 0;
}
</style>
