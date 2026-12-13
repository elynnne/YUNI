package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.ClubMembership
import com.acm431.yeditepekulup.data.model.ParticipationRequest
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.DashedActionCard
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.SectionHeader
import com.acm431.yeditepekulup.ui.components.StatTile
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** Panelde bekleyen isteklerin tek listede gösterimi için birleşik tip. */
private sealed interface PendingItem {
    val createdAt: Long
    val key: String

    data class Event(val request: ParticipationRequest) : PendingItem {
        override val createdAt = request.createdAtMillis
        override val key = "e_" + request.id
    }

    data class Membership(val membership: ClubMembership) : PendingItem {
        override val createdAt = membership.createdAtMillis
        override val key = "m_" + membership.id
    }
}

/**
 * Yönetici paneli: kulüp adı, sağ üstte Karanlık/Aydınlık mod düğmesi + dil kapsülü + "Profil" etiketli avatar,
 * çıkış bağlantısı; 3 gerçek zamanlı ve tıklanabilir sayaç (Bekleyen istek, Üye, Etkinlik), bekleyen istek
 * önizlemesi (hızlı Onayla/Reddet; işlenen istek anında listeden düşer), önerilen etkinlikler ("N kişi istiyor")
 * ve kesikli "Yeni etkinlik ekle" kartı.
 */
@Composable
fun PanelScreen(
    viewModel: PresidentViewModel,
    onOpenProfile: () -> Unit,
    onOpenRequests: (RequestsTab, RequestsStatusFilter) -> Unit,
    onOpenEvents: () -> Unit,
    onSeeAllSuggestions: () -> Unit,
    onAddEvent: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val club by viewModel.club.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val eventRequests by viewModel.eventRequests.collectAsStateWithLifecycle()
    val memberships by viewModel.memberships.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    val pendingItems = remember(eventRequests, memberships) {
        val eventItems = eventRequests.orEmpty().filter { it.status == RequestStatus.PENDING }.map { PendingItem.Event(it) }
        val membershipItems = memberships.orEmpty().filter { it.status == RequestStatus.PENDING }.map { PendingItem.Membership(it) }
        (eventItems + membershipItems).sortedByDescending { it.createdAt }
    }
    val pendingTab = if (pendingItems.none { it is PendingItem.Event } && pendingItems.isNotEmpty()) {
        RequestsTab.MEMBERSHIPS
    } else {
        RequestsTab.EVENT_REQUESTS
    }
    val openPending: () -> Unit = { onOpenRequests(pendingTab, RequestsStatusFilter.PENDING) }
    val clubSuggestions = remember(suggestions, profile) {
        suggestions.orEmpty().filter { it.clubId == profile?.managedClubId }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                showBrand = true,
                showThemeToggle = true,
                showLanguageToggle = true,
                avatarText = profile?.initials ?: "…",
                avatarLabel = s.profileTab,
                onAvatarClick = onOpenProfile,
                title = s.adminPanel,
                subtitle = club?.displayName(language) ?: s.loading,
                titleStyle = MaterialTheme.typography.headlineMedium
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::requestLogout)
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = colors.heroContent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = s.logout, style = MaterialTheme.typography.labelMedium, color = colors.heroContent)
                }
            }
        }
        item {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    value = pendingItems.size.toString(),
                    label = s.pendingRequestsStat,
                    modifier = Modifier.weight(1f),
                    onClick = openPending
                )
                StatTile(
                    value = (club?.memberCount ?: 0L).toString(),
                    label = s.membersStat,
                    modifier = Modifier.weight(1f),
                    onClick = { onOpenRequests(RequestsTab.MEMBERSHIPS, RequestsStatusFilter.ALL) }
                )
                StatTile(
                    value = events.orEmpty().size.toString(),
                    label = s.eventsStat,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenEvents
                )
            }
        }
        item {
            SectionHeader(
                title = s.pendingRequestsTitle,
                actionText = s.seeAll,
                onAction = openPending,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        if (pendingItems.isEmpty()) {
            item { EmptyStateView(title = s.noPendingRequestsTitle, message = s.noPendingRequestsMessage) }
        } else {
            items(pendingItems.take(3), key = { it.key }) { item ->
                when (item) {
                    is PendingItem.Event -> EventRequestCard(
                        request = item.request,
                        busy = busy.contains(PresidentViewModel.requestKey(item.request.id)),
                        nowMillis = now,
                        onApprove = { viewModel.approveEventRequest(item.request) },
                        onReject = { viewModel.rejectEventRequest(item.request) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    is PendingItem.Membership -> MembershipRequestCard(
                        membership = item.membership,
                        busy = busy.contains(PresidentViewModel.membershipKey(item.membership.id)),
                        onApprove = { viewModel.approveMembership(item.membership) },
                        onReject = { viewModel.rejectMembership(item.membership) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
        item {
            SectionHeader(
                title = s.suggestedEvents,
                actionText = s.seeAll,
                onAction = onSeeAllSuggestions,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)
            )
        }
        if (clubSuggestions.isEmpty()) {
            item { EmptyStateView(title = s.noSuggestionsForClubTitle, message = s.noSuggestionsForClubMessage) }
        } else {
            items(clubSuggestions.take(3), key = { it.id }) { suggestion ->
                YuniCard(modifier = Modifier.padding(horizontal = 20.dp), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ClubAvatar(initial = suggestion.idea.trim().take(1).uppercase(), logoUrl = "", size = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = suggestion.idea,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.peopleWant(suggestion.supportCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        StatusBadge(text = suggestion.supportCount.toString(), kind = BadgeKind.WARNING)
                    }
                }
            }
        }
        item {
            DashedActionCard(
                title = s.addNewEvent,
                subtitle = s.addNewEventSubtitle,
                onClick = onAddEvent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
    }
}
