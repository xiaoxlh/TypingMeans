package com.xiaoxlh.typingmeans.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AlertDialog
import androidx.wear.compose.material3.CompactButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedCard
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.transformedHeight
import com.xiaoxlh.typingmeans.ui.components.AdaptiveScreenScaffold
import com.xiaoxlh.typingmeans.ui.i18n.LocalStrings
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansColors
import com.xiaoxlh.typingmeans.ui.theme.WatchMetrics
import com.xiaoxlh.typingmeans.ui.theme.rememberAdaptiveTransformationSpec

private data class OpenSourceDependency(
    val name: String,
    val version: String,
    val license: String,
    val notice: String
)

private val bundledNotices = listOf(
    OpenSourceDependency(
        name = "AndroidX Wear Compose Material 3 & Foundation",
        version = "1.7.2",
        license = "Apache License 2.0",
        notice = "Copyright (C) The Android Open Source Project"
    ),
    OpenSourceDependency(
        name = "Jetpack Compose UI",
        version = "1.11.2",
        license = "Apache License 2.0",
        notice = "Copyright (C) The Android Open Source Project"
    ),
    OpenSourceDependency(
        name = "AndroidX Core KTX & Activity Compose",
        version = "1.16.0 / 1.10.0",
        license = "Apache License 2.0",
        notice = "Copyright (C) The Android Open Source Project"
    ),
    OpenSourceDependency(
        name = "Kotlin Standard Library",
        version = "2.3.21",
        license = "Apache License 2.0",
        notice = "Copyright (C) JetBrains s.r.o. and Kotlin contributors"
    ),
    OpenSourceDependency(
        name = "CNWearOverlay",
        version = "1.3.1",
        license = "Apache License 2.0",
        notice = "Compatibility bridge by Star-ZER0 (github.com/Star-ZER0/cnwearoverlay)"
    ),
    OpenSourceDependency(
        name = "Shizuku API & Provider",
        version = "13.1.5",
        license = "Apache License 2.0",
        notice = "Privileged API by RikkaApps (github.com/RikkaApps/Shizuku-API)"
    ),
    OpenSourceDependency(
        name = "Material Symbols Rounded",
        version = "Icon set",
        license = "Apache License 2.0",
        notice = "Copyright (C) Google LLC"
    ),
    OpenSourceDependency(
        name = "JUnit / Robolectric / Roborazzi",
        version = "4.13.2 / 4.18.1 / 1.82.0",
        license = "EPL-1.0 / MIT / Apache License 2.0",
        notice = "Unit testing and screenshot verification tools (test only)"
    )
)

@Composable
fun OpenSourceLicensesScreen(metrics: WatchMetrics) {
    val strings = LocalStrings.current
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberAdaptiveTransformationSpec(metrics)
    var selected by remember { mutableStateOf<OpenSourceDependency?>(null) }

    AdaptiveScreenScaffold(
        metrics = metrics,
        scrollState = listState
    ) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(5.dp),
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
                        text = strings.openSourceLicenses,
                        style = MaterialTheme.typography.titleMedium,
                        color = TypingMeansColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            item(key = "intro") {
                ListHeader(
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Text(
                        text = strings.openSourceIntro,
                        style = MaterialTheme.typography.labelSmall,
                        color = TypingMeansColors.OnSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            items(bundledNotices, key = { it.name }) { dep ->
                OutlinedCard(
                    onClick = { selected = dep },
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = dep.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TypingMeansColors.OnSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.Brand)) {
                                    append(dep.version)
                                }
                                append("  ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.OnSurfaceVariant)) {
                                    append(dep.license)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    AlertDialog(
        visible = selected != null,
        onDismissRequest = { selected = null },
        title = {
            Text(
                text = selected?.name.orEmpty(),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Text(
                text = selected?.let { "${it.version}\n${it.license}\n\n${it.notice}" }.orEmpty()
            )
        },
        confirmButton = {
            CompactButton(onClick = { selected = null }) { Text(strings.ok) }
        }
    )
}
