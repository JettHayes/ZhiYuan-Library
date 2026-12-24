<a id="top"></a>

<p align="center">
  <img src="docs/banner.png" alt="ZhiYuan-Library 知源全栈脚手架模板封面" width="100%">
</p>

<h1 align="center">知源 · ZhiYuan-Library</h1>

<p align="center">
  <a href="book-backend/pom.xml"><img src="https://img.shields.io/badge/Spring_Boot-3.5.16-0071E3?style=flat-square&amp;logo=springboot&amp;logoColor=white" alt="Spring Boot 3.5.16"></a>
  <a href="book-backend/pom.xml"><img src="https://img.shields.io/badge/Java-17%2B-1C1C22?style=flat-square&amp;logo=openjdk&amp;logoColor=white" alt="Java 17+"></a>
  <a href="book-frontend/package.json"><img src="https://img.shields.io/badge/Vue-3.5-0071E3?style=flat-square&amp;logo=vuedotjs&amp;logoColor=white" alt="Vue 3.5"></a>
  <a href="book-frontend/package.json"><img src="https://img.shields.io/badge/Vite-8-1C1C22?style=flat-square&amp;logo=vite&amp;logoColor=white" alt="Vite 8"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-CC_BY--NC--SA_4.0-0071E3?style=flat-square" alt="CC BY-NC-SA 4.0"></a>
</p>

<p align="center">
  <strong>中文简体</strong> &nbsp;·&nbsp; <a href="./README.en.md">English</a>
</p>

<p align="center">
  <a href="#features">内置能力</a> &nbsp;·&nbsp; <a href="#structure">目录结构</a> &nbsp;·&nbsp; <a href="#quickstart">快速起步</a> &nbsp;·&nbsp; <a href="#license">许可声明</a>
</p>

---

**ZhiYuan-Library（知源）** 是一套基于 **Spring Boot 3.5** 与 **Vue 3.5 + Vite 8** 的前后端分离全栈脚手架模板。

本仓库剥离了具体业务逻辑，保留干净、可编译运行的工程骨架与视觉组件体系，适合作为全栈项目起步底座、界面设计参考或二次开发模板。

<a id="features"></a>

## ✨ 内置能力

| 层级 | 说明 |
| --- | --- |
| 后端骨架（`book-backend`） | Spring Boot 3.5 + MyBatis-Plus 物理分页 + Redis 令牌黑名单（`StringRedisTemplate`）+ Spring Security（BCrypt / CORS）+ JWT 鉴权拦截器 + `/api` 统一前缀 + 全局异常与统一响应 `Result<T>` + Knife4j / OpenAPI 3 |
| 最小示例接口 | 内置 `GET /api/health` 健康检查与 `/api/auth/{register,login,current,logout}` 注册认证闭环及 `user` 建表脚本（内置默认管理员账号） |
| 前端骨架（`book-frontend`） | Vue 3.5 + Vite 8 分包构建 + ESLint 9 + Pinia + Vue Router 4（含 View Transitions 转场、后台登录守卫与令牌失效自动跳转）+ 封装 Axios 请求与统一轻提示 |
| 视觉与动效体系 | 晴空 Arc 明暗双主题设计令牌（支持跟随系统）、`@wxperia/liquid-glass-vue` 液态玻璃与基础 UI 组件、后台通用骨架（`AdminPage` / `AdminDataView` / `ResultChip`）、GSAP + Lenis 动效工具及 404 页面 |
| 配置模板化 | 提供全注释的 `application.yml`、`application-local.example.yml` 与环境变量驱动的 `application-prod.example.yml`，不含任何私有密钥 |

<a id="structure"></a>

## 📁 目录结构

```text
ZhiYuan-Library/
├── README.md                              # 中文说明（默认）
├── README.en.md                           # English README
├── LICENSE                                # CC BY-NC-SA 4.0 许可协议
├── docs/banner.png                        # 项目封面横幅
├── book-backend/                          # Spring Boot 3.5 后端脚手架（包名 com.zhiyuan.library）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/zhiyuan/library/      # 公共响应、异常、配置、JWT 工具与注册/登录示例接口
│       └── resources/
│           ├── application.yml
│           ├── application-local.example.yml
│           ├── application-prod.example.yml
│           └── sql/schema.sql             # 基础 user 表结构与默认管理员账号
└── book-frontend/                         # Vue 3.5 + Vite 8 前端脚手架
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── assets/style/                  # 明暗双主题设计令牌与全局样式
        ├── components/                    # 液态玻璃 UI 组件、后台骨架组件与主题切换器
        ├── composables/                   # 响应式断点组合函数
        ├── layouts/                       # 前台 / 后台 / 认证三套布局外壳
        ├── motion/                        # GSAP / Lenis / View Transitions 动效封装
        ├── router/ & store/ & utils/      # 路由守卫、Pinia 状态、Axios 请求与轻提示
        └── views/                         # Home / Login / Register / Dashboard / 404 示例页面
```

<a id="quickstart"></a>

## 🚀 快速起步

环境要求：**JDK 17+**、**Maven 3.8+**、**Node.js 22.12+ LTS**、**MySQL 8.x**、**Redis 6+ / 7.x**。

### 1) 启动后端

```bash
# 1. 导入基础表结构与默认管理员（book-backend/src/main/resources/sql/schema.sql）
# 2. 复制本地配置模板并填写 MySQL / Redis / JWT 密钥
cp book-backend/src/main/resources/application-local.example.yml \
   book-backend/src/main/resources/application-local.yml

# 3. 启动服务（默认 http://localhost:1234，文档地址 /api/doc.html）
cd book-backend
mvn spring-boot:run
```

### 2) 启动前端

```bash
cd book-frontend
npm install
npm run dev       # 启动开发服务器（默认 http://localhost:5173，自动代理 /api）
npm run lint      # ESLint 代码检查
npm run build     # 生产构建 -> dist/
```

### 3) 注册与登录流程

1. 访问 `/register` 注册新账号（调用 `POST /api/auth/register`，用户名去首尾空格后 3–50 字符，密码 6–64 字符且 UTF-8 不超过 72 字节，角色固定为 `USER`），注册成功后自动跳转 `/login`。
2. 在 `/login` 使用刚注册的账号（或 `schema.sql` 内置的默认管理员账号 `admin` / `admin123`，生产环境请务必修改密码）登录，获取 2 小时有效的 JWT 访问令牌。
3. 登录成功后访问 `/back/dashboard` 进入后台工作台；后台布局挂载时自动调用 `GET /api/auth/current` 校验令牌，令牌过期或失效时会清理会话并跳回 `/login`（携带 `redirect` 参数）。
4. 点击退出登录将调用 `POST /api/auth/logout`，后端把当前令牌写入 Redis 黑名单直至自然过期，旧令牌将无法继续访问受保护接口。

<a id="license"></a>

## 📜 许可声明

本项目采用 **[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International (CC BY-NC-SA 4.0)](./LICENSE)** 协议发布。

- **署名（BY）**：使用或二次开发须保留原作者署名与本仓库来源链接。
- **非商业性使用（NC）**：不得将本项目用于商业用途或商业交付。
- **相同方式共享（SA）**：基于本项目修改并对外分发时，须采用相同协议共享。

Copyright © 2026 [JettHayes](https://github.com/JettHayes).

<p align="center"><a href="#top">↑ 回到顶部</a></p>
