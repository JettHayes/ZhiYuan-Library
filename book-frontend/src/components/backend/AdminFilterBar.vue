<template>
  <div class="admin-filter-bar" :class="{ 'is-mobile': isMobile }">
    <!-- 手机端 (<768px)：顶部快捷搜索 + 筛选抽屉按钮 -->
    <template v-if="isMobile">
      <div class="admin-filter-bar__mobile-row">
        <div class="admin-filter-bar__mobile-quick">
          <slot name="mobile-quick">
            <el-input
              v-model="keywordModel"
              :placeholder="keywordPlaceholder"
              clearable
              class="admin-filter-bar__keyword-input"
              @keyup.enter="handleSearch"
              @clear="handleSearch"
            >
              <template #prefix>
                <Search :size="16" :stroke-width="2" class="filter-icon" aria-hidden="true" />
              </template>
            </el-input>
          </slot>
        </div>

        <button
          v-if="hasAdvanced && $slots.default"
          type="button"
          class="admin-filter-bar__trigger"
          :class="{ 'is-active': activeCount > 0 }"
          :aria-label="activeCount > 0 ? `打开筛选条件，当前已启用 ${activeCount} 项` : '打开筛选条件'"
          @click="sheetVisible = true"
        >
          <SlidersHorizontal :size="16" :stroke-width="2" aria-hidden="true" />
          <span>筛选</span>
          <span v-if="activeCount > 0" class="admin-filter-bar__badge tabular-nums">
            {{ activeCount }}
          </span>
        </button>

        <button
          v-else
          type="button"
          class="admin-filter-bar__trigger admin-filter-bar__trigger--primary"
          aria-label="执行搜索"
          @click="handleSearch"
        >
          <Search :size="16" :stroke-width="2" aria-hidden="true" />
          <span>查询</span>
        </button>
      </div>

      <BottomSheet
        v-if="hasAdvanced && $slots.default"
        v-model="sheetVisible"
        title="筛选条件"
      >
        <div class="admin-filter-bar__sheet-fields">
          <slot />
        </div>

        <template #footer>
          <div class="admin-filter-bar__sheet-actions">
            <el-button class="sheet-btn" @click="handleSheetReset">
              <RotateCcw :size="15" :stroke-width="2" class="btn-icon" aria-hidden="true" />
              <span>重置</span>
            </el-button>
            <el-button type="primary" class="sheet-btn sheet-btn--primary" @click="handleSheetApply">
              <Search :size="15" :stroke-width="2" class="btn-icon" aria-hidden="true" />
              <span>应用筛选</span>
            </el-button>
          </div>
        </template>
      </BottomSheet>
    </template>

    <!-- 平板 (2 列) / 桌面 (多列自适应网格) -->
    <div v-else class="admin-filter-bar__panel">
      <div class="admin-filter-bar__grid">
        <div v-if="hasKeywordProp" class="admin-filter-bar__keyword-cell">
          <el-input
            v-model="keywordModel"
            :placeholder="keywordPlaceholder"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <Search :size="16" :stroke-width="2" class="filter-icon" aria-hidden="true" />
            </template>
          </el-input>
        </div>

        <slot />

        <div class="admin-filter-bar__actions">
          <slot name="actions">
            <el-button type="primary" @click="handleSearch">
              <Search :size="15" :stroke-width="2" class="btn-icon" aria-hidden="true" />
              <span>查询</span>
            </el-button>
            <el-button @click="handleReset">
              <RotateCcw :size="15" :stroke-width="2" class="btn-icon" aria-hidden="true" />
              <span>重置</span>
            </el-button>
          </slot>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { Search, SlidersHorizontal, RotateCcw } from 'lucide-vue-next'
import BottomSheet from '@/components/ui/BottomSheet.vue'
import { useBreakpoint } from '@/composables/useBreakpoint'

