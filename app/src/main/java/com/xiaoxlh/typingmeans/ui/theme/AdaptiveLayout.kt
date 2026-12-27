package com.xiaoxlh.typingmeans.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnItemScrollProgress
import androidx.wear.compose.material3.lazy.TransformationSpec
import androidx.wear.compose.material3.lazy.TransformedContainerPainterScope
import androidx.wear.compose.material3.lazy.rememberTransformationSpec

/**
 * Adaptive watch metrics following WearM3 Expressive percentages on round screens
 * (5.2% side margin, top/bottom bezel clearance) and compact insets on square screens.
 */
@Immutable
data class WatchMetrics(
    val isRound: Boolean,
    val horizontalPadding: Dp,
    val topPadding: Dp,
    val bottomPadding: Dp,
    val screenWidthDp: Int,
    val screenHeightDp: Int
) {
    val scaffoldContentPadding: PaddingValues
        get() = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = topPadding,
            bottom = bottomPadding
        )
}

/**
 * No-op TransformationSpec for flat square/rectangular screens so cards and buttons
 * keep uniform full width, height, and opacity instead of circular edge shrinking.
 */
object FlatTransformationSpec : TransformationSpec {
    override fun getTransformedHeight(
        measuredHeight: Int,
        scrollProgress: TransformingLazyColumnItemScrollProgress
    ): Int = measuredHeight

    override fun GraphicsLayerScope.applyContentTransformation(
        scrollProgress: TransformingLazyColumnItemScrollProgress
    ) = Unit

    override fun GraphicsLayerScope.applyContainerTransformation(
        scrollProgress: TransformingLazyColumnItemScrollProgress
    ) = Unit

    override fun TransformedContainerPainterScope.createTransformedContainerPainter(
        painter: Painter,
        shape: Shape,
        border: BorderStroke?
    ): Painter = object : Painter() {
        override val intrinsicSize: Size = Size.Unspecified

        override fun DrawScope.onDraw() {
            val outline = shape.createOutline(size, layoutDirection, this)
            val clip = Path().apply {
                when (outline) {
                    is Outline.Rectangle -> addRect(outline.rect)
                    is Outline.Rounded -> addRoundRect(outline.roundRect)
                    is Outline.Generic -> addPath(outline.path)
                }
            }
            clipPath(clip) {
                with(painter) {
                    draw(size = this@onDraw.size)
                }
                if (border != null) {
                    drawOutline(
                        outline = outline,
                        brush = border.brush,
                        style = Stroke(width = border.width.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun rememberAdaptiveTransformationSpec(metrics: WatchMetrics): TransformationSpec {
    val roundSpec = rememberTransformationSpec()
    return if (metrics.isRound) roundSpec else FlatTransformationSpec
}

@Composable
fun rememberWatchMetrics(): WatchMetrics {
    val config = LocalConfiguration.current
    val isRound = config.isScreenRound
    val w = config.screenWidthDp
    val h = config.screenHeightDp

    return remember(isRound, w, h) {
        if (isRound) {
            WatchMetrics(
                isRound = true,
                horizontalPadding = (w * 0.052f).coerceAtLeast(10f).dp,
                topPadding = (h * 0.13f).coerceAtLeast(24f).dp,
                bottomPadding = (h * 0.16f).coerceAtLeast(32f).dp,
                screenWidthDp = w,
                screenHeightDp = h
            )
        } else {
            WatchMetrics(
                isRound = false,
                horizontalPadding = 8.dp,
                topPadding = 8.dp,
                bottomPadding = 12.dp,
                screenWidthDp = w,
                screenHeightDp = h
            )
        }
    }
}
