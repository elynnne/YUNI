package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toEventComment
import com.acm431.yeditepekulup.data.model.EventComment
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CommentRepository(firestore: FirebaseFirestore) {

    private val comments = firestore.collection(FirestoreCollections.EVENT_COMMENTS)

    /** Etkinliğin yorumları, en yeni üstte (sıralama Kotlin tarafında). */
    fun observeComments(eventId: String): Flow<List<EventComment>> =
        comments.whereEqualTo("eventId", eventId).snapshotFlow().map { snapshot ->
            snapshot.documents.mapNotNull { it.toEventComment() }.sortedByDescending { it.createdAtMillis }
        }

    /** authorName, kurallarda `users/{uid}.fullName` ile eşleşmek zorundadır (kimlik taklidi engeli). */
    suspend fun addComment(eventId: String, authorUid: String, authorName: String, text: String) {
        comments.document().set(
            mapOf(
                "eventId" to eventId,
                "authorUid" to authorUid,
                "authorName" to authorName,
                "text" to text.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    /** Yalnızca yorumun yazarı silebilir (kurallar tarafından da zorunlu tutulur). */
    suspend fun deleteComment(commentId: String) {
        comments.document(commentId).delete().await()
    }
}
