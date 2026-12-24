<template>
  <div class="backend-shell">
    <!-- 左侧管理导航栏 -->
    <aside class="backend-shell__sidebar">
      <router-link to="/" class="backend-brand">
        <img src="/favicon.png" alt="" width="28" height="28">
        <div>
          <div class="backend-brand__name">知源控制台</div>
          <div class="backend-brand__sub">Starter Console</div>
        </div>
      </router-link>

      <nav class="backend-menu" aria-label="后台导航">
        <router-link to="/back/dashboard" class="backend-menu__item" active-class="is-active">
          <LayoutDashboard :size="17" aria-hidden="true" />
          <span>控制台示例</span>
        </router-link>
        <router-link to="/" class="backend-menu__item">
          <Home :size="17" aria-hidden="true" />
          <span>返回前台首页</span>
        </router-link>
      </nav>
    </aside>

    <!-- 右侧顶栏与主工作区 -->
    <div class="backend-shell__body">
      <header class="backend-topbar">
        <div class="backend-topbar__title">{{ route.meta?.title || '控制台' }}</div>
        <div class="backend-topbar__actions">
          <ThemeSwitcher />
          <template v-if="userStore.isLoggedIn">
            <span class="backend-topbar__user">
              {{ userStore.userInfo.name || userStore.userInfo.username || '已登录' }}
            </span>
            <GlassButton size="sm" variant="secondary" @click="handleLogout">
              退出
            </GlassButton>
          </template>
          <GlassButton v-else size="sm" variant="secondary" @click="router.push('/login')">
            登录页
          </GlassButton>
        </div>
      </header>

      <main class="backend-shell__content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Home, LayoutDashboard } from 'lucide-vue-next'
import ThemeSwitcher from '@/components/layout/ThemeSwitcher.vue'
import GlassButton from '@/components/ui/GlassButton.vue'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import toast from '@/utils/toast'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const verifySession = async () => {
  try {
    const data = await request.get('/auth/current', null, { showDefaultMsg: false })
    if (data && typeof data === 'object') {
      userStore.setUserInfo(data)
    }
  } catch {
    // 401 已由请求层触发 auth-expired 并跳转登录页；其余网络或服务异常由控制台静默记录
  }
}

const handleLogout = async () => {
  try {
    await userStore.logout()
    toast.success('已退出登录')
    router.replace('/login')
  } catch {
    // 退出失败提示已由请求层展示
  }
}

onMounted(() => {
  verifySession()
})
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.backend-shell {
  min-height: 100dvh;
  display: grid;
  grid-template-columns: 1fr;

  @include up($bp-md) {
    grid-template-columns: 236px minmax(0, 1fr);
  }
}

.backend-shell__sidebar {
  display: flex;
  flex-direction: column;
  gap: $space-lg;
  padding: 20px 16px;
  background: rgba(var(--glass-surface-rgb), 0.62);
  backdrop-filter: blur(18px);
  border-bottom: 1px solid var(--color-border-light);

  @include up($bp-md) {
    border-bottom: none;
    border-right: 1px solid var(--color-border-light);
  }
}

.backend-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 8px;
  text-decoration: none;
}

.backend-brand__name {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.backend-brand__sub {
  font-size: 11px;
  color: var(--color-text-tertiary);
}

.backend-menu {
  display: flex;
  flex-direction: row;
  gap: 6px;

  @include up($bp-md) {
    flex-direction: column;
  }
}

.backend-menu__item {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: $radius-md;
  font-size: $text-sm;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-decoration: none;
  transition: background-color $dur-xs $ease-default, color $dur-xs $ease-default;

  &:hover,
  &.is-active {
    color: var(--color-primary);
    background: rgba(var(--color-primary-rgb), 0.1);
  }
}

.backend-shell__body {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.backend-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 24px;
  border-bottom: 1px solid var(--color-border-light);
  background: rgba(var(--glass-surface-rgb), 0.45);
  backdrop-filter: blur(14px);
}

.backend-topbar__title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.backend-topbar__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.backend-topbar__user {
  font-size: $text-sm;
  color: var(--color-text-secondary);
  display: none;

  @include up($bp-sm) {
    display: inline;
  }
}

.backend-shell__content {
  flex: 1;
  padding: 24px;
}
</style>
