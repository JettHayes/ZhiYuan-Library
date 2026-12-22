<template>
  <div
    class="admin-data-view"
    :class="rootClass"
    :style="rootStyle"
  >
    <!-- 手机端 (<768px)：L0 卡片列表视图 -->
    <template v-if="isMobile">
      <div v-if="loading && data.length === 0" class="admin-data-view__skeletons" aria-busy="true">
        <div v-for="n in 3" :key="n" class="admin-data-skeleton">
          <div class="admin-data-skeleton__line admin-data-skeleton__line--title" />
          <div class="admin-data-skeleton__line admin-data-skeleton__line--mid" />
          <div class="admin-data-skeleton__line admin-data-skeleton__line--short" />
        </div>
      </div>

      <template v-else-if="!loading && data.length === 0">
        <slot name="empty">
          <EmptyState
            :title="emptyTitle"
            :description="emptyDescription"
            compact
          />
        </slot>
      </template>

      <div v-else v-loading="loading" class="admin-data-view__mobile-wrap">
        <div v-if="selectable" class="admin-data-view__select-bar">
          <el-checkbox
            :model-value="isAllSelected"
            :indeterminate="isIndeterminate"
            @change="handleToggleSelectAll"
          >
            全选
          </el-checkbox>
          <span class="admin-data-view__select-count tabular-nums">
            已选 {{ selectedKeys.size }} / {{ data.length }} 项
          </span>
        </div>

        <div class="admin-data-view__cards">
          <article
            v-for="(row, index) in data"
            :key="getRowKey(row, index)"
            class="admin-data-card"
            :class="{
              'is-selectable': selectable,
              'is-selected': selectable && isRowSelected(row, index)
            }"
          >
            <div v-if="selectable" class="admin-data-card__check">
              <el-checkbox
                :model-value="isRowSelected(row, index)"
                :aria-label="`选择第 ${index + 1} 项`"
                @change="checked => handleToggleRow(row, index, checked)"
              />
            </div>

            <div class="admin-data-card__body">
              <slot name="card" :row="row" :index="index" />
            </div>
          </article>
        </div>
      </div>
    </template>

    <!-- 平板 / 桌面 (≥768px)：重皮化 el-table -->
    <template v-else>
      <div class="admin-data-view__table-card">
        <template v-if="!loading && data.length === 0">
          <div class="admin-data-view__empty-wrap">
            <slot name="empty">
              <EmptyState
                :title="emptyTitle"
                :description="emptyDescription"
              />
            </slot>
          </div>
        </template>

        <el-table
          v-else
          ref="tableRef"
          v-loading="loading"
          v-bind="tableAttrs"
          :data="data"
          :row-key="rowKey"
          :stripe="false"
          class="admin-data-table"
          @selection-change="handleTableSelectionChange"
        >
          <el-table-column
            v-if="selectable"
            type="selection"
            width="48"
            align="center"
          />
          <slot name="table" />
        </el-table>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, ref, useAttrs, watch } from 'vue'
import EmptyState from '@/components/ui/EmptyState.vue'
import { useBreakpoint } from '@/composables/useBreakpoint'

defineOptions({
  inheritAttrs: false
})

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  emptyTitle: {
    type: String,
    default: '暂无数据'
  },
  emptyDescription: {
    type: String,
    default: ''
  },
  rowKey: {
    type: String,
    default: 'id'
  },
  selectable: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['selection-change'])

const attrs = useAttrs()
const { isMobile } = useBreakpoint()
const tableRef = ref(null)
const selectedKeys = ref(new Set())

const rootClass = computed(() => attrs.class)
const rootStyle = computed(() => attrs.style)

const tableAttrs = computed(() => {
  const rest = {}
  for (const [key, value] of Object.entries(attrs)) {
    if (key !== 'class' && key !== 'style') {
      rest[key] = value
    }
  }
  return rest
})

const getRowKey = (row, index) => {
  if (row && typeof row === 'object' && props.rowKey && row[props.rowKey] !== undefined && row[props.rowKey] !== null) {
    return row[props.rowKey]
  }
  return index
}

const isRowSelected = (row, index) => selectedKeys.value.has(getRowKey(row, index))

const isAllSelected = computed(() => (
  props.data.length > 0 && selectedKeys.value.size === props.data.length
))

const isIndeterminate = computed(() => (
  selectedKeys.value.size > 0 && selectedKeys.value.size < props.data.length
))

const emitMobileSelection = () => {
  const rows = props.data.filter((row, index) => selectedKeys.value.has(getRowKey(row, index)))
  emit('selection-change', rows)
}

const handleToggleRow = (row, index, checked) => {
  const key = getRowKey(row, index)
  const next = new Set(selectedKeys.value)
  if (checked) {
    next.add(key)
  } else {
    next.delete(key)
  }
  selectedKeys.value = next
  emitMobileSelection()
}

