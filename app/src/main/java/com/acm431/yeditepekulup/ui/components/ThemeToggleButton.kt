package com.acm431.yeditepekulup.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.data.preferences.ThemeMode
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.ui.theme.LocalDarkTheme
import com.acm431.yeditepekulup.ui.theme.LocalThemeChanger

/**
 * Hızlı erişim Karanlık/Aydınlık mod düğmesi (ay / güneş ikonu).
 * Açık temada ay ikonu gösterir ve koyu temaya geçirir; koyu temada güneş ikonu gösterir ve açık temaya geçirir.
 * Seçim SharedPreferences'a yazılır, tüm ekranlara ve sistem çubuklarına anında yansır.
 */
@Composable
fun ThemeToggleButton(
    modifier: Modifier = Modifier,
    onHero: Boolean = false,
    size: Dp = 36.dp
) {
    val colors = LocalAppColors.current
    val darkTheme = LocalDarkTheme.current
    val changeTheme = LocalThemeChanger.current
    val s = strings()

    val borderColor = if (onHero) colors.heroContent else colors.cardBorder
    val containerColor = if (onHero) Color.Transparent else colors.cardBackground
    val iconColor = if (onHero) colors.heroContent else colors.textPrimary

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                role = Role.Switch,
                onClickLabel = if (darkTheme) s.switchToLightMode else s.switchToDarkMode
            ) {
                changeTheme(if (darkTheme) ThemeMode.LIGHT else ThemeMode.DARK)
            },
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = darkTheme, label = "themeIcon") { dark ->
            Icon(
                imageVector = if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = if (dark) s.switchToLightMode else s.switchToDarkMode,
                tint = iconColor,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}
