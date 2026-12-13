package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.EventCard
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.SearchField
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.badgeKind
import com.acm431.yeditepekulup.util.DateUtils
import com.acm431.yeditepekulup.util.SearchUtils
import com.acm431.yeditepekulup.util.sortedAlphabetically

private const val FILTER_ALL = "all"
private const val FILTER_WEEK = "week"
private const val FILTER_EXPIRED = "expired"
private const val CLUB_FILTER_PREFIX = "club:"

/**
 * Yaklaşanlar: Türkçe duyarlı arama + "Tümü", "Bu hafta", "Tarihi Geçmiş" ve kulüp çipleri.
 * "Tümü": önce yaklaşanlar (artan), ardından tarihi geçmişler (yeniden eskiye) "Tarihi Geçmiş" rozetiyle.
 */
@Composable
fun UpcomingScreen(
    viewModel: StudentViewModel,
    onOpenEvent: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(FILTER_ALL) }

    val clubChips = remember(events, clubMap, language) {
        events.orEmpty()
            .map { it.clubId }
            .distinct()
            .mapNotNull { clubId -> clubMap[clubId]?.let { ChipItem(CLUB_FILTER_PREFIX + clubId, it.displayName(language)) } }
            .sortedAlphabetically(language) { it.label }
    }
    val chips = listOf(
        ChipItem(FILTER_ALL, s.filterAll),
        ChipItem(FILTER_WEEK, s.filterThisWeek),
        ChipItem(FILTER_EXPIRED, s.expired)
    ) + clubChips

    val visibleEvents = remember(events, now, filter, query, clubMap, language) {
        val all = events.orEmpty()
        val upcoming = all.filter { !DateUtils.isEventExpired(it, now) }.sortedBy { DateUtils.eventDateTimeMillis(it) }
        val expired = all.filter { DateUtils.isEventExpired(it, now) }.sortedByDescending { DateUtils.eventDateTimeMillis(it) }
        val base = when {
            filter == FILTER_WEEK -> upcoming.filter { DateUtils.isWithinThisWeek(it, now) }
            filter == FILTER_EXPIRED -> expired
            filter.startsWith(CLUB_FILTER_PREFIX) -> {
                val clubId = filter.removePrefix(CLUB_FILTER_PREFIX)
                upcoming.filter { it.clubId == clubId } + expired.filter { it.clubId == clubId }
            }
            else -> upcoming + expired
        }
        base.filter { event ->
            val club = clubMap[event.clubId]
            SearchUtils.matchesQuery(
                query,
                event.title,
                event.location,
                event.organizers,
                event.clubName,
                club?.name,
                club?.nameTr,
                club?.shortName
            )
        }
    }
    val requestByEvent = remember(requests) { requests.orEmpty().associateBy { it.eventId } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                showBrand = true,
                avatarText = profile?.initials ?: "…",
                onAvatarClick = onOpenProfile,
                title = s.upcomingTitle,
                titleStyle = MaterialTheme.typography.headlineMedium
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                SearchField(value = query, onValueChange = { query = it }, placeholder = s.searchPlaceholder)
            }
        }
        item {
            ChipRow(items = chips, selectedKey = filter, onSelect = { filter = it })
        }
        when {
            events == null -> item { LoadingView(modifier = Modifier.height(200.dp)) }
            visibleEvents.isEmpty() -> item {
                EmptyStateView(title = s.noEventsFoundTitle, message = s.noEventsFoundMessage)
            }
            else -> items(visibleEvents, key = { it.id }) { event ->
                EventCard(
                    event = event,
                    clubName = clubMap[event.clubId]?.displayName(language) ?: event.clubName,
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
    }
}
