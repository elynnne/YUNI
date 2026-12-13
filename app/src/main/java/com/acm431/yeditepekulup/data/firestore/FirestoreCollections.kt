package com.acm431.yeditepekulup.data.firestore

/** Firestore koleksiyon adları (firestore.rules ile birebir aynı olmalı). */
object FirestoreCollections {
    const val USERS = "users"
    const val CLUBS = "clubs"
    const val EVENTS = "events"
    const val PARTICIPATION_REQUESTS = "participation_requests"
    const val CLUB_MEMBERSHIPS = "club_memberships"
    const val EVENT_COMMENTS = "event_comments"
    const val SUGGESTIONS = "suggestions"

    /**
     * Yardımcı benzersizlik indeksi: `student_numbers/{11 haneli no}` -> { uid }.
     * Aynı öğrenci numarasıyla ikinci hesap açılmasını kurallar düzeyinde (atomik) engeller ve
     * `users` koleksiyonunun herkese listelenmesine gerek bırakmaz (KVKK).
     */
    const val STUDENT_NUMBERS = "student_numbers"
}
