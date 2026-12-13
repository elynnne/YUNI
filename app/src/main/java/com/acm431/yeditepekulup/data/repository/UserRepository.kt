package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.firestore.FirestoreCollections
import com.acm431.yeditepekulup.data.firestore.snapshotFlow
import com.acm431.yeditepekulup.data.firestore.toUserProfile
import com.acm431.yeditepekulup.data.model.UserProfile
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class UserRepository(private val firestore: FirebaseFirestore) {

    private val users = firestore.collection(FirestoreCollections.USERS)
    private val studentNumbers = firestore.collection(FirestoreCollections.STUDENT_NUMBERS)

    suspend fun getProfile(uid: String): UserProfile? =
        users.document(uid).get().await().toUserProfile()

    fun observeProfile(uid: String): Flow<UserProfile?> =
        users.document(uid).snapshotFlow().map { it.toUserProfile() }

    /** Kayıt öncesi mükerrer öğrenci numarası kontrolü (yalnızca var/yok bilgisi okunur). */
    suspend fun isStudentNumberTaken(studentNumber: String): Boolean =
        studentNumbers.document(studentNumber).get().await().exists()

    /**
     * Profili ve öğrenci numarası benzersizlik kaydını tek bir atomik toplu yazma ile oluşturur.
     * Numara başka bir hesaba aitse firestore.rules yazmayı reddeder ve hiçbir belge oluşmaz.
     */
    suspend fun createProfile(profile: UserProfile, registerStudentNumber: Boolean) {
        val batch = firestore.batch()
        batch.set(users.document(profile.uid), profileMap(profile))
        if (registerStudentNumber) {
            batch.set(
                studentNumbers.document(profile.studentNumber),
                mapOf(
                    "uid" to profile.uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
    }

    private fun profileMap(profile: UserProfile): Map<String, Any?> = mapOf(
        "fullName" to profile.fullName,
        "email" to profile.email,
        "studentNumber" to profile.studentNumber,
        "department" to profile.department,
        "role" to profile.role.key,
        "managedClubId" to profile.managedClubId,
        "createdAt" to FieldValue.serverTimestamp()
    )
}
