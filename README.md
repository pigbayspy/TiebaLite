# 贴吧 Lite · TiebaLite

<p align="center"><strong>第三方百度贴吧 Android 客户端</strong></p>

<p align="center">
  <a href="https://github.com/pigbayspy/TiebaLite/releases/latest"><img alt="Latest Release" src="https://img.shields.io/github/v/release/pigbayspy/TiebaLite?style=flat&color=blue"></a>
  <a href="https://github.com/pigbayspy/TiebaLite/actions/workflows/build.yml"><img alt="Build Status" src="https://github.com/pigbayspy/TiebaLite/actions/workflows/build.yml/badge.svg?branch=develop"></a>
  <a href="https://github.com/pigbayspy/TiebaLite/blob/main/LICENSE"><img alt="License" src="https://img.shields.io/badge/License-GPL%203.0-green.svg"></a>
  <img alt="API" src="https://img.shields.io/badge/API-21%2B-brightgreen">
</p>

## 简介 / Introduction

贴吧 Lite 是一个**非官方**的百度贴吧 Android 客户端，使用 Kotlin 与 Jetpack Compose 构建，对百度贴吧 API 做逆向实现，追求轻量、干净、无广告的浏览体验。

Tieba Lite is an **unofficial** Baidu Tieba client for Android, built with Kotlin and Jetpack Compose. It reimplements the Tieba API for a lightweight, clean and ad-free experience.

## 特性 / Features

- **全量一键签到 / One-tap check-in** — 分页拉取全部关注贴吧，单次覆盖 3000+ 吧
- **定时自动签到 / Scheduled check-in** — Doze 下精准唤醒，零后台驻留
- **草稿箱回溯 / Draft recovery** — 回复自动保存，点击直达原帖楼层
- **图片批量下载 / Batch image download** — PhotoView 多选、跨页保存
- **应用内更新 / In-app update** — 探测 GitHub Release，直链下载
- **多账号 · 内容密度 · 离线缓存 / Multi-account · Density · Offline cache**
- **无广告 · 隐私优先 · Material You / Ad-free · Privacy-first · Material You**

## 下载 / Download

从 [Releases](https://github.com/pigbayspy/TiebaLite/releases/latest) 下载最新 APK。

## 构建 / Build

**环境 / Prerequisites**
- JDK 17+、Android SDK（compileSdk 36）、Android Studio（推荐 / Recommended）

**签名 / Signing**
- debug 构建自动使用仓库内置的 `app/tblite_debug.jks`，保证开发包覆盖安装。
- release 构建使用 `keystore.properties` 指向的正式密钥；该文件包含敏感信息，请勿提交。
- GitHub Actions 的 main / Tag 构建通过仓库 Secrets 配置正式签名，缺失时直接失败。

**命令 / Commands**
```bash
./gradlew assembleDebug
./gradlew assembleRelease
```
产物位于 `app/build/outputs/apk/`。 / Outputs are under `app/build/outputs/apk/`.

**版本 / Versioning**

正式版本由 `vX.Y.Z` Git Tag 决定：`versionName=X.Y.Z`，`versionCode=100000*X+1000*Y+Z`。

在干净的 main 工作区创建 annotated tag（不会自动推送）：
```bash
./gradlew createReleaseTag -Pbump=patch
./gradlew createReleaseTag -Pbump=minor
./gradlew createReleaseTag -Pbump=major
```
也可使用 `-Pversion=X.Y.Z` 指定版本，或通过 `-PdryRun=true` 仅预览结果。

## 免责声明 / Disclaimer

**中文**
1. 本软件为非官方贴吧客户端，与百度公司无任何关联。
2. 本软件及源码仅供学习交流，严禁用于商业用途。
3. 使用本软件所产生的一切后果由使用者自行承担，不保证功能的完整性与稳定性。

**English**
1. This is an unofficial Tieba client and is not affiliated with Baidu, Inc.
2. For learning and communication only; commercial use is strictly prohibited.
3. Use at your own risk; completeness and stability are not guaranteed.

## 版权 / Credits

原项目由 [HuanCheng65](https://github.com/HuanCheng65) 开发并于 2024 年归档；本 Fork 由 AI 协助维护，原始代码与架构贡献均归原作者所有。
Original project by [HuanCheng65](https://github.com/HuanCheng65), archived in 2024. This fork is maintained with AI assistance; all original code and contributions belong to the original author.

许可证 / License: [GPL v3](LICENSE)
