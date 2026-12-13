package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader

/**
 * İstekler: "Etkinlik İstekleri" ve "Kulüp Üyelikleri" sekmeleri + durum filtresi
 * (Bekleyen, Tümü, Onaylanan, Reddedilen). Sekme ve filtre ViewModel'de tutulur; böylece profildeki
 * "Bekleyen" / "Üye" kutuları ekranı doğrudan ilgili sekmeyle açar. Listeler gerçek zamanlıdır:
 * yeni başvurular anında eklenir, Onayla/Reddet'e basılan istek "Bekleyen" listesinden hemen düşer.
 */
@Composable
fun RequestsScreen(
    viewModel: PresidentViewModel,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val club by viewModel.club.collectAsStateWithLifecycle()
    val eventRequests by viewModel.eventRequests.collectAsStateWithLifecycle()
    val memberships by viewModel.memberships.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()
    val tab by viewModel.requestsTab.collectAsStateWithLifecycle()
    val statusFilter by viewModel.requestsStatusFilter.collectAsStateWithLifecycle()

    val tabs = listOf(
        ChipItem(RequestsTab.EVENT_REQUESTS.name, s.tabEventRequests),
        ChipItem(RequestsTab.MEMBERSHIPS.name, s.tabClubMemberships)
    )
    val statusChips = listOf(
        ChipItem(RequestsStatusFilter.PENDING.name, s.filterPending),
        ChipItem(RequestsStatusFilter.ALL.name, s.filterAll),
        ChipItem(RequestsStatusFilter.APPROVED.name, s.filterApproved),
        ChipItem(RequestsStatusFilter.REJECTED.name, s.filterRejected)
    )
    val visibleEventRequests = remember(eventRequests, statusFilter) {
        eventRequests.orEmpty().filter { statusFilter.matches(it.status) }
    }
    val visibleMemberships = remember(memberships, statusFilter) {
        memberships.orEmpty().filter { statusFilter.matches(it.status) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                showBrand = true,
                avatarText = profile?.initials ?: "…",
                avatarLabel = s.profileTab,
                onAvatarClick = onOpenProfile,
                title = s.requestsTitle,
                subtitle = club?.displayName(language)
            )
        }
        item {
            ChipRow(
                items = tabs,
                selectedKey = tab.name,
                onSelect = { key -> viewModel.selectRequestsTab(RequestsTab.valueOf(key)) }
            )
        }
        item {
            ChipRow(
                items = statusChips,
                selectedKey = statusFilter.name,
                onSelect = { key -> viewModel.selectRequestsStatusFilter(RequestsStatusFilter.valueOf(key)) }
            )
        }
        if (tab == RequestsTab.EVENT_REQUESTS) {
            when {
                eventRequests == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
                visibleEventRequests.isEmpty() -> item {
                    EmptyStateView(title = s.noRequestsTitle, message = s.noRequestsMessage)
                }
                else -> items(visibleEventRequests, key = { it.id }) { request ->
                    EventRequestCard(
                        request = request,
                        busy = busy.contains(PresidentViewModel.requestKey(request.id)),
                        nowMillis = now,
                        onApprove = { viewModel.approveEventRequest(request) },
                        onReject = { viewModel.rejectEventRequest(request) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        } else {
            when {
                memberships == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
                visibleMemberships.isEmpty() -> item {
                    EmptyStateView(title = s.noRequestsTitle, message = s.noRequestsMessage)
                }
                else -> items(visibleMemberships, key = { it.id }) { membership ->
                    MembershipRequestCard(
                        membership = membership,
                        busy = busy.contains(PresidentViewModel.membershipKey(membership.id)),
                        onApprove = { viewModel.approveMembership(membership) },
                        onReject = { viewModel.rejectMembership(membership) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }
    }
}

/** Filtrenin verilen durumu kapsayıp kapsamadığı. */
private fun RequestsStatusFilter.matches(status: RequestStatus): Boolean = when (this) {
    RequestsStatusFilter.ALL -> true
    RequestsStatusFilter.PENDING -> status == RequestStatus.PENDING
    RequestsStatusFilter.APPROVED -> status == RequestStatus.APPROVED
    RequestsStatusFilter.REJECTED -> status == RequestStatus.REJECTED
}
