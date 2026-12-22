<template>
  <div class="home-starter">
    <PageHero
      eyebrow="ZHIYUAN-LIBRARY STARTER"
      title="知源全栈脚手架模板"
      subtitle="基于 Spring Boot 3.5 + Vue 3.5 + Vite 8 的极简空壳底座，内置晴空 Arc 明暗双主题、液态玻璃组件体系与 JWT 鉴权骨架。"
    >
      <template #actions>
        <GlassButton variant="primary" size="md" @click="router.push('/back/dashboard')">
          <LayoutDashboard :size="16" aria-hidden="true" />
          <span>进入后台工作台</span>
        </GlassButton>
        <GlassButton variant="secondary" size="md" :loading="checking" @click="checkHealth">
          <Activity :size="16" aria-hidden="true" />
          <span>检测后端联通性</span>
        </GlassButton>
      </template>
    </PageHero>

    <!-- Bento 概览展示 -->
    <BentoGrid :cols="4" gap="18px">
      <BentoTile :col-span="2" surface="hero">
        <div class="starter-card__eyebrow">BACKEND HEALTH</div>
        <h2 class="starter-card__title">接口联通状态</h2>
        <p class="starter-card__desc">
          通过 <code>GET /api/health</code> 验证前端 Vite 代理与后端 Spring Boot 服务是否正常联通。
        </p>
        <div class="health-status" :class="`is-${healthState}`">
          <span class="health-status__dot" />
          <span>{{ healthMessage }}</span>
        </div>
      </BentoTile>

      <BentoTile surface="l0">
        <StatTile label="后端基线" :value="3.5" suffix="SB" subtext="Spring Boot + MyBatis-Plus + Redis" :icon="Server" />
      </BentoTile>

      <BentoTile surface="l0">
        <StatTile label="前端基线" :value="8" suffix="Vite" subtext="Vue 3.5 + Pinia + Liquid Glass" :icon="Layers" />
      </BentoTile>
    </BentoGrid>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Activity, Layers, LayoutDashboard, Server } from 'lucide-vue-next'
import PageHero from '@/components/ui/PageHero.vue'
import GlassButton from '@/components/ui/GlassButton.vue'
import BentoGrid from '@/components/ui/BentoGrid.vue'
import BentoTile from '@/components/ui/BentoTile.vue'
import StatTile from '@/components/ui/StatTile.vue'
import request from '@/utils/request'

const router = useRouter()
const checking = ref(false)
const healthState = ref('idle')
const healthMessage = ref('等待检测…')

const checkHealth = async () => {
  checking.value = true
  try {
    const data = await request.get('/health', null, { showDefaultMsg: false })
    healthState.value = 'ok'
    healthMessage.value = `${data?.service || 'Backend'} · ${data?.status || 'UP'}`
  } catch {
    healthState.value = 'offline'
    healthMessage.value = '后端未启动或 /api 代理不可达（纯前端预览不受影响）'
  } finally {
    checking.value = false
  }
}

onMounted(() => {
  checkHealth()
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.home-starter {
  @include container($container-max);
  display: flex;
  flex-direction: column;
  gap: $space-xl;
}

.starter-card__eyebrow {
  @include eyebrow;
  margin-bottom: 8px;
}

.starter-card__title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.starter-card__desc {
  margin: 0 0 16px;
  font-size: $text-sm;
  line-height: 1.6;
  color: var(--color-text-secondary);
}

.health-status {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: $radius-full;
  font-size: $text-xs;
  font-weight: 600;
  background: rgba(var(--color-primary-rgb), 0.08);
  color: var(--color-text-secondary);

  &.is-ok {
    background: rgba(15, 159, 110, 0.12);
    color: var(--color-success);
  }

  &.is-offline {
    background: rgba(227, 138, 14, 0.12);
    color: var(--color-warning);
  }
}

.health-status__dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: currentColor;
}
</style>
