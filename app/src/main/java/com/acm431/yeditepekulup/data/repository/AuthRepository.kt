package com.acm431.yeditepekulup.data.repository

import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.data.model.UserRole
import com.acm431.yeditepekulup.data.seed.DemoAccounts
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.AppException
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await

/** Kayıt formundan gelen doğrulanmış veriler. */
data class RegistrationData(
    val fullName: String,
    val studentNumber: String,
    val department: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val managedClubId: String?
)

/**
 * Kayıt sonucu. Hesap ve profil her durumda oluşmuştur; doğrulama e-postası gönderilemediyse
 * [verificationError] doludur ve kullanıcıya gösterilir (sessizce yutulmaz).
 */
data class RegistrationResult(
    val email: String,
    val verificationError: AppError?
) {
    val verificationSent: Boolean get() = verificationError == null
}

class AuthRepository(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) {
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun setLanguage(language: AppLanguage) {
        auth.setLanguageCode(language.code)
    }

    fun isVerifiedOrDemo(user: FirebaseUser): Boolean =
        user.isEmailVerified || DemoAccounts.isDemo(user.email)

    /**
     * E-posta/şifre ile giriş. Demo hesaplar Firebase Auth'ta henüz yoksa (ilk sunum) otomatik oluşturulur.
     */
    suspend fun signIn(email: String, password: String): FirebaseUser {
        val normalized = Validators.normalizeEmail(email)
        return try {
            auth.signInWithEmailAndPassword(normalized, password).await().user
                ?: throw AppException(AppError.UNKNOWN)
        } catch (error: Exception) {
            val canBootstrapDemo = DemoAccounts.isDemo(normalized) &&
                password == DemoAccounts.PASSWORD &&
                (error is FirebaseAuthInvalidCredentialsException || error is FirebaseAuthInvalidUserException)
            if (!canBootstrapDemo) throw error
            try {
                auth.createUserWithEmailAndPassword(normalized, password).await().user
                    ?: throw AppException(AppError.UNKNOWN)
            } catch (collision: FirebaseAuthUserCollisionException) {
                // Hesap zaten var -> girilen şifre yanlış.
                throw error
            }
        }
    }

    /** Demo hesabın `users/{uid}` belgesi eksikse oluşturur. */
    suspend fun ensureDemoProfile(user: FirebaseUser) {
        val demo = DemoAccounts.find(user.email) ?: return
        if (userRepository.getProfile(user.uid) != null) return
        userRepository.createProfile(
            UserProfile(
                uid = user.uid,
                fullName = demo.fullName,
                email = demo.email,
                studentNumber = demo.studentNumber,
                department = demo.department,
                role = demo.role,
                managedClubId = demo.managedClubId
            ),
            registerStudentNumber = false
        )
    }

