package com.xiaoxlh.imeswich.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.transformedHeight
import com.xiaoxlh.imeswich.core.DeviceCapabilities
import com.xiaoxlh.imeswich.core.ImeRepository
import com.xiaoxlh.imeswich.ui.components.AdaptiveScreenScaffold
import com.xiaoxlh.imeswich.ui.components.CommandCard
import com.xiaoxlh.imeswich.ui.i18n.LocalStrings
import com.xiaoxlh.imeswich.ui.theme.TypingMeansColors
import com.xiaoxlh.imeswich.ui.theme.WatchMetrics
import com.xiaoxlh.imeswich.ui.theme.rememberAdaptiveTransformationSpec

@Composable
fun SetupScreen(
    metrics: WatchMetrics,
    capabilities: DeviceCapabilities,
    onCopyCommand: (label: String, command: String) -> Unit
) {
    val strings = LocalStrings.current
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberAdaptiveTransformationSpec(metrics)

    val statusAccent = when {
        capabilities.hasWritePermission -> TypingMeansColors.Success
        capabilities.hasRoot -> TypingMeansColors.Warning
        else -> TypingMeansColors.OnSurfaceVariant
    }

    val nextHint = when {
        capabilities.hasWritePermission -> strings.nextReady
        capabilities.hasRoot -> strings.nextRoot
        capabilities.isWifiConnected -> strings.nextWifi
        else -> strings.nextNeedWifi
    }

    AdaptiveScreenScaffold(
        metrics = metrics,
        scrollState = listState
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(TypingMeansColors.Background)
        ) {
            item(key = "header") {
                ListHeader(
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Text(
                        text = strings.setupTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TypingMeansColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            item(key = "status") {
                Card(
                    onClick = {},
                    enabled = false,
                    transformation = SurfaceTransformation(spec),
                    border = BorderStroke(
                        1.dp,
                        if (capabilities.hasWritePermission) {
                            TypingMeansColors.Success.copy(alpha = 0.4f)
                        } else {
                            TypingMeansColors.OutlineVariant
                        }
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = TypingMeansColors.Surface,
                        contentColor = TypingMeansColors.OnSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurface)) {
                                    append(strings.permLabel)
                                }
                                append("  ")
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        color = if (capabilities.hasWritePermission) {
                                            TypingMeansColors.Success
                                        } else {
                                            TypingMeansColors.OnSurface
                                        }
                                    )
                                ) {
                                    append(if (capabilities.hasWritePermission) strings.permGranted else strings.permMissing)
                                }
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurface)) {
                                    append(strings.rootLabel)
                                }
                                append(" ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.OnSurfaceVariant)) {
                                    append(if (capabilities.hasRoot) strings.rootFound else strings.rootMissing)
                                }
                                append("   ")
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurface)) {
                                    append(strings.wifiLabel)
                                }
                                append(" ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.OnSurfaceVariant)) {
                                    append(if (capabilities.isWifiConnected) strings.wifiConnected else strings.wifiDisconnected)
                                }
                            },
                            style = MaterialTheme.typography.bodyExtraSmall
                        )
                        Text(
                            text = nextHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusAccent
                        )
                        if (!capabilities.hasWritePermission) {
                            Text(
                                text = strings.setupNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = TypingMeansColors.OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (!capabilities.hasWritePermission) {
                item(key = "adb_cmd") {
                    CommandCard(
                        spec = spec,
                        title = strings.adbTitle,
                        command = ImeRepository.ADB_GRANT_CMD,
                        copyLabel = strings.copyAdb,
                        onCopy = { onCopyCommand("adb", ImeRepository.ADB_GRANT_CMD) }
                    )
                }

                item(key = "shell_cmd") {
                    CommandCard(
                        spec = spec,
                        title = strings.shellTitle,
                        subtitle = strings.shellSubtitle,
                        command = ImeRepository.SHELL_GRANT_CMD,
                        copyLabel = strings.copyShell,
                        onCopy = { onCopyCommand("shell", ImeRepository.SHELL_GRANT_CMD) }
                    )
                }
            }
        }
    }
}
