package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.DashedInfoBox
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.EventCard
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SecondaryButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.badgeKind
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Kulüp detayı: üyelik durumuna göre "Kulübe katıl" / "Onay bekliyor + İsteği geri çek" /
 * "Üyesin + Kulüpten ayrıl" / "İstek reddedildi + Yeniden katıl"; Hakkında ve sıralanabilir Etkinlikler.
 */
@Composable
fun ClubDetailScreen(
    viewModel: StudentViewModel,
    clubId: String,
    onBack: () -> Unit,
    onOpenEvent: (String) -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val memberships by viewModel.myMemberships.collectAsStateWithLifecycle()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    var newestFirst by rememberSaveable { mutableStateOf(true) }

    if (clubs == null) {
        LoadingView()
        return
    }
    val club = clubMap[clubId]
    if (club == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            YuniHeroHeader(backLabel = s.navClubs, onBack = onBack, title = s.clubNotFound)
            EmptyStateView(title = s.clubNotFound, message = s.noClubsFoundMessage)
        }
        return
    }

    val membership = memberships.orEmpty().firstOrNull { it.clubId == clubId }
    val clubEvents = remember(events, clubId, newestFirst) {
        val list = events.orEmpty().filter { it.clubId == clubId }
        if (newestFirst) list.sortedByDescending { DateUtils.eventDateTimeMillis(it) }
        else list.sortedBy { DateUtils.eventDateTimeMillis(it) }
    }
    val requestByEvent = remember(requests) { requests.orEmpty().associateBy { it.eventId } }
    val isBusy = busy.contains(StudentViewModel.clubKey(clubId))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            YuniHeroHeader(backLabel = s.navClubs, onBack = onBack) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ClubAvatar(initial = club.initial(language), logoUrl = club.logoUrl, size = 64.dp, onHero = true)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = club.displayName(language),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.heroContent
                        )
                        Text(
                            text = "${s.categoryLabel(club.category)} · ${s.members(club.memberCount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.heroContentSecondary
                        )
                        if (membership?.status == RequestStatus.PENDING) {
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusBadge(text = s.awaitingApproval, kind = BadgeKind.PENDING)
                        }
                    }
                }
            }
        }
        item {
            MembershipActions(
                membership = membership,
                busy = isBusy,
                onJoin = { viewModel.joinClub(clubId) },
                onWithdraw = { viewModel.requestWithdrawClub(clubId) },
                onLeave = { viewModel.requestLeaveClub(clubId) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(text = s.about, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = club.description(language), style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            }
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.eventsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Switch) { newestFirst = !newestFirst }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapVert,
                        contentDescription = null,
                        tint = colors.linkText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (newestFirst) s.sortNewestFirst else s.sortOldestFirst,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.linkText
                    )
                }
            }
        }
        if (clubEvents.isEmpty()) {
            item { EmptyStateView(title = s.noClubEventsTitle, message = s.noClubEventsMessage) }
        } else {
            items(clubEvents, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    clubName = club.displayName(language),
                    nowMillis = now,
                    onClick = { onOpenEvent(event.id) },
                    showClubName = false,
                    modifier = Modifier.padding(horizontal = 20.dp),
                    extraBadges = {
                        requestByEvent[event.id]?.let { request ->
                            StatusBadge(text = s.statusLabel(request.status), kind = request.status.badgeKind())
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MembershipActions(
    membership: ClubMembership?,
    busy: Boolean,
    onJoin: () -> Unit,
    onWithdraw: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val colors = LocalAppColors.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when (membership?.status) {
            null -> PrimaryButton(
                text = s.joinClub,
                onClick = onJoin,
                loading = busy,
                modifier = Modifier.fillMaxWidth()
            )
            RequestStatus.PENDING -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(colors.chipUnselectedBackground)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = s.requestSent,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.chipUnselectedText,
                        textAlign = TextAlign.Center
                    )
                }
                SecondaryButton(
                    text = s.withdrawRequest,
                    onClick = onWithdraw,
                    loading = busy,
                    modifier = Modifier.fillMaxWidth()
                )
                DashedInfoBox(text = s.pendingInfo)
            }
            RequestStatus.APPROVED -> {
                StatusBadge(text = s.youAreMember, kind = BadgeKind.APPROVED)
                SecondaryButton(
                    text = s.leaveClub,
                    onClick = onLeave,
                    loading = busy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            RequestStatus.REJECTED -> {
                StatusBadge(text = s.requestRejected, kind = BadgeKind.REJECTED)
                PrimaryButton(
                    text = s.rejoin,
                    onClick = onJoin,
                    loading = busy,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
