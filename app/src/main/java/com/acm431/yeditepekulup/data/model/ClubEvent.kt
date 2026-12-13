package com.acm431.yeditepekulup.data.model

import com.acm431.yeditepekulup.i18n.AppLanguage

/**
 * Firestore `events/{eventId}` belgesi.
 * [date] "yyyy-MM-dd", [startTime] ve [endTime] "HH:mm" (24 saat) biçimindedir.
 * Tarihi geçmiş kontrolü DateUtils.isEventExpired ile [date] + [startTime] birleştirilerek yapılır.
 */
data class ClubEvent(
    val id: String,
    val clubId: String,
    val clubName: String,
    val title: String,
    val description: String,
    val descriptionEn: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val location: String,
    val capacity: Long,
    val approvedCount: Long,
    val organizers: String,
    val seeded: Boolean
) {
    fun description(language: AppLanguage): String =
        if (language == AppLanguage.EN && descriptionEn.isNotBlank()) descriptionEn else description

    /** Onaylı katılımcı oranı (0f..1f). */
    val fillRatio: Float
        get() = if (capacity <= 0L) 0f else (approvedCount.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)

    val isFull: Boolean
        get() = capacity in 1..approvedCount

    /** Kontenjanın %80 veya fazlası dolu mu? ("Kontenjan Dolmak Üzere" rozeti). */
    val isAlmostFull: Boolean
        get() = capacity > 0L && fillRatio >= 0.8f
}
