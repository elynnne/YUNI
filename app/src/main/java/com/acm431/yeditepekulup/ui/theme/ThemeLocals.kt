package com.acm431.yeditepekulup.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import com.acm431.yeditepekulup.data.preferences.ThemeMode

/** Şu an koyu temanın uygulanıp uygulanmadığı (tercih + sistem teması birlikte değerlendirilmiş hâli). */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** Kullanıcının kayıtlı tema tercihi (Sistem / Açık / Koyu). */
val LocalThemeMode = staticCompositionLocalOf { ThemeMode.SYSTEM }

/** Tema tercihini değiştirir; SharedPreferences'a yazılır ve tüm ekranlara anında yansır. */
val LocalThemeChanger = staticCompositionLocalOf<(ThemeMode) -> Unit> { {} }
