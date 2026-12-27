package com.xiaoxlh.typingmeans.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.wear.compose.material3.ColorScheme
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Typography

/**
 * OLED dark palette aligned with HoleRord, keeping TypingMeans brand accent #FF5454
 * with high-contrast #2B0B0B foreground text on active pills.
 */
object TypingMeansColors {
    val Background = Color(0xFF000000)
    val SurfaceLow = Color(0xFF141416)
    val Surface = Color(0xFF1E1E22)
    val SurfaceHigh = Color(0xFF2A2A30)

    val OnSurface = Color(0xFFF4F4F6)
    val OnSurfaceVariant = Color(0xFFAEB0B8)
    val Outline = Color(0xFF45464F)
    val OutlineVariant = Color(0xFF2B2C33)

    val Brand = Color(0xFFFF5454)
    val BrandDim = Color(0xFFB83A3A)
    val OnBrand = Color(0xFF2B0B0B)
    val BrandContainer = Color(0xFF3A1212)
    val OnBrandContainer = Color(0xFFFFDADA)

    val Success = Color(0xFF66D19E)
    val Warning = Color(0xFFFFB74D)
    val Error = Color(0xFFFF6E6E)
    val ErrorContainer = Color(0xFF4D1417)
    val OnErrorContainer = Color(0xFFFFD9D9)
}

private val TypingMeansColorScheme = ColorScheme(
    primary = TypingMeansColors.Brand,
    primaryDim = TypingMeansColors.BrandDim,
    primaryContainer = TypingMeansColors.BrandContainer,
    onPrimary = TypingMeansColors.OnBrand,
    onPrimaryContainer = TypingMeansColors.OnBrandContainer,
    secondary = TypingMeansColors.SurfaceHigh,
    secondaryDim = TypingMeansColors.Surface,
    secondaryContainer = TypingMeansColors.Surface,
    onSecondary = TypingMeansColors.OnSurface,
    onSecondaryContainer = TypingMeansColors.OnSurface,
    tertiary = TypingMeansColors.Warning,
    tertiaryDim = Color(0xFFB88332),
    tertiaryContainer = Color(0xFF3A2910),
    onTertiary = Color(0xFF211500),
    onTertiaryContainer = Color(0xFFFFE5B8),
    surfaceContainerLow = TypingMeansColors.SurfaceLow,
    surfaceContainer = TypingMeansColors.Surface,
    surfaceContainerHigh = TypingMeansColors.SurfaceHigh,
    onSurface = TypingMeansColors.OnSurface,
    onSurfaceVariant = TypingMeansColors.OnSurfaceVariant,
    outline = TypingMeansColors.Outline,
    outlineVariant = TypingMeansColors.OutlineVariant,
    background = TypingMeansColors.Background,
    onBackground = TypingMeansColors.OnSurface,
    error = TypingMeansColors.Error,
    errorDim = TypingMeansColors.BrandDim,
    errorContainer = TypingMeansColors.ErrorContainer,
    onError = TypingMeansColors.OnBrand,
    onErrorContainer = TypingMeansColors.OnErrorContainer
)

private fun buildTypography(): Typography {
    val base = Typography()
    return base.copy(
        displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = base.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontWeight = FontWeight.Normal),
        bodyMedium = base.bodyMedium.copy(fontWeight = FontWeight.Normal),
        bodySmall = base.bodySmall.copy(fontWeight = FontWeight.Normal),
        bodyExtraSmall = base.bodyExtraSmall.copy(fontWeight = FontWeight.Normal)
    )
}

@Composable
fun TypingMeansTheme(content: @Composable () -> Unit) {
    val typography = remember { buildTypography() }
    MaterialTheme(
        colorScheme = TypingMeansColorScheme,
        typography = typography,
        content = content
    )
}
