package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toClub
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.util.sortedAlphabetically
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ClubRepository(firestore: FirebaseFirestore) {

    private val clubs = firestore.collection(FirestoreCollections.CLUBS)

    /** Tüm kulüpler (sıralama Kotlin tarafında yapılır; composite index gerekmez). */
    fun observeClubs(): Flow<List<Club>> =
        clubs.snapshotFlow().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toClub() }
                .sortedAlphabetically(AppLanguage.EN) { it.name }
        }

    fun observeClub(clubId: String): Flow<Club?> =
        clubs.document(clubId).snapshotFlow().map { it.toClub() }
}