const props = defineProps({
  keyword: {
    type: String,
    default: undefined
  },
  keywordPlaceholder: {
    type: String,
    default: '输入关键词搜索...'
  },
  hasAdvanced: {
    type: Boolean,
    default: true
  },
  activeCount: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['update:keyword', 'search', 'reset'])

const { isMobile } = useBreakpoint()
const sheetVisible = ref(false)
const internalKeyword = ref('')

const hasKeywordProp = computed(() => props.keyword !== undefined)

const keywordModel = computed({
  get: () => (hasKeywordProp.value ? props.keyword : internalKeyword.value),
  set: value => {
    internalKeyword.value = value
    emit('update:keyword', value)
  }
})

watch(isMobile, mobile => {
  if (!mobile && sheetVisible.value) {
    sheetVisible.value = false
  }
})

const handleSearch = () => {
  emit('search')
}

const handleReset = () => {
  if (hasKeywordProp.value) {
    emit('update:keyword', '')
  } else {
    internalKeyword.value = ''
  }
  emit('reset')
}

const handleSheetApply = () => {
  sheetVisible.value = false
  emit('search')
}

const handleSheetReset = () => {
  sheetVisible.value = false
  handleReset()
}
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.admin-filter-bar {
  min-width: 0;

  .filter-icon {
    color: var(--color-text-tertiary);
    flex-shrink: 0;
  }

  .btn-icon {
    margin-right: 5px;
    flex-shrink: 0;
  }

  &__mobile-row {
    display: flex;
    align-items: stretch;
    gap: $space-sm;
  }

  &__mobile-quick {
    flex: 1 1 auto;
    min-width: 0;

    :deep(.el-input__wrapper) {
      min-height: 44px;
      border-radius: $radius-md;
    }
  }

  &__trigger {
    position: relative;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    flex-shrink: 0;
    min-height: 44px;
    padding: 0 14px;
    border-radius: $radius-md;
    border: 1px solid var(--color-border);
    background: var(--color-bg-card);
    color: var(--color-text-primary);
    font-size: $text-base;
    font-weight: 500;
    cursor: pointer;
    box-shadow: var(--shadow-sm);
    transition:
      border-color $dur-xs $ease-default,
      background-color $dur-xs $ease-default,
      color $dur-xs $ease-default;
    @include focus-ring;

    &.is-active {
      border-color: rgba(var(--color-primary-rgb), 0.45);
      background: rgba(var(--color-primary-rgb), 0.08);
      color: var(--color-primary);
    }

    &--primary {
      border-color: transparent;
      background: var(--brand-gradient);
      color: #ffffff;
    }

    @include reduced-motion {
      transition: none;
    }
  }

  &__badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 20px;
    height: 20px;
    padding: 0 6px;
    border-radius: $radius-full;
    background: var(--color-primary);
    color: #ffffff;
    font-size: 11px;
    font-weight: 700;
    line-height: 1;
  }

  &__sheet-fields {
    display: flex;
    flex-direction: column;
    gap: 14px;

    :deep(.el-form) {
      display: flex;
      flex-direction: column;
      gap: 14px;
    }

    :deep(.el-form-item) {
      margin: 0 !important;
      display: flex;
      flex-direction: column;
      align-items: stretch;
    }

    :deep(.el-form-item__label) {
      justify-content: flex-start;
      padding-bottom: 6px;
      line-height: 1.3;
      height: auto;
      font-size: $text-sm;
      color: var(--color-text-secondary);
    }

    :deep(.el-input),
    :deep(.el-select),
    :deep(.el-tree-select),
    :deep(.el-date-editor),
    :deep(.el-cascader) {
      width: 100% !important;
    }
  }

  &__sheet-actions {
    display: grid;
    grid-template-columns: 1fr 1.4fr;
    gap: 10px;

    .sheet-btn {
      width: 100%;
      min-height: 44px;
      margin: 0;
      border-radius: $radius-md;
      font-weight: 600;
    }
  }

  // 平板 / 桌面 L0 筛选卡
  &__panel {
    @include surface-l0($radius-lg);
    padding: $space-md;

    @include up($bp-xl) {
      padding: 16px 18px;
    }
  }

  &__grid {
    display: grid;
    grid-template-columns: minmax(0, 1fr);
    gap: 12px;
    align-items: end;

    // 平板 (768–1279px)：2 列网格
    @include up($bp-md) {
      grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    // 桌面 (≥1280px)：多列自适应网格
    @include up($bp-xl) {
      grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
    }

    // 兼容插槽内传入 <el-form> 或直接传入表单项
    :deep(> .el-form) {
      display: contents;
    }

    :deep(.el-form-item) {
      margin: 0 !important;
      min-width: 0;
    }

    :deep(.el-form-item__content) {
      min-width: 0;
    }

    :deep(.el-input),
    :deep(.el-select),
    :deep(.el-tree-select),
    :deep(.el-date-editor),
    :deep(.el-cascader) {
      width: 100% !important;
    }
  }

  &__keyword-cell {
    min-width: 0;
  }

  &__actions {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-end;
    gap: $space-sm;

    @include up($bp-md) {
      grid-column: 1 / -1;
    }

    @include up($bp-xl) {
      grid-column: auto;
      justify-self: end;
    }
  }
}
</style>
