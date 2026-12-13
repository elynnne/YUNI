package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.DateBadge
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.badgeKind
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

private const val FILTER_ALL = "all"

/**
 * Başvurularım: etkinlik katılım başvuruları (Tümü / Bekleyen / Onaylanan / Reddedilen).
 * Günü/saati geçmiş etkinliklerde "Tarihi Geçmiş" etiketi; tarihi geçmemiş bekleyenlerde "Geri çek".
 */
@Composable
fun MyApplicationsScreen(
    viewModel: StudentViewModel,
    onBack: () -> Unit,
    onOpenEvent: (String) -> Unit
) {
    val s = strings()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    var filter by rememberSaveable { mutableStateOf(FILTER_ALL) }
    val chips = listOf(
        ChipItem(FILTER_ALL, s.filterAll),
        ChipItem(RequestStatus.PENDING.key, s.filterPending),
        ChipItem(RequestStatus.APPROVED.key, s.filterApproved),
        ChipItem(RequestStatus.REJECTED.key, s.filterRejected)
    )
    val visible = remember(requests, filter) {
        requests.orEmpty()
            .filter { filter == FILTER_ALL || it.status.key == filter }
            .sortedByDescending { DateUtils.eventDateTimeMillis(it.eventDate, it.eventTime) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                backLabel = s.profileTitle,
                onBack = onBack,
                title = s.myApplications,
                subtitle = s.applicationCount(requests.orEmpty().size)
            )
        }
        item { ChipRow(items = chips, selectedKey = filter, onSelect = { filter = it }) }
        when {
            requests == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
            visible.isEmpty() -> item {
                EmptyStateView(title = s.noApplicationsTitle, message = s.noApplicationsMessage)
            }
            else -> items(visible, key = { it.id }) { request ->
                ApplicationRow(
                    request = request,
                    nowMillis = now,
                    busy = busy.contains(StudentViewModel.eventKey(request.eventId)),
                    onOpen = { onOpenEvent(request.eventId) },
                    onWithdraw = { viewModel.requestWithdrawEvent(request) }
                )
            }
        }
    }
}

@Composable
private fun ApplicationRow(
    request: ParticipationRequest,
    nowMillis: Long,
    busy: Boolean,
    onOpen: () -> Unit,
    onWithdraw: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val expired = DateUtils.isEventExpired(request.eventDate, request.eventTime, nowMillis)
    YuniCard(
        modifier = Modifier.padding(horizontal = 20.dp),
        onClick = onOpen,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DateBadge(date = request.eventDate, nowMillis = nowMillis)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.eventTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = DateUtils.formatDayAndTime(request.eventDate, request.eventTime, language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = s.statusLabel(request.status), kind = request.status.badgeKind())
                    if (expired) {
                        StatusBadge(text = s.expired, kind = BadgeKind.EXPIRED)
                    }
                }
            }
            if (request.status == RequestStatus.PENDING && !expired) {
                Spacer(modifier = Modifier.width(8.dp))
                SmallPillButton(
                    text = s.withdrawShort,
                    onClick = onWithdraw,
                    style = PillButtonStyle.OUTLINED,
                    enabled = !busy
                )
            }
        }
    }
}
