package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toSuggestion
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.data.model.UserProfile
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SuggestionRepository(firestore: FirebaseFirestore) {

    private val suggestions = firestore.collection(FirestoreCollections.SUGGESTIONS)

    /** Tüm öneriler: önce destek sayısına, sonra tarihe göre azalan. */
    fun observeSuggestions(): Flow<List<Suggestion>> =
        suggestions.snapshotFlow().map { snapshot ->
            snapshot.documents
                .mapNotNull { it.toSuggestion() }
                .sortedWith(compareByDescending<Suggestion> { it.supportCount }.thenByDescending { it.createdAtMillis })
        }

    suspend fun createSuggestion(club: Club, idea: String, description: String, author: UserProfile) {
        suggestions.document().set(
            mapOf(
                "clubId" to club.id,
                "clubName" to club.name,
                "idea" to idea.trim(),
                "description" to description.trim(),
                "authorUid" to author.uid,
                "authorName" to author.fullName,
                "supporterUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    /** "Ben de isterim" destekle / geri al: yalnızca kendi uid'ini ekler veya çıkarır. */
    suspend fun setSupport(suggestionId: String, uid: String, support: Boolean) {
        val value = if (support) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        suggestions.document(suggestionId).update("supporterUids", value).await()
    }
}
