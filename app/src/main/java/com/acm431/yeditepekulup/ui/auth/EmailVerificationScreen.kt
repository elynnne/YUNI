package com.acm431.yeditepekulup.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.MascotWithWordmark
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SecondaryButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * E-postanı Doğrula: "Doğruladım, Devam Et" (user.reload() + isEmailVerified), "Bağlantıyı Tekrar Gönder"
 * (sendEmailVerification) ve "Çıkış yap". Demo hesaplar bu ekrana hiç yönlendirilmez.
 */
@Composable
fun EmailVerificationScreen(viewModel: AuthViewModel) {
    val s = strings()
    val colors = LocalAppColors.current
    val loading by viewModel.verifyLoading.collectAsStateWithLifecycle()
    val resendLoading by viewModel.resendLoading.collectAsStateWithLifecycle()
    val notice by viewModel.verificationNotice.collectAsStateWithLifecycle()
    val email = viewModel.currentEmail

    AuthScaffold {
        AuthTopBar(onBack = null, showMascot = false)
        Spacer(modifier = Modifier.height(16.dp))
        MascotWithWordmark(
            mascotSize = 110.dp,
            wordmarkHeight = 22.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Outlined.MarkEmailRead, contentDescription = null, tint = colors.linkText)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = s.verifyTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = email,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.linkText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        when (val current = notice) {
            is VerificationNotice.Sent -> VerificationNoticeCard(
                title = s.verificationSentTitle,
                message = s.verificationSentNotice(current.email),
                kind = BadgeKind.APPROVED
            )
            is VerificationNotice.Failed -> VerificationNoticeCard(
                title = s.verificationFailedTitle,
                message = s.verificationFailedNotice(current.email, s.errorMessage(current.error)),
                kind = BadgeKind.REJECTED
            )
            null -> Text(
                text = s.verifyMessage(email),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        PrimaryButton(
            text = s.verifiedContinue,
            onClick = viewModel::verifyAndContinue,
            loading = loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        SecondaryButton(
            text = s.resendLink,
            onClick = viewModel::resendVerification,
            loading = resendLoading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = viewModel::requestLogout,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 16.dp)
        ) {
            Text(text = s.logout, style = MaterialTheme.typography.labelLarge, color = colors.linkText)
        }
    }

    AuthDialogHost(viewModel = viewModel)
}

/** Gönderim durumu kartı: başarılıysa yeşil rozetli bilgi, başarısızsa kırmızı rozetli hata. */
@Composable
private fun VerificationNoticeCard(title: String, message: String, kind: BadgeKind) {
    val colors = LocalAppColors.current
    YuniCard(modifier = Modifier.fillMaxWidth()) {
        StatusBadge(text = title, kind = kind)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )
    }
}
