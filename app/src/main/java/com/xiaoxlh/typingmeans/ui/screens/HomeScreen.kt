package com.xiaoxlh.typingmeans.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.OutlinedButton
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.transformedHeight
import com.xiaoxlh.typingmeans.R
import com.xiaoxlh.typingmeans.core.DeviceCapabilities
import com.xiaoxlh.typingmeans.core.ImeItem
import com.xiaoxlh.typingmeans.ui.components.AdaptiveScreenScaffold
import com.xiaoxlh.typingmeans.ui.i18n.LocalStrings
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansColors
import com.xiaoxlh.typingmeans.ui.theme.WatchMetrics
import com.xiaoxlh.typingmeans.ui.theme.rememberAdaptiveTransformationSpec
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    metrics: WatchMetrics,
    imes: List<ImeItem>,
    capabilities: DeviceCapabilities,
    onSelectIme: (ImeItem) -> Unit,
    onOpenPicker: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val strings = LocalStrings.current
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberAdaptiveTransformationSpec(metrics)
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val activeIme = imes.firstOrNull { it.isActive }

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
            if (!capabilities.hasWritePermission) {
                item(key = "ungranted_banner") {
                    Card(
                        onClick = onOpenSetup,
                        transformation = SurfaceTransformation(spec),
                        border = BorderStroke(1.dp, TypingMeansColors.Brand.copy(alpha = 0.45f)),
                        colors = CardDefaults.cardColors(
                            containerColor = TypingMeansColors.BrandContainer,
                            contentColor = TypingMeansColors.OnBrandContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, spec)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.ungrantedTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = TypingMeansColors.Brand,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.ungrantedHint,
                                style = MaterialTheme.typography.bodyExtraSmall,
                                color = TypingMeansColors.OnBrandContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item(key = "header") {
                ListHeader(
                    transformation = SurfaceTransformation(spec),
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                ) {
                    Column(
                        horizontalAlignment = if (metrics.isRound) Alignment.CenterHorizontally else Alignment.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TypingMeansColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!metrics.isRound) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TypingMeansColors.OnSurfaceVariant)) {
                                        append(strings.currentLabel)
                                    }
                                    append("  ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = TypingMeansColors.OnSurface)) {
                                        append(activeIme?.label ?: strings.notSet)
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (imes.isEmpty()) {
                item(key = "empty") {
                    Card(
                        onClick = onOpenPicker,
                        transformation = SurfaceTransformation(spec),
                        border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                        colors = CardDefaults.cardColors(
                            containerColor = TypingMeansColors.Surface,
                            contentColor = TypingMeansColors.OnSurfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, spec)
                    ) {
                        Text(
                            text = strings.emptyImes,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(items = imes, key = { it.canonicalId }) { item ->
                    val statusText = when {
                        item.isActive -> strings.activeTag
                        item.isEnabled -> strings.enabledTag
                        else -> strings.disabledTag
                    }
                    val secondary = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(statusText)
                        }
                        append("  ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Normal)) {
                            append(item.packageName)
                        }
                    }
                    val a11y = strings.a11yState(item.label, item.isActive, item.isEnabled)
                    FilledTonalButton(
                        onClick = {
                            if (!item.isActive) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSelectIme(item)
                            }
                        },
                        transformation = SurfaceTransformation(spec),
                        border = if (item.isActive) {
                            null
                        } else {
                            BorderStroke(1.dp, TypingMeansColors.OutlineVariant)
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (item.isActive) {
                                TypingMeansColors.Brand
                            } else {
                                TypingMeansColors.Surface
                            },
                            contentColor = if (item.isActive) {
                                TypingMeansColors.OnBrand
                            } else {
                                TypingMeansColors.OnSurface
                            },
                            secondaryContentColor = if (item.isActive) {
                                TypingMeansColors.OnBrand.copy(alpha = 0.88f)
                            } else {
                                TypingMeansColors.OnSurfaceVariant
                            }
                        ),
                        icon = {
                            RadioDot(active = item.isActive)
                        },
                        label = {
                            Text(
                                text = item.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        secondaryLabel = {
                            Text(
                                text = secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, spec)
                            .semantics { contentDescription = a11y }
                    )
                }
            }

            item(key = "picker") {
                FilledTonalButton(
                    onClick = onOpenPicker,
                    transformation = SurfaceTransformation(spec),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = TypingMeansColors.SurfaceHigh,
                        contentColor = TypingMeansColors.OnSurface
                    ),
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_keyboard),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = strings.systemPicker,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .transformedHeight(this, spec)
                )
            }

            item(key = "setup") {
                OutlinedButton(
                    onClick = onOpenSetup,
                    transformation = SurfaceTransformation(spec),
                    border = BorderStroke(1.dp, TypingMeansColors.Outline),
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = null,
                            tint = TypingMeansColors.Brand,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = strings.setupEntry,
                            color = TypingMeansColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                )
            }

            item(key = "about") {
                OutlinedButton(
                    onClick = onOpenAbout,
                    transformation = SurfaceTransformation(spec),
                    border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = null,
                            tint = TypingMeansColors.OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = {
                        Text(
                            text = strings.aboutEntry,
                            color = TypingMeansColors.OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, spec)
                )
            }

            if (imes.size >= 4) {
                item(key = "back_to_top") {
                    OutlinedButton(
                        onClick = {
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                        transformation = SurfaceTransformation(spec),
                        border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
                        icon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_up),
                                contentDescription = null,
                                tint = TypingMeansColors.OnSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = strings.backToTop,
                                color = TypingMeansColors.OnSurfaceVariant,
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
        }
    }
}

@Composable
private fun RadioDot(active: Boolean) {
    val ringColor = if (active) TypingMeansColors.OnBrand else TypingMeansColors.Outline
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .border(width = if (active) 2.dp else 1.5.dp, color = ringColor, shape = CircleShape)
    ) {
        if (active) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(TypingMeansColors.OnBrand)
            )
        }
    }
}
