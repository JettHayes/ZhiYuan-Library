<template>
  <div class="frontend-shell">
    <!-- 顶部液态玻璃悬浮导航 -->
    <header class="top-nav-wrap">
      <LgSurface class="top-nav" preset="nav">
        <router-link to="/" class="top-nav__brand">
          <img src="/favicon.png" alt="" width="28" height="28" class="top-nav__logo">
          <span class="top-nav__title">知源</span>
          <span class="top-nav__tag">Starter</span>
        </router-link>

        <nav class="top-nav__links" aria-label="主导航">
          <router-link to="/" class="top-nav__link" exact-active-class="is-active">
            首页
          </router-link>
          <router-link to="/back/dashboard" class="top-nav__link" active-class="is-active">
            后台工作台
          </router-link>
        </nav>

        <div class="top-nav__actions">
          <ThemeSwitcher />
          <template v-if="userStore.isLoggedIn">
            <span class="top-nav__user">{{ userStore.userInfo.name || userStore.userInfo.username }}</span>
            <GlassButton size="sm" variant="secondary" @click="handleLogout">
              退出
            </GlassButton>
          </template>
          <GlassButton v-else size="sm" variant="primary" @click="router.push('/login')">
            登录
          </GlassButton>
        </div>
      </LgSurface>
    </header>

    <!-- 主内容区域 -->
    <main class="frontend-shell__main">
      <router-view />
    </main>

    <SiteFooter />
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import LgSurface from '@/components/ui/LgSurface.vue'
import GlassButton from '@/components/ui/GlassButton.vue'
import ThemeSwitcher from '@/components/layout/ThemeSwitcher.vue'
import SiteFooter from '@/components/layout/SiteFooter.vue'
import { useUserStore } from '@/store/user'
import { startLenis, stopLenis } from '@/motion/useLenis'
import toast from '@/utils/toast'

const router = useRouter()
const userStore = useUserStore()

const handleLogout = async () => {
  try {
    await userStore.logout()
    toast.success('已退出登录')
  } catch {
    // 错误提示已由请求层展示
  }
}

onMounted(() => startLenis())
onBeforeUnmount(() => stopLenis())
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.frontend-shell {
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
}

.top-nav-wrap {
  position: sticky;
  top: 14px;
  z-index: 40;
  padding: 0 $space-md;
}

.top-nav {
  @include container($container-max);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: $space-md;
  padding: 10px 18px;
  border-radius: $radius-full;
}

.top-nav__brand {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: var(--color-text-primary);
}

.top-nav__logo {
  border-radius: 6px;
}

.top-nav__title {
  @include display-title($gradient: true);
  font-size: 18px;
}

.top-nav__tag {
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: $radius-full;
  color: var(--color-primary);
  background: rgba(var(--color-primary-rgb), 0.1);
}

.top-nav__links {
  display: flex;
  align-items: center;
  gap: $space-xs;
}

.top-nav__link {
  padding: 6px 14px;
  border-radius: $radius-full;
  font-size: $text-sm;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-decoration: none;
  transition: color $dur-xs $ease-default, background-color $dur-xs $ease-default;

  &:hover,
  &.is-active {
    color: var(--color-primary);
    background: rgba(var(--color-primary-rgb), 0.1);
  }
}

.top-nav__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.top-nav__user {
  font-size: $text-sm;
  color: var(--color-text-secondary);
  display: none;

  @include up($bp-md) {
    display: inline;
  }
}

.frontend-shell__main {
  flex: 1;
  padding-top: $space-lg;
  padding-bottom: $space-2xl;
}
</style>
