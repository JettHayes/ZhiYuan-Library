<template>
  <div
    class="empty-state"
    :class="{ 'empty-state--compact': compact }"
    role="status"
    aria-live="polite"
  >
    <div class="empty-state__icon" aria-hidden="true">
      <slot name="icon">
        <svg
          class="empty-state__svg"
          viewBox="0 0 140 112"
          fill="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <!-- 晴空柔光背景弧 -->
          <circle
            cx="70"
            cy="56"
            r="44"
            fill="var(--color-primary)"
            fill-opacity="0.08"
          />
          <circle
            cx="102"
            cy="26"
            r="14"
            fill="var(--color-accent)"
            fill-opacity="0.14"
          />
          <!-- 飘云/晴空细线 -->
          <path
            d="M22 44C26 40 33 40 37 44"
            stroke="var(--color-primary)"
            stroke-opacity="0.35"
            stroke-width="2"
            stroke-linecap="round"
          />
          <path
            d="M106 54C110 51 116 51 119 54"
            stroke="var(--color-accent)"
            stroke-opacity="0.45"
            stroke-width="2"
            stroke-linecap="round"
          />
          <!-- 展开的极简书本 -->
          <path
            d="M34 42C34 38.6863 36.6863 36 40 36H62C66.4183 36 70 39.5817 70 44V84C70 80.6863 67.3137 78 64 78H40C36.6863 78 34 75.3137 34 72V42Z"
            fill="var(--color-bg-card)"
            stroke="var(--color-primary)"
            stroke-opacity="0.45"
            stroke-width="2"
            stroke-linejoin="round"
          />
          <path
            d="M106 42C106 38.6863 103.314 36 100 36H78C73.5817 36 70 39.5817 70 44V84C70 80.6863 72.6863 78 76 78H100C103.314 78 106 75.3137 106 72V42Z"
            fill="var(--color-bg-card)"
            stroke="var(--color-primary)"
            stroke-opacity="0.45"
            stroke-width="2"
            stroke-linejoin="round"
          />
          <!-- 书页排版微线 -->
          <path
            d="M44 50H60M44 58H57M44 66H53"
            stroke="var(--color-text-tertiary)"
            stroke-opacity="0.55"
            stroke-width="2"
            stroke-linecap="round"
          />
          <path
            d="M80 50H96M80 58H93"
            stroke="var(--color-text-tertiary)"
            stroke-opacity="0.55"
            stroke-width="2"
            stroke-linecap="round"
          />
          <!-- 书签高亮 -->
          <path
            d="M88 36V51L92 48L96 51V36"
            fill="var(--color-accent)"
            fill-opacity="0.32"
            stroke="var(--color-primary)"
            stroke-width="1.6"
            stroke-linejoin="round"
          />
          <!-- 底部柔和投影线 -->
          <ellipse
            cx="70"
            cy="92"
            rx="38"
            ry="4"
            fill="var(--color-primary)"
            fill-opacity="0.1"
          />
        </svg>
      </slot>
    </div>

    <h3 class="empty-state__title">{{ title }}</h3>

    <p v-if="description" class="empty-state__desc">
      {{ description }}
    </p>

    <div v-if="$slots.action || actionText" class="empty-state__action">
      <slot name="action">
        <button
          type="button"
          class="empty-state__btn"
          @click="emit('action')"
        >
          {{ actionText }}
        </button>
      </slot>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '暂无相关内容'
  },
  description: {
    type: String,
    default: ''
  },
  actionText: {
    type: String,
    default: ''
  },
  compact: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['action'])
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: clamp(32px, 6vw, 60px) $space-lg;
  border-radius: $radius-xl;
  background: rgba(var(--glass-surface-rgb), 0.42);
  border: 1px dashed var(--color-border);

  &--compact {
    padding: 24px $space-md;
    border-radius: $radius-lg;

    .empty-state__svg {
      width: 96px;
      height: 76px;
    }

    .empty-state__title {
      font-size: 16px;
    }
  }

  &__icon {
    margin-bottom: 14px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--color-primary);
  }

  &__svg {
    width: 128px;
    height: 102px;
    display: block;
  }

  &__title {
    margin: 0;
    font-family: var(--font-display);
    font-size: 19px;
    font-weight: 700;
    line-height: 1.35;
    color: var(--color-text-primary);
  }

  &__desc {
    margin: 8px 0 0;
    max-width: 38ch;
    font-size: $text-base;
    line-height: 1.65;
    color: var(--color-text-secondary);
  }

  &__action {
    margin-top: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__btn {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-height: 44px;
    padding: 10px 22px;
    border: none;
    border-radius: $radius-full;
    background: var(--brand-gradient);
    color: var(--color-text-inverse);
    font-size: $text-base;
    font-weight: 600;
    cursor: pointer;
    box-shadow: 0 4px 14px rgba(var(--color-primary-rgb), 0.28);
    transition:
      transform $dur-sm $ease-out-expo,
      box-shadow $dur-sm $ease-out-expo,
      filter $dur-sm $ease-out-expo;
    @include focus-ring;

    @include hover-only {
      &:hover {
        transform: translateY(-2px);
        filter: brightness(1.06);
        box-shadow: 0 8px 22px rgba(var(--color-primary-rgb), 0.36);
      }
    }

    &:active {
      transform: translateY(0);
    }
  }

  @include reduced-motion {
    &__btn {
      transition: none;
    }
  }
}
</style>