    /**
     * Yeni hesap:
     * 1. Firebase'in e-posta dili ayarlanır (doğrulama e-postası seçili dilde gider).
     * 2. Auth kullanıcısı oluşturulur, mükerrer öğrenci no kontrol edilir.
     * 3. Profil + öğrenci no indeksi tek atomik yazmada oluşturulur. Başarısız olursa Auth kullanıcısı geri silinir.
     * 4. Profil oluşturulduktan hemen sonra `user.reload()` + `sendEmailVerification()` çalıştırılır;
     *    geçici ağ hatasında 1 kez otomatik yeniden denenir, kalıcı hata [RegistrationResult.verificationError] ile döner.
     */
    suspend fun register(data: RegistrationData, language: AppLanguage): RegistrationResult {
        setLanguage(language)
        val email = Validators.normalizeEmail(data.email)
        val user = auth.createUserWithEmailAndPassword(email, data.password).await().user
            ?: throw AppException(AppError.UNKNOWN)
        try {
            if (userRepository.isStudentNumberTaken(data.studentNumber)) {
                throw AppException(AppError.STUDENT_NUMBER_TAKEN)
            }
            userRepository.createProfile(
                UserProfile(
                    uid = user.uid,
                    fullName = Validators.normalizeName(data.fullName),
                    email = email,
                    studentNumber = data.studentNumber.trim(),
                    department = data.department,
                    role = data.role,
                    managedClubId = data.managedClubId
                ),
                registerStudentNumber = true
            )
        } catch (error: Exception) {
            runCatching { user.delete().await() }
            runCatching { auth.signOut() }
            throw error
        }

        val verificationError = sendVerificationEmailReliably(user)

        // Görünen ad yalnızca e-posta şablonlarında kullanılır; başarısız olması kaydı etkilemez.
        runCatching {
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(Validators.normalizeName(data.fullName)).build()
            ).await()
        }
        return RegistrationResult(email = email, verificationError = verificationError)
    }

    /**
     * `user.reload()` + `sendEmailVerification()`; geçici ağ hatasında 1 kez yeniden dener.
     * Başarıda null, kalıcı hatada [AppError] döner.
     */
    private suspend fun sendVerificationEmailReliably(user: FirebaseUser): AppError? {
        var attempt = 0
        while (true) {
            try {
                user.reload().await()
                user.sendEmailVerification().await()
                return null
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                val transient = error is FirebaseNetworkException
                if (!transient || attempt >= VERIFICATION_RETRY_COUNT) {
                    return error.toAppError()
                }
                attempt++
                delay(VERIFICATION_RETRY_DELAY_MS)
            }
        }
    }

    /** Kullanıcıyı sunucudan yeniler; doğrulandıysa kimlik jetonunu da yeniler (kurallar email_verified görsün). */
    suspend fun reloadAndCheckVerified(): Boolean {
        val user = auth.currentUser ?: return false
        runCatching { user.reload().await() }
        val refreshed = auth.currentUser ?: return false
        val verified = isVerifiedOrDemo(refreshed)
        if (verified) {
            runCatching { refreshed.getIdToken(true).await() }
        }
        return verified
    }

    suspend fun refreshToken() {
        auth.currentUser?.getIdToken(true)?.await()
    }

    /** "Bağlantıyı Tekrar Gönder": aynı güvenilir gönderim; hata varsa fırlatılır ve kullanıcıya gösterilir. */
    suspend fun resendVerificationEmail(language: AppLanguage) {
        setLanguage(language)
        val user = auth.currentUser ?: throw AppException(AppError.UNKNOWN)
        val error = sendVerificationEmailReliably(user)
        if (error != null) throw AppException(error)
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(Validators.normalizeEmail(email)).await()
    }

    /**
     * Profil > Şifre Değiştir: mevcut şifreyle yeniden kimlik doğrulama, ardından yeni şifre.
     * Mevcut şifre yanlışsa [AppError.WRONG_CURRENT_PASSWORD] fırlatılır.
     * Demo hesapların şifresi sunum akışını bozmamak için değiştirilemez.
     */
    suspend fun changePassword(currentPassword: String, newPassword: String) {
        val user = auth.currentUser ?: throw AppException(AppError.PROFILE_NOT_FOUND)
        val email = user.email ?: throw AppException(AppError.PROFILE_NOT_FOUND)
        if (DemoAccounts.isDemo(email)) throw AppException(AppError.DEMO_PASSWORD_LOCKED)
        val credential = EmailAuthProvider.getCredential(email, currentPassword)
        try {
            user.reauthenticate(credential).await()
        } catch (error: FirebaseAuthInvalidCredentialsException) {
            throw AppException(AppError.WRONG_CURRENT_PASSWORD)
        }
        try {
            user.updatePassword(newPassword).await()
        } catch (error: FirebaseAuthWeakPasswordException) {
            throw AppException(AppError.WEAK_PASSWORD)
        }
    }

    fun signOut() {
        auth.signOut()
    }

    private companion object {
        const val VERIFICATION_RETRY_COUNT = 1
        const val VERIFICATION_RETRY_DELAY_MS = 1500L
    }
}
