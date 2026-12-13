package com.acm431.yeditepekulup.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * MainActivity içinde WindowCompat.getInsetsController ile durum çubuğu ikon rengini değiştiren fonksiyon.
 * true -> koyu ikonlar (açık zemin), false -> açık ikonlar (mor bant / koyu mod).
 */
val LocalStatusBarDarkIcons = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

/** Ekran kompozisyona girdiğinde durum çubuğu ikonlarını ayarlar. */
@Composable
fun StatusBarIcons(darkIcons: Boolean) {
    val apply = LocalStatusBarDarkIcons.current
    DisposableEffect(darkIcons) {
        apply(darkIcons)
        onDispose { }
    }
}
