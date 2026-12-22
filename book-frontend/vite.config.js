/**
 * Vite 8 构建与开发服务器配置
 * 负责 Vue 3 插件注册、@ 路径别名、生产分包策略与本地 /api 反向代理
 */
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // @ 指向源码根目录 src
      '@': resolve(__dirname, 'src')
    }
  },
  build: {
    rollupOptions: {
      output: {
        // 按职责拆分第三方依赖包，提升长期缓存命中率
        manualChunks(id) {
          if (!id.includes('node_modules')) return
          const normalized = id.replace(/\\/g, '/')
          // Vue 核心生态
          if (
            normalized.includes('/node_modules/vue/') ||
            normalized.includes('/node_modules/@vue/') ||
            normalized.includes('/node_modules/vue-router/') ||
            normalized.includes('/node_modules/pinia/')
          ) {
            return 'vue-vendor'
          }
          // Element Plus 组件库
          if (
            normalized.includes('/node_modules/element-plus/') ||
            normalized.includes('/node_modules/@element-plus/')
          ) {
            return 'element-plus'
          }
          // GSAP Flip 插件独立分包
          if (/\/node_modules\/gsap\/(Flip|utils\/matrix)\.js$/.test(normalized)) {
            return 'flip'
          }
          // Lenis 平滑滚动
          if (normalized.includes('/node_modules/lenis/')) return 'lenis'
          // GSAP 动效核心
          if (normalized.includes('/node_modules/gsap/')) return 'motion'
          // 液态玻璃组件库
          if (normalized.includes('/node_modules/@wxperia/liquid-glass-vue/')) return 'glass'
        }
      }
    }
  },
  server: {
    // 监听 0.0.0.0，同时兼容 IPv4 与 IPv6 本地访问
    host: '0.0.0.0',
    strictPort: true,
    // 开发期将 /api 转发至本地 Spring Boot 后端
    proxy: {
      '/api': {
        target: 'http://localhost:1234',
        changeOrigin: true
      }
    }
  }
})
