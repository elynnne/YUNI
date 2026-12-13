package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.DashedActionCard
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.EventCard
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.SectionHeader
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.badgeKind
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils
import com.acm431.yeditepekulup.util.sortedAlphabetically

/**
 * Ana sayfa: mor karşılama bandı ("Bu hafta kampüste N etkinlik var." — yalnızca tarihi geçmemiş etkinlikler),
 * Yaklaşanlar (ilk 3 aktif etkinlik), Kulüplerim (yalnızca onaylı üyelikler) ve kesikli "Etkinlik öner" kartı.
 */
@Composable
fun HomeScreen(
    viewModel: StudentViewModel,
    onOpenEvent: (String) -> Unit,
    onOpenClub: (String) -> Unit,
    onSeeAllUpcoming: () -> Unit,
    onOpenMyClubs: () -> Unit,
    onSuggest: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()
    val memberships by viewModel.myMemberships.collectAsStateWithLifecycle()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    val upcoming = remember(events, now) {
        events.orEmpty()
            .filter { !DateUtils.isEventExpired(it, now) }
            .sortedBy { DateUtils.eventDateTimeMillis(it) }
    }
    val thisWeekCount = remember(upcoming, now) { upcoming.count { DateUtils.isWithinThisWeek(it, now) } }
    val myClubs = remember(memberships, clubMap, language) {
        memberships.orEmpty()
            .filter { it.status == RequestStatus.APPROVED }
            .mapNotNull { clubMap[it.clubId] }
            .sortedAlphabetically(language) { it.displayName(language) }
    }
    val requestByEvent = remember(requests) { requests.orEmpty().associateBy { it.eventId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                showThemeToggle = true,
                showBrand = true,
                avatarText = profile?.initials ?: "…",
                onAvatarClick = onOpenProfile,
                title = s.homeHeroTitle,
                subtitle = s.eventsThisWeek(thisWeekCount),
                titleStyle = MaterialTheme.typography.headlineLarge
            )
        }
        item {
            SectionHeader(
                title = s.upcomingTitle,
                actionText = s.seeAll,
                onAction = onSeeAllUpcoming,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
        when {
            events == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
            upcoming.isEmpty() -> item {
                EmptyStateView(title = s.noUpcomingTitle, message = s.noUpcomingMessage)
            }
            else -> items(upcoming.take(3), key = { it.id }) { event ->
                val clubName = clubMap[event.clubId]?.displayName(language) ?: event.clubName
                EventCard(
                    event = event,
                    clubName = clubName,
                    nowMillis = now,
                    onClick = { onOpenEvent(event.id) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                    extraBadges = {
                        requestByEvent[event.id]?.let { request ->
                            StatusBadge(text = s.statusLabel(request.status), kind = request.status.badgeKind())
                        }
                    }
                )
            }
        }
        item {
            SectionHeader(
                title = s.myClubsTitle,
                actionText = s.seeAll,
                onAction = onOpenMyClubs,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)
            )
        }
        item {
            if (myClubs.isEmpty()) {
                EmptyStateView(title = s.noMyClubsTitle, message = s.noMyClubsMessage)
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(myClubs, key = { it.id }) { club ->
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) { onOpenClub(club.id) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ClubAvatar(initial = club.initial(language), logoUrl = club.logoUrl, size = 56.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = club.displayName(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        item {
            DashedActionCard(
                title = s.suggestEventTitle,
                subtitle = s.suggestEventSubtitle,
                onClick = onSuggest,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
    }
}
