package com.xenon.vpn.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Xenon Custom Theme Color Palette supporting dynamic Light & Dark mode switching.
 */
data class XenonColors(
    val bg: Color,
    val surface: Color,
    val card: Color,
    val cardStrong: Color,
    val cardLight: Color,
    val border: Color,
    val borderLight: Color,
    val white: Color,
    val text: Color,
    val textSecondary: Color,
    val dim: Color,
    val accent: Color,
    val cyan: Color,
    val blue: Color,
    val green: Color,
    val red: Color,
    val gold: Color,
    val glowCyan: Color,
    val isDark: Boolean
)

val DarkXenonColors = XenonColors(
    bg = Color(0xFF000000),          // True OLED Black
    surface = Color(0xFF101010),     // Clean Deep Dark Surface
    card = Color(0xFF161616),        // Neutral Charcoal Card
    cardStrong = Color(0xFF1F1F1F),  // Elevated Dark Card
    cardLight = Color(0xFF282828),   // High-level Charcoal
    border = Color(0xFF303030),      // Subtle Neutral Gray Border
    borderLight = Color(0xFF444444), // Clean Light Gray Border
    white = Color(0xFFFFFFFF),       // Crisp Pure White
    text = Color(0xFFF8F8F8),        // Pure White Text
    textSecondary = Color(0xFFD4D4D8), // Light Neutral Text
    dim = Color(0xFF8E8E93),         // Clean Slate Neutral Gray
    accent = Color(0xFFFFFFFF),      // Pure White Accent
    cyan = Color(0xFFFFFFFF),        // White
    blue = Color(0xFFE4E4E7),        // Light Platinum
    green = Color(0xFF22C55E),       // Clean Emerald for Active/Connected state
    red = Color(0xFFEF4444),         // Crisp Red for Alerts/Disconnect
    gold = Color(0xFFFBBF24),        // Gold / Platinum
    glowCyan = Color(0x33FFFFFF),    // Crisp Ambient Glow
    isDark = true
)

val LightXenonColors = XenonColors(
    bg = Color(0xFFF6F8FA),          // Clean Modern Light Canvas
    surface = Color(0xFFFFFFFF),     // Pure White Surface
    card = Color(0xFFFFFFFF),        // Clean Light Card
    cardStrong = Color(0xFFEEF2F6),  // Elevated Light Gray
    cardLight = Color(0xFFE2E8F0),   // Mid Light Gray
    border = Color(0xFFE2E8F0),      // Slate Light Border
    borderLight = Color(0xFFCBD5E1), // Crisp Light Border
    white = Color(0xFF0F172A),       // High contrast dark foreground for text/icons
    text = Color(0xFF0F172A),        // Dark Slate High-contrast Text
    textSecondary = Color(0xFF334155), // Mid Dark Text
    dim = Color(0xFF64748B),         // Clean Slate Dim Gray
    accent = Color(0xFF0F172A),      // Crisp Dark Accent
    cyan = Color(0xFF0284C7),        // Crisp Sky Blue
    blue = Color(0xFF2563EB),        // Clean Cobalt Blue
    green = Color(0xFF16A34A),       // Rich Emerald Green
    red = Color(0xFFDC2626),         // Vibrant Red
    gold = Color(0xFFD97706),        // Warm Amber Gold
    glowCyan = Color(0x1A0F172A),    // Subtle Dark Glow
    isDark = false
)

val LocalXenonColors = staticCompositionLocalOf { DarkXenonColors }

object XenonTheme {
    val colors: XenonColors
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current

    val Bg: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.bg

    val Surface: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.surface

    val Card: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.card

    val CardStrong: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.cardStrong

    val CardLight: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.cardLight

    val Border: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.border

    val BorderLight: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.borderLight

    val White: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.white

    val Text: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.text

    val TextSecondary: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.textSecondary

    val Dim: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.dim

    val Accent: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.accent

    val Cyan: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.cyan

    val Blue: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.blue

    val Green: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.green

    val Red: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.red

    val Gold: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.gold

    val GlowCyan: Color
        @Composable
        @ReadOnlyComposable
        get() = LocalXenonColors.current.glowCyan
}

val ThaiTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.2.sp
    )
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    secondary = Color(0xFF22C55E),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF8F8F8),
    surface = Color(0xFF161616),
    onSurface = Color(0xFFF8F8F8),
    surfaceVariant = Color(0xFF1F1F1F),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF303030),
    error = Color(0xFFEF4444)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0F172A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E8F0),
    onPrimaryContainer = Color(0xFF0F172A),
    secondary = Color(0xFF16A34A),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F8FA),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626)
)

@Composable
fun XenonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val customColors = if (darkTheme) DarkXenonColors else LightXenonColors

    CompositionLocalProvider(
        LocalXenonColors provides customColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ThaiTypography,
            content = content
        )
    }
}
