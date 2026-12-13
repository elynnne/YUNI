package com.acm431.yeditepekulup.data.model

/** Kulüp başkanının etkinlik oluştur/düzenle formundan gelen doğrulanmış veriler. */
data class EventDraft(
    val title: String,
    val description: String,
    val date: String,
    val startTime: String,
    val location: String,
    val capacity: Long
)
