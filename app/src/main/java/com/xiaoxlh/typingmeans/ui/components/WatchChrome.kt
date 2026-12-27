package com.xiaoxlh.typingmeans.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScope
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonSize
import androidx.wear.compose.material3.FilledTonalButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import com.xiaoxlh.typingmeans.R
import com.xiaoxlh.typingmeans.ui.theme.TypingMeansColors
import com.xiaoxlh.typingmeans.ui.theme.WatchMetrics

@Composable
fun AdaptiveScreenScaffold(
    metrics: WatchMetrics,
    scrollState: TransformingLazyColumnState,
    edgeButton: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable BoxScope.(PaddingValues) -> Unit
) {
    if (metrics.isRound) {
        if (edgeButton != null) {
            ScreenScaffold(
                scrollState = scrollState,
                contentPadding = metrics.scaffoldContentPadding,
                edgeButton = edgeButton,
                content = content
            )
        } else {
            ScreenScaffold(
                scrollState = scrollState,
                contentPadding = metrics.scaffoldContentPadding,
                content = content
            )
        }
    } else {
        if (edgeButton != null) {
            ScreenScaffold(
                scrollState = scrollState,
                contentPadding = metrics.scaffoldContentPadding,
                scrollIndicator = { FlatScrollIndicator(scrollState) },
                edgeButton = edgeButton,
                content = content
            )
        } else {
            ScreenScaffold(
                scrollState = scrollState,
                contentPadding = metrics.scaffoldContentPadding,
                scrollIndicator = { FlatScrollIndicator(scrollState) },
                content = content
            )
        }
    }
}

@Composable
private fun BoxScope.FlatScrollIndicator(state: TransformingLazyColumnState) {
    val metrics by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val total = info.totalItemsCount
            val visible = info.visibleItems
            if (total <= 0 || visible.isEmpty()) {
                null
            } else {
                val allFit = visible.size >= total &&
                    visible.first().index == 0 &&
                    visible.last().index == total - 1 &&
                    visible.first().offset >= 0 &&
                    (visible.last().offset + visible.last().transformedHeight) <= info.viewportSize.height
                if (allFit) {
                    null
                } else {
                    val thumbFraction = (visible.size.toFloat() / total.toFloat()).coerceIn(0.18f, 1f)
                    val maxScrollIndex = (total - visible.size).coerceAtLeast(1)
                    val progress = (visible.first().index.toFloat() / maxScrollIndex.toFloat()).coerceIn(0f, 1f)
                    thumbFraction to progress
                }
            }
        }
    }
    val indicator = metrics ?: return
    val (thumbFraction, progress) = indicator
    val trackHeight = 72.dp
    val thumbHeight = (trackHeight * thumbFraction).coerceAtLeast(16.dp)
    val thumbOffset = (trackHeight - thumbHeight) * progress

    Box(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 3.dp)
            .width(3.dp)
            .height(trackHeight)
            .clip(CircleShape)
            .background(TypingMeansColors.OutlineVariant.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .padding(top = thumbOffset)
                .fillMaxWidth()
                .height(thumbHeight)
                .clip(CircleShape)
                .background(TypingMeansColors.OnSurfaceVariant.copy(alpha = 0.85f))
        )
    }
}

@Composable
fun AdaptiveEdgeAction(
    metrics: WatchMetrics,
    label: String,
    iconRes: Int? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (metrics.isRound) {
        EdgeButton(
            onClick = onClick,
            enabled = enabled,
            buttonSize = EdgeButtonSize.Small,
            colors = ButtonDefaults.buttonColors(
                containerColor = TypingMeansColors.Brand,
                contentColor = TypingMeansColors.OnBrand
            )
        ) {
            if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = label,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = metrics.horizontalPadding, vertical = 6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TypingMeansColors.Brand,
                contentColor = TypingMeansColors.OnBrand
            ),
            icon = iconRes?.let { res ->
                {
                    Icon(
                        painter = painterResource(res),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            label = {
                Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        )
    }
}

@Composable
fun TransformingLazyColumnItemScope.CommandCard(
    spec: TransformationSpec,
    title: String,
    subtitle: String? = null,
    command: String,
    copyLabel: String,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onCopy,
        transformation = SurfaceTransformation(spec),
        border = BorderStroke(1.dp, TypingMeansColors.OutlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = TypingMeansColors.Surface,
            contentColor = TypingMeansColors.OnSurface
        ),
        modifier = modifier
            .fillMaxWidth()
            .transformedHeight(this, spec)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TypingMeansColors.OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TypingMeansColors.OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(TypingMeansColors.SurfaceLow)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = command,
                        style = MaterialTheme.typography.bodyExtraSmall.copy(
                            fontFamily = FontFamily.Monospace
                        ),
                        color = TypingMeansColors.OnSurface
                    )
                }
            }
            FilledTonalButton(
                onClick = onCopy,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = TypingMeansColors.SurfaceHigh,
                    contentColor = TypingMeansColors.OnSurface
                ),
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_copy),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = copyLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
