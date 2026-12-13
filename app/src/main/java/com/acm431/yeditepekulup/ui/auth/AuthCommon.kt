package com.acm431.yeditepekulup.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.AppDialog
import com.acm431.yeditepekulup.ui.components.BackLink
import com.acm431.yeditepekulup.ui.components.LanguageTogglePill
import com.acm431.yeditepekulup.ui.components.MascotWithWordmark
import com.acm431.yeditepekulup.ui.components.StatusBarIcons
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * Açık zeminli auth ekranlarının ortak iskeleti: kaydırılabilir, klavye ve sistem çubuğu boşluklu.
 * Açık modda koyu durum çubuğu ikonları, koyu modda açık ikonlar.
 */
@Composable
fun AuthScaffold(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAppColors.current
    StatusBarIcons(darkIcons = !colors.isDark)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.scaffoldBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        content = content
    )
}

/** Sol üstte "← Geri", sağ üstte TR | EN kapsülü ve küçük maskot. */
@Composable
fun AuthTopBar(
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    backLabel: String? = null,
    showMascot: Boolean = true
) {
    val s = strings()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            BackLink(text = backLabel ?: s.back, onClick = onBack)
        }
        Spacer(modifier = Modifier.weight(1f))
        LanguageTogglePill()
        if (showMascot) {
            Spacer(modifier = Modifier.width(10.dp))
            MascotWithWordmark(mascotSize = 40.dp, wordmarkHeight = 9.dp)
        }
    }
}

/**
 * AuthViewModel dialoglarını tek yerden gösterir.
 * [onErrorConfirm] verilirse hata dialoğunun birincil butonu "Tekrar dene" olur (açılışta ağ hatası).
 */
@Composable
fun AuthDialogHost(
    viewModel: AuthViewModel,
    onErrorConfirm: (() -> Unit)? = null,
    onErrorSecondary: (() -> Unit)? = null,
    onResetLinkAcknowledged: (() -> Unit)? = null
) {
    val s = strings()
    val dialog by viewModel.dialog.collectAsStateWithLifecycle()
    when (val current = dialog) {
        null -> Unit
        is AuthDialog.Error -> AppDialog(
            title = s.errorTitle,
            message = s.errorMessage(current.error),
            confirmText = if (onErrorConfirm != null) s.retry else s.ok,
            onConfirm = onErrorConfirm ?: viewModel::dismissDialog,
            onDismissRequest = viewModel::dismissDialog,
            dismissText = if (onErrorSecondary != null) s.logout else null,
            onDismiss = onErrorSecondary
        )
        is AuthDialog.ResetLinkSent -> AppDialog(
            title = s.linkSentTitle,
            message = s.resetSentMessage(current.email),
            confirmText = s.ok,
            onConfirm = {
                viewModel.dismissDialog()
                onResetLinkAcknowledged?.invoke()
            },
            onDismissRequest = viewModel::dismissDialog
        )
        is AuthDialog.VerificationSendFailed -> AppDialog(
            title = s.verificationFailedTitle,
            message = s.verificationFailedNotice(current.email, s.errorMessage(current.error)),
            confirmText = s.ok,
            onConfirm = viewModel::dismissDialog,
            onDismissRequest = viewModel::dismissDialog
        )
        is AuthDialog.VerificationResent -> AppDialog(
            title = s.linkSentTitle,
            message = s.verificationResentMessage(current.email),
            confirmText = s.ok,
            onConfirm = viewModel::dismissDialog,
            onDismissRequest = viewModel::dismissDialog
        )
        AuthDialog.ConfirmLogout -> AppDialog(
            title = s.confirmLogoutTitle,
            message = s.confirmLogoutMessage,
            confirmText = s.yesLogout,
            onConfirm = viewModel::confirmLogout,
            onDismissRequest = viewModel::dismissDialog,
            dismissText = s.cancel,
            onDismiss = viewModel::dismissDialog
        )
    }
}
