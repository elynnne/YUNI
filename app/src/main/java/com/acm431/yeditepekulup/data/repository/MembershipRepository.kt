package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toClubMembership
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.data.model.UserProfile
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MembershipRepository(private val firestore: FirebaseFirestore) {

    private val memberships = firestore.collection(FirestoreCollections.CLUB_MEMBERSHIPS)
    private val clubs = firestore.collection(FirestoreCollections.CLUBS)

    fun observeMyMemberships(uid: String): Flow<List<ClubMembership>> =
        memberships.whereEqualTo("uid", uid).snapshotFlow().map { snapshot ->
            snapshot.documents.mapNotNull { it.toClubMembership() }.sortedByDescending { it.createdAtMillis }
        }

    fun observeClubMemberships(clubId: String): Flow<List<ClubMembership>> =
        memberships.whereEqualTo("clubId", clubId).snapshotFlow().map { snapshot ->
            snapshot.documents.mapNotNull { it.toClubMembership() }.sortedByDescending { it.createdAtMillis }
        }

    /**
     * Katılma isteği (`{clubId}_{uid}`, status = pending). Daha önce reddedilmiş istek varsa aynı belge
     * yeniden "pending" olarak yazılır ("Yeniden katıl").
     */
    suspend fun requestToJoin(club: Club, profile: UserProfile) {
        memberships.document(ClubMembership.documentId(club.id, profile.uid)).set(
            mapOf(
                "clubId" to club.id,
                "clubName" to club.name,
                "uid" to profile.uid,
                "studentName" to profile.fullName,
                "studentDepartment" to profile.department,
                "studentEmail" to profile.email,
                "status" to RequestStatus.PENDING.key,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    /** Bekleyen isteği geri çeker (belge silinir). */
    suspend fun withdraw(clubId: String, uid: String) {
        memberships.document(ClubMembership.documentId(clubId, uid)).delete().await()
    }

    /** Onaylı üyelikten ayrılma: üyelik belgesi silinir ve kulübün üye sayısı 1 azaltılır (atomik). */
    suspend fun leave(clubId: String, uid: String) {
        val batch = firestore.batch()
        batch.delete(memberships.document(ClubMembership.documentId(clubId, uid)))
        batch.update(clubs.document(clubId), "memberCount", FieldValue.increment(-1L))
        batch.commit().await()
    }

    /**
     * Kulüp başkanı onay/ret. Transaction içinde üyeliğin GÜNCEL durumu okunur ve üye sayısı yalnızca
     * gerçek geçişe göre değişir (approved olmayan -> approved: +1, approved -> rejected: -1).
     * Belge artık yoksa (öğrenci isteğini geri çekti) [StatusChangeResult.GONE], durum zaten aynıysa
     * [StatusChangeResult.UNCHANGED] döner; ikisinde de hata gösterilmez.
     * Yazılan alanlar firestore.rules ile uyumludur: üyelikte yalnızca `status` + `updatedAt`,
     * kulüpte yalnızca `memberCount` (>= 0).
     */
    suspend fun setStatus(membership: ClubMembership, newStatus: RequestStatus): StatusChangeResult {
        val membershipReference = memberships.document(membership.id)
        val clubReference = clubs.document(membership.clubId)
        return firestore.runTransaction { transaction ->
            val membershipSnapshot = transaction.get(membershipReference)
            if (!membershipSnapshot.exists()) return@runTransaction StatusChangeResult.GONE
            val clubSnapshot = transaction.get(clubReference)
            val currentStatus = RequestStatus.fromKey(membershipSnapshot.getString("status"))
            if (currentStatus == newStatus) return@runTransaction StatusChangeResult.UNCHANGED

            val delta = when {
                newStatus == RequestStatus.APPROVED -> 1L
                currentStatus == RequestStatus.APPROVED -> -1L
                else -> 0L
            }
            if (delta != 0L && clubSnapshot.exists()) {
                val memberCount = clubSnapshot.getLong("memberCount") ?: 0L
                val updated = (memberCount + delta).coerceAtLeast(0L)
                if (updated != memberCount) {
                    transaction.update(clubReference, "memberCount", updated)
                }
            }
            transaction.update(
                membershipReference,
                mapOf(
                    "status" to newStatus.key,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            StatusChangeResult.UPDATED
        }.await()
    }
}