const handleToggleSelectAll = checked => {
  if (checked) {
    selectedKeys.value = new Set(props.data.map((row, index) => getRowKey(row, index)))
  } else {
    selectedKeys.value = new Set()
  }
  emitMobileSelection()
}

const handleTableSelectionChange = selection => {
  emit('selection-change', selection)
}

const clearSelection = () => {
  selectedKeys.value = new Set()
  tableRef.value?.clearSelection?.()
  // 桌面选择只存在于 el-table 和父组件，切换布局后表格可能已卸载。
  emit('selection-change', [])
}

// 数据变化时同步清理移动端已失效的选中项
watch(
  () => props.data,
  nextData => {
    if (!isMobile.value || selectedKeys.value.size === 0) return
    const validKeys = new Set(nextData.map((row, index) => getRowKey(row, index)))
    const pruned = new Set([...selectedKeys.value].filter(key => validKeys.has(key)))
    if (pruned.size !== selectedKeys.value.size) {
      selectedKeys.value = pruned
      emitMobileSelection()
    }
  }
)

// 视口跨端切换时重置多选状态，避免桌面/移动端状态不一致
watch(isMobile, clearSelection, { flush: 'sync' })

defineExpose({
  tableRef,
  clearSelection
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.admin-data-view {
  min-width: 0;

  &__skeletons {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__mobile-wrap {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  &__select-bar {
    @include surface-l0($radius-md);
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 14px;
  }

  &__select-count {
    font-size: $text-xs;
    color: var(--color-text-secondary);
  }

  &__cards {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  &__table-card {
    @include surface-l0($radius-lg);
    overflow: hidden;
  }

  &__empty-wrap {
    padding: $space-lg;
  }
}

.admin-data-skeleton {
  @include surface-l0($radius-mobile-card);
  padding: $space-md;
  display: flex;
  flex-direction: column;
  gap: 10px;

  &__line {
    height: 14px;
    border-radius: $radius-xs;
    @include skeleton-shimmer;

    &--title {
      width: 58%;
      height: 18px;
    }

    &--mid {
      width: 84%;
    }

    &--short {
      width: 42%;
    }
  }
}

.admin-data-card {
  @include surface-l0($radius-mobile-card);
  padding: $space-md;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  transition: border-color $dur-xs $ease-default, box-shadow $dur-xs $ease-default;

  &.is-selected {
    border-color: rgba(var(--color-primary-rgb), 0.55);
    box-shadow: 0 0 0 2px rgba(var(--color-primary-rgb), 0.12);
  }

  &__check {
    padding-top: 2px;
    flex-shrink: 0;
  }

  &__body {
    flex: 1 1 auto;
    min-width: 0;
  }

  @include reduced-motion {
    transition: none;
  }
}

// 重新皮肤化的后台数据表格：表头 13px 大写柔灰无底块、行高 56px、浅主色 hover、无斑马纹
:deep(.admin-data-table.el-table) {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-header-text-color: var(--color-text-tertiary);
  --el-table-text-color: var(--color-text-primary);
  --el-table-border-color: var(--color-border-light);

  width: 100%;
  background: transparent;

  &::before {
    display: none;
  }

  .el-table__inner-wrapper::before {
    display: none;
  }

  th.el-table__cell {
    background: transparent !important;
    padding: 14px 0;
    border-bottom: 1px solid var(--color-border-light);

    .cell {
      font-size: 13px;
      font-weight: 600;
      letter-spacing: 0.05em;
      text-transform: uppercase;
      color: var(--color-text-tertiary);
      line-height: 1.4;
    }
  }

  td.el-table__cell {
    padding: 0;
    height: 56px;
    border-bottom: 1px solid var(--color-border-light);
    background: transparent;
    transition: background-color $dur-xs $ease-default;

    .cell {
      line-height: 1.45;
    }
  }

  .el-table__body tr:last-child td.el-table__cell {
    border-bottom: none;
  }

  .el-table__body tr.hover-row > td.el-table__cell,
  .el-table__body tr:hover > td.el-table__cell {
    background-color: var(--el-table-row-hover-bg-color) !important;
  }

  // 固定列背景跟随卡片实体底色，防止横向滚动透字
  .el-table-fixed-column--left,
  .el-table-fixed-column--right {
    background-color: var(--color-bg-card) !important;
  }

  .el-table__body tr.hover-row > td.el-table-fixed-column--left,
  .el-table__body tr.hover-row > td.el-table-fixed-column--right,
  .el-table__body tr:hover > td.el-table-fixed-column--left,
  .el-table__body tr:hover > td.el-table-fixed-column--right {
    background-color: var(--color-bg-subtle) !important;
  }
}
</style>
