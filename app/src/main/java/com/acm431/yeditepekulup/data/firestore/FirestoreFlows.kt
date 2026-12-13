package com.acm431.yeditepekulup.data.firestore

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.tasks.await

/** Firestore sorgusunu gerçek zamanlı bir Flow'a çevirir; toplama bittiğinde dinleyici kaldırılır. */
fun Query.snapshotFlow(): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            close(error)
            return@addSnapshotListener
        }
        if (snapshot != null) {
            trySend(snapshot)
        }
    }
    awaitClose { registration.remove() }
}

/** Tek bir belgeyi gerçek zamanlı bir Flow'a çevirir. */
fun DocumentReference.snapshotFlow(): Flow<DocumentSnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            close(error)
            return@addSnapshotListener
        }
        if (snapshot != null) {
            trySend(snapshot)
        }
    }
    awaitClose { registration.remove() }
}

private const val RETRY_BASE_DELAY_MS = 1_000L
private const val RETRY_MAX_DELAY_MS = 15_000L

/**
 * Gerçek zamanlı dinleyiciyi geçici hatalara karşı dayanıklı yapar.
 *
 * Firestore bir dinleyiciyi hata ile kapattığında (ör. girişten hemen sonra kimlik jetonu henüz
 * `email_verified` içermediği için PERMISSION_DENIED, ağ kesintisi için UNAVAILABLE) `retryWhen`
 * dinleyiciyi kapatmak yerine artan beklemeyle (1 sn, 2 sn, 4 sn … en fazla 15 sn) yeniden kurar.
 * İzin/kimlik hatalarında yeniden bağlanmadan önce jeton yenilenir. Kullanıcı çıkış yaptıysa
 * yeniden deneme durur ve hata aşağı akıştaki `catch` bloğuna iletilir.
 */
fun <T> Flow<T>.retryWhileSignedIn(auth: FirebaseAuth): Flow<T> = retryWhen { cause, attempt ->
    if (cause is CancellationException) return@retryWhen false
    val user = auth.currentUser ?: return@retryWhen false
    val authProblem = cause is FirebaseFirestoreException && (
        cause.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            cause.code == FirebaseFirestoreException.Code.UNAUTHENTICATED
        )
    if (authProblem) {
        runCatching { user.getIdToken(true).await() }
    }
    val exponent = attempt.coerceAtMost(4L).toInt()
    delay((RETRY_BASE_DELAY_MS shl exponent).coerceAtMost(RETRY_MAX_DELAY_MS))
    true
}

/**
 * Tek seferlik bir Firestore yazma işlemini çalıştırır; izin/kimlik hatası alınırsa (ör. kimlik jetonu
 * henüz `email_verified` içermiyor) jetonu yenileyip işlemi BİR kez daha dener. Diğer hatalar aynen fırlatılır.
 */
suspend fun <T> FirebaseAuth.withFreshTokenOnDenied(block: suspend () -> T): T =
    try {
        block()
    } catch (error: FirebaseFirestoreException) {
        val authProblem = error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            error.code == FirebaseFirestoreException.Code.UNAUTHENTICATED
        val user = currentUser
        if (!authProblem || user == null) throw error
        user.getIdToken(true).await()
        block()
    }
