package com.healthauto.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// ─── HAKEEM Color Tokens ────────────────────────────────────────────────────

object HakeemColors {
    // Primary — healthcare green
    val Primary50   = Color(0xFFF3FBF6)
    val Primary100  = Color(0xFFDDF4E6)
    val Primary200  = Color(0xFFBEE8D1)
    val Primary300  = Color(0xFF8ED5B1)
    val Primary400  = Color(0xFF5BC492)
    val Primary500  = Color(0xFF35B476)
    val Primary600  = Color(0xFF2E9E67)
    val Primary700  = Color(0xFF277E53)
    val Primary800  = Color(0xFF215F41)
    val Primary900  = Color(0xFF1B4A33)

    // Secondary — neutral sage
    val Secondary50  = Color(0xFFF5F7F6)
    val Secondary100 = Color(0xFFE6EBE8)
    val Secondary200 = Color(0xFFD5DDD9)
    val Secondary300 = Color(0xFFBAC6C0)
    val Secondary400 = Color(0xFF9AA9A1)
    val Secondary500 = Color(0xFF7E8E85)
    val Secondary600 = Color(0xFF64736C)
    val Secondary700 = Color(0xFF4D5953)
    val Secondary800 = Color(0xFF39413D)
    val Secondary900 = Color(0xFF262C29)

    // Grays
    val Gray50  = Color(0xFFFAFAFA)
    val Gray100 = Color(0xFFF4F5F6)
    val Gray200 = Color(0xFFE9ECEF)
    val Gray300 = Color(0xFFD9DDE1)
    val Gray400 = Color(0xFFB6BDC5)
    val Gray500 = Color(0xFF8A949E)
    val Gray600 = Color(0xFF6C757D)
    val Gray700 = Color(0xFF495057)
    val Gray800 = Color(0xFF343A40)
    val Gray900 = Color(0xFF1F2327)

    // Accents
    val Warning = Color(0xFFF2B94B)
    val Danger  = Color(0xFFEB5757)
    val Success = Color(0xFF27AE60)
    val Info    = Color(0xFF2D9CDB)

    // Subtle tints for backgrounds
    val WarningSubtle = Color(0xFFFDF6E7)
    val DangerSubtle  = Color(0xFFFBECE9)
    val SuccessSubtle = Color(0xFFEBF4EB)
    val InfoSubtle    = Color(0xFFE8F4F7)
}

// ─── Extended color set exposed via CompositionLocal ─────────────────────────

@Stable
class HakeemExtendedColors(
    // Semantic backgrounds
    val appBackground: Color,
    val cardBackground: Color,
    val sidebarBackground: Color,
    // Text
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    // Borders
    val borderDefault: Color,
    val borderSoft: Color,
    // Shadows (informational – used in Modifier.shadow calls)
    val cardShadowAlpha: Float,
    // Brand
    val primary: Color,
    val primarySubtle: Color,
    val onPrimary: Color,
    // Accents
    val warning: Color,
    val warningSubtle: Color,
    val danger: Color,
    val dangerSubtle: Color,
    val success: Color,
    val successSubtle: Color,
    val info: Color,
    val infoSubtle: Color,
)

val LightExtendedColors = HakeemExtendedColors(
    appBackground     = Color(0xFFF5F7F6),
    cardBackground    = Color(0xFFFFFFFF),
    sidebarBackground = Color(0xFFF8FAF9),
    textPrimary       = Color(0xFF1F2327),
    textSecondary     = Color(0xFF6C757D),
    textMuted         = Color(0xFF9AA9A1),
    borderDefault     = Color(0xFFE6EBE8),
    borderSoft        = Color(0xFFF0F3F2),
    cardShadowAlpha   = 0.05f,
    primary           = HakeemColors.Primary500,
    primarySubtle     = HakeemColors.Primary50,
    onPrimary         = Color.White,
    warning           = HakeemColors.Warning,
    warningSubtle     = HakeemColors.WarningSubtle,
    danger            = HakeemColors.Danger,
    dangerSubtle      = HakeemColors.DangerSubtle,
    success           = HakeemColors.Success,
    successSubtle     = HakeemColors.SuccessSubtle,
    info              = HakeemColors.Info,
    infoSubtle        = HakeemColors.InfoSubtle,
)

val DarkExtendedColors = HakeemExtendedColors(
    appBackground     = Color(0xFF0F1412),
    cardBackground    = Color(0xFF1A211D),
    sidebarBackground = Color(0xFF141A17),
    textPrimary       = Color(0xFFF5F7F6),
    textSecondary     = Color(0xFFBAC6C0),
    textMuted         = Color(0xFF7E8E85),
    borderDefault     = Color(0xFF2B3330),
    borderSoft        = Color(0xFF222826),
    cardShadowAlpha   = 0.60f,
    primary           = HakeemColors.Primary400,
    primarySubtle     = HakeemColors.Primary900,
    onPrimary         = Color.White,
    warning           = HakeemColors.Warning,
    warningSubtle     = Color(0xFF3D3222),
    danger            = HakeemColors.Danger,
    dangerSubtle      = Color(0xFF3D2222),
    success           = HakeemColors.Success,
    successSubtle     = Color(0xFF1E3322),
    info              = HakeemColors.Info,
    infoSubtle        = Color(0xFF1E2D33),
)

