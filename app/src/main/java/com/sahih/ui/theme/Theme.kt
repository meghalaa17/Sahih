package com.sahih.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.sahih.engine.RiskLevel

private val SahihColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = NavySoft,
    onPrimaryContainer = Navy,
    secondary = Sos,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF3EEE6),
    onSurfaceVariant = InkMuted,
    error = Danger,
    onError = Color.White,
    outline = Line,
)

/** Light theme only (no dark theme). [textScale] applies the helper's text size (FR10.3). */
@Composable
fun SahihTheme(textScale: Float = 1f, content: @Composable () -> Unit) {
    val base = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(base.density, base.fontScale * textScale)) {
        MaterialTheme(colorScheme = SahihColors, typography = SahihTypography, content = content)
    }
}

fun levelColor(level: RiskLevel): Color = when (level) {
    RiskLevel.HIGH -> Danger
    RiskLevel.CAUTION -> Warn
    RiskLevel.LOW -> Calm
}

fun levelSoft(level: RiskLevel): Color = when (level) {
    RiskLevel.HIGH -> DangerSoft
    RiskLevel.CAUTION -> WarnSoft
    RiskLevel.LOW -> CalmSoft
}
