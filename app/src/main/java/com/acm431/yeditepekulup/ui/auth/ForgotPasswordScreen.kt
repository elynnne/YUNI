package com.acm431.yeditepekulup.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * "Yeni şifre belirle": Firebase sendPasswordResetEmail ile sıfırlama bağlantısı gönderir.
 * (Figma'daki iki şifre alanı, Firebase'in güvenli sıfırlama sayfasında doldurulur.)
 */
@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val state by viewModel.forgot.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.prefillForgotEmail() }

    AuthScaffold {
        AuthTopBar(onBack = onBack, backLabel = s.backToLogin)
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = s.forgotTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = s.forgotSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.linkText
        )
        Spacer(modifier = Modifier.height(24.dp))
        YuniTextField(
            value = state.email,
            onValueChange = viewModel::onForgotEmailChange,
            label = s.schoolEmail,
            placeholder = s.emailPlaceholder,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            onImeAction = viewModel::sendPasswordReset,
            errorText = state.error?.let { s.fieldError(it) }
        )
        Spacer(modifier = Modifier.height(22.dp))
        PrimaryButton(
            text = s.sendResetLink,
            onClick = viewModel::sendPasswordReset,
            loading = state.loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
    }

    AuthDialogHost(viewModel = viewModel, onResetLinkAcknowledged = onBack)
}