val LocalHakeemColors = staticCompositionLocalOf { LightExtendedColors }

// ─── Material 3 Color Schemes ───────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary            = HakeemColors.Primary500,
    onPrimary          = Color.White,
    primaryContainer   = HakeemColors.Primary100,
    onPrimaryContainer = HakeemColors.Primary800,
    secondary          = HakeemColors.Secondary500,
    onSecondary        = Color.White,
    secondaryContainer = HakeemColors.Secondary100,
    onSecondaryContainer = HakeemColors.Secondary800,
    error              = HakeemColors.Danger,
    onError            = Color.White,
    errorContainer     = HakeemColors.DangerSubtle,
    background         = Color(0xFFF5F7F6),
    onBackground       = HakeemColors.Gray900,
    surface            = Color(0xFFFFFFFF),
    onSurface          = HakeemColors.Gray900,
    surfaceVariant     = Color(0xFFF8FAF9),
    onSurfaceVariant   = HakeemColors.Gray600,
    outline            = HakeemColors.Secondary200,
    outlineVariant     = Color(0xFFF0F3F2),
)

private val DarkColorScheme = darkColorScheme(
    primary            = HakeemColors.Primary400,
    onPrimary          = Color.White,
    primaryContainer   = HakeemColors.Primary800,
    onPrimaryContainer = HakeemColors.Primary200,
    secondary          = HakeemColors.Secondary400,
    onSecondary        = Color.White,
    secondaryContainer = HakeemColors.Secondary800,
    onSecondaryContainer = HakeemColors.Secondary200,
    error              = HakeemColors.Danger,
    onError            = Color.White,
    errorContainer     = Color(0xFF3D2222),
    background         = Color(0xFF0F1412),
    onBackground       = Color(0xFFF5F7F6),
    surface            = Color(0xFF1A211D),
    onSurface          = Color(0xFFF5F7F6),
    surfaceVariant     = Color(0xFF141A17),
    onSurfaceVariant   = HakeemColors.Secondary300,
    outline            = Color(0xFF2B3330),
    outlineVariant     = Color(0xFF222826),
)

// ─── Typography ─────────────────────────────────────────────────────────────

private val HakeemTypography = Typography(
    displayLarge  = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold,     letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp),
    headlineMedium= TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
    titleLarge    = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
    titleMedium   = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium,   letterSpacing = 0.1.sp),
    titleSmall    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium,   letterSpacing = 0.1.sp),
    bodyLarge     = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal,   letterSpacing = 0.15.sp),
    bodyMedium    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal,   letterSpacing = 0.15.sp),
    bodySmall     = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal,   letterSpacing = 0.2.sp),
    labelLarge    = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium,   letterSpacing = 0.1.sp),
    labelMedium   = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium,   letterSpacing = 0.3.sp),
    labelSmall    = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium,   letterSpacing = 0.4.sp),
)

// ─── Backward-compat alias ──────────────────────────────────────────────────
// Screens that still reference MinimalColors keep compiling.

object MinimalColors {
    val Primary         get() = HakeemColors.Primary500
    val PrimaryMuted    get() = HakeemColors.Primary300
    val PrimarySubtle   get() = HakeemColors.Primary50

    val Secondary       get() = HakeemColors.Success
    val SecondaryMuted  get() = HakeemColors.Secondary300
    val SecondarySubtle get() = HakeemColors.SuccessSubtle

    val Coral           get() = HakeemColors.Danger
    val CoralSubtle     get() = HakeemColors.DangerSubtle

    val Amber           get() = HakeemColors.Warning
    val AmberSubtle     get() = HakeemColors.WarningSubtle

    val TextPrimary     get() = HakeemColors.Gray900
    val TextSecondary   get() = HakeemColors.Gray600
    val TextTertiary    get() = HakeemColors.Gray500
    val Surface         get() = Color(0xFFFFFFFF)
    val SurfaceVariant  get() = Color(0xFFF7F5F2)
    val Background      get() = Color(0xFFF5F7F6)
    val Outline         get() = HakeemColors.Secondary200
    val OutlineLight    get() = Color(0xFFF0F3F2)

    val Purple          get() = Color(0xFF8B7EC8)
    val PurpleSubtle    get() = Color(0xFFF0EEFA)
}

// ─── Theme composable ───────────────────────────────────────────────────────

@Composable
fun HealthAutoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    // Tint the status bar
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalHakeemColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = HakeemTypography,
            content     = content
        )
    }
}
