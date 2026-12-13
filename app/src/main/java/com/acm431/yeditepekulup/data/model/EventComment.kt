package com.acm431.yeditepekulup.data.model

/** Firestore `event_comments/{commentId}` belgesi. */
data class EventComment(
    val id: String,
    val eventId: String,
    val authorUid: String,
    val authorName: String,
    val text: String,
    val createdAtMillis: Long
)
