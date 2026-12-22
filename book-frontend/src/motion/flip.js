/**
 * 按需注册并导出 GSAP Flip 插件（独立分包，避免未使用的页面加载 Flip 代码）
 */
import { Flip } from 'gsap/Flip'
import { gsap } from './gsap'

gsap.registerPlugin(Flip)
export { Flip }
