<template>
  <el-config-provider :message="messageConfig">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useThemeStore } from '@/store/theme'
import { resolveToastOffset, syncVisibleToastOffset } from '@/utils/toast'

useThemeStore()

const route = useRoute()
const viewportWidth = ref(typeof window !== 'undefined' ? window.innerWidth : 1280)

const syncViewportWidth = () => {
  viewportWidth.value = window.innerWidth
}

onMounted(() => {
  syncViewportWidth()
  window.addEventListener('resize', syncViewportWidth)
})

onUnmounted(() => {
  window.removeEventListener('resize', syncViewportWidth)
})

const messageConfig = computed(() => ({
  duration: 2000,
  grouping: true,
  offset: resolveToastOffset(route.path, viewportWidth.value),
  placement: 'top'
}))

watch(
  () => [route.path, viewportWidth.value],
  async () => {
    await nextTick()
    syncVisibleToastOffset()
  }
)
</script>
