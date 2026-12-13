package com.acm431.yeditepekulup.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.acm431.yeditepekulup.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * SharedPreferences tabanlı yerel ayarlar:
 * - seçili dil (TR/EN)
 * - tema tercihi (Sistem / Açık / Koyu) — uygulama içi Karanlık Mod anahtarı
 * - "Beni hatırla" (remember_me, varsayılan true)
 * - kullanıcıya özel etkinlik hatırlatıcıları ("Hatırlat" / "Takip" sekmesi)
 * - seeder sürüm bayrağı
 *
 * Burada kişisel veri (ad, e-posta, öğrenci no) saklanmaz; yalnızca tercih bayrakları ve etkinlik kimlikleri tutulur.
 */
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.TR.code)))
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key)))

    /** Kalıcı tema tercihi; MainActivity bunu dinleyerek YuniTheme içindeki darkTheme değerini anında günceller. */
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val reminderVersion = MutableStateFlow(0)

    fun setLanguage(language: AppLanguage) {
        prefs.edit { putString(KEY_LANGUAGE, language.code) }
        _language.value = language
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.key) }
        _themeMode.value = mode
    }

    var rememberMe: Boolean
        get() = prefs.getBoolean(KEY_REMEMBER_ME, true)
        set(value) {
            prefs.edit { putBoolean(KEY_REMEMBER_ME, value) }
        }

    /** Bu cihazda en son başarıyla çalışan tohumlayıcı sürümü (DatabaseSeeder.SEED_VERSION). */
    var seededVersion: Long
        get() = prefs.getLong(KEY_SEEDED_VERSION, 0L)
        set(value) {
            prefs.edit { putLong(KEY_SEEDED_VERSION, value) }
        }

    fun reminders(uid: String): Set<String> =
        prefs.getStringSet(reminderKey(uid), emptySet())?.toSet() ?: emptySet()

    fun remindersFlow(uid: String): Flow<Set<String>> = reminderVersion.map { reminders(uid) }

    fun isReminderEnabled(uid: String, eventId: String): Boolean = reminders(uid).contains(eventId)

    /** Hatırlatıcıyı açıp kapatır ve yeni durumu döndürür. */
    fun toggleReminder(uid: String, eventId: String): Boolean {
        val current = reminders(uid).toMutableSet()
        val enabled = if (current.contains(eventId)) {
            current.remove(eventId)
            false
        } else {
            current.add(eventId)
            true
        }
        prefs.edit { putStringSet(reminderKey(uid), current) }
        reminderVersion.value = reminderVersion.value + 1
        return enabled
    }

    fun removeReminder(uid: String, eventId: String) {
        val current = reminders(uid).toMutableSet()
        if (current.remove(eventId)) {
            prefs.edit { putStringSet(reminderKey(uid), current) }
            reminderVersion.value = reminderVersion.value + 1
        }
    }

    private fun reminderKey(uid: String) = "$KEY_REMINDERS_PREFIX$uid"

    companion object {
        private const val PREFS_NAME = "yuni_preferences"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_THEME_MODE = "theme_mode"
        const val KEY_REMEMBER_ME = "remember_me"
        private const val KEY_SEEDED_VERSION = "seeded_version_v2"
        private const val KEY_REMINDERS_PREFIX = "reminders_"
    }
}
