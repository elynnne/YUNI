package com.acm431.yeditepekulup.ui.student

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.AppDialog

/** StudentViewModel'deki dialog state'ini tek merkezden AppDialog olarak gösterir. */
@Composable
fun StudentDialogHost(viewModel: StudentViewModel) {
    val s = strings()
    val language = LocalAppLanguage.current
    val dialog by viewModel.dialog.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()

    fun clubName(clubId: String): String = clubMap[clubId]?.displayName(language) ?: clubId
    val dismiss: () -> Unit = viewModel::dismissDialog

    when (val current = dialog) {
        null -> Unit
        is StudentDialog.ClubJoinSent -> AppDialog(
            title = s.joinRequestSentTitle,
            message = s.clubJoinSentMessage(clubName(current.clubId)),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is StudentDialog.ConfirmWithdrawClub -> AppDialog(
            title = s.confirmWithdrawTitle,
            message = s.confirmWithdrawClubMessage(clubName(current.clubId)),
            confirmText = s.yesWithdraw,
            onConfirm = { viewModel.confirmWithdrawClub(current.clubId) },
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is StudentDialog.ClubWithdrawn -> AppDialog(
            title = if (current.fromPendingList) s.pendingWithdrawnTitle else s.withdrawnTitle,
            message = s.clubWithdrawnMessage(clubName(current.clubId)),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is StudentDialog.ConfirmLeaveClub -> AppDialog(
            title = s.confirmLeaveTitle,
            message = s.confirmLeaveMessage(clubName(current.clubId)),
            confirmText = s.yesLeave,
            onConfirm = { viewModel.confirmLeaveClub(current.clubId) },
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is StudentDialog.LeftClub -> AppDialog(
            title = s.leftClubTitle,
            message = s.leftClubMessage(clubName(current.clubId)),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is StudentDialog.AcceptedToClub -> AppDialog(
            title = s.acceptedTitle,
            message = s.acceptedMessage(clubName(current.clubId)),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is StudentDialog.EventJoinSent -> AppDialog(
            title = s.joinRequestSentTitle,
            message = s.eventJoinSentMessage(current.eventTitle),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        is StudentDialog.ConfirmWithdrawEvent -> AppDialog(
            title = s.confirmWithdrawTitle,
            message = s.confirmWithdrawEventMessage(current.eventTitle),
            confirmText = s.yesWithdraw,
            onConfirm = { viewModel.confirmWithdrawEvent(current.requestId) },
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is StudentDialog.EventWithdrawn -> AppDialog(
            title = s.withdrawnTitle,
            message = s.eventWithdrawnMessage(current.eventTitle),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        StudentDialog.SuggestionSent -> AppDialog(
            title = s.suggestionSentTitle,
            message = s.suggestionSentMessage,
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
        StudentDialog.ConfirmLogout -> AppDialog(
            title = s.confirmLogoutTitle,
            message = s.confirmLogoutMessage,
            confirmText = s.yesLogout,
            onConfirm = viewModel::confirmLogout,
            onDismissRequest = dismiss,
            dismissText = s.cancel,
            onDismiss = dismiss
        )
        is StudentDialog.Error -> AppDialog(
            title = s.errorTitle,
            message = s.errorMessage(current.error),
            confirmText = s.ok,
            onConfirm = dismiss,
            onDismissRequest = dismiss
        )
    }
}
