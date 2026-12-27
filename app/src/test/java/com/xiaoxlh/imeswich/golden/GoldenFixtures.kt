package com.xiaoxlh.imeswich.golden

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.TimeSource
import androidx.wear.compose.material3.TimeText
import com.github.takahirom.roborazzi.captureRoboImage
import com.xiaoxlh.imeswich.core.DeviceCapabilities
import com.xiaoxlh.imeswich.core.ImeItem
import com.xiaoxlh.imeswich.ui.i18n.AppLanguage
import com.xiaoxlh.imeswich.ui.i18n.ChineseStrings
import com.xiaoxlh.imeswich.ui.i18n.LocalStrings
import com.xiaoxlh.imeswich.ui.screens.AboutScreen
import com.xiaoxlh.imeswich.ui.screens.HomeScreen
import com.xiaoxlh.imeswich.ui.screens.OpenSourceLicensesScreen
import com.xiaoxlh.imeswich.ui.screens.SetupScreen
import com.xiaoxlh.imeswich.ui.theme.TypingMeansColors
import com.xiaoxlh.imeswich.ui.theme.TypingMeansTheme
import com.xiaoxlh.imeswich.ui.theme.WatchMetrics
import com.xiaoxlh.imeswich.ui.theme.rememberWatchMetrics

object GoldenFixtures {

    private val fixedTimeSource = object : TimeSource {
        @Composable
        override fun currentTime(): String = "10:08"
    }

    val sampleImes = listOf(
        ImeItem(
            id = "com.sohu.inputmethod.sogou/.SogouIME",
            canonicalId = "com.sohu.inputmethod.sogou/com.sohu.inputmethod.sogou.SogouIME",
            label = "搜狗输入法",
            packageName = "com.sohu.inputmethod.sogou",
            isActive = true,
            isEnabled = true
        ),
        ImeItem(
            id = "com.android.inputmethod.latin/.LatinIME",
            canonicalId = "com.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            label = "Android 键盘",
            packageName = "com.android.inputmethod.latin",
            isActive = false,
            isEnabled = true
        ),
        ImeItem(
            id = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            canonicalId = "com.google.android.inputmethod.latin/com.android.inputmethod.latin.LatinIME",
            label = "Gboard",
            packageName = "com.google.android.inputmethod.latin",
            isActive = false,
            isEnabled = false
        )
    )

    val capsGranted = DeviceCapabilities(
        hasWritePermission = true,
        hasRoot = false,
        isWifiConnected = true,
        shizukuInstalled = true,
        shizukuRunning = true,
        shizukuAuthorized = true
    )

    val capsUngranted = DeviceCapabilities(
        hasWritePermission = false,
        hasRoot = false,
        isWifiConnected = true,
        shizukuInstalled = true,
        shizukuRunning = true,
        shizukuAuthorized = false
    )

    @Composable
    fun RenderScenario(scenario: String, metrics: WatchMetrics) {
        when (scenario) {
            "01_home_granted" -> HomeScreen(
                metrics = metrics,
                imes = sampleImes,
                capabilities = capsGranted,
                onSelectIme = {},
                onOpenPicker = {},
                onOpenSetup = {},
                onOpenAbout = {}
            )
            "02_home_ungranted" -> HomeScreen(
                metrics = metrics,
                imes = sampleImes,
                capabilities = capsUngranted,
                onSelectIme = {},
                onOpenPicker = {},
                onOpenSetup = {},
                onOpenAbout = {}
            )
            "03_setup_ungranted" -> SetupScreen(
                metrics = metrics,
                capabilities = capsUngranted,
                onCopyCommand = { _, _ -> }
            )
            "04_setup_granted" -> SetupScreen(
                metrics = metrics,
                capabilities = capsGranted,
                onCopyCommand = { _, _ -> }
            )
            "05_about" -> AboutScreen(
                metrics = metrics,
                versionLabel = "3.1.0 (8)",
                packageName = "com.xiaoxlh.imeswich",
                language = AppLanguage.ZH,
                onOpenRepo = {},
                onOpenLicenses = {},
                onSelectLanguage = {}
            )
            "06_licenses" -> OpenSourceLicensesScreen(metrics = metrics)
        }
    }

    fun captureScreen(
        composeRule: ComposeContentTestRule,
        prefix: String,
        scenario: String
    ) {
        composeRule.setContent {
            val metrics = rememberWatchMetrics()
            CompositionLocalProvider(LocalStrings provides ChineseStrings) {
                TypingMeansTheme {
                    AppScaffold(
                        timeText = {
                            if (metrics.isRound) {
                                TimeText(timeSource = fixedTimeSource)
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TypingMeansColors.Background)
                        ) {
                            RenderScenario(scenario = scenario, metrics = metrics)
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage(
            filePath = "src/test/snapshots/${prefix}_${scenario}.png"
        )
    }
}
