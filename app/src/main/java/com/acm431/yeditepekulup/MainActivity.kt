package com.acm431.yeditepekulup

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.preferences.ThemeMode
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.LocalLanguageChanger
import com.acm431.yeditepekulup.ui.components.LocalStatusBarDarkIcons
import com.acm431.yeditepekulup.ui.navigation.AppNavHost
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.ui.theme.LocalDarkTheme
import com.acm431.yeditepekulup.ui.theme.LocalThemeChanger
import com.acm431.yeditepekulup.ui.theme.LocalThemeMode
import com.acm431.yeditepekulup.ui.theme.YuniTheme

class MainActivity : ComponentActivity() {

    /** Ekranların en son istediği durum çubuğu ikon rengi (tema değişince yeniden uygulanır). */
    private var statusBarDarkIcons: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as YuniApplication).container

        setContent {
            val language by container.preferences.language.collectAsStateWithLifecycle()
            val themeMode by container.preferences.themeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Mor üst bantlı ekranlarda ve koyu modda açık ikonlar (false), açık zeminli ekranlarda koyu ikonlar (true).
            val setStatusBarDarkIcons: (Boolean) -> Unit = remember {
                { darkIcons ->
                    statusBarDarkIcons = darkIcons
                    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = darkIcons
                }
            }
            val changeLanguage: (AppLanguage) -> Unit = remember {
                { newLanguage -> container.preferences.setLanguage(newLanguage) }
            }
            val changeTheme: (ThemeMode) -> Unit = remember {
                { mode -> container.preferences.setThemeMode(mode) }
            }

            LaunchedEffect(language) {
                // Firebase'in gönderdiği doğrulama / şifre sıfırlama e-postaları da seçili dilde olsun.
                container.authRepository.setLanguage(language)
            }
            LaunchedEffect(darkTheme) {
                applySystemBars(darkTheme)
            }

            YuniTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(
                    LocalAppLanguage provides language,
                    LocalLanguageChanger provides changeLanguage,
                    LocalStatusBarDarkIcons provides setStatusBarDarkIcons,
                    LocalDarkTheme provides darkTheme,
                    LocalThemeMode provides themeMode,
                    LocalThemeChanger provides changeTheme
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = LocalAppColors.current.scaffoldBackground
                    ) {
                        AppNavHost(container = container)
                    }
                }
            }
        }
    }

    /**
     * Uygulama içi tema değiştiğinde (sistem teması değişmese bile) navigasyon çubuğu zeminini ve ikonlarını
     * anında günceller; durum çubuğu ikonları ise ekranın en son istediği değere geri döndürülür.
     */
    private fun applySystemBars(darkTheme: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            navigationBarStyle = SystemBarStyle.auto(LIGHT_NAVIGATION_SCRIM, DARK_NAVIGATION_SCRIM) { darkTheme }
        )
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = statusBarDarkIcons
        controller.isAppearanceLightNavigationBars = !darkTheme
    }

    private companion object {
        /** 3 tuşlu navigasyonda açık tema için yarı saydam beyaz zemin. */
        val LIGHT_NAVIGATION_SCRIM = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)

        /** 3 tuşlu navigasyonda koyu tema için yarı saydam koyu zemin (#16141F tabanlı). */
        val DARK_NAVIGATION_SCRIM = Color.argb(0xE6, 0x16, 0x14, 0x1F)
    }
}
