package com.acm431.yeditepekulup.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acm431.yeditepekulup.data.model.UserRole
import com.acm431.yeditepekulup.data.repository.RegistrationData
import com.acm431.yeditepekulup.data.seed.DemoAccounts
import com.acm431.yeditepekulup.data.seed.YeditepeDepartments
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.AppException
import com.acm431.yeditepekulup.util.FieldError
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Kimlik doğrulama akışının yönlendirme hedefleri. */
sealed interface AuthDestination {
    data object StudentHome : AuthDestination
    data object PresidentHome : AuthDestination
    data object VerifyEmail : AuthDestination
    data object Splash : AuthDestination
}

/** Auth ekranlarının dialog durumları (ViewModel'de tutulur). */
sealed interface AuthDialog {
    data class Error(val error: AppError) : AuthDialog
    data class ResetLinkSent(val email: String) : AuthDialog
    data class VerificationResent(val email: String) : AuthDialog
    data class VerificationSendFailed(val email: String, val error: AppError) : AuthDialog
    data object ConfirmLogout : AuthDialog
}

/** E-posta doğrulama ekranının üstünde gösterilen gönderim durumu. */
sealed interface VerificationNotice {
    data class Sent(val email: String) : VerificationNotice
    data class Failed(val email: String, val error: AppError) : VerificationNotice
}

data class SplashUiState(
    val checkingSession: Boolean = true,
    val showButtons: Boolean = false
)

enum class LoginField { EMAIL, PASSWORD }

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val errors: Map<LoginField, FieldError> = emptyMap(),
    val loading: Boolean = false
)

enum class RegisterField { NAME, STUDENT_NUMBER, DEPARTMENT, EMAIL, PASSWORD, CLUB }

data class RegisterUiState(
    val fullName: String = "",
    val studentNumber: String = "",
    val department: String? = null,
    val email: String = "",
    val password: String = "",
    val isPresident: Boolean = false,
    val clubId: String? = null,
    val errors: Map<RegisterField, FieldError> = emptyMap(),
    val loading: Boolean = false
)

data class ForgotUiState(
    val email: String = "",
    val error: FieldError? = null,
    val loading: Boolean = false
)

class AuthViewModel(private val container: AppContainer) : ViewModel() {

    private val authRepository = container.authRepository
    private val userRepository = container.userRepository
    private val preferences = container.preferences

    private val _destinations = Channel<AuthDestination>(Channel.BUFFERED)
    val destinations: Flow<AuthDestination> = _destinations.receiveAsFlow()

    private val _dialog = MutableStateFlow<AuthDialog?>(null)
    val dialog: StateFlow<AuthDialog?> = _dialog.asStateFlow()

    private val _splash = MutableStateFlow(SplashUiState())
    val splash: StateFlow<SplashUiState> = _splash.asStateFlow()

    private val _login = MutableStateFlow(LoginUiState(rememberMe = preferences.rememberMe))
    val login: StateFlow<LoginUiState> = _login.asStateFlow()

    private val _register = MutableStateFlow(RegisterUiState())
    val register: StateFlow<RegisterUiState> = _register.asStateFlow()

    private val _forgot = MutableStateFlow(ForgotUiState())
    val forgot: StateFlow<ForgotUiState> = _forgot.asStateFlow()

    private val _verifyLoading = MutableStateFlow(false)
    val verifyLoading: StateFlow<Boolean> = _verifyLoading.asStateFlow()

    private val _resendLoading = MutableStateFlow(false)
    val resendLoading: StateFlow<Boolean> = _resendLoading.asStateFlow()

    /** Kayıt / yeniden gönderim sonrasında doğrulama e-postasının durumu (null = bu oturumda gönderim yapılmadı). */
    private val _verificationNotice = MutableStateFlow<VerificationNotice?>(null)
    val verificationNotice: StateFlow<VerificationNotice?> = _verificationNotice.asStateFlow()

    private var splashAnimationPlayed = false
    private var splashJob: Job? = null

    val currentEmail: String
        get() = authRepository.currentUser?.email.orEmpty()

