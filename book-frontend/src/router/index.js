/**
 * Vue Router 4 路由配置（脚手架精简版）
 * 包含认证页、前台布局、后台工作台布局、404 兜底及基础登录守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import { installRouteTransitions, routeMotion } from '@/motion/routeTransition'

const routes = [
  // 认证页路由（使用 AuthLayout）
  {
    path: '/',
    component: () => import('@/layouts/AuthLayout.vue'),
    children: [
      {
        path: 'login',
        name: 'Login',
        component: () => import('@/views/frontend/Login.vue'),
        meta: { title: '登录', isPublic: true }
      },
      {
        path: 'register',
        name: 'Register',
        component: () => import('@/views/frontend/Register.vue'),
        meta: { title: '注册', isPublic: true }
      }
    ]
  },
  // 前台门户布局路由
  {
    path: '/',
    component: () => import('@/layouts/FrontendLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/frontend/Home.vue'),
        meta: { title: '首页', isPublic: true }
      }
    ]
  },
  // 后台管理工作台路由
  {
    path: '/back',
    component: () => import('@/layouts/BackendLayout.vue'),
    redirect: '/back/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/backend/Dashboard.vue'),
        meta: { title: '控制台', requiresAuth: true }
      }
    ]
  },
  // 捕获未匹配路径，直接渲染 404 页面并保留真实缺失路径
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404', isPublic: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  scrollBehavior(to, from, savedPosition) {
    const lenis = routeMotion.lenis
    if (lenis?.isScrolling === 'smooth') lenis.reset()
    return savedPosition || { top: 0, left: 0 }
  },
  routes
})

// 安装基于 View Transitions API 的路由平滑转场
installRouteTransitions(router)

// 全局前置守卫：同步页面标题与基础登录校验
router.beforeEach((to, from, next) => {
  if (to.meta?.title) {
    document.title = `${to.meta.title} - ZhiYuan-Library`
  }

  const userStore = useUserStore()
  const requiresAuth = to.matched.some(record => record.meta?.requiresAuth)
  if (requiresAuth && !userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }

  next()
})

export default router
