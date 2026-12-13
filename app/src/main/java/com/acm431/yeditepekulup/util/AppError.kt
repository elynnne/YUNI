package com.acm431.yeditepekulup.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * Kullanıcıya gösterilen hata türleri. Metinler AppStrings.errorMessage ile TR/EN çevrilir.
 */
enum class AppError {
    NETWORK,
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    STUDENT_NUMBER_TAKEN,
    PERMISSION_DENIED,
    PROFILE_NOT_FOUND,
    ROLE_MISMATCH_PRESIDENT,
    ROLE_MISMATCH_STUDENT,
    EMAIL_NOT_VERIFIED,
    CAPACITY_FULL,
    EVENT_EXPIRED,
    ALREADY_REQUESTED,
    EVENT_NOT_FOUND,
    TOO_MANY_REQUESTS,
    WRONG_CURRENT_PASSWORD,
    REQUIRES_RECENT_LOGIN,
    DEMO_PASSWORD_LOCKED,
    UNKNOWN
}

/** Uygulama içi iş kuralı ihlallerini taşıyan istisna. */
class AppException(val error: AppError) : Exception(error.name)

/**
 * Firebase / iş kuralı istisnalarını [AppError] değerine çevirir.
 * Firestore transaction içinde fırlatılan [AppException] bazen sarmalanarak döndüğü için
 * neden (cause) zinciri de taranır.
 */
fun Throwable.toAppError(): AppError {
    var current: Throwable? = this
    var depth = 0
    while (current != null && depth < 6) {
        if (current is AppException) return current.error
        current = current.cause
        depth++
    }
    return when (this) {
        is FirebaseNetworkException -> AppError.NETWORK
        is FirebaseTooManyRequestsException -> AppError.TOO_MANY_REQUESTS
        is FirebaseAuthUserCollisionException -> AppError.EMAIL_IN_USE
        is FirebaseAuthWeakPasswordException -> AppError.WEAK_PASSWORD
        is FirebaseAuthRecentLoginRequiredException -> AppError.REQUIRES_RECENT_LOGIN
        is FirebaseAuthInvalidCredentialsException -> AppError.INVALID_CREDENTIALS
        is FirebaseAuthInvalidUserException -> AppError.INVALID_CREDENTIALS
        is FirebaseFirestoreException -> when (code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.PERMISSION_DENIED
            FirebaseFirestoreException.Code.UNAVAILABLE -> AppError.NETWORK
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AppError.NETWORK
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> AppError.PERMISSION_DENIED
            FirebaseFirestoreException.Code.NOT_FOUND -> AppError.EVENT_NOT_FOUND
            else -> AppError.UNKNOWN
        }
        else -> AppError.UNKNOWN
    }
}
