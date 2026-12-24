<a id="top"></a>

<p align="center">
  <img src="docs/banner.png" alt="ZhiYuan-Library Full-Stack Starter Banner" width="100%">
</p>

<h1 align="center">ZhiYuan-Library · Starter Template</h1>

<p align="center">
  <a href="book-backend/pom.xml"><img src="https://img.shields.io/badge/Spring_Boot-3.5.16-0071E3?style=flat-square&amp;logo=springboot&amp;logoColor=white" alt="Spring Boot 3.5.16"></a>
  <a href="book-backend/pom.xml"><img src="https://img.shields.io/badge/Java-17%2B-1C1C22?style=flat-square&amp;logo=openjdk&amp;logoColor=white" alt="Java 17+"></a>
  <a href="book-frontend/package.json"><img src="https://img.shields.io/badge/Vue-3.5-0071E3?style=flat-square&amp;logo=vuedotjs&amp;logoColor=white" alt="Vue 3.5"></a>
  <a href="book-frontend/package.json"><img src="https://img.shields.io/badge/Vite-8-1C1C22?style=flat-square&amp;logo=vite&amp;logoColor=white" alt="Vite 8"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-CC_BY--NC--SA_4.0-0071E3?style=flat-square" alt="CC BY-NC-SA 4.0"></a>
</p>

<p align="center">
  <a href="./README.md">中文简体</a> &nbsp;·&nbsp; <strong>English</strong>
</p>

<p align="center">
  <a href="#features">Highlights</a> &nbsp;·&nbsp; <a href="#structure">Structure</a> &nbsp;·&nbsp; <a href="#quickstart">Quick Start</a> &nbsp;·&nbsp; <a href="#license">License</a>
</p>

---

**ZhiYuan-Library** is a clean, runnable full-stack starter template built with **Spring Boot 3.5** and **Vue 3.5 + Vite 8**.

All domain-specific business code has been stripped out, leaving a modular engineering foundation, authentication skeleton, and liquid-glass design system ready for rapid secondary development.

<a id="features"></a>

## ✨ Highlights

| Layer | What's Included |
| --- | --- |
| Backend Shell (`book-backend`) | Spring Boot 3.5, MyBatis-Plus pagination, Redis token blacklist (`StringRedisTemplate`), Spring Security (BCrypt & CORS), JWT interceptor, global `/api` prefix, unified `Result<T>` & exception handling, and Knife4j / OpenAPI 3 |
| Minimal Starter Endpoints | `GET /api/health` readiness check, `/api/auth/{register,login,current,logout}` auth flow, and `user` table DDL with a built-in default admin account |
| Frontend Shell (`book-frontend`) | Vue 3.5, Vite 8 chunk splitting, ESLint 9, Pinia, Vue Router 4 (View Transitions, protected `/back` guard & automatic login redirect on token expiry), wrapped Axios client, and unified toast utilities |
| Design & Motion System | Light/dark/system design tokens, `@wxperia/liquid-glass-vue` glass UI primitives, reusable admin page scaffolding (`AdminPage`, `AdminDataView`, `ResultChip`), GSAP + Lenis helpers, and a styled 404 page |
| Clean Config Templates | Commented `application.yml`, `application-local.example.yml`, and env-driven `application-prod.example.yml` with zero bundled secrets |

<a id="structure"></a>

## 📁 Project Structure

```text
ZhiYuan-Library/
├── README.md                              # Default Chinese README
├── README.en.md                           # English README
├── LICENSE                                # CC BY-NC-SA 4.0 License
├── docs/banner.png                        # Project hero banner
├── book-backend/                          # Spring Boot 3.5 starter (com.zhiyuan.library)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/zhiyuan/library/      # Common wrapper, exceptions, config, JWT utils & auth/health APIs
│       └── resources/
│           ├── application.yml
│           ├── application-local.example.yml
│           ├── application-prod.example.yml
│           └── sql/schema.sql             # Minimal user table DDL & built-in default admin account
└── book-frontend/                         # Vue 3.5 + Vite 8 starter
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── assets/style/                  # Light/dark design tokens & global styles
        ├── components/                    # Liquid-glass UI primitives, admin shells & theme switcher
        ├── composables/                   # Responsive breakpoint composable
        ├── layouts/                       # Frontend, Backend & Auth layout shells
        ├── motion/                        # GSAP, Lenis & View Transitions utilities
        ├── router/ & store/ & utils/      # Router guard, Pinia stores, Axios & toast helpers
        └── views/                         # Home, Login, Register, Dashboard & 404 starter pages
```

<a id="quickstart"></a>

## 🚀 Quick Start

Prerequisites: **JDK 17+**, **Maven 3.8+**, **Node.js 22.12+ LTS**, **MySQL 8.x**, **Redis 6+ / 7.x**.

### 1) Backend

```bash
# 1. Import base schema and default admin account: book-backend/src/main/resources/sql/schema.sql
# 2. Copy local config template and fill in MySQL / Redis / JWT settings
cp book-backend/src/main/resources/application-local.example.yml \
   book-backend/src/main/resources/application-local.yml

# 3. Start Spring Boot (default http://localhost:1234, API docs at /api/doc.html)
cd book-backend
mvn spring-boot:run
```

### 2) Frontend

```bash
cd book-frontend
npm install
npm run dev       # Dev server (default http://localhost:5173 with /api proxy)
npm run lint      # ESLint check
npm run build     # Production build -> dist/
```

### 3) Registration & Authentication Flow

1. Visit `/register` to create a standard account (`POST /api/auth/register`: trimmed username 3–50 chars, password 6–64 chars and ≤ 72 UTF-8 bytes, role fixed to `USER`). On success, the app redirects to `/login`.
2. Sign in at `/login` with your new account (or the built-in admin account `admin` / `admin123` seeded by `schema.sql`; change this password before deploying to production) to obtain a 2-hour JWT token.
3. Navigate to `/back/dashboard` to open the admin console. `BackendLayout` verifies the active session via `GET /api/auth/current` on mount, and expired/invalid tokens redirect back to `/login` with the `redirect` query preserved.
4. Clicking Logout calls `POST /api/auth/logout` and stores the token's `jti` in the Redis blacklist until its natural expiration, rejecting subsequent requests made with the revoked token.

<a id="license"></a>

## 📜 License

Licensed under **[Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International (CC BY-NC-SA 4.0)](./LICENSE)**.

- **Attribution (BY)** — Give appropriate credit and link back to this repository.
- **NonCommercial (NC)** — Not permitted for commercial use or commercial delivery.
- **ShareAlike (SA)** — Derivative works distributed publicly must use the same license.

Copyright © 2026 [JettHayes](https://github.com/JettHayes).

<p align="center"><a href="#top">↑ Back to top</a></p>