    fun dismissDialog() {
        _dialog.value = null
    }

    // ------------------------------------------------------------------
    // Açılış + kalıcı oturum ("Beni hatırla")
    // ------------------------------------------------------------------
    fun startSplash() {
        if (splashJob?.isActive == true) return
        splashJob = viewModelScope.launch {
            val minimumDuration = if (splashAnimationPlayed) 0L else SPLASH_MIN_DURATION_MS
            val animation = async { delay(minimumDuration) }
            _splash.value = SplashUiState(checkingSession = true, showButtons = false)

            val user = authRepository.currentUser
            if (user != null && !preferences.rememberMe) {
                // Kullanıcı son girişinde "Beni hatırla"yı kaldırmıştı: soğuk başlatmada oturumu kapat.
                authRepository.signOut()
            }

            if (authRepository.currentUser == null) {
                animation.await()
                splashAnimationPlayed = true
                _splash.value = SplashUiState(checkingSession = false, showButtons = true)
                return@launch
            }

            val destination = try {
                val verified = authRepository.reloadAndCheckVerified()
                if (!verified) AuthDestination.VerifyEmail else resolveSignedInDestination(expectedRole = null)
            } catch (error: Exception) {
                val appError = error.toAppError()
                if (appError == AppError.PROFILE_NOT_FOUND) authRepository.signOut()
                animation.await()
                splashAnimationPlayed = true
                _splash.value = SplashUiState(checkingSession = false, showButtons = authRepository.currentUser == null)
                _dialog.value = AuthDialog.Error(appError)
                return@launch
            }
            animation.await()
            splashAnimationPlayed = true
            _destinations.send(destination)
        }
    }

    /** Hata dialoğundaki "Tekrar dene" (oturum hâlâ açıkken). */
    fun retrySplash() {
        _dialog.value = null
        startSplash()
    }

    /**
     * Oturum açık kullanıcıyı doğrulama durumuna, profiline ve rolüne göre yönlendirir.
     * [expectedRole] verilirse (rol seçimi ekranından) rol uyuşmazlığında hata fırlatılır.
     */
    private suspend fun resolveSignedInDestination(expectedRole: UserRole?): AuthDestination {
        val user = authRepository.currentUser ?: throw AppException(AppError.PROFILE_NOT_FOUND)
        if (!authRepository.isVerifiedOrDemo(user)) return AuthDestination.VerifyEmail
        runCatching { authRepository.refreshToken() }
        if (DemoAccounts.isDemo(user.email)) {
            authRepository.ensureDemoProfile(user)
        }
        val profile = userRepository.getProfile(user.uid) ?: throw AppException(AppError.PROFILE_NOT_FOUND)
        if (expectedRole == UserRole.CLUB_PRESIDENT && !profile.isPresident) {
            throw AppException(AppError.ROLE_MISMATCH_PRESIDENT)
        }
        if (expectedRole == UserRole.STUDENT && profile.isPresident) {
            throw AppException(AppError.ROLE_MISMATCH_STUDENT)
        }
        container.launchSeeder()
        return if (profile.isPresident) AuthDestination.PresidentHome else AuthDestination.StudentHome
    }

    // ------------------------------------------------------------------
    // Giriş
    // ------------------------------------------------------------------
    fun onLoginEmailChange(value: String) =
        _login.update { it.copy(email = value, errors = it.errors - LoginField.EMAIL) }

    fun onLoginPasswordChange(value: String) =
        _login.update { it.copy(password = value, errors = it.errors - LoginField.PASSWORD) }

    fun onRememberMeChange(value: Boolean) = _login.update { it.copy(rememberMe = value) }

    fun fillDemoAccount(email: String) =
        _login.update { it.copy(email = email, password = DemoAccounts.PASSWORD, errors = emptyMap()) }

