package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toClubEvent
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.EventDraft
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.AppException
import com.acm431.yeditepekulup.util.DateUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EventRepository(private val firestore: FirebaseFirestore) {

    private val events = firestore.collection(FirestoreCollections.EVENTS)
    private val requests = firestore.collection(FirestoreCollections.PARTICIPATION_REQUESTS)

    /** Tüm etkinlikler, başlangıç anına göre artan sırada (Kotlin tarafında sıralanır). */
    fun observeEvents(): Flow<List<ClubEvent>> =
        events.snapshotFlow().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toClubEvent() }
                .sortedBy { DateUtils.eventDateTimeMillis(it) }
        }

    /** Tek kulübün etkinlikleri (yalnızca whereEqualTo; orderBy yok -> composite index gerekmez). */
    fun observeClubEvents(clubId: String): Flow<List<ClubEvent>> =
        events.whereEqualTo("clubId", clubId).snapshotFlow().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toClubEvent() }
                .sortedBy { DateUtils.eventDateTimeMillis(it) }
        }

    suspend fun createEvent(clubId: String, clubName: String, creatorUid: String, draft: EventDraft): String {
        val document = events.document()
        document.set(
            mapOf(
                "clubId" to clubId,
                "clubName" to clubName,
                "title" to draft.title,
                "description" to draft.description,
                "descriptionEn" to "",
                "date" to draft.date,
                "startTime" to draft.startTime,
                "endTime" to "",
                "startAt" to startTimestamp(draft),
                "location" to draft.location,
                "capacity" to draft.capacity,
                "approvedCount" to 0L,
                "organizers" to "",
                "seeded" to false,
                "createdBy" to creatorUid,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
        return document.id
    }

    /** Düzenleme: kontenjan, onaylı katılımcı sayısının altına düşürülemez (transaction ile kontrol). */
    suspend fun updateEvent(eventId: String, draft: EventDraft) {
        val reference = events.document(eventId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(reference)
            if (!snapshot.exists()) throw AppException(AppError.EVENT_NOT_FOUND)
            val approved = snapshot.getLong("approvedCount") ?: 0L
            if (draft.capacity < approved) throw AppException(AppError.CAPACITY_FULL)
            transaction.update(
                reference,
                mapOf(
                    "title" to draft.title,
                    "description" to draft.description,
                    "descriptionEn" to "",
                    "date" to draft.date,
                    "startTime" to draft.startTime,
                    "startAt" to startTimestamp(draft),
                    "location" to draft.location,
                    "capacity" to draft.capacity
                )
            )
            null
        }.await()
    }

    /** Etkinliği ve ona ait katılım isteklerini tek toplu yazmada siler (başkan yetkisi). */
    suspend fun deleteEventWithRequests(eventId: String, clubId: String) {
        val relatedRequests = requests
            .whereEqualTo("clubId", clubId)
            .whereEqualTo("eventId", eventId)
            .get().await()
        val batch = firestore.batch()
        relatedRequests.documents.forEach { batch.delete(it.reference) }
        batch.delete(events.document(eventId))
        batch.commit().await()
    }

    private fun startTimestamp(draft: EventDraft): Timestamp =
        Timestamp(Date(DateUtils.eventDateTimeMillis(draft.date, draft.startTime)))
}
