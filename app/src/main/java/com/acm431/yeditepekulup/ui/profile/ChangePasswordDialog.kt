package com.acm431.yeditepekulup.ui.profile

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.AppDialog
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.AppError

/**
 * "Şifre Değiştir" penceresi: Mevcut Şifre, Yeni Şifre (en az 6 karakter), Yeni Şifre (Tekrar).
 * Başarıda aynı pencere "Şifren başarıyla güncellendi" bilgisini gösterir.
 */
@Composable
fun ChangePasswordDialog(viewModel: ChangePasswordViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (!state.visible) return
    val s = strings()
    val colors = LocalAppColors.current

    if (state.success) {
        AppDialog(
            title = s.passwordChangedTitle,
            message = s.passwordChangedMessage,
            confirmText = s.ok,
            onConfirm = viewModel::close,
            onDismissRequest = viewModel::close
        )
        return
    }

    AppDialog(
        title = s.changePassword,
        message = s.changePasswordSubtitle,
        confirmText = s.updatePassword,
        onConfirm = viewModel::submit,
        onDismissRequest = viewModel::close,
        dismissText = s.cancel,
        confirmLoading = state.saving
    ) {
        YuniTextField(
            value = state.currentPassword,
            onValueChange = viewModel::onCurrentChange,
            label = s.currentPassword,
            placeholder = s.currentPasswordPlaceholder,
            errorText = state.errors[ChangePasswordField.CURRENT]?.let { s.fieldError(it) },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        YuniTextField(
            value = state.newPassword,
            onValueChange = viewModel::onNewChange,
            label = s.newPassword,
            placeholder = s.newPasswordPlaceholder,
            errorText = state.errors[ChangePasswordField.NEW]?.let { s.fieldError(it) },
            keyboardType = KeyboardType.Password,
            isPassword = true,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        YuniTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmChange,
            label = s.newPasswordRepeat,
            placeholder = s.newPasswordRepeatPlaceholder,
            errorText = state.errors[ChangePasswordField.CONFIRM]?.let { s.fieldError(it) },
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
            enabled = !state.saving,
            onImeAction = viewModel::submit,
            modifier = Modifier.fillMaxWidth()
        )
        val generalError = state.error
        if (generalError != null && generalError != AppError.WRONG_CURRENT_PASSWORD) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = s.errorMessage(generalError),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = if (colors.isDark) colors.textPrimary else colors.rejectedBackground
            )
        }
    }
}
