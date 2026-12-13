package com.acm431.yeditepekulup.data.seed

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.preferences.AppPreferences
import com.acm431.yeditepekulup.util.DateUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import java.util.Date
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

/**
 * Doküman bazlı, idempotent ve sürümlü veri tohumlayıcı (SEED_VERSION = 2).
 *
 * Kullanıcı giriş yaptıktan sonra çalışır:
 * 1. Güncel 57 kulübü yazar. Kulüp belgesi yoksa tam olarak oluşturur; daha eski sürümle yazılmışsa
 *    `memberCount` değerine DOKUNMADAN `name`, `nameTr`, `shortName`, `category`, `descriptionTr`,
 *    `descriptionEn` alanlarını yeni bilgilerle günceller.
 * 2. Eski listeden kalıp yeni 57 kulüp listesinde olmayan `seeded == true` kulüp belgelerini siler.
 * 3. Boş veritabanında tüm tohum etkinliklerini ekler; daha önce tohumlanmış veritabanında eski sürümle yazılmış
 *    tohum etkinliklerinin `clubId`/`clubName` alanlarını yeni kulüp kimliklerine taşır (`approvedCount` korunur).
 *    Böylece hiçbir etkinlik geçersiz kulübe bağlı kalmaz ve başkanın sildiği tohum etkinlikleri geri gelmez.
 *
 * Tüm işlemler en fazla 400 işlemlik WriteBatch partileriyle yapılır. Başarılı çalışmadan sonra
 * [SEED_VERSION] SharedPreferences'a yazılır; aynı cihazda tekrar okuma yapılmaz.
 * firestore.rules içindeki `seedVersion == 2` kontrolleri bu sabitle birlikte güncellenmelidir.
 */
