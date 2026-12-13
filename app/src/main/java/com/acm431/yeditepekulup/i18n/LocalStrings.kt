package com.acm431.yeditepekulup.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/** Seçili uygulama dili (SharedPreferences'tan gelir, MainActivity'de sağlanır). */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.TR }

/** Dil değiştirme fonksiyonu; TR | EN kapsülü ve profil/panel ekranları kullanır. */
val LocalLanguageChanger = staticCompositionLocalOf<(AppLanguage) -> Unit> { {} }

/** Kısa erişim: val s = strings() */
@Composable
@ReadOnlyComposable
fun strings(): AppStrings = AppStrings.of(LocalAppLanguage.current)
