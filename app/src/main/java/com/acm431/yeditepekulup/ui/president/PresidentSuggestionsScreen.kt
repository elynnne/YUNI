package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.data.seed.SeedClubs
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.ChipItem
import com.acm431.yeditepekulup.ui.components.ChipRow
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

private const val FILTER_MY_CLUB = "my_club"
private const val FILTER_ALL = "all"

/** Öneriler: tüm öneriler destek sayısına göre (Kulübüm / Tümü filtresiyle). */
@Composable
fun PresidentSuggestionsScreen(
    viewModel: PresidentViewModel,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    var filter by rememberSaveable { mutableStateOf(FILTER_MY_CLUB) }
    val chips = listOf(ChipItem(FILTER_MY_CLUB, s.filterMyClub), ChipItem(FILTER_ALL, s.filterAll))
    val visible = remember(suggestions, filter, profile) {
        suggestions.orEmpty()
            .filter { filter == FILTER_ALL || it.clubId == profile?.managedClubId }
            .sortedWith(compareByDescending<Suggestion> { it.supportCount }.thenByDescending { it.createdAtMillis })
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
                title = s.suggestionsTitle,
                subtitle = s.suggestionCount(visible.size)
            )
        }
        item { ChipRow(items = chips, selectedKey = filter, onSelect = { filter = it }) }
        when {
            suggestions == null -> item { LoadingView(modifier = Modifier.height(160.dp)) }
            visible.isEmpty() -> item {
                EmptyStateView(title = s.noSuggestionsForClubTitle, message = s.noSuggestionsForClubMessage)
            }
            else -> items(visible, key = { it.id }) { suggestion ->
                val seedClub = SeedClubs.byId(suggestion.clubId)
                val clubName = when {
                    seedClub == null -> suggestion.clubName
                    language == AppLanguage.TR -> seedClub.nameTr
                    else -> seedClub.nameEn
                }
                YuniCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = suggestion.idea, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                            Text(text = clubName, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                        StatusBadge(text = s.peopleWant(suggestion.supportCount), kind = BadgeKind.WARNING)
                    }
                    if (suggestion.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = suggestion.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
