package com.acm431.yeditepekulup.i18n

/**
 * Uygulamada desteklenen diller. Seçim SharedPreferences içinde [code] ile saklanır.
 */
enum class AppLanguage(val code: String, val label: String) {
    TR("tr", "TR"),
    EN("en", "EN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TR
    }
}
