package com.acm431.yeditepekulup.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** Ekranların sabit hex yazmadan eriştiği anlamsal renkler. */
val LocalAppColors = staticCompositionLocalOf { LightAppColors }

private val YuniLightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = PureWhite,
    primaryContainer = LightLilac,
    onPrimaryContainer = LightInk,
    secondary = LightAccentBlue,
    onSecondary = LightInk,
    secondaryContainer = LightAccentBlueSoft,
    onSecondaryContainer = LightInk,
    tertiary = LightAccentYellow,
    onTertiary = DarkBackground,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightLilac,
    onSurfaceVariant = LightInkSoft,
    surfaceTint = LightPrimary,
    outline = LightPeriwinkle,
    outlineVariant = LightLilac,
    error = StatusRejectedLight,
    onError = PureWhite,
    surfaceContainerLowest = LightCard,
    surfaceContainerLow = LightCard,
    surfaceContainer = LightCard,
    surfaceContainerHigh = LightCard,
    surfaceContainerHighest = LightBackground,
    surfaceBright = LightCard,
    surfaceDim = LightBackground,
    inverseSurface = LightInk,
    inverseOnSurface = LightCard,
    inversePrimary = LightPeriwinkle
)

private val YuniDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = PureWhite,
    primaryContainer = DarkHero,
    onPrimaryContainer = DarkOnSurface,
    secondary = DarkAccentBlue,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = DarkAccentYellow,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurface,
    surfaceTint = DarkPrimary,
    outline = DarkDecor,
    outlineVariant = DarkDecor,
    error = StatusRejectedDark,
    onError = DarkOnSurface,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurface,
    surfaceContainerHighest = DarkSurfaceVariant,
    surfaceBright = DarkSurfaceVariant,
    surfaceDim = DarkBackground,
    inverseSurface = DarkOnSurface,
    inverseOnSurface = DarkBackground,
    inversePrimary = DarkDecor
)

private val YuniShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/**
 * Uygulama teması: MainActivity, kullanıcının tema tercihine (Sistem / Açık / Koyu) göre darkTheme değerini verir;
 * Light/Dark paletleri ayrı ayrı uygulanır. Varsayılan değer yalnızca önizlemeler içindir (sistem teması).
 */
@Composable
fun YuniTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val appColors = if (darkTheme) DarkAppColors else LightAppColors
    val colorScheme = if (darkTheme) YuniDarkColorScheme else YuniLightColorScheme
    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = YuniTypography,
            shapes = YuniShapes,
            content = content
        )
    }
}
