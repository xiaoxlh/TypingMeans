package com.xiaoxlh.imeswich.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

enum class AppLanguage {
    SYSTEM,
    ZH,
    EN
}

@Immutable
data class AppStrings(
    val appName: String,
    val notSet: String,
    val ok: String,
    val ungrantedTitle: String,
    val ungrantedHint: String,
    val currentLabel: String,
    val emptyImes: String,
    val activeTag: String,
    val enabledTag: String,
    val disabledTag: String,
    val systemPicker: String,
    val setupEntry: String,
    val aboutEntry: String,
    val backToTop: String,
    val tryingRoot: String,
    val switchedToast: (String) -> String,
    val switchedViaRoot: String,
    val needPermissionToast: String,
    val pickerUnavailable: String,
    val copiedToast: String,
    val linkCopiedToast: String,
    val copyFailedToast: String,
    // Setup
    val setupTitle: String,
    val permLabel: String,
    val permGranted: String,
    val permMissing: String,
    val rootLabel: String,
    val rootFound: String,
    val rootMissing: String,
    val wifiLabel: String,
    val wifiConnected: String,
    val wifiDisconnected: String,
    val nextReady: String,
    val nextRoot: String,
    val nextWifi: String,
    val nextNeedWifi: String,
    val setupNote: String,
    val adbTitle: String,
    val copyAdb: String,
    val shellTitle: String,
    val shellSubtitle: String,
    val copyShell: String,
    // About
    val aboutTitle: String,
    val screenRound: String,
    val screenSquare: String,
    val authorLabel: String,
    val licenseLabel: String,
    val packageLabel: String,
    val repoTitle: String,
    val openSourceLicenses: String,
    val openSourceIntro: String,
    val privacyTitle: String,
    val privacyBody: String,
    val languageSection: String,
    val langSystem: String,
    val langZh: String,
    val langEn: String,
    val a11yState: (label: String, isActive: Boolean, isEnabled: Boolean) -> String
)

val ChineseStrings = AppStrings(
    appName = "TypingMeans",
    notSet = "未设置",
    ok = "确定",
    ungrantedTitle = "尚未授权",
    ungrantedHint = "点击查看授权步骤",
    currentLabel = "当前",
    emptyImes = "未检测到输入法",
    activeTag = "使用中",
    enabledTag = "已启用",
    disabledTag = "未启用",
    systemPicker = "系统选择器",
    setupEntry = "权限与授权",
    aboutEntry = "关于",
    backToTop = "回到顶部",
    tryingRoot = "正在通过 Root 切换…",
    switchedToast = { name -> "已切换至 $name" },
    switchedViaRoot = "已通过 Root 切换",
    needPermissionToast = "请先完成一次权限授予",
    pickerUnavailable = "系统选择器不可用",
    copiedToast = "已复制",
    linkCopiedToast = "未找到浏览器，已复制链接",
    copyFailedToast = "复制失败",
    setupTitle = "权限与授权",
    permLabel = "设置权限",
    permGranted = "已授权",
    permMissing = "未授权",
    rootLabel = "Root",
    rootFound = "可用",
    rootMissing = "未检测",
    wifiLabel = "Wi-Fi",
    wifiConnected = "已连接",
    wifiDisconnected = "未连接",
    nextReady = "已就绪，返回即可直接切换",
    nextRoot = "已检测到 Root，切换时自动使用",
    nextWifi = "Wi-Fi 已连接，可通过 Shizuku 完成授权",
    nextNeedWifi = "请先连接 Wi-Fi 或电脑完成授权",
    setupNote = "仅需授权一次，重启后持续有效",
    adbTitle = "电脑 ADB",
    copyAdb = "复制 ADB",
    shellTitle = "本机 Shell",
    shellSubtitle = "Shizuku / 终端 / Root",
    copyShell = "复制 Shell",
    aboutTitle = "关于",
    screenRound = "圆屏",
    screenSquare = "方屏",
    authorLabel = "作者",
    licenseLabel = "开源协议",
    packageLabel = "包名",
    repoTitle = "项目仓库",
    openSourceLicenses = "开源软件许可",
    openSourceIntro = "点击条目查看许可声明",
    privacyTitle = "隐私声明",
    privacyBody = "不联网 无统计 无后台常驻",
    languageSection = "语言",
    langSystem = "跟随系统",
    langZh = "中文",
    langEn = "English",
    a11yState = { label, active, enabled ->
        val state = when {
            active -> "当前使用"
            enabled -> "已启用"
            else -> "未启用"
        }
        "$label，$state"
    }
)

val EnglishStrings = AppStrings(
    appName = "TypingMeans",
    notSet = "Not set",
    ok = "OK",
    ungrantedTitle = "Permission required",
    ungrantedHint = "Tap to view setup steps",
    currentLabel = "Active",
    emptyImes = "No keyboards detected",
    activeTag = "Active",
    enabledTag = "Enabled",
    disabledTag = "Off",
    systemPicker = "System picker",
    setupEntry = "Permissions",
    aboutEntry = "About",
    backToTop = "Back to top",
    tryingRoot = "Switching via root…",
    switchedToast = { name -> "Switched to $name" },
    switchedViaRoot = "Switched via root",
    needPermissionToast = "Permission required before switching",
    pickerUnavailable = "System picker unavailable",
    copiedToast = "Copied",
    linkCopiedToast = "No browser found, link copied",
    copyFailedToast = "Copy failed",
    setupTitle = "Permissions",
    permLabel = "Settings access",
    permGranted = "Granted",
    permMissing = "Missing",
    rootLabel = "Root",
    rootFound = "Available",
    rootMissing = "None",
    wifiLabel = "Wi-Fi",
    wifiConnected = "Connected",
    wifiDisconnected = "Offline",
    nextReady = "Ready to switch keyboards",
    nextRoot = "Root available, used automatically",
    nextWifi = "Wi-Fi connected, grant via Shizuku",
    nextNeedWifi = "Connect Wi-Fi or PC to grant",
    setupNote = "One-time grant, persists across reboots",
    adbTitle = "Computer ADB",
    copyAdb = "Copy ADB",
    shellTitle = "Local Shell",
    shellSubtitle = "Shizuku / Terminal / Root",
    copyShell = "Copy Shell",
    aboutTitle = "About",
    screenRound = "Round",
    screenSquare = "Square",
    authorLabel = "Author",
    licenseLabel = "License",
    packageLabel = "Package",
    repoTitle = "Repository",
    openSourceLicenses = "Open source licenses",
    openSourceIntro = "Tap an item to view details",
    privacyTitle = "Privacy",
    privacyBody = "Offline  No analytics  No background service",
    languageSection = "Language",
    langSystem = "System",
    langZh = "中文",
    langEn = "English",
    a11yState = { label, active, enabled ->
        val state = when {
            active -> "active"
            enabled -> "enabled"
            else -> "disabled"
        }
        "$label, $state"
    }
)

fun resolveStrings(language: AppLanguage, locale: Locale = Locale.getDefault()): AppStrings =
    when (language) {
        AppLanguage.ZH -> ChineseStrings
        AppLanguage.EN -> EnglishStrings
        AppLanguage.SYSTEM -> if (locale.language.startsWith("zh")) ChineseStrings else EnglishStrings
    }

val LocalStrings = staticCompositionLocalOf { ChineseStrings }
