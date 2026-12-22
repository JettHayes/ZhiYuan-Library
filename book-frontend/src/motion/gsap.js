/**
 * GSAP 动效引擎统一入口：注册 ScrollTrigger 插件、设置默认缓动曲线并挂载路由转场刷新钩子
 */
import { gsap } from 'gsap'
import { ScrollTrigger } from 'gsap/ScrollTrigger'
import { routeMotion } from './routeTransition'

gsap.registerPlugin(ScrollTrigger)
// 合并相邻的布局刷新，滚动过程中等待滚动结束再重新测量。
routeMotion.refresh = () => ScrollTrigger.refresh(true)

gsap.defaults({
  ease: 'expo.out',
  duration: 0.6
})

ScrollTrigger.config({
  // 忽略移动端地址栏收起/展开导致的视口高度抖动，防止重复触发入场计算
  ignoreMobileResize: true
})

export { gsap, ScrollTrigger }
