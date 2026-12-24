import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useUserStore } from '@/store/user'
// 导入 Element Plus 及简体中文语言包
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
// 导入自定义主题变量与明暗双主题样式
import './assets/style/element-variables.scss'
import 'element-plus/theme-chalk/dark/css-vars.css'
import './assets/style/global.scss'

const app = createApp(App)
const pinia = createPinia()
const userStore = useUserStore(pinia)

// 监听请求层派发的登录过期事件，统一清理会话并在受保护页面跳转登录页
window.addEventListener('auth-expired', () => {
  userStore.clearUserInfo()
  const currentRoute = router.currentRoute.value
  const requiresAuth = currentRoute.matched.some(record => record.meta?.requiresAuth)
  if (requiresAuth && currentRoute.path !== '/login') {
    router.replace({ path: '/login', query: { redirect: currentRoute.fullPath } })
  }
})

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
