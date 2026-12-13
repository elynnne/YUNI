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
import com.acm431.yeditepekulup.data.model.Club
import com.acm431.yeditepekulup.data.model.ClubCategory
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.ClubAvatar
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.SearchField
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.SearchUtils
import com.acm431.yeditepekulup.util.sortedAlphabetically

private const val CATEGORY_ALL = "all"

/** Kulüpler: arama + kategori çipleri + 46 aktif kulüp; sağda üyelik durumu (Katıl / Bekliyor / Üye). */
@Composable
fun ClubsScreen(
    viewModel: StudentViewModel,
    onOpenClub: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val memberships by viewModel.myMemberships.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()

    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(CATEGORY_ALL) }

    val chips = listOf(ChipItem(CATEGORY_ALL, s.filterAll)) +
        ClubCategory.entries.map { ChipItem(it.key, s.categoryLabel(it)) }
    val statusByClub = remember(memberships) { memberships.orEmpty().associate { it.clubId to it.status } }
    val visibleClubs = remember(clubs, query, category, language) {
        clubs.orEmpty().filter { club ->
            (category == CATEGORY_ALL || club.category.key == category) &&
                SearchUtils.matchesQuery(
                    query,
                    club.name,
                    club.nameTr,
                    club.shortName,
                    club.description(language),
                    s.categoryLabel(club.category)
                )
        }.sortedAlphabetically(language) { it.displayName(language) }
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
                onAvatarClick = onOpenProfile,
                title = s.clubsTitle,
                subtitle = clubs?.let { s.activeClubCount(it.size) },
                titleStyle = MaterialTheme.typography.headlineMedium
            ) {
                Spacer(modifier = Modifier.height(14.dp))
                SearchField(value = query, onValueChange = { query = it }, placeholder = s.searchPlaceholder)
            }
        }
        item {
            ChipRow(items = chips, selectedKey = category, onSelect = { category = it })
        }
        when {
            clubs == null || clubs.orEmpty().isEmpty() && query.isBlank() && category == CATEGORY_ALL -> item {
                EmptyStateView(title = s.loading, message = s.clubsLoadingMessage)
            }
            visibleClubs.isEmpty() -> item {
                EmptyStateView(title = s.noClubsFoundTitle, message = s.noClubsFoundMessage)
            }
            else -> items(visibleClubs, key = { it.id }) { club ->
                ClubRow(
                    club = club,
                    status = statusByClub[club.id],
                    busy = busy.contains(StudentViewModel.clubKey(club.id)),
                    onOpen = { onOpenClub(club.id) },
                    onJoin = { viewModel.joinClub(club.id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun ClubRow(
    club: Club,
    status: RequestStatus?,
    busy: Boolean,
    onOpen: () -> Unit,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    YuniCard(modifier = modifier, onClick = onOpen, contentPadding = PaddingValues(12.dp)) {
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
            when (status) {
                RequestStatus.PENDING -> StatusBadge(text = s.pendingShort, kind = BadgeKind.PENDING)
                RequestStatus.APPROVED -> StatusBadge(text = s.memberShort, kind = BadgeKind.APPROVED)
                RequestStatus.REJECTED, null -> SmallPillButton(
                    text = s.join,
                    onClick = onJoin,
                    style = PillButtonStyle.OUTLINED,
                    enabled = !busy
                )
            }
        }
    }
}