class DatabaseSeeder(
    private val firestore: FirebaseFirestore,
    private val preferences: AppPreferences
) {
    private val mutex = Mutex()

    data class SeedResult(
        val clubsCreated: Int,
        val clubsUpdated: Int,
        val clubsRemoved: Int,
        val eventsCreated: Int,
        val eventsMigrated: Int
    )

    suspend fun seedIfNeeded(force: Boolean = false): SeedResult = mutex.withLock {
        if (!force && preferences.seededVersion >= SEED_VERSION) {
            return@withLock SeedResult(0, 0, 0, 0, 0)
        }

        val clubsCollection = firestore.collection(FirestoreCollections.CLUBS)
        val eventsCollection = firestore.collection(FirestoreCollections.EVENTS)

        val existingClubs = clubsCollection.get().await().documents.associateBy { it.id }
        val existingEvents = eventsCollection
            .whereEqualTo("seeded", true)
            .get().await()
            .documents.associateBy { it.id }

        val operations = mutableListOf<(WriteBatch) -> Unit>()
        var clubsCreated = 0
        var clubsUpdated = 0
        var clubsRemoved = 0
        var eventsCreated = 0
        var eventsMigrated = 0

        // 1) 57 kulüp: oluştur veya üye sayısını koruyarak bilgilerini güncelle
        SeedClubs.all.forEach { club ->
            val reference = clubsCollection.document(club.id)
            val existing = existingClubs[club.id]
            when {
                existing == null -> {
                    operations += { batch -> batch.set(reference, fullClubData(club)) }
                    clubsCreated++
                }
                existing.seedVersionOrLegacy() < SEED_VERSION -> {
                    operations += { batch -> batch.update(reference, clubMetadata(club)) }
                    clubsUpdated++
                }
            }
        }

        // 2) Yeni listede olmayan eski tohum kulüplerini temizle
        val currentIds = SeedClubs.ids.toSet()
        existingClubs.values
            .filter { it.id !in currentIds && it.getBoolean("seeded") == true }
            .forEach { stale ->
                operations += { batch -> batch.delete(stale.reference) }
                clubsRemoved++
            }

        // 3) Tohum etkinlikler: veritabanı ilk kez tohumlanıyorsa hepsini ekle; daha önce tohumlanmışsa
        //    yalnızca eski sürümdekileri yeni kulüp kimliklerine taşı (başkanın sildiği tohum etkinlikleri geri gelmez).
        val freshDatabase = existingEvents.isEmpty()
        SeedEvents.build().forEach { event ->
            val reference = eventsCollection.document(event.id)
            val existing = existingEvents[event.id]
            val clubName = SeedClubs.byId(event.clubId)?.nameEn ?: event.clubId
            when {
                existing == null && freshDatabase -> {
                    operations += { batch -> batch.set(reference, fullEventData(event, clubName)) }
                    eventsCreated++
                }
                existing != null && existing.seedVersionOrLegacy() < SEED_VERSION -> {
                    operations += { batch ->
                        batch.update(
                            reference,
                            mapOf(
                                "clubId" to event.clubId,
                                "clubName" to clubName,
                                "seedVersion" to SEED_VERSION
                            )
                        )
                    }
                    eventsMigrated++
                }
            }
        }

        operations.chunked(MAX_BATCH_OPERATIONS).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { operation -> operation(batch) }
            batch.commit().await()
        }

        preferences.seededVersion = SEED_VERSION
        SeedResult(clubsCreated, clubsUpdated, clubsRemoved, eventsCreated, eventsMigrated)
    }

    /**
     * Giriş yapan kullanıcının KENDİ eski (SEED_VERSION 1) verisini güncel kulüp kimliklerine taşır.
     * Her girişte çalışır; taşınacak bir şey yoksa yalnızca 1 belge + 2 sorgu okur ve hiçbir şey yazmaz.
     *
     * - Eski kulübü yöneten başkanın `managedClubId` alanı [LegacyClubIds] karşılığına güncellenir.
     * - Eski kulübe ait üyelik belgesi (`{eskiKulüp}_{uid}`) aynı durumla `{yeniKulüp}_{uid}` olarak
     *   yeniden yazılır ve eskisi silinir (aynı yeni kulübe zaten üyelik varsa yalnızca eskisi silinir).
     * - Katılım başvurularının `clubId`/`clubName` alanları, etkinliğin güncel kulübüyle eşitlenir.
     *
     * Her adımın kuralı firestore.rules içinde ayrıca tanımlıdır (`legacyClubMap()`).
     */
    suspend fun migrateLegacyUserData(uid: String) {
        val currentIds = SeedClubs.ids.toSet()

        val userReference = firestore.collection(FirestoreCollections.USERS).document(uid)
        val profile = userReference.get().await()
        val managedClubId = profile.getString("managedClubId")
        val managedReplacement = LegacyClubIds.replacementFor(managedClubId)
        if (profile.getString("role") == ROLE_PRESIDENT && managedReplacement != null && managedReplacement in currentIds) {
            userReference.update("managedClubId", managedReplacement).await()
        }

        val membershipsCollection = firestore.collection(FirestoreCollections.CLUB_MEMBERSHIPS)
        val myMemberships = membershipsCollection.whereEqualTo("uid", uid).get().await().documents
        val activeClubIds = myMemberships.mapNotNull { it.getString("clubId") }.filter { it in currentIds }.toMutableSet()
        myMemberships
            .filter { (it.getString("clubId") ?: "") !in currentIds }
            .forEach { legacy ->
                val target = LegacyClubIds.replacementFor(legacy.getString("clubId"))
                val batch = firestore.batch()
                if (target != null && target in currentIds && target !in activeClubIds) {
                    val data = HashMap<String, Any?>(legacy.data.orEmpty())
                    data["clubId"] = target
                    data["clubName"] = SeedClubs.byId(target)?.nameEn ?: target
                    data["migratedFrom"] = legacy.id
                    data["updatedAt"] = FieldValue.serverTimestamp()
                    batch.set(membershipsCollection.document("${target}_$uid"), data)
                    activeClubIds += target
                }
                batch.delete(legacy.reference)
                batch.commit().await()
            }

        val requestsCollection = firestore.collection(FirestoreCollections.PARTICIPATION_REQUESTS)
        val eventsCollection = firestore.collection(FirestoreCollections.EVENTS)
        requestsCollection.whereEqualTo("uid", uid).get().await().documents
            .filter { (it.getString("clubId") ?: "") !in currentIds }
            .forEach { legacy ->
                val eventId = legacy.getString("eventId") ?: return@forEach
                val event = eventsCollection.document(eventId).get().await()
                val eventClubId = event.getString("clubId")
                if (event.exists() && eventClubId != null && eventClubId in currentIds) {
                    legacy.reference.update(
                        mapOf(
                            "clubId" to eventClubId,
                            "clubName" to (event.getString("clubName") ?: eventClubId)
                        )
                    ).await()
                }
            }
    }

    /** v1 tohum belgelerinde `seedVersion` alanı yoktu; bu belgeler 1. sürüm kabul edilir. */
    private fun DocumentSnapshot.seedVersionOrLegacy(): Long = getLong("seedVersion") ?: 1L

    /** Üye sayısı hariç kulüp bilgileri (güncellemede memberCount korunur). */
    private fun clubMetadata(club: SeedClub): Map<String, Any> = mapOf(
        "name" to club.nameEn,
        "nameTr" to club.nameTr,
        "shortName" to club.shortName,
        "category" to club.category.key,
        "descriptionTr" to club.descriptionTr,
        "descriptionEn" to club.descriptionEn,
        "seeded" to true,
        "seedVersion" to SEED_VERSION
    )

    private fun fullClubData(club: SeedClub): Map<String, Any> =
        clubMetadata(club) + mapOf(
            "memberCount" to club.memberCount,
            "logoUrl" to ""
        )

    private fun fullEventData(event: SeedEvent, clubName: String): Map<String, Any> {
        val startMillis = DateUtils.eventDateTimeMillis(event.date, event.startTime)
        return mapOf(
            "clubId" to event.clubId,
            "clubName" to clubName,
            "title" to event.title,
            "description" to event.descriptionTr,
            "descriptionEn" to event.descriptionEn,
            "date" to event.date,
            "startTime" to event.startTime,
            "endTime" to event.endTime,
            "startAt" to Timestamp(Date(startMillis)),
            "location" to event.location,
            "capacity" to event.capacity,
            "approvedCount" to event.approvedCount,
            "organizers" to event.organizers,
            "seeded" to true,
            "seedVersion" to SEED_VERSION,
            "createdBy" to "seeder",
            "createdAt" to FieldValue.serverTimestamp()
        )
    }

    companion object {
        /** firestore.rules içindeki `seedVersion == 2` ile aynı olmalıdır. */
        const val SEED_VERSION = 2L
        private const val MAX_BATCH_OPERATIONS = 400
        private const val ROLE_PRESIDENT = "club_president"
    }
}
