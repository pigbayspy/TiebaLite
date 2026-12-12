# AGENTS.md

本文件面向维护本项目的 AI agent / 开发者，描述工程约定与踩坑记录。

## 项目概述

TiebaLite（贴吧 Lite）是**非官方**百度贴吧 Android 客户端，GPL v3。
原创作者 HuanCheng65（2024 年归档），现由 AI 协助维护。
本质：对百度贴吧私有 API 的逆向实现（Wire protobuf 二进制 + web JSON 双轨）。

## 技术栈

- 语言/UI：Kotlin 2.0.21 + Jetpack Compose（BOM 2024.12.01，Material 2）
- 构建：AGP 8.7.3 / Gradle 8.9；依赖用 Version Catalog（`gradle/libs.versions.toml`）
- 网络：Retrofit + OkHttp + Wire（proto 位于 `app/src/main/protos`）+ Gson / kotlinx.serialization
- DI：Hilt；图片：Sketch（主）、Glide（遗留）；数据库：LitePal
- 兼容：minSdk 21（仅保证可编译）；**运行目标为 Android 15（API 35）及以上系统**（Android 15/16/…），采用 edge-to-edge + WindowInsets 适配

## 目录结构

- `api/`：ITiebaApi + MixedTiebaApiImpl + protobuf/web 模型 + retrofit 转换器/拦截器
- `ui/`：Compose 页面 `page/{thread,forum,reply,subposts,search,settings,...}`；`widgets/` 通用组件
- `arch/`：MVI 基建（UiState/UiIntent/UiEvent/PartialChange + BaseViewModel）
- `models/database/`：LitePal 实体（Account/Draft/History/...）
- `services/`：签到服务；`utils/`：工具（SystemBarController、ColorExt、ThemeUtil 等）

## 架构约定

- MVI：ViewModel 接收 Intent → PartialChange → State，页面用 `collectPartialAsState`
- Repository + Hilt（`@HiltViewModel` / `@AndroidEntryPoint`）
- 路由：`Routes.kt` 字符串路由 + Navigation Compose（`compose-destinations` 已移除）

## 构建与签名

- 环境：JDK 17+、Android SDK（compileSdk 36）
- 命令：`./gradlew :app:assembleDebug` / `./gradlew :app:assembleRelease`
- 签名：debug 使用 `app/tblite_debug.jks`；release 使用 `keystore.properties` 指向的正式密钥
- 版本号：以 `vX.Y.Z` Git Tag 为准；`versionName=X.Y.Z`，`versionCode=100000*X+1000*Y+Z`
- 创建版本 Tag：在干净的 `main` 工作区运行 `./gradlew createReleaseTag -Pbump=patch`（也支持 `minor` / `major`，不自动推送）

## 依赖管理约定

- 依赖版本统一在 `gradle/libs.versions.toml` 管理
- 移除/替换依赖前，先评估其**传递依赖**与**源码引用面**，避免遗漏间接受影响处
- 目标为 Android 15+，可直接删除废弃 API，无需编写低版本分支

## 系统栏 / Inset 适配约定

- 外观/显隐统一用 `utils/SystemBarController`（基于 `WindowInsetsControllerCompat`）：`applySystemBarStyle()` / `setSystemBarsHidden()`
- 布局留白：Compose 用 `WindowInsets`（`statusBarsPadding` / `navigationBarsPadding` / `windowInsetsTopHeight`）；View 页面用 `ViewCompat.setOnApplyWindowInsetsListener`
- 系统栏透明，背景由内容绘制；透明主题使用浅色状态栏图标
- `RelativeLayout` 不向子 View 分发 WindowInsets，此类页面需手动给 appbar 加 inset（见 `AppFontSizeActivity`）
- 已移除：immersionbar、accompanist-systemuicontroller、StatusBarUtil

## 已知坑

- release 的 proguard 用 `-assumenosideeffects` 剥离 Log，排障请用 debug 包 + logcat
- KAPT 增量缓存损坏 → 删 `app/build/tmp/kapt3` 后重建
- Windows 下 Gradle 缓存文件锁（`AccessDeniedException`）→ `./gradlew --stop` 后重试

## 提交规范

- 中文 conventional commits：`fix:` / `feat:` / `refactor:` / `docs:` 等
