package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.DashedActionCard
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.EventCard
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Kulübün etkinlikleri: önce yaklaşanlar, sonra tarihi geçmişler ("Tarihi Geçmiş" rozetiyle);
 * her kartta "Düzenle" ve onaylı "Sil". Tarihi geçmiş etkinlik düzenlenemez.
 */
@Composable
fun PresidentEventsScreen(
    viewModel: PresidentViewModel,
    onOpenProfile: () -> Unit,
    onCreateEvent: () -> Unit,
    onEditEvent: (String) -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val club by viewModel.club.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val now by viewModel.now.collectAsStateWithLifecycle()

    val ordered = remember(events, now) {
        val all = events.orEmpty()
        val upcoming = all.filter { !DateUtils.isEventExpired(it, now) }.sortedBy { DateUtils.eventDateTimeMillis(it) }
        val expired = all.filter { DateUtils.isEventExpired(it, now) }.sortedByDescending { DateUtils.eventDateTimeMillis(it) }
        upcoming + expired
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
                title = s.clubEventsTitle,
                subtitle = club?.displayName(language)
            )
        }
        item {
            DashedActionCard(
                title = s.addNewEvent,
                subtitle = s.addNewEventSubtitle,
                onClick = onCreateEvent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )
        }
        when {
            events == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
            ordered.isEmpty() -> item {
                EmptyStateView(title = s.noPresidentEventsTitle, message = s.noPresidentEventsMessage)
            }
            else -> items(ordered, key = { it.id }) { event ->
                val expired = DateUtils.isEventExpired(event, now)
                val isBusy = busy.contains(PresidentViewModel.eventKey(event.id))
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    EventCard(
                        event = event,
                        clubName = club?.displayName(language) ?: event.clubName,
                        nowMillis = now,
                        onClick = { if (!expired) onEditEvent(event.id) },
                        showClubName = false,
                        extraBadges = {
                            StatusBadge(
                                text = s.capacityValue(event.approvedCount, event.capacity),
                                kind = BadgeKind.NEUTRAL
                            )
                        },
                        trailing = {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!expired) {
                                    SmallPillButton(
                                        text = s.edit,
                                        onClick = { onEditEvent(event.id) },
                                        style = PillButtonStyle.OUTLINED,
                                        enabled = !isBusy
                                    )
                                }
                                SmallPillButton(
                                    text = s.delete,
                                    onClick = { viewModel.requestDeleteEvent(event) },
                                    style = PillButtonStyle.DANGER,
                                    enabled = !isBusy
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}
