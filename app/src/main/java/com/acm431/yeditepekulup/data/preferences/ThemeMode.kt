package com.acm431.yeditepekulup.data.preferences

/**
 * Kullanıcının uygulama içi tema tercihi. [SYSTEM] telefonun temasını izler;
 * [LIGHT] / [DARK] uygulama içi anahtarla seçilir ve SharedPreferences'ta kalıcıdır.
 */
enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}
