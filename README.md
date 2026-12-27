# TypingMeans

面向无「输入法」设置入口的 Android 智能手表输入法切换工具。

仓库地址：https://github.com/xiaoxlh/TypingMeans

| 项目 | 值 |
|---|---|
| 应用名称 | TypingMeans |
| 包名 | `com.xiaoxlh.typingmeans` |
| 版本 | 3.1.1 (versionCode 8) |
| 强调色 | `#FF5454`（选中文字 `#2B0B0B`） |
| 最低系统 | Android 8.0 (API 26) |
| 目标系统 | Android 16 (targetSdk 36) |
| 开源协议 | Apache License 2.0 |

## 特性

- **直写默认输入法**：绕过被精简的系统设置界面，点击即可切换
- **WearM3 Expressive 自适应**：OLED 纯黑 `#000000` 底色，圆屏弧形滚动与边缘缩放，方屏直边排版
- **Shizuku 一键授权**：接入官方 Shizuku SDK（UserService + AIDL），手表端免电脑直接授予 `WRITE_SECURE_SETTINGS`
- **独立双页导航**：首页专注切换，`权限与授权`、`关于`、`开源软件许可` 独立成页，支持手势侧滑返回
- **双语免重启切换**：内置跟随系统 / 中文 / English
- **隐私友好**：不联网、无统计、无后台常驻
- **轻量构建**：R8 混淆与资源压缩后 Release APK 约 **1.07 MB**

## 安装与授权

```bash
# 1. 安装
adb install -r TypingMeans-v3.1.1.apk

# 2. 电脑 ADB 授权（只需一次，重启后持续有效）
adb shell pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

无电脑环境可在手表连接 Wi-Fi 后，通过 Shizuku 或本机 Shell 执行：

```bash
pm grant com.xiaoxlh.typingmeans android.permission.WRITE_SECURE_SETTINGS
```

## 技术栈

- Kotlin 2.3.21 + Android Gradle Plugin 9.5.0
- Wear Compose Material 3 & Foundation 1.7.2
- CNWearOverlay 1.3.1（非 Wear OS 手表兼容桥接）
- Shizuku API & Provider 13.1.5（手表端一键授权）
- Jetpack Compose UI 1.11.2
- JUnit 4.13.2 + Robolectric 4.18.1 + Roborazzi 1.82.0

## 构建与测试

```powershell
# 运行单元测试
.\gradlew.bat :app:testDebugUnitTest

# 录制 / 校验 Roborazzi 黄金截图（输出至 app/src/test/snapshots/）
.\gradlew.bat :app:recordRoborazziDebug
.\gradlew.bat :app:verifyRoborazziDebug

# 构建 Release APK
.\gradlew.bat :app:assembleRelease
```

Release 签名参数可在 `local.properties`（参考 `local.properties.example`）或环境变量中配置；未配置时输出未签名包。

## 开源许可

本项目以 [Apache License 2.0](LICENSE) 发布。主要依赖：

- AndroidX Wear Compose Material 3 & Foundation (`1.7.2`, Apache License 2.0)
- Jetpack Compose UI (`1.11.2`, Apache License 2.0)
- AndroidX Core KTX & Activity Compose (`1.16.0 / 1.10.0`, Apache License 2.0)
- Kotlin Standard Library (`2.3.21`, Apache License 2.0)
- CNWearOverlay (`1.3.1`, Apache License 2.0)
- Shizuku API & Provider (`13.1.5`, Apache License 2.0)
- Material Symbols Rounded (Apache License 2.0)
- JUnit / Robolectric / Roborazzi (test only)
