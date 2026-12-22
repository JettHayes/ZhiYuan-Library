<template>
  <div class="theme-switcher">
    <div ref="triggerRef" class="theme-switcher__anchor">
      <slot
        name="trigger"
        :open="open"
        :label="triggerLabel"
        :preference="themeStore.themePreference"
        :toggle="toggleMenu"
      >
        <button
          type="button"
          class="theme-switcher__trigger"
          :class="{ 'is-open': open }"
          :aria-label="triggerLabel"
          :title="triggerLabel"
          aria-haspopup="menu"
          :aria-expanded="open ? 'true' : 'false'"
          @click="toggleMenu"
        >
          <Monitor v-if="themeStore.themePreference === 'system'" :size="iconSize" aria-hidden="true" />
          <Sun v-else-if="themeStore.themePreference === 'light'" :size="iconSize" aria-hidden="true" />
          <Moon v-else :size="iconSize" aria-hidden="true" />
        </button>
      </slot>
    </div>

    <Teleport to="body">
      <Transition name="theme-menu">
        <div
          v-if="open"
          ref="panelRef"
          class="theme-switcher__layer"
          :style="panelStyle"
        >
          <LgSurface preset="sheet" :radius="16" class="theme-switcher__panel">
            <div
              class="theme-switcher__menu"
              role="menu"
              aria-label="外观模式"
            >
              <button
                v-for="option in THEME_OPTIONS"
                :key="option.value"
                type="button"
                class="theme-switcher__option"
                :class="{ 'is-active': themeStore.themePreference === option.value }"
                role="menuitemradio"
                :aria-checked="themeStore.themePreference === option.value ? 'true' : 'false'"
                @click="selectTheme(option.value)"
              >
                <component :is="option.icon" :size="16" aria-hidden="true" />
                <span>{{ option.label }}</span>
                <Check
                  v-if="themeStore.themePreference === option.value"
                  :size="15"
                  class="theme-switcher__check"
                  aria-hidden="true"
                />
              </button>
            </div>
          </LgSurface>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue'
import { Check, Monitor, Moon, Sun } from 'lucide-vue-next'
import { useThemeStore } from '@/store/theme'
import LgSurface from '@/components/ui/LgSurface.vue'

const THEME_OPTIONS = Object.freeze([
  { value: 'light', label: '浅色', icon: Sun },
  { value: 'dark', label: '深色', icon: Moon },
  { value: 'system', label: '跟随系统', icon: Monitor }
])

defineProps({
  iconSize: {
    type: Number,
    default: 18
  }
})

const themeStore = useThemeStore()
const open = ref(false)
const triggerRef = ref(null)
const panelRef = ref(null)
const panelStyle = ref({})

const triggerLabel = computed(() => {
  if (themeStore.themePreference === 'system') return '外观：跟随系统'
  if (themeStore.themePreference === 'dark') return '外观：深色'
  return '外观：浅色'
})

function updatePosition() {
  const trigger = triggerRef.value
  if (!trigger) return

  const rect = trigger.getBoundingClientRect()
  const bar = trigger.closest('.floating-nav, .mobile-top-bar, .navbar, .auth-topbar')
  const barRect = bar?.getBoundingClientRect()
  const panelWidth = 176
  const viewportWidth = window.innerWidth || document.documentElement.clientWidth || panelWidth + 16
  const viewportHeight = window.innerHeight || document.documentElement.clientHeight || 0
  const left = Math.min(
    Math.max(8, rect.right - panelWidth),
    Math.max(8, viewportWidth - panelWidth - 8)
  )
  // 与铃铛弹层一样，贴在顶部栏底边下方
  const preferredTop = barRect ? barRect.bottom : rect.bottom + 8
  const top = viewportHeight > 0
    ? Math.min(preferredTop, Math.max(8, viewportHeight - 8))
    : preferredTop

  panelStyle.value = {
    top: `${Math.round(top)}px`,
    left: `${Math.round(left)}px`
  }
}

function openMenu() {
  open.value = true
  nextTick(() => {
    updatePosition()
  })
}

function closeMenu() {
  open.value = false
}

function toggleMenu() {
  if (open.value) closeMenu()
  else openMenu()
}

function selectTheme(value) {
  themeStore.setThemePreference(value)
  closeMenu()
}

function handlePointerDown(event) {
  const target = event.target
  if (triggerRef.value?.contains(target) || panelRef.value?.contains(target)) return
  closeMenu()
}

function handleKeydown(event) {
  if (event.key === 'Escape') closeMenu()
}

watch(open, isOpen => {
  if (isOpen) {
    window.addEventListener('resize', updatePosition)
    window.addEventListener('scroll', updatePosition, true)
    document.addEventListener('pointerdown', handlePointerDown)
    document.addEventListener('keydown', handleKeydown)
    return
  }

  window.removeEventListener('resize', updatePosition)
  window.removeEventListener('scroll', updatePosition, true)
  document.removeEventListener('pointerdown', handlePointerDown)
  document.removeEventListener('keydown', handleKeydown)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', updatePosition)
  window.removeEventListener('scroll', updatePosition, true)
  document.removeEventListener('pointerdown', handlePointerDown)
  document.removeEventListener('keydown', handleKeydown)
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.theme-switcher,
.theme-switcher__anchor {
  display: inline-flex;
  align-items: center;
}

.theme-switcher__trigger.is-open {
  color: var(--color-primary);
}

.theme-switcher__layer {
  position: fixed;
  z-index: $z-overlay;
  width: 176px;
  transform-origin: top right;
}

.theme-switcher__panel {
  width: 100%;
}

.theme-switcher__menu {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 6px;
}

.theme-switcher__option {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  min-height: 36px;
  padding: 0 10px;
  border: 0;
  border-radius: 10px;
  background: transparent;
  color: var(--color-text-primary);
  font-size: $text-sm;
  text-align: left;
  cursor: pointer;
  transition:
    background-color $dur-xs $ease-default,
    color $dur-xs $ease-default;
  @include focus-ring;

  &.is-active {
    background: rgba(var(--color-primary-rgb), 0.12);
    color: var(--color-primary);
  }

  @include hover-only {
    &:hover {
      background: rgba(var(--color-primary-rgb), 0.1);
      color: var(--color-primary);
    }
  }
}

.theme-switcher__check {
  margin-left: auto;
  flex-shrink: 0;
}

.theme-menu-enter-active,
.theme-menu-leave-active {
  transition:
    opacity $dur-sm $ease-out-expo,
    transform $dur-sm $ease-out-expo;
}

.theme-menu-enter-from,
.theme-menu-leave-to {
  opacity: 0;
  transform: translateY(-8px) scale(0.97);
}

@media (prefers-reduced-motion: reduce) {
  .theme-menu-enter-active,
  .theme-menu-leave-active {
    transition: opacity $dur-sm $ease-out-expo;
  }

  .theme-menu-enter-from,
  .theme-menu-leave-to {
    transform: none;
  }
}
</style>
