package com.kpit.cockpit.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ── AutoSync brand + automotive palette ────────────────────────────────
object CockpitColors {
    val KpitBlue        = Color(0xFF3B8ED6)
    val KpitBlueDark    = Color(0xFF0057A0)
    val SpeedGreen      = Color(0xFF00C896)
    val WarnAmber       = Color(0xFFFFA500)
    val AlertRed        = Color(0xFFE53935)
    val ClusterBg       = Color(0xFF0A0A14)
    val IviBg           = Color(0xFF0E0E18)
    val CardBg          = Color(0xFF1A1A2A)
    val CardBgLight     = Color(0xFF252535)
    val TextPrimary     = Color(0xFFE8E8F0)
    val TextSecondary   = Color(0xFFA0A0B8)
    val TextTertiary    = Color(0xFF606078)
    val Divider         = Color(0xFF2A2A3A)
}

private val CockpitDarkColorScheme = darkColorScheme(
    primary          = CockpitColors.KpitBlue,
    onPrimary        = Color.White,
    primaryContainer = CockpitColors.KpitBlueDark,
    secondary        = CockpitColors.SpeedGreen,
    onSecondary      = Color.Black,
    tertiary         = CockpitColors.WarnAmber,
    error            = CockpitColors.AlertRed,
    surface          = CockpitColors.CardBg,
    onSurface        = CockpitColors.TextPrimary,
    surfaceContainer = CockpitColors.CardBgLight,
    background       = CockpitColors.IviBg,
    onBackground     = CockpitColors.TextPrimary,
    outline          = CockpitColors.Divider,
)

private val CockpitTypography = Typography(
    // Large metric display — speedometer number, battery %
    displayLarge  = TextStyle(fontSize = 72.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-2).sp),
    displayMedium = TextStyle(fontSize = 48.sp, fontWeight = FontWeight.Bold),
    displaySmall  = TextStyle(fontSize = 36.sp, fontWeight = FontWeight.Bold),

    // Section headers on IVI tabs
    headlineLarge  = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),

    // Card titles
    titleLarge  = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Medium),

    // Body / descriptions
    bodyLarge  = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall  = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Normal),

    // Labels, chips, status bar items
    labelLarge  = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall  = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp),
)

@Composable
fun CockpitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CockpitDarkColorScheme,
        typography  = CockpitTypography,
        content     = content
    )
}

// Convenience: cluster always stays in dark theme regardless of system setting
@Composable
fun ClusterTheme(content: @Composable () -> Unit) = CockpitTheme(content)
