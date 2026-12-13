package com.acm431.yeditepekulup.data.model

/**
 * Firestore `participation_requests/{eventId}_{uid}` belgesi (etkinlik katılım başvurusu).
 * Öğrenci bilgileri kulüp başkanının `users` koleksiyonunu okumasına gerek kalmaması için
 * istek belgesine kopyalanır (kurallar bu alanların `users/{uid}` ile eşleştiğini doğrular).
 */
data class ParticipationRequest(
    val id: String,
    val eventId: String,
    val clubId: String,
    val uid: String,
    val eventTitle: String,
    val eventDate: String,
    val eventTime: String,
    val studentName: String,
    val studentDepartment: String,
    val studentEmail: String,
    val status: RequestStatus,
    val createdAtMillis: Long
) {
    companion object {
        fun documentId(eventId: String, uid: String): String = "${eventId}_$uid"
    }
}
