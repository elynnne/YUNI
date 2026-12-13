package com.acm431.yeditepekulup.ui.president

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.AppDialog

/** PresidentViewModel'deki dialog state'ini AppDialog olarak gösterir. */
@Composable
fun PresidentDialogHost(viewModel: PresidentViewModel) {
    val s = strings()
    val dialog by viewModel.dialog.collectAsStateWithLifecycle()
    val dismiss: () -> Unit = viewModel::dismissDialog

    when (val current = dialog) {
        null -> Unit
        is PresidentDialog.ConfirmDeleteEvent -> AppDialog(
            title = s.confirmDeleteEventTitle,
            message = s.confirmDeleteEventMessage(current.title),
            confirmText = s.yesDelete,
            onConfirm = { viewModel.confirmDeleteEvent(current.eventId, current.title) },
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is PresidentDialog.EventDeleted -> AppDialog(
            title = s.eventDeletedTitle,
            message = s.eventDeletedMessage(current.title),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is PresidentDialog.EventSaved -> AppDialog(
            title = s.eventSavedTitle,
            message = if (current.created) s.eventCreatedMessage(current.title) else s.eventUpdatedMessage(current.title),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        PresidentDialog.ConfirmLogout -> AppDialog(
            title = s.confirmLogoutTitle,
            message = s.confirmLogoutMessage,
            confirmText = s.yesLogout,
            onConfirm = viewModel::confirmLogout,
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is PresidentDialog.Error -> AppDialog(
            title = s.errorTitle,
            message = s.errorMessage(current.error),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
    }
}
