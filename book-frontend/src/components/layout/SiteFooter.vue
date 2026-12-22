<template>
  <footer class="site-footer">
    <div class="site-footer__inner">
      <!-- 栏一：品牌与简介 -->
      <section class="site-footer__col site-footer__brand-col" aria-label="品牌简介">
        <router-link to="/" class="site-footer__brand">
          <img
            src="/favicon.png"
            alt=""
            class="site-footer__logo"
            width="34"
            height="34"
          >
          <div class="site-footer__brand-text">
            <span class="site-footer__brand-name">知源</span>
            <span class="site-footer__brand-sub">ZhiYuan-Library Full-Stack Starter</span>
          </div>
        </router-link>

        <p class="site-footer__desc">
          基于 Spring Boot 3 与 Vue 3 + Vite 8 构建的前后端分离全栈脚手架模板，内置晴空 Arc 液态玻璃组件体系与明暗双主题。
        </p>

        <div class="site-footer__pills" aria-label="核心特性">
          <span class="site-footer__pill">Spring Boot 3.5</span>
          <span class="site-footer__pill">Vue 3 + Vite 8</span>
          <span class="site-footer__pill">Liquid Glass UI</span>
        </div>
      </section>

      <!-- 栏二：模板信息与许可 -->
      <section class="site-footer__col site-footer__info-col" aria-label="模板信息与许可">
        <h3 class="site-footer__heading">架构与许可</h3>
        <ul class="site-footer__contact">
          <li class="site-footer__contact-item">
            <Clock :size="15" class="site-footer__contact-icon" aria-hidden="true" />
            <span>开箱即用的 JWT 鉴权、统一异常与前后台双布局</span>
          </li>
          <li class="site-footer__contact-item">
            <MapPin :size="15" class="site-footer__contact-icon" aria-hidden="true" />
            <span>按需扩展业务模块，自由替换静态资源与接口</span>
          </li>
          <li class="site-footer__contact-item">
            <Info :size="15" class="site-footer__contact-icon" aria-hidden="true" />
            <span>License: CC BY-NC-SA 4.0</span>
          </li>
        </ul>

        <p class="site-footer__copyright">
          © <span class="site-footer__year">{{ currentYear }}</span> JettHayes · ZhiYuan-Library Starter.
        </p>
      </section>
    </div>
  </footer>
</template>

<script setup>
import { Clock, Info, MapPin } from 'lucide-vue-next'

const currentYear = new Date().getFullYear()
</script>

<style lang="scss" scoped>
@use '@/assets/style/tokens' as *;
@use '@/assets/style/mixins' as *;

.site-footer {
  position: relative;
  margin-top: auto;
  padding-top: $space-lg;
  padding-bottom: calc(#{$space-lg} + var(--footer-bottom-offset, 0px) + env(safe-area-inset-bottom, 0px));
  background: rgba(var(--glass-surface-rgb), 0.56);
  backdrop-filter: blur(18px) saturate(1.3);
  -webkit-backdrop-filter: blur(18px) saturate(1.3);
  border-top: 1px solid var(--color-border-light);
  color: var(--color-text-secondary);

  // 顶部弧光细线
  &::before {
    content: '';
    position: absolute;
    top: -1px;
    left: 0;
    right: 0;
    height: 1px;
    background: linear-gradient(
      90deg,
      transparent 0%,
      rgba(var(--color-primary-rgb), 0.45) 35%,
      rgba(var(--color-accent-rgb), 0.4) 65%,
      transparent 100%
    );
    pointer-events: none;
  }

  @include up($bp-md) {
    padding-top: 28px;
    padding-bottom: calc(24px + env(safe-area-inset-bottom, 0px));
  }
}

.site-footer__inner {
  @include container($container-max);
  display: grid;
  grid-template-columns: 1fr;
  gap: $space-lg;

  @include up($bp-md) {
    grid-template-columns: minmax(0, 1.3fr) minmax(0, 1fr);
    gap: $space-lg $space-2xl;
    align-items: center;
  }
}

.site-footer__info-col {
  @include up($bp-md) {
    justify-self: end;
  }
}

.site-footer__col {
  min-width: 0;
}

// === Brand Column ===
.site-footer__brand {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  border-radius: $radius-md;
  @include focus-ring;
}

.site-footer__logo {
  width: 30px;
  height: 30px;
  object-fit: contain;
  flex-shrink: 0;
  filter: drop-shadow(0 3px 10px rgba(var(--color-primary-rgb), 0.24));
}

.site-footer__brand-text {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.site-footer__brand-name {
  @include display-title($gradient: true);
  font-size: 20px;
  letter-spacing: 0.06em;
  line-height: 1.1;
}

.site-footer__brand-sub {
  font-size: $text-xs;
  color: var(--color-text-tertiary);
  letter-spacing: 0.04em;
}

.site-footer__desc {
  margin: 10px 0 0;
  max-width: 42ch;
  font-size: $text-sm;
  line-height: 1.6;
  color: var(--color-text-secondary);
}

.site-footer__pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}

.site-footer__pill {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: $radius-full;
  font-size: 11px;
  font-weight: 500;
  color: var(--color-primary);
  background: rgba(var(--color-primary-rgb), 0.08);
  border: 1px solid rgba(var(--color-primary-rgb), 0.16);
}

// === Headings ===
.site-footer__heading {
  @include eyebrow;
  margin: 0 0 10px;
  font-size: 11px;
}

// === Contact & Copyright ===
.site-footer__contact {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.site-footer__contact-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: $text-xs;
  line-height: 1.5;
  color: var(--color-text-secondary);
}

.site-footer__contact-icon {
  flex-shrink: 0;
  color: var(--color-primary);
}

.site-footer__inline-link {
  color: var(--color-text-secondary);
  text-decoration: none;
  border-bottom: 1px dashed rgba(var(--color-primary-rgb), 0.4);
  transition: color $dur-xs $ease-default, border-color $dur-xs $ease-default;
  @include focus-ring;

  @include hover-only {
    &:hover {
      color: var(--color-primary);
      border-bottom-color: var(--color-primary);
    }
  }

  @include reduced-motion {
    transition: none;
  }
}

.site-footer__copyright {
  margin: 12px 0 0;
  padding-top: 10px;
  border-top: 1px solid var(--color-border-light);
  font-size: $text-xs;
  line-height: 1.5;
  color: var(--color-text-tertiary);
}

.site-footer__year {
  font-family: var(--font-numeric);
  font-variant-numeric: tabular-nums;
}
</style>
