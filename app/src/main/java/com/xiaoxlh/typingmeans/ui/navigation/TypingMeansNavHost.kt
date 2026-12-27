package com.xiaoxlh.typingmeans.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.BasicSwipeToDismissBox
import androidx.wear.compose.foundation.rememberSwipeToDismissBoxState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.TimeText
import com.xiaoxlh.typingmeans.core.DeviceCapabilities
import com.xiaoxlh.typingmeans.core.ImeItem
import com.xiaoxlh.typingmeans.ui.i18n.AppLanguage
import com.xiaoxlh.typingmeans.ui.screens.AboutScreen
import com.xiaoxlh.typingmeans.ui.screens.HomeScreen
import com.xiaoxlh.typingmeans.ui.screens.OpenSourceLicensesScreen
import com.xiaoxlh.typingmeans.ui.screens.SetupScreen
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansColors
import com.xiaoxlh.typingmeans.ui.theme.WatchMetrics
import com.xiaoxlh.typingmeans.ui.theme.rememberWatchMetrics

sealed interface Route {
    data object Home : Route
    data object Setup : Route
    data object About : Route
    data object Licenses : Route
}

@Composable
fun TypingMeansNavHost(
    imes: List<ImeItem>,
    capabilities: DeviceCapabilities,
    versionLabel: String,
    packageName: String,
    language: AppLanguage,
    isGrantingViaShizuku: Boolean = false,
    onSwitchIme: (ImeItem) -> Unit,
    onOpenPicker: () -> Unit,
    onGrantViaShizuku: () -> Unit = {},
    onOpenShizuku: () -> Unit = {},
    onCopyCommand: (label: String, command: String) -> Unit,
    onOpenRepo: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val metrics = rememberWatchMetrics()
    val backStack = remember { mutableStateListOf<Route>(Route.Home) }
    val current = backStack.last()
    val previous = if (backStack.size > 1) backStack[backStack.lastIndex - 1] else null
    val isSubScreen = previous != null

    fun push(route: Route) {
        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    fun pop() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    // Home never intercepts system back so the watch OS exits naturally; sub-screens handle back.
    BackHandler(enabled = isSubScreen) {
        pop()
    }

    AppScaffold(
        timeText = { if (metrics.isRound) TimeText() }
    ) {
        if (!isSubScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TypingMeansColors.Background)
            ) {
                RenderRoute(
                    route = current,
                    metrics = metrics,
                    imes = imes,
                    capabilities = capabilities,
                    versionLabel = versionLabel,
                    packageName = packageName,
                    language = language,
                    isGrantingViaShizuku = isGrantingViaShizuku,
                    onSwitchIme = onSwitchIme,
                    onOpenPicker = onOpenPicker,
                    onGrantViaShizuku = onGrantViaShizuku,
                    onOpenShizuku = onOpenShizuku,
                    onCopyCommand = onCopyCommand,
                    onOpenRepo = onOpenRepo,
                    onSelectLanguage = onSelectLanguage,
                    onPush = ::push
                )
            }
        } else {
            val swipeState = rememberSwipeToDismissBoxState()
            BasicSwipeToDismissBox(
                state = swipeState,
                userSwipeEnabled = true,
                backgroundKey = previous,
                contentKey = current,
                onDismissed = { pop() },
                modifier = Modifier
                    .fillMaxSize()
                    .background(TypingMeansColors.Background)
            ) { isBackground ->
                val target = if (isBackground) previous else current
                RenderRoute(
                    route = target,
                    metrics = metrics,
                    imes = imes,
                    capabilities = capabilities,
                    versionLabel = versionLabel,
                    packageName = packageName,
                    language = language,
                    isGrantingViaShizuku = isGrantingViaShizuku,
                    onSwitchIme = onSwitchIme,
                    onOpenPicker = onOpenPicker,
                    onGrantViaShizuku = onGrantViaShizuku,
                    onOpenShizuku = onOpenShizuku,
                    onCopyCommand = onCopyCommand,
                    onOpenRepo = onOpenRepo,
                    onSelectLanguage = onSelectLanguage,
                    onPush = ::push
                )
            }
        }
    }
}

@Composable
private fun RenderRoute(
    route: Route,
    metrics: WatchMetrics,
    imes: List<ImeItem>,
    capabilities: DeviceCapabilities,
    versionLabel: String,
    packageName: String,
    language: AppLanguage,
    isGrantingViaShizuku: Boolean,
    onSwitchIme: (ImeItem) -> Unit,
    onOpenPicker: () -> Unit,
    onGrantViaShizuku: () -> Unit,
    onOpenShizuku: () -> Unit,
    onCopyCommand: (label: String, command: String) -> Unit,
    onOpenRepo: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onPush: (Route) -> Unit
) {
    when (route) {
        Route.Home -> HomeScreen(
            metrics = metrics,
            imes = imes,
            capabilities = capabilities,
            onSelectIme = onSwitchIme,
            onOpenPicker = onOpenPicker,
            onOpenSetup = { onPush(Route.Setup) },
            onOpenAbout = { onPush(Route.About) }
        )
        Route.Setup -> SetupScreen(
            metrics = metrics,
            capabilities = capabilities,
            isGrantingViaShizuku = isGrantingViaShizuku,
            onGrantViaShizuku = onGrantViaShizuku,
            onOpenShizuku = onOpenShizuku,
            onCopyCommand = onCopyCommand
        )
        Route.About -> AboutScreen(
            metrics = metrics,
            versionLabel = versionLabel,
            packageName = packageName,
            language = language,
            onOpenRepo = onOpenRepo,
            onOpenLicenses = { onPush(Route.Licenses) },
            onSelectLanguage = onSelectLanguage
        )
        Route.Licenses -> OpenSourceLicensesScreen(metrics = metrics)
    }
}
