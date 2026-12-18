package com.example.c001apk.compose.ui.theme

import android.app.Activity
import android.os.Build.VERSION.SDK_INT
import android.os.Build.VERSION_CODES.Q
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.util.FontManager
import java.io.File

/**
 * iOS 26 inspired static light / dark palettes.
 *
 * The app intentionally no longer uses Material You / wallpaper-derived colors.
 * The palette follows Apple's system grouped background, label, separator and
 * system-blue accent colors so the existing Compose screens can share one
 * consistent iOS-like look.
 */
private val IosLightColorScheme = lightColorScheme(
    primary = Color(0xFF888888),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF),
    onPrimaryContainer = Color(0xFF003A66),
    secondary = Color(0xFF5E5CE6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E4FF),
    onSecondaryContainer = Color(0xFF1B1A4A),
    tertiary = Color(0xFFFF9F0A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE8C2),
    onTertiaryContainer = Color(0xFF4A2A00),
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF3C3C43),
    surfaceTint = Color(0xFF888888),
    inverseSurface = Color(0xFF1C1C1E),
    inverseOnSurface = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF888888),
    error = Color(0xFFFF3B30),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF888888),
    outlineVariant = Color(0xFFD1D1D6),
    scrim = Color(0x66000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE5E5EA),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF2F2F7),
    surfaceContainerHighest = Color(0xFFE5E5EA),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
)

private data class NightPalette(
    val background: Color,
    val surface: Color,
    val surfaceDim: Color,
    val surfaceBright: Color,
    val surfaceVariant: Color,
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
)

/**
 * 夜间底色选项：
 * 0 石墨灰（默认，比纯黑柔和）
 * 1 深空灰
 * 2 夜蓝
 * 3 暖棕
 * 4 纯黑（原版）
 * 5 砖红（#7A3838）
 * 6 烟粉（#906565）
 * 7 豆沙粉（#9B6666）
 */
private fun nightPalette(style: Int): NightPalette = when (style) {
    1 -> NightPalette(
        background = Color(0xFF19191C),
        surface = Color(0xFF242428),
        surfaceDim = Color(0xFF19191C),
        surfaceBright = Color(0xFF3D3D42),
        surfaceVariant = Color(0xFF323237),
        surfaceContainerLowest = Color(0xFF121215),
        surfaceContainerLow = Color(0xFF1E1E22),
        surfaceContainer = Color(0xFF242428),
        surfaceContainerHigh = Color(0xFF2E2E33),
        surfaceContainerHighest = Color(0xFF39393F),
    )
    2 -> NightPalette(
        background = Color(0xFF121923),
        surface = Color(0xFF1C2735),
        surfaceDim = Color(0xFF121923),
        surfaceBright = Color(0xFF33465C),
        surfaceVariant = Color(0xFF2A3A4D),
        surfaceContainerLowest = Color(0xFF0C131C),
        surfaceContainerLow = Color(0xFF16202C),
        surfaceContainer = Color(0xFF1C2735),
        surfaceContainerHigh = Color(0xFF253345),
        surfaceContainerHighest = Color(0xFF30415A),
    )
    3 -> NightPalette(
        background = Color(0xFF1B1614),
        surface = Color(0xFF27211D),
        surfaceDim = Color(0xFF1B1614),
        surfaceBright = Color(0xFF453A33),
        surfaceVariant = Color(0xFF382F29),
        surfaceContainerLowest = Color(0xFF130F0D),
        surfaceContainerLow = Color(0xFF201A17),
        surfaceContainer = Color(0xFF27211D),
        surfaceContainerHigh = Color(0xFF322A25),
        surfaceContainerHighest = Color(0xFF3F352F),
    )
    4 -> NightPalette(
        background = Color(0xFF000000),
        surface = Color(0xFF1C1C1E),
        surfaceDim = Color(0xFF000000),
        surfaceBright = Color(0xFF3A3A3C),
        surfaceVariant = Color(0xFF2C2C2E),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF1C1C1E),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
    )
    5 -> NightPalette(
        background = Color(0xFF7A3838),
        surface = Color(0xFF8C4646),
        surfaceDim = Color(0xFF7A3838),
        surfaceBright = Color(0xFFA85C5C),
        surfaceVariant = Color(0xFF9A5252),
        surfaceContainerLowest = Color(0xFF6B2F2F),
        surfaceContainerLow = Color(0xFF833F3F),
        surfaceContainer = Color(0xFF8C4646),
        surfaceContainerHigh = Color(0xFF9C5252),
        surfaceContainerHighest = Color(0xFFAC6262),
    )
    6 -> NightPalette(
        background = Color(0xFF906565),
        surface = Color(0xFFA07474),
        surfaceDim = Color(0xFF906565),
        surfaceBright = Color(0xFFBA8C8C),
        surfaceVariant = Color(0xFFAC8080),
        surfaceContainerLowest = Color(0xFF825858),
        surfaceContainerLow = Color(0xFF996C6C),
        surfaceContainer = Color(0xFFA07474),
        surfaceContainerHigh = Color(0xFFB08282),
        surfaceContainerHighest = Color(0xFFC09090),
    )
    7 -> NightPalette(
        background = Color(0xFF9B6666),
        surface = Color(0xFFAB7777),
        surfaceDim = Color(0xFF9B6666),
        surfaceBright = Color(0xFFC29090),
        surfaceVariant = Color(0xFFB68282),
        surfaceContainerLowest = Color(0xFF8C5A5A),
        surfaceContainerLow = Color(0xFFA36F6F),
        surfaceContainer = Color(0xFFAB7777),
        surfaceContainerHigh = Color(0xFFBA8585),
        surfaceContainerHighest = Color(0xFFCA9898),
    )
    else -> NightPalette(
        background = Color(0xFF17181C),
        surface = Color(0xFF22242A),
        surfaceDim = Color(0xFF17181C),
        surfaceBright = Color(0xFF3B3E46),
        surfaceVariant = Color(0xFF30343C),
        surfaceContainerLowest = Color(0xFF111216),
        surfaceContainerLow = Color(0xFF1C1E23),
        surfaceContainer = Color(0xFF22242A),
        surfaceContainerHigh = Color(0xFF2B2E36),
        surfaceContainerHighest = Color(0xFF363A43),
    )
}

