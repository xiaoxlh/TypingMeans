<div align="center">

<img src="art/icon.svg" width="72" height="72" alt="TypingMeans Icon" />

# TypingMeans

**Lightweight Wear Compose M3 Expressive input method switcher for round & square Android smartwatches**

面向无「输入法」设置入口的 Android 智能手表输入法切换工具

[![Latest Release](https://img.shields.io/github/v/release/xiaoxlh/TypingMeans?style=flat-square&color=FF5454)](https://github.com/xiaoxlh/TypingMeans/releases/latest)
[![CI](https://img.shields.io/github/actions/workflow/status/xiaoxlh/TypingMeans/android.yml?branch=main&style=flat-square&label=CI)](https://github.com/xiaoxlh/TypingMeans/actions)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-3DDC84?style=flat-square&logo=android&logoColor=white)
![APK Size](https://img.shields.io/badge/APK-~1.17%20MB-1E1E22?style=flat-square)
![Shizuku](https://img.shields.io/badge/Shizuku-Supported-3B82F6?style=flat-square)
[![License](https://img.shields.io/github/license/xiaoxlh/TypingMeans?style=flat-square&color=66D19E)](LICENSE)

[**Download Latest APK**](https://github.com/xiaoxlh/TypingMeans/releases/latest) &nbsp;|&nbsp; [English](#english) &nbsp;|&nbsp; [简体中文](#简体中文)

</div>

<p align="center">
  <img src="app/src/test/snapshots/round_01_home_granted.png" width="23%" alt="Round Home" />
  <img src="app/src/test/snapshots/round_03_setup_ungranted.png" width="23%" alt="Round Setup / Shizuku" />
  <img src="app/src/test/snapshots/square_01_home_granted.png" width="23%" alt="Square Home" />
  <img src="app/src/test/snapshots/square_03_setup_ungranted.png" width="23%" alt="Square Setup / Shizuku" />
</p>

---

## English

Many Android smartwatches (both Wear OS and non-Wear OS Chinese watches) strip out the system **Input Method** settings screen, making it hard to switch keyboards after sideloading a new IME. **TypingMeans** writes the default IME directly through `WRITE_SECURE_SETTINGS` in a compact, pure-OLED interface.

### Key Features

- **Direct IME Switching**: Bypass stripped system settings and switch keyboards in one tap (with duplicate IME canonicalization)
- **Round & Square Adaptive UI**: Pure OLED `#000000` canvas built on Wear Compose Material 3 Expressive (`1.7.2`) with curved scrolling and edge scaling on round screens, flat layout on square screens, and non-Wear OS compatibility via `CNWearOverlay`
- **One-Tap Shizuku Grant**: Integrated official Shizuku SDK (`13.1.5`, UserService + AIDL) to grant `WRITE_SECURE_SETTINGS` directly on the watch without a PC
- **Clean Multi-Screen Navigation**: Focused home screen with dedicated **Setup**, **About**, and **Open Source Licenses** screens supporting swipe-to-dismiss
- **Bilingual UI (No Restart)**: Switch between System / 中文 / English instantly
- **Private & Lightweight**: Zero network access, zero telemetry, zero background services; R8-shrunk release APK is **~1.17 MB**

### Quick Install

```bash
# 1. Install the APK from Releases
adb install -r TypingMeans-v3.1.2.apk

# 2. Grant WRITE_SECURE_SETTINGS once via ADB (persists across reboots)
adb shell pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

No PC handy? Use the built-in **Shizuku** one-tap grant inside the **Setup** page, or run the command below from an on-watch shell / ADB Wi-Fi tool:

```bash
pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

---

## 简体中文

许多 Android 智能手表（含 Wear OS 及部分非 Wear OS 国产手表）精简了系统「输入法」设置入口，侧载新输入法后难以切换。**TypingMeans** 在纯粹的 OLED 界面下通过 `WRITE_SECURE_SETTINGS` 直接切换默认输入法。

### 基本信息

| 项目 | 值 |
|---|---|
| 应用名称 | TypingMeans |
| 包名 | `com.xiaoxlh.typingmeans` |
| 当前版本 | 3.1.2 (versionCode 10) |
| 强调色 | `#FF5454`（高对比文字 `#2B0B0B`） |
| 最低系统 | Android 8.0 (API 26) |
| 目标系统 | Android 16 (targetSdk 36) |
| 安装包体积 | 约 **1.17 MB**（R8 混淆 + 资源压缩） |
| 开源协议 | Apache License 2.0 |

### 特性

- **直写默认输入法**：绕过被精简的系统设置界面，点击即可切换，自动规整重复输入法项
- **WearM3 Expressive 自适应**：OLED 纯黑 `#000000` 底色，圆屏弧形滚动与边缘缩放，方屏直边排版，通过 `CNWearOverlay` 兼容非 Wear OS 手表
- **Shizuku 一键授权**：接入官方 Shizuku SDK（UserService + AIDL），手表端免电脑直接授予 `WRITE_SECURE_SETTINGS`
- **独立页面导航**：首页专注切换，`权限与授权`、`关于`、`开源软件许可` 独立成页，支持手势侧滑返回
- **双语免重启切换**：内置跟随系统 / 中文 / English
- **隐私友好**：不联网、无统计、无后台常驻

### 安装与授权

```bash
# 1. 安装
adb install -r TypingMeans-v3.1.2.apk

# 2. 电脑 ADB 授权（只需一次，重启后持续有效）
adb shell pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

无电脑环境可在手表端使用 **Shizuku 一键授权**，或通过本机 Shell 执行：

```bash
pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

---

## Tech Stack / 技术栈

- **Kotlin** `2.3.21` | **AGP** `9.5.0` | **Jetpack Compose UI** `1.11.2`
- **Wear Compose Material 3 & Foundation** `1.7.2`
- **CNWearOverlay** `1.3.1` (non-Wear OS smartwatch bridge)
- **Shizuku API & Provider** `13.1.5` (on-watch permission grant)
- **JUnit** `4.13.2` | **Robolectric** `4.18.1` | **Roborazzi** `1.82.0`

## Build & Test / 构建与测试

```powershell
# Unit tests
.\gradlew.bat :app:testDebugUnitTest

# Record / verify Roborazzi golden screenshots (app/src/test/snapshots/)
.\gradlew.bat :app:recordRoborazziDebug
.\gradlew.bat :app:verifyRoborazziDebug

# Build Release APK
.\gradlew.bat :app:assembleRelease
```

Configure release signing in `local.properties` (see `local.properties.example`) or environment variables; unsigned APKs are generated when omitted.

## License / 开源许可

Licensed under the [Apache License 2.0](LICENSE).

Key open-source dependencies:
- AndroidX Wear Compose Material 3 & Foundation (`1.7.2`, Apache-2.0)
- Jetpack Compose UI (`1.11.2`, Apache-2.0)
- AndroidX Core KTX & Activity Compose (`1.16.0` / `1.10.0`, Apache-2.0)
- Kotlin Standard Library (`2.3.21`, Apache-2.0)
- CNWearOverlay (`1.3.1`, Apache-2.0)
- Shizuku API & Provider (`13.1.5`, Apache-2.0)
- Material Symbols Rounded (Apache-2.0)
- JUnit / Robolectric / Roborazzi (test only)
