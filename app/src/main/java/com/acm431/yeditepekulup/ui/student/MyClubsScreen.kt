package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.DashedActionCard
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.EventCard
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils
import com.acm431.yeditepekulup.util.sortedAlphabetically

/**
 * Kulüplerim: Üyeliklerim ("Ayrıl"), Bekleyenler ("Geri çek" — anında iptal), Takip (hatırlatıcı eklenen etkinlikler)
 * + kesikli "Yeni kulüp keşfet" kartı. [initialTab] rota argümanından gelir (profil kutuları / menü satırı).
 */
@Composable
fun MyClubsScreen(
    viewModel: StudentViewModel,
    initialTab: MyClubsTab,
    onBack: () -> Unit,
    onOpenClub: (String) -> Unit,
    onOpenEvent: (String) -> Unit,
    onDiscoverClubs: () -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val memberships by viewModel.myMemberships.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableStateOf(initialTab.key) }

    val approvedClubs = remember(memberships, clubMap, language) {
        memberships.orEmpty()
            .filter { it.status == RequestStatus.APPROVED }
            .mapNotNull { clubMap[it.clubId] }
            .sortedAlphabetically(language) { it.displayName(language) }
    }
    val pendingClubs = remember(memberships, clubMap, language) {
        memberships.orEmpty()
            .filter { it.status == RequestStatus.PENDING }
            .mapNotNull { clubMap[it.clubId] }
            .sortedAlphabetically(language) { it.displayName(language) }
    }
    val followedEvents = remember(events, reminders) {
        events.orEmpty().filter { reminders.contains(it.id) }.sortedBy { DateUtils.eventDateTimeMillis(it) }
    }

    val subtitle = when (tab) {
        MyClubsTab.PENDING.key -> if (pendingClubs.isEmpty()) s.noPendingSubtitle else s.pendingClubCount(pendingClubs.size)
        MyClubsTab.FOLLOWING.key -> s.followingCount(followedEvents.size)
        else -> s.memberOfCount(approvedClubs.size)
    }
    val chips = listOf(
        ChipItem(MyClubsTab.MEMBERSHIPS.key, s.tabMemberships),
        ChipItem(MyClubsTab.PENDING.key, if (pendingClubs.isEmpty()) s.tabPending else "${s.tabPending} ${pendingClubs.size}"),
        ChipItem(MyClubsTab.FOLLOWING.key, s.tabFollowing)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                backLabel = s.back,
                onBack = onBack,
                title = s.myClubsTitle,
                subtitle = subtitle
            )
        }
        item { ChipRow(items = chips, selectedKey = tab, onSelect = { tab = it }) }
        when (tab) {
            MyClubsTab.PENDING.key -> {
                if (pendingClubs.isEmpty()) {
                    item { EmptyStateView(title = s.noPendingTitle, message = s.noPendingMessage) }
                } else {
                    items(pendingClubs, key = { it.id }) { club ->
                        ClubListRow(
                            club = club,
                            actionText = s.withdrawShort,
                            actionEnabled = !busy.contains(StudentViewModel.clubKey(club.id)),
                            onAction = { viewModel.withdrawClubImmediately(club.id) },
                            onOpen = { onOpenClub(club.id) }
                        )
                    }
                }
            }
            MyClubsTab.FOLLOWING.key -> {
                if (followedEvents.isEmpty()) {
                    item { EmptyStateView(title = s.noFollowingTitle, message = s.noFollowingMessage) }
                } else {
                    items(followedEvents, key = { it.id }) { event ->
                        EventCard(
                            event = event,
                            clubName = clubMap[event.clubId]?.displayName(language) ?: event.clubName,
                            nowMillis = now,
                            onClick = { onOpenEvent(event.id) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }
            else -> {
                if (approvedClubs.isEmpty()) {
                    item { EmptyStateView(title = s.noMembershipsTitle, message = s.noMembershipsMessage) }
                } else {
                    items(approvedClubs, key = { it.id }) { club ->
                        ClubListRow(
                            club = club,
                            actionText = s.leave,
                            actionEnabled = !busy.contains(StudentViewModel.clubKey(club.id)),
                            onAction = { viewModel.requestLeaveClub(club.id) },
                            onOpen = { onOpenClub(club.id) }
                        )
                    }
                }
            }
        }
        item {
            DashedActionCard(
                title = s.discoverClubs,
                subtitle = s.discoverClubsSubtitle,
                onClick = onDiscoverClubs,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun ClubListRow(
    club: Club,
    actionText: String,
    actionEnabled: Boolean,
    onAction: () -> Unit,
    onOpen: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    YuniCard(
        modifier = Modifier.padding(horizontal = 20.dp),
        onClick = onOpen,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClubAvatar(initial = club.initial(language), logoUrl = club.logoUrl, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = club.displayName(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${s.categoryLabel(club.category)} · ${s.members(club.memberCount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SmallPillButton(
                text = actionText,
                onClick = onAction,
                style = PillButtonStyle.OUTLINED,
                enabled = actionEnabled
            )
        }
    }
}
