package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.data.model.EventComment
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.AppDialog
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.CapacityBar
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.InfoTile
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SecondaryButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Etkinlik detayı: kulüp rozeti + başlık, Tarih/Yer kutuları, açıklama, kontenjan çubuğu,
 * katılım durumu (Katıl / Onay Bekliyor + geri çek / Onaylandı / Reddedildi + yeniden başvur),
 * "Tarihi Geçmiş" durumunda pasif "Etkinlik Tarihi Geçti" butonu, "Hatırlat" ve yorumlar.
 */
@Composable
fun EventDetailScreen(
    studentViewModel: StudentViewModel,
    container: AppContainer,
    eventId: String,
    onBack: () -> Unit,
    onOpenClub: (String) -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val detailViewModel: EventDetailViewModel = viewModel(key = "event_detail_$eventId") {
        EventDetailViewModel(container, eventId)
    }

    val events by studentViewModel.events.collectAsStateWithLifecycle()
    val clubMap by studentViewModel.clubMap.collectAsStateWithLifecycle()
    val requests by studentViewModel.myRequests.collectAsStateWithLifecycle()
    val reminders by studentViewModel.reminders.collectAsStateWithLifecycle()
    val busy by studentViewModel.busy.collectAsStateWithLifecycle()
    val now by studentViewModel.now.collectAsStateWithLifecycle()
    val profile by studentViewModel.profile.collectAsStateWithLifecycle()

    val comments by detailViewModel.comments.collectAsStateWithLifecycle()
    val commentText by detailViewModel.commentText.collectAsStateWithLifecycle()
    val commentError by detailViewModel.commentError.collectAsStateWithLifecycle()
    val sending by detailViewModel.sending.collectAsStateWithLifecycle()
    val deleting by detailViewModel.deleting.collectAsStateWithLifecycle()
    val detailError by detailViewModel.error.collectAsStateWithLifecycle()

    val event = events?.firstOrNull { it.id == eventId }

    if (events == null) {
        LoadingView()
        return
    }
    if (event == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            YuniHeroHeader(backLabel = s.navUpcoming, onBack = onBack, title = s.eventNotFound)
            EmptyStateView(title = s.eventNotFound, message = s.eventNotFoundMessage)
        }
        return
    }

    val club = clubMap[event.clubId]
    val clubName = club?.displayName(language) ?: event.clubName
    val expired = DateUtils.isEventExpired(event, now)
    val request = requests.orEmpty().firstOrNull { it.eventId == event.id }
    val reminderOn = reminders.contains(event.id)
    val isBusy = busy.contains(StudentViewModel.eventKey(event.id))

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            YuniHeroHeader(backLabel = s.navUpcoming, onBack = onBack) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = clubName,
                        kind = BadgeKind.ON_HERO,
                        modifier = Modifier.clickable(role = Role.Button) { onOpenClub(event.clubId) }
                    )
                    if (expired) {
                        StatusBadge(text = s.expired, kind = BadgeKind.EXPIRED)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.heroContent
                )
            }
        }
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoTile(
                    label = s.dateLabel,
                    value = DateUtils.formatFullDate(event.date, event.startTime, language) +
                        if (event.endTime.isNotBlank() && event.endTime != event.startTime) "–${event.endTime}" else "",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                InfoTile(
                    label = s.locationLabel,
                    value = event.location,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = event.description(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textPrimary
                )
                if (event.organizers.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${s.organizersLabel}: ${event.organizers}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = s.capacityLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = s.capacityValue(event.approvedCount, event.capacity),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                CapacityBar(approved = event.approvedCount, capacity = event.capacity)
                if (!expired && event.isAlmostFull) {
                    Spacer(modifier = Modifier.height(8.dp))
                    StatusBadge(text = s.almostFull, kind = BadgeKind.WARNING)
                }
            }
        }
        item {
            ParticipationSection(
                event = event,
                request = request,
                expired = expired,
                busy = isBusy,
                reminderOn = reminderOn,
                onJoin = { studentViewModel.joinEvent(event) },
                onWithdraw = { pending -> studentViewModel.requestWithdrawEvent(pending) },
                onToggleReminder = { studentViewModel.toggleReminder(event.id) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        item {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = s.comments,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (comments.orEmpty().isEmpty()) s.noCommentsYet else s.commentCount(comments.orEmpty().size),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.linkText
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Top) {
                    YuniTextField(
                        value = commentText,
                        onValueChange = detailViewModel::onCommentChange,
                        label = "",
                        placeholder = s.writeComment,
                        singleLine = false,
                        minLines = 1,
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Default,
                        errorText = commentError?.let { s.fieldError(it) },
                        supportingText = if (commentText.isNotEmpty()) "${commentText.length}/500" else null,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        if (sending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(onClick = { detailViewModel.sendComment(profile?.fullName) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Send,
                                    contentDescription = s.send,
                                    tint = colors.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
        when {
            comments == null -> item { LoadingView(modifier = Modifier.height(100.dp)) }
            else -> items(comments.orEmpty(), key = { it.id }) { comment ->
                CommentRow(
                    comment = comment,
                    isMine = detailViewModel.isMine(comment),
                    deleting = deleting.contains(comment.id),
                    onDelete = { detailViewModel.deleteComment(comment.id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }

    detailError?.let { error ->
        AppDialog(
            title = s.errorTitle,
            message = s.errorMessage(error),
            confirmText = s.ok,
            onConfirm = detailViewModel::dismissError,
            onDismissRequest = detailViewModel::dismissError
        )
    }
}

@Composable
private fun ParticipationSection(
    event: ClubEvent,
    request: ParticipationRequest?,
    expired: Boolean,
    busy: Boolean,
    reminderOn: Boolean,
    onJoin: () -> Unit,
    onWithdraw: (ParticipationRequest) -> Unit,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (request != null) {
            val (label, kind) = when (request.status) {
                RequestStatus.PENDING -> s.statusPendingApproval to BadgeKind.PENDING
                RequestStatus.APPROVED -> s.statusAttendanceApproved to BadgeKind.APPROVED
                RequestStatus.REJECTED -> s.statusRequestRejected to BadgeKind.REJECTED
            }
            StatusBadge(text = label, kind = kind)
        }
        if (expired) {
            // Tarihi geçmiş etkinlik: katılım butonu pasif, bekleyen istek geri çekilemez.
            PrimaryButton(
                text = s.eventPassed,
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                when (request?.status) {
                    null, RequestStatus.REJECTED -> PrimaryButton(
                        text = when {
                            event.isFull -> s.capacityFullButton
                            request?.status == RequestStatus.REJECTED -> s.reapply
                            else -> s.attend
                        },
                        onClick = onJoin,
                        enabled = !event.isFull,
                        loading = busy,
                        modifier = Modifier.weight(1f)
                    )
                    RequestStatus.PENDING -> SecondaryButton(
                        text = s.withdrawRequest,
                        onClick = { request?.let(onWithdraw) },
                        loading = busy,
                        modifier = Modifier.weight(1f)
                    )
                    RequestStatus.APPROVED -> Spacer(modifier = Modifier.weight(1f))
                }
                ReminderToggle(enabled = reminderOn, onToggle = onToggleReminder)
            }
        }
    }
}

/** "Hatırlat" kapsülü (cihazda kullanıcıya özel kayıt). */
@Composable
private fun ReminderToggle(enabled: Boolean, onToggle: () -> Unit) {
    val s = strings()
    val colors = LocalAppColors.current
    val accent = if (colors.isDark) colors.secondary else colors.primary
    Row(
        modifier = Modifier
            .heightIn(min = 50.dp)
            .clip(CircleShape)
            .background(if (enabled) colors.primary else colors.cardBackground)
            .border(1.5.dp, if (enabled) colors.primary else accent, CircleShape)
            .clickable(role = Role.Switch, onClick = onToggle)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (enabled) Icons.Outlined.NotificationsActive else Icons.Outlined.Notifications,
            contentDescription = null,
            tint = if (enabled) colors.onPrimary else accent,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (enabled) s.reminderOn else s.remind,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) colors.onPrimary else accent
        )
    }
}

@Composable
private fun CommentRow(
    comment: EventComment,
    isMine: Boolean,
    deleting: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val colors = LocalAppColors.current
    YuniCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isMine) "${comment.authorName} (${s.you})" else comment.authorName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            if (isMine) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !deleting, role = Role.Button, onClick = onDelete)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = colors.linkText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = s.delete, style = MaterialTheme.typography.labelMedium, color = colors.linkText)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = comment.text, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
    }
}
