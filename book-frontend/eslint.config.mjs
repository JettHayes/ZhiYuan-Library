/**
 * ESLint 9 Flat Config 配置
 * 覆盖前端源码与根目录构建脚本的基础 JS / Vue 3 语法检查规则
 */
import js from '@eslint/js'
import pluginVue from 'eslint-plugin-vue'
import globals from 'globals'

export default [
  {
    // 忽略构建产物、静态公共目录与第三方依赖
    ignores: ['dist/**', 'public/**', 'node_modules/**']
  },
  js.configs.recommended,
  ...pluginVue.configs['flat/essential'],
  {
    files: ['src/**/*.{js,vue}', '*.{js,mjs}'],
    languageOptions: {
      ecmaVersion: 'latest',
      sourceType: 'module',
      globals: {
        ...globals.browser,
        ...globals.node
      }
    },
    rules: {
      // 生产构建提示残留 console / debugger，本地开发关闭以便排障
      'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
      'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
      // 允许单词命名的视图组件（如 Home.vue、Login.vue）
      'vue/multi-word-component-names': 'off',
      'no-unused-vars': 'warn'
    }
  }
]
