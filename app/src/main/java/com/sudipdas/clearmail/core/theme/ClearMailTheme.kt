package com.sudipdas.clearmail.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object ObsidianColors {
    val Background = Color(0xFF0B0F14)
    val Surface = Color(0xFF141A23)
    val SurfaceElevated = Color(0xFF1C2431)
    val SurfaceStroke = Color(0xFF283244)
    val NavBar = Color(0xFF0E141B)

    val Emerald = Color(0xFF10B981)
    val EmeraldDim = Color(0xFF064E3B)
    val EmeraldGlow = Color(0xFF34D399)

    val Cyan = Color(0xFF38BDF8)
    val CyanDim = Color(0xFF0C4A6E)

    val Amber = Color(0xFFF59E0B)
    val AmberDim = Color(0xFF78350F)

    val Coral = Color(0xFFEF4444)
    val CoralDim = Color(0xFF7F1D1D)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val ClearMailDarkScheme = darkColorScheme(
    primary = ObsidianColors.Emerald,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = ObsidianColors.EmeraldDim,
    onPrimaryContainer = ObsidianColors.EmeraldGlow,
    secondary = ObsidianColors.Cyan,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = ObsidianColors.CyanDim,
    onSecondaryContainer = ObsidianColors.TextPrimary,
    tertiary = ObsidianColors.Amber,
    background = ObsidianColors.Background,
    onBackground = ObsidianColors.TextPrimary,
    surface = ObsidianColors.Surface,
    onSurface = ObsidianColors.TextPrimary,
    surfaceVariant = ObsidianColors.SurfaceElevated,
    onSurfaceVariant = ObsidianColors.TextSecondary,
    outline = ObsidianColors.SurfaceStroke,
    error = ObsidianColors.Coral,
    onError = Color.White,
    errorContainer = ObsidianColors.CoralDim
)

private val ClearMailTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun ClearMailTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClearMailDarkScheme,
        typography = ClearMailTypography,
        content = content
    )
}
