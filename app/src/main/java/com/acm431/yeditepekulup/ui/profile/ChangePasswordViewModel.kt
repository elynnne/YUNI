package com.acm431.yeditepekulup.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.acm431.yeditepekulup.data.repository.AuthRepository
import com.acm431.yeditepekulup.util.AppError
import com.acm431.yeditepekulup.util.FieldError
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.toAppError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ChangePasswordField { CURRENT, NEW, CONFIRM }

/**
 * Şifre Değiştir penceresinin durumu. Şifreler yalnızca bellekte tutulur; hiçbir yere yazılmaz
 * ve pencere kapanınca/başarıdan sonra temizlenir.
 */
data class ChangePasswordState(
    val visible: Boolean = false,
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val errors: Map<ChangePasswordField, FieldError> = emptyMap(),
    val error: AppError? = null,
    val saving: Boolean = false,
    val success: Boolean = false
)

/**
 * Profil ekranındaki "Şifre Değiştir" akışı (öğrenci ve kulüp başkanı için ortak).
 * Doğrulama: mevcut şifre zorunlu, yeni şifre en az 6 karakter, tekrarı aynı ve mevcut şifreden farklı.
 * Ardından AuthRepository.changePassword: EmailAuthProvider ile yeniden kimlik doğrulama + updatePassword.
 */
class ChangePasswordViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordState())
    val state: StateFlow<ChangePasswordState> = _state.asStateFlow()

    fun open() {
        _state.value = ChangePasswordState(visible = true)
    }

    fun close() {
        if (_state.value.saving) return
        _state.value = ChangePasswordState()
    }

    fun onCurrentChange(value: String) = _state.update {
        it.copy(currentPassword = value, errors = it.errors - ChangePasswordField.CURRENT, error = null)
    }

    fun onNewChange(value: String) = _state.update {
        it.copy(newPassword = value, errors = it.errors - ChangePasswordField.NEW - ChangePasswordField.CONFIRM, error = null)
    }

    fun onConfirmChange(value: String) = _state.update {
        it.copy(confirmPassword = value, errors = it.errors - ChangePasswordField.CONFIRM, error = null)
    }

    fun submit() {
        val current = _state.value
        if (current.saving || current.success) return
        val errors = buildMap<ChangePasswordField, FieldError> {
            if (current.currentPassword.isEmpty()) put(ChangePasswordField.CURRENT, FieldError.PASSWORD_REQUIRED)
            Validators.passwordError(current.newPassword, checkLength = true)?.let { put(ChangePasswordField.NEW, it) }
            if (current.newPassword.isNotEmpty() && current.currentPassword.isNotEmpty() &&
                current.newPassword == current.currentPassword
            ) {
                put(ChangePasswordField.NEW, FieldError.PASSWORD_SAME_AS_OLD)
            }
            when {
                current.confirmPassword.isEmpty() -> put(ChangePasswordField.CONFIRM, FieldError.PASSWORD_REQUIRED)
                current.confirmPassword != current.newPassword -> put(ChangePasswordField.CONFIRM, FieldError.PASSWORD_MISMATCH)
            }
        }
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors, error = null) }
            return
        }
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                authRepository.changePassword(current.currentPassword, current.newPassword)
                _state.value = ChangePasswordState(visible = true, success = true)
            } catch (error: Exception) {
                val appError = error.toAppError()
                _state.update {
                    it.copy(
                        saving = false,
                        error = appError,
                        errors = if (appError == AppError.WRONG_CURRENT_PASSWORD) {
                            it.errors + (ChangePasswordField.CURRENT to FieldError.WRONG_CURRENT_PASSWORD)
                        } else {
                            it.errors
                        }
                    )
                }
            }
        }
    }
}