private fun iosDarkColorScheme(nightBackground: Int) = nightPalette(nightBackground).let { p ->
    darkColorScheme(
        primary = Color(0xFF888888),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF004A99),
        onPrimaryContainer = Color(0xFFD6E9FF),
        secondary = Color(0xFF5E5CE6),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF2D2C6B),
        onSecondaryContainer = Color(0xFFE5E4FF),
        tertiary = Color(0xFFFF9F0A),
        onTertiary = Color.Black,
        tertiaryContainer = Color(0xFF5C3A00),
        onTertiaryContainer = Color(0xFFFFE8C2),
        background = p.background,
        onBackground = Color(0xFFFFFFFF),
        surface = p.surface,
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = p.surfaceVariant,
        onSurfaceVariant = Color(0xFFEBEBF5),
        surfaceTint = Color(0xFF888888),
        inverseSurface = Color(0xFFF2F2F7),
        inverseOnSurface = Color(0xFF1C1C1E),
        inversePrimary = Color(0xFF888888),
        error = Color(0xFFFF453A),
        onError = Color.White,
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF888888),
        outlineVariant = Color(0xFF48484A),
        scrim = Color(0xCC000000),
        surfaceBright = p.surfaceBright,
        surfaceDim = p.surfaceDim,
        surfaceContainer = p.surfaceContainer,
        surfaceContainerHigh = p.surfaceContainerHigh,
        surfaceContainerHighest = p.surfaceContainerHighest,
        surfaceContainerLow = p.surfaceContainerLow,
        surfaceContainerLowest = p.surfaceContainerLowest,
    )
}

/** iOS-like rounded geometry used by cards, sheets, buttons and the glass bar. */
val IosShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
)

@Composable
fun C001apkComposeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeType: ThemeType = ThemeType.Default,
    seedColor: String? = null,
    materialYou: Boolean = true,
    pureBlack: Boolean = false,
    nightBackground: Int = 0,
    paletteStyle: Int = 0,
    fontScale: Float = 1.00f,
    contentScale: Float = 1.00f,
    content: @Composable () -> Unit,
) {
    // Kept in the signature for compatibility with existing preferences, but
    // the visual system is now a fixed iOS 26 light / dark palette.
    @Suppress("UNUSED_EXPRESSION")
    themeType
    @Suppress("UNUSED_EXPRESSION")
    seedColor
    @Suppress("UNUSED_EXPRESSION")
    materialYou
    @Suppress("UNUSED_EXPRESSION")
    pureBlack
    @Suppress("UNUSED_EXPRESSION")
    paletteStyle

    val colorScheme = if (darkTheme) iosDarkColorScheme(nightBackground) else IosLightColorScheme

    // 全局自定义字体：设置了本地字体则用它重建 Typography，否则用系统默认
    val fontPath = FontManager.currentPath
    val typography = if (fontPath != null) {
        val family = runCatching {
            FontFamily(Font(File(fontPath), FontWeight.Normal, FontStyle.Normal))
        }.getOrNull()
        if (family != null) buildTypography(family) else Typography
    } else Typography

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            if (SDK_INT >= Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars =
                !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = IosShapes,
        content = {
            CompositionLocalProvider(
                LocalDensity provides Density(
                    LocalDensity.current.density * contentScale,
                    LocalDensity.current.fontScale * fontScale,
                )
            ) {
                content()
            }
        }
    )
}
