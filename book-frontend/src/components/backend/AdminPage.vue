<template>
  <section class="admin-page">
    <PageHero
      :eyebrow="eyebrow"
      :title="title"
      :subtitle="subtitle"
      :count="count"
      :count-label="countLabel"
      class="admin-page__hero"
    >
      <template v-if="$slots.actions" #actions>
        <slot name="actions" />
      </template>
      <template v-if="$slots.extra" #extra>
        <slot name="extra" />
      </template>
    </PageHero>

    <div v-if="$slots.filters" class="admin-page__filters">
      <slot name="filters" />
    </div>

    <div class="admin-page__content">
      <slot />
    </div>

    <div v-if="$slots.pagination" class="admin-page__pagination">
      <slot name="pagination" />
    </div>
  </section>
</template>

<script setup>
import PageHero from '@/components/ui/PageHero.vue'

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
  count: {
    type: [Number, String],
    default: null
  },
  countLabel: {
    type: String,
    default: '条'
  }
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

// 外层不额外加大 padding，由 BackendLayout .content-container 统一控制边距
.admin-page {
  display: flex;
  flex-direction: column;
  gap: $space-md;
  min-width: 0;
  @include admin-toolbar-button-micro;

  @include up($bp-md) {
    gap: 20px;
  }

  &__hero {
    margin-bottom: 0;
    padding-bottom: $space-md;

    @include up($bp-md) {
      padding-bottom: 18px;
    }

    :deep(.page-hero__title) {
      font-size: clamp(22px, 2.4vw, 30px);
    }

    :deep(.page-hero__subtitle) {
      font-size: $text-base;
    }
  }

  &__filters {
    min-width: 0;
  }

  &__content {
    min-width: 0;
  }

  &__pagination {
    display: flex;
    justify-content: center;
    padding-top: $space-xs;

    @include up($bp-md) {
      justify-content: flex-end;
    }
  }
}
</style>
