package com.xiaoxlh.typingmeans.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedCard
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.transformedHeight
import com.xiaoxlh.typingmeans.R
import com.xiaoxlh.typingmeans.ui.components.AdaptiveScreenScaffold
import com.xiaoxlh.typingmeans.ui.i18n.AppLanguage
import com.xiaoxlh.typingmeans.ui.i18n.LocalStrings
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansColors
import com.xiaoxlh.typingmeans.ui.theme.WatchMetrics
import com.xiaoxlh.typingmeans.ui.theme.rememberAdaptiveTransformationSpec

const val REPO_URL = "https://github.com/xiaoxlh/TypingMeans"
private const val REPO_DISPLAY = "github.com/xiaoxlh/TypingMeans"

@Composable
fun AboutScreen(
    metrics: WatchMetrics,
    versionLabel: String,
    packageName: String,
    language: AppLanguage,
    onOpenRepo: () -> Unit,
    onOpenLicenses: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val strings = LocalStrings.current
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberAdaptiveTransformationSpec(metrics)
    val screenMode = if (metrics.isRound) strings.screenRound else strings.screenSquare
    val screenSize = "${metrics.screenWidthDp}×${metrics.screenHeightDp}dp"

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
                        text = strings.aboutTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TypingMeansColors.OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            item(key = "brand") {
                ListHeader(
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_launcher),
                            contentDescription = strings.appName,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(if (metrics.isRound) 40.dp else 44.dp)
                        )
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TypingMeansColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "v$versionLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = TypingMeansColors.OnSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurfaceVariant)) {
                                    append(screenMode)
                                }
                                append("  ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.Outline)) {
                                    append(screenSize)
                                }
                            },
                            style = MaterialTheme.typography.bodyExtraSmall,
                            maxLines = 1
                        )
                    }
                }
            }

            item(key = "project_info") {
                OutlinedCard(
                    onClick = {},
                    enabled = false,
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        InfoRow(label = strings.authorLabel, value = "xiaoxlh")
                        InfoRow(label = strings.licenseLabel, value = "Apache License 2.0")
                        InfoRow(label = strings.packageLabel, value = packageName)
                    }
                }
            }

            item(key = "repo") {
                FilledTonalButton(
                    onClick = onOpenRepo,
                    transformation = SurfaceTransformation(spec),
                    border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = TypingMeansColors.Surface,
                        contentColor = TypingMeansColors.OnSurface,
                        secondaryContentColor = TypingMeansColors.OnSurfaceVariant
                    ),
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_link),
                            contentDescription = null,
                            tint = TypingMeansColors.Brand,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = strings.repoTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    secondaryLabel = {
                        Text(
                            text = REPO_DISPLAY,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                )
            }

            item(key = "licenses") {
                FilledTonalButton(
                    onClick = onOpenLicenses,
                    transformation = SurfaceTransformation(spec),
                    border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = TypingMeansColors.Surface,
                        contentColor = TypingMeansColors.OnSurface
                    ),
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = null,
                            tint = TypingMeansColors.Brand,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = strings.openSourceLicenses,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                )
            }

            item(key = "lang_header") {
                ListHeader(
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Text(
                        text = strings.languageSection,
                        style = MaterialTheme.typography.labelMedium,
                        color = TypingMeansColors.OnSurfaceVariant
                    )
                }
            }

            val langOptions = listOf(
                AppLanguage.SYSTEM to strings.langSystem,
                AppLanguage.ZH to strings.langZh,
                AppLanguage.EN to strings.langEn
            )
            langOptions.forEach { (option, title) ->
                item(key = "lang_${option.name}") {
                    val selected = language == option
                    FilledTonalButton(
                        onClick = { onSelectLanguage(option) },
                        transformation = SurfaceTransformation(spec),
                        border = if (selected) null else BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (selected) {
                                TypingMeansColors.Brand
                            } else {
                                TypingMeansColors.Surface
                            },
                            contentColor = if (selected) {
                                TypingMeansColors.OnBrand
                            } else {
                                TypingMeansColors.OnSurface
                            }
                        ),
                        icon = {
                            Icon(
                                painter = painterResource(
                                    if (selected) R.drawable.ic_check else R.drawable.ic_language
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, spec)
                    )
                }
            }

            item(key = "privacy") {
                OutlinedCard(
                    onClick = {},
                    enabled = false,
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.privacyTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = TypingMeansColors.OnSurface
                        )
                        Text(
                            text = strings.privacyBody,
                            style = MaterialTheme.typography.bodyExtraSmall,
                            color = TypingMeansColors.OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurfaceVariant)) {
                append(label)
            }
            append("  ")
            withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.OnSurface)) {
                append(value)
            }
        },
        style = MaterialTheme.typography.bodyExtraSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}
