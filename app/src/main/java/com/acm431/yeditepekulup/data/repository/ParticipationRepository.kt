package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toParticipationRequest
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.AppException
import com.acm431.yeditepekulup.util.DateUtils
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ParticipationRepository(private val firestore: FirebaseFirestore) {

    private val requests = firestore.collection(FirestoreCollections.PARTICIPATION_REQUESTS)
    private val events = firestore.collection(FirestoreCollections.EVENTS)

    fun observeMyRequests(uid: String): Flow<List<ParticipationRequest>> =
        requests.whereEqualTo("uid", uid).snapshotFlow().map { snapshot ->
            snapshot.documents.mapNotNull { it.toParticipationRequest() }.sortedByDescending { it.createdAtMillis }
        }

    fun observeClubRequests(clubId: String): Flow<List<ParticipationRequest>> =
        requests.whereEqualTo("clubId", clubId).snapshotFlow().map { snapshot ->
            snapshot.documents.mapNotNull { it.toParticipationRequest() }.sortedByDescending { it.createdAtMillis }
        }

    /**
     * "Katılıyorum": Firestore Transaction içinde etkinliğin tarihi ve kontenjanı (approvedCount < capacity)
     * kontrol edilir, ardından `{eventId}_{uid}` kimlikli "pending" başvuru oluşturulur.
     */
    suspend fun requestToJoin(event: ClubEvent, profile: UserProfile) {
        val eventReference = events.document(event.id)
        val requestReference = requests.document(ParticipationRequest.documentId(event.id, profile.uid))
        firestore.runTransaction { transaction ->
            val eventSnapshot = transaction.get(eventReference)
            if (!eventSnapshot.exists()) throw AppException(AppError.EVENT_NOT_FOUND)
            val date = eventSnapshot.getString("date").orEmpty()
            val time = eventSnapshot.getString("startTime").orEmpty()
            if (DateUtils.isEventExpired(date, time)) throw AppException(AppError.EVENT_EXPIRED)
            val capacity = eventSnapshot.getLong("capacity") ?: 0L
            val approved = eventSnapshot.getLong("approvedCount") ?: 0L
            if (approved >= capacity) throw AppException(AppError.CAPACITY_FULL)

            val existing = transaction.get(requestReference)
            if (existing.exists() && existing.getString("status") != RequestStatus.REJECTED.key) {
                throw AppException(AppError.ALREADY_REQUESTED)
            }
            transaction.set(
                requestReference,
                mapOf(
                    "eventId" to event.id,
                    "clubId" to (eventSnapshot.getString("clubId") ?: event.clubId),
                    "uid" to profile.uid,
                    "eventTitle" to (eventSnapshot.getString("title") ?: event.title),
                    "eventDate" to date,
                    "eventTime" to time,
                    "studentName" to profile.fullName,
                    "studentDepartment" to profile.department,
                    "studentEmail" to profile.email,
                    "status" to RequestStatus.PENDING.key,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            null
        }.await()
    }

    /** Bekleyen başvuruyu geri çeker (yalnızca tarihi geçmemiş etkinliklerde; kurallar da denetler). */
    suspend fun withdraw(request: ParticipationRequest) {
        if (DateUtils.isEventExpired(request.eventDate, request.eventTime)) {
            throw AppException(AppError.EVENT_EXPIRED)
        }
        requests.document(request.id).delete().await()
    }

    /**
     * Kulüp başkanı onay/ret. Transaction içinde başvurunun ve etkinliğin GÜNCEL hâli okunur:
     * - Başvuru artık yoksa (öğrenci geri çekti / etkinlik silindi) hata verilmez, [StatusChangeResult.GONE] döner.
     * - Durum zaten istenen değerdeyse hiçbir şey yazılmaz, [StatusChangeResult.UNCHANGED] döner.
     * - Onayda kontenjan doluysa [AppError.CAPACITY_FULL] fırlatılır.
     * - approvedCount yalnızca gerçek geçişe göre değişir (pending/rejected -> approved: +1, approved -> rejected: -1).
     * Yazılan alanlar firestore.rules ile birebir uyumludur: başvuruda yalnızca `status` + `updatedAt`,
     * etkinlikte yalnızca `approvedCount` (0..capacity).
     */
    suspend fun setStatus(request: ParticipationRequest, newStatus: RequestStatus): StatusChangeResult {
        val requestReference = requests.document(request.id)
        val eventReference = events.document(request.eventId)
        return firestore.runTransaction { transaction ->
            val requestSnapshot = transaction.get(requestReference)
            if (!requestSnapshot.exists()) return@runTransaction StatusChangeResult.GONE
            val eventSnapshot = transaction.get(eventReference)
            val currentStatus = RequestStatus.fromKey(requestSnapshot.getString("status"))
            if (currentStatus == newStatus) return@runTransaction StatusChangeResult.UNCHANGED

            if (eventSnapshot.exists()) {
                val capacity = eventSnapshot.getLong("capacity") ?: 0L
                val approved = eventSnapshot.getLong("approvedCount") ?: 0L
                val delta = when {
                    newStatus == RequestStatus.APPROVED -> 1L
                    currentStatus == RequestStatus.APPROVED -> -1L
                    else -> 0L
                }
                if (delta > 0L && approved >= capacity) throw AppException(AppError.CAPACITY_FULL)
                if (delta != 0L) {
                    val updated = (approved + delta).coerceIn(0L, capacity.coerceAtLeast(0L))
                    if (updated != approved) {
                        transaction.update(eventReference, "approvedCount", updated)
                    }
                }
            } else if (newStatus == RequestStatus.APPROVED) {
                // Etkinlik silinmiş: onaylanacak bir şey kalmadı.
                return@runTransaction StatusChangeResult.GONE
            }

            transaction.update(
                requestReference,
                mapOf(
                    "status" to newStatus.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            StatusChangeResult.UPDATED
        }.await()
    }
}