    fun signIn(selectedRole: UserRole) {
        val state = _login.value
        if (state.loading) return
        val errors = buildMap<LoginField, FieldError> {
            Validators.emailError(state.email)?.let { put(LoginField.EMAIL, it) }
            Validators.passwordError(state.password, checkLength = false)?.let { put(LoginField.PASSWORD, it) }
        }
        if (errors.isNotEmpty()) {
            _login.update { it.copy(errors = errors) }
            return
        }
        _login.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val user = authRepository.signIn(state.email, state.password)
                preferences.rememberMe = state.rememberMe
                val destination = if (!authRepository.isVerifiedOrDemo(user)) {
                    AuthDestination.VerifyEmail
                } else {
                    resolveSignedInDestination(expectedRole = selectedRole)
                }
                _login.update { it.copy(loading = false, password = "") }
                _destinations.send(destination)
            } catch (error: Exception) {
                val appError = error.toAppError()
                if (appError == AppError.ROLE_MISMATCH_PRESIDENT ||
                    appError == AppError.ROLE_MISMATCH_STUDENT ||
                    appError == AppError.PROFILE_NOT_FOUND
                ) {
                    authRepository.signOut()
                }
                _login.update { it.copy(loading = false) }
                _dialog.value = AuthDialog.Error(appError)
            }
        }
    }

    // ------------------------------------------------------------------
    // Kayıt
    // ------------------------------------------------------------------
    fun onRegisterNameChange(value: String) =
        _register.update { it.copy(fullName = value, errors = it.errors - RegisterField.NAME) }

    fun onRegisterStudentNumberChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(11)
        _register.update { it.copy(studentNumber = digitsOnly, errors = it.errors - RegisterField.STUDENT_NUMBER) }
    }

    fun onRegisterDepartmentChange(departmentTr: String) =
        _register.update { it.copy(department = departmentTr, errors = it.errors - RegisterField.DEPARTMENT) }

    fun onRegisterEmailChange(value: String) =
        _register.update { it.copy(email = value, errors = it.errors - RegisterField.EMAIL) }

    fun onRegisterPasswordChange(value: String) =
        _register.update { it.copy(password = value, errors = it.errors - RegisterField.PASSWORD) }

    fun onRegisterPresidentToggle(value: Boolean) = _register.update {
        it.copy(
            isPresident = value,
            clubId = if (value) it.clubId else null,
            errors = it.errors - RegisterField.CLUB
        )
    }

    fun onRegisterClubChange(clubId: String) =
        _register.update { it.copy(clubId = clubId, errors = it.errors - RegisterField.CLUB) }

    fun submitRegistration() {
        val state = _register.value
        if (state.loading) return
        val errors = buildMap<RegisterField, FieldError> {
            Validators.fullNameError(state.fullName)?.let { put(RegisterField.NAME, it) }
            Validators.studentNumberError(state.studentNumber)?.let { put(RegisterField.STUDENT_NUMBER, it) }
            if (state.department == null || !YeditepeDepartments.isKnown(state.department)) {
                put(RegisterField.DEPARTMENT, FieldError.DEPARTMENT_REQUIRED)
            }
            Validators.emailError(state.email)?.let { put(RegisterField.EMAIL, it) }
            Validators.passwordError(state.password, checkLength = true)?.let { put(RegisterField.PASSWORD, it) }
            // Kulüp başkanı kaydı: yalnızca kulüp seçimi gerekir (yetki kodu yok).
            if (state.isPresident && state.clubId == null) {
                put(RegisterField.CLUB, FieldError.CLUB_REQUIRED)
            }
        }
        if (errors.isNotEmpty()) {
            _register.update { it.copy(errors = errors) }
            return
        }
        _register.update { it.copy(loading = true) }
        viewModelScope.launch {
            try {
                val result = authRepository.register(
                    data = RegistrationData(
                        fullName = state.fullName,
                        studentNumber = state.studentNumber,
                        department = state.department.orEmpty(),
                        email = state.email,
                        password = state.password,
                        role = if (state.isPresident) UserRole.CLUB_PRESIDENT else UserRole.STUDENT,
                        managedClubId = if (state.isPresident) state.clubId else null
                    ),
                    language = preferences.language.value
                )
                // Yeni hesaplar varsayılan olarak "Beni hatırla" açık başlar.
                preferences.rememberMe = true
                _register.value = RegisterUiState()
                val sendError = result.verificationError
                if (sendError == null) {
                    _verificationNotice.value = VerificationNotice.Sent(result.email)
                } else {
                    // Hesap oluştu ama e-posta gitmedi: sessizce yutma, doğrulama ekranında göster.
                    _verificationNotice.value = VerificationNotice.Failed(result.email, sendError)
                    _dialog.value = AuthDialog.VerificationSendFailed(result.email, sendError)
                }
                _destinations.send(AuthDestination.VerifyEmail)
            } catch (error: Exception) {
                _register.update { it.copy(loading = false) }
                _dialog.value = AuthDialog.Error(error.toAppError())
            }
        }
    }

    // ------------------------------------------------------------------
    // E-posta doğrulama
    // ------------------------------------------------------------------
    fun verifyAndContinue() {
        if (_verifyLoading.value) return
        _verifyLoading.value = true
        viewModelScope.launch {
            try {
                val verified = authRepository.reloadAndCheckVerified()
                if (!verified) {
                    _dialog.value = AuthDialog.Error(AppError.EMAIL_NOT_VERIFIED)
                } else {
                    _destinations.send(resolveSignedInDestination(expectedRole = null))
                }
            } catch (error: Exception) {
                _dialog.value = AuthDialog.Error(error.toAppError())
            } finally {
                _verifyLoading.value = false
            }
        }
    }

    fun resendVerification() {
        if (_resendLoading.value) return
        _resendLoading.value = true
        viewModelScope.launch {
            val email = currentEmail
            try {
                authRepository.resendVerificationEmail(preferences.language.value)
                _verificationNotice.value = VerificationNotice.Sent(email)
                _dialog.value = AuthDialog.VerificationResent(email)
            } catch (error: Exception) {
                val appError = error.toAppError()
                _verificationNotice.value = VerificationNotice.Failed(email, appError)
                _dialog.value = AuthDialog.VerificationSendFailed(email, appError)
            } finally {
                _resendLoading.value = false
            }
        }
    }

    fun requestLogout() {
        _dialog.value = AuthDialog.ConfirmLogout
    }

    fun confirmLogout() {
        _dialog.value = null
        authRepository.signOut()
        onLoggedOut()
        viewModelScope.launch { _destinations.send(AuthDestination.Splash) }
    }

    /** Çıkış sonrası formları sıfırlar; açılış animasyonu tekrar uzun beklenmez. */
    fun onLoggedOut() {
        splashAnimationPlayed = true
        _login.value = LoginUiState(rememberMe = preferences.rememberMe)
        _register.value = RegisterUiState()
        _forgot.value = ForgotUiState()
        _verificationNotice.value = null
        _splash.value = SplashUiState(checkingSession = false, showButtons = true)
    }

    // ------------------------------------------------------------------
    // Şifremi unuttum
    // ------------------------------------------------------------------
    fun onForgotEmailChange(value: String) = _forgot.update { it.copy(email = value, error = null) }

    fun prefillForgotEmail() {
        if (_forgot.value.email.isBlank()) {
            _forgot.update { it.copy(email = _login.value.email) }
        }
    }

    fun sendPasswordReset() {
        val state = _forgot.value
        if (state.loading) return
        val error = Validators.emailError(state.email)
        if (error != null) {
            _forgot.update { it.copy(error = error) }
            return
        }
        _forgot.update { it.copy(loading = true) }
        authRepository.setLanguage(preferences.language.value)
        viewModelScope.launch {
            try {
                authRepository.sendPasswordReset(state.email)
                _forgot.update { it.copy(loading = false) }
                _dialog.value = AuthDialog.ResetLinkSent(Validators.normalizeEmail(state.email))
            } catch (error: Exception) {
                _forgot.update { it.copy(loading = false) }
                _dialog.value = AuthDialog.Error(error.toAppError())
            }
        }
    }

    companion object {
        const val SPLASH_MIN_DURATION_MS = 1500L
    }
}
