package com.acm431.yeditepekulup.util

import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.i18n.AppLanguage
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Etkinlik tarih/saat yardımcıları.
 *
 * Kampüs İstanbul'da olduğundan tüm etkinlik zamanları Europe/Istanbul saat diliminde yorumlanır.
 * Bir etkinlik, günü + başlangıç saati birleştirilerek elde edilen an (eventDateTimeMillis)
 * cihazın o anki zamanına eşit veya ondan küçükse otomatik olarak "Tarihi Geçmiş" kabul edilir.
 */
object DateUtils {
    val ZONE: ZoneId = ZoneId.of("Europe/Istanbul")

    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    private const val WEEK_DAYS = 7L

    private val monthsTr = listOf(
        "Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
        "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"
    )
    private val monthsShortTr = listOf(
        "OCA", "ŞUB", "MAR", "NİS", "MAY", "HAZ", "TEM", "AĞU", "EYL", "EKİ", "KAS", "ARA"
    )
    private val monthsEn = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val monthsShortEn = listOf(
        "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
    )
    private val daysTr = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar")
    private val daysEn = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    fun parseDate(date: String): LocalDate? =
        runCatching { LocalDate.parse(date.trim(), DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()

    fun parseTime(time: String): LocalTime? = runCatching {
        val parts = time.trim().split(":")
        LocalTime.of(parts[0].toInt(), parts[1].toInt())
    }.getOrNull()

    /** Etkinlik günü + başlangıç saati -> epoch milisaniye (Europe/Istanbul). */
    fun eventDateTimeMillis(date: String, time: String): Long {
        val localDate = parseDate(date) ?: return Long.MAX_VALUE
        val localTime = parseTime(time) ?: LocalTime.MIDNIGHT
        return ZonedDateTime.of(localDate, localTime, ZONE).toInstant().toEpochMilli()
    }

    fun eventDateTimeMillis(event: ClubEvent): Long = eventDateTimeMillis(event.date, event.startTime)

    fun isEventExpired(date: String, time: String, nowMillis: Long = System.currentTimeMillis()): Boolean =
        eventDateTimeMillis(date, time) <= nowMillis

    fun isEventExpired(event: ClubEvent, nowMillis: Long = System.currentTimeMillis()): Boolean =
        isEventExpired(event.date, event.startTime, nowMillis)

    /** "Bu hafta": tarihi geçmemiş ve önümüzdeki 7 gün içinde başlayan etkinlikler. */
    fun isWithinThisWeek(event: ClubEvent, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val start = eventDateTimeMillis(event)
        return start > nowMillis && start <= nowMillis + WEEK_DAYS * DAY_MILLIS
    }

    fun dayOfMonth(date: String): String = parseDate(date)?.dayOfMonth?.toString() ?: "--"

    fun monthShort(date: String, language: AppLanguage): String {
        val localDate = parseDate(date) ?: return "--"
        val index = localDate.monthValue - 1
        return if (language == AppLanguage.TR) monthsShortTr[index] else monthsShortEn[index]
    }

    /** Etkinlik bugün veya yarınsa "BUGÜN"/"YARIN" ("TODAY"/"TOMORROW") döner, aksi halde null. */
    fun relativeDayLabel(date: String, language: AppLanguage, nowMillis: Long = System.currentTimeMillis()): String? {
        val localDate = parseDate(date) ?: return null
        val today = Instant.ofEpochMilli(nowMillis).atZone(ZONE).toLocalDate()
        return when (ChronoUnit.DAYS.between(today, localDate)) {
            0L -> if (language == AppLanguage.TR) "BUGÜN" else "TODAY"
            1L -> if (language == AppLanguage.TR) "YARIN" else "TOMORROW"
            else -> null
        }
    }

    /** "Cuma, 23 Ekim · 17:30" / "Friday, 23 October · 17:30" */
    fun formatFullDate(date: String, time: String, language: AppLanguage): String {
        val localDate = parseDate(date) ?: return date
        val dayName = dayName(localDate, language)
        val month = if (language == AppLanguage.TR) monthsTr[localDate.monthValue - 1] else monthsEn[localDate.monthValue - 1]
        val timePart = time.ifBlank { "--:--" }
        return "$dayName, ${localDate.dayOfMonth} $month · $timePart"
    }

    /** "Çarşamba · 17:30" */
    fun formatDayAndTime(date: String, time: String, language: AppLanguage): String {
        val localDate = parseDate(date) ?: return time
        return "${dayName(localDate, language)} · ${time.ifBlank { "--:--" }}"
    }

    /** "23 Ekim 2026" / "23 October 2026" */
    fun formatDateOnly(date: String, language: AppLanguage): String {
        val localDate = parseDate(date) ?: return date
        val month = if (language == AppLanguage.TR) monthsTr[localDate.monthValue - 1] else monthsEn[localDate.monthValue - 1]
        return "${localDate.dayOfMonth} $month ${localDate.year}"
    }

    /** "23 EKİ · 17:30" (kısa satır içi gösterim). */
    fun formatShort(date: String, time: String, language: AppLanguage): String =
        "${dayOfMonth(date)} ${monthShort(date, language)} · ${time.ifBlank { "--:--" }}"

    private fun dayName(localDate: LocalDate, language: AppLanguage): String {
        val index = localDate.dayOfWeek.value - 1
        return if (language == AppLanguage.TR) daysTr[index] else daysEn[index]
    }

    fun formatTime(hour: Int, minute: Int): String = String.format(Locale.US, "%02d:%02d", hour, minute)

    /** Material3 DatePicker UTC gece yarısı milisaniyesi döndürür; "yyyy-MM-dd" biçimine çevirir. */
    fun isoDateFromUtcMillis(utcMillis: Long): String =
        Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate().toString()

    fun utcMillisFromIsoDate(date: String): Long? =
        parseDate(date)?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()

    /** Bugünün (İstanbul) UTC gece yarısı karşılığı; DatePicker'da geçmiş günleri kapatmak için. */
    fun todayStartUtcMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        Instant.ofEpochMilli(nowMillis).atZone(ZONE).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun currentYear(nowMillis: Long = System.currentTimeMillis()): Int =
        Instant.ofEpochMilli(nowMillis).atZone(ZONE).year

    /** Seeder'daki göreli demo etkinlikleri için: bugünden [daysFromToday] gün sonrası (yyyy-MM-dd). */
    fun isoDatePlusDays(daysFromToday: Long, nowMillis: Long = System.currentTimeMillis()): String =
        Instant.ofEpochMilli(nowMillis).atZone(ZONE).toLocalDate().plusDays(daysFromToday).toString()
}
