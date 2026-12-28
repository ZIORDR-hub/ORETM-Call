package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentPreset
import com.example.data.AppThemeStyle

data class OretmExtraColors(
    val themeStyle: AppThemeStyle,
    val accentPreset: AccentPreset,
    val isDark: Boolean,
    val glassCard: Color,
    val glassCardElevated: Color,
    val glassBorder: Color,
    val subtleText: Color,
    val skyAccent: Color,
    val heroGlow: Brush,
    val accentGradient: Brush,
    val callScrim: Color,
    val fontScale: Float,
    val liquidGlassEnabled: Boolean = true
)

val LocalOretmColors = staticCompositionLocalOf {
    OretmExtraColors(
        themeStyle = AppThemeStyle.OBSIDIAN_PRO,
        accentPreset = AccentPreset.CORNFLOWER,
        isDark = true,
        glassCard = GraphiteCard,
        glassCardElevated = GraphiteCardHigh,
        glassBorder = BorderWhite12,
        subtleText = CrispSilver,
        skyAccent = SkyBlue,
        heroGlow = Brush.radialGradient(listOf(Color(0x335B8DEF), Color.Transparent)),
        accentGradient = Brush.linearGradient(listOf(CornflowerBlue, ElectricBlue)),
        callScrim = Color(0x721E222B),
        fontScale = 1.0f
    )
}

val OretmShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun OretmCallTheme(
    style: AppThemeStyle = AppThemeStyle.OBSIDIAN_PRO,
    accentPreset: AccentPreset = AccentPreset.CORNFLOWER,
    fontScale: Float = 1.0f,
    liquidGlassEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val accent = Color(accentPreset.hex)
    val isLight = when (style) {
        AppThemeStyle.GLASS_LIGHT -> true
        AppThemeStyle.SYSTEM -> !systemDark
        else -> false
    }
    val onAccent = if (accentPreset == AccentPreset.SILVER && !isLight) GraphiteBg else PureWhite

    // No pure #000000 anywhere — even deeper dark preset uses refined graphite-slate
    val bgColor = when {
        isLight -> Color(0xFFEFF4FA)
        style == AppThemeStyle.AMOLED_BLACK -> Color(0xFF171A22)
        else -> GraphiteBg // #1E222B
    }

    val cardColor = when {
        isLight -> if (liquidGlassEnabled) PureWhite.copy(alpha = 0.90f) else PureWhite
        style == AppThemeStyle.AMOLED_BLACK -> if (liquidGlassEnabled) Color(0xFF212530).copy(alpha = 0.92f) else Color(0xFF212530)
        else -> if (liquidGlassEnabled) GraphiteCard.copy(alpha = 0.92f) else GraphiteCard // #282D38
    }

    val cardHigh = when {
        isLight -> if (liquidGlassEnabled) Color(0xFFE1ECF8).copy(alpha = 0.94f) else Color(0xFFE1ECF8)
        style == AppThemeStyle.AMOLED_BLACK -> if (liquidGlassEnabled) Color(0xFF2A2F3C).copy(alpha = 0.94f) else Color(0xFF2A2F3C)
        else -> if (liquidGlassEnabled) GraphiteCardHigh.copy(alpha = 0.94f) else GraphiteCardHigh // #313744
    }

    val onBg = if (isLight) Color(0xFF0F172A) else PureWhite
    val subtle = if (isLight) Color(0xFF475569) else CrispSilver
    val border = when {
        isLight -> Color(0x1F0F172A)
        liquidGlassEnabled -> Color.White.copy(alpha = 0.14f)
        else -> Color.White.copy(alpha = 0.12f)
    }

    val scheme = if (isLight) {
        lightColorScheme(
            primary = accent,
            onPrimary = PureWhite,
            primaryContainer = accent.copy(alpha = 0.16f),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = ElectricBlue,
            onSecondary = PureWhite,
            background = bgColor,
            onBackground = onBg,
            surface = cardColor,
            onSurface = onBg,
            surfaceVariant = cardHigh,
            onSurfaceVariant = subtle,
            error = DangerRed,
            onError = PureWhite,
            outline = Color(0xFFCBD5E1)
        )
    } else {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.24f),
            onPrimaryContainer = PureWhite,
            secondary = SkyBlue,
            onSecondary = GraphiteBg,
            background = bgColor,
            onBackground = PureWhite,
            surface = cardColor,
            onSurface = PureWhite,
            surfaceVariant = cardHigh,
            onSurfaceVariant = CrispSilver,
            error = DangerRed,
            onError = PureWhite,
            outline = Color(0xFF3E4556)
        )
    }

    val extra = OretmExtraColors(
        themeStyle = style,
        accentPreset = accentPreset,
        isDark = !isLight,
        glassCard = cardColor,
        glassCardElevated = cardHigh,
        glassBorder = border,
        subtleText = subtle,
        skyAccent = if (isLight) ElectricBlue else SkyBlue,
        heroGlow = Brush.radialGradient(listOf(accent.copy(alpha = if (isLight) 0.14f else 0.24f), Color.Transparent)),
        accentGradient = Brush.linearGradient(listOf(accent, ElectricBlue)),
        callScrim = if (isLight) Color(0x44FFFFFF) else Color(0x701E222B),
        fontScale = fontScale,
        liquidGlassEnabled = liquidGlassEnabled
    )

    val scaledTypography = OretmTypography.copy(
        displayLarge = OretmTypography.displayLarge.copy(fontSize = OretmTypography.displayLarge.fontSize * fontScale),
        headlineLarge = OretmTypography.headlineLarge.copy(fontSize = OretmTypography.headlineLarge.fontSize * fontScale),
        headlineMedium = OretmTypography.headlineMedium.copy(fontSize = OretmTypography.headlineMedium.fontSize * fontScale),
        titleLarge = OretmTypography.titleLarge.copy(fontSize = OretmTypography.titleLarge.fontSize * fontScale),
        titleMedium = OretmTypography.titleMedium.copy(fontSize = OretmTypography.titleMedium.fontSize * fontScale),
        bodyLarge = OretmTypography.bodyLarge.copy(fontSize = OretmTypography.bodyLarge.fontSize * fontScale),
        bodyMedium = OretmTypography.bodyMedium.copy(fontSize = OretmTypography.bodyMedium.fontSize * fontScale),
        labelLarge = OretmTypography.labelLarge.copy(fontSize = OretmTypography.labelLarge.fontSize * fontScale),
        labelSmall = OretmTypography.labelSmall.copy(fontSize = OretmTypography.labelSmall.fontSize * fontScale)
    )

    CompositionLocalProvider(LocalOretmColors provides extra) {
        MaterialTheme(
            colorScheme = scheme,
            typography = scaledTypography,
            shapes = OretmShapes,
            content = content
        )
    }
}
