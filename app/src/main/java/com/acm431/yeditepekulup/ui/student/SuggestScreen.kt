package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.Suggestion
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.EmptyStateView
import com.acm431.yeditepekulup.ui.components.LoadingView
import com.acm431.yeditepekulup.ui.components.PillButtonStyle
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SectionHeader
import com.acm431.yeditepekulup.ui.components.SelectionField
import com.acm431.yeditepekulup.ui.components.SelectionOption
import com.acm431.yeditepekulup.ui.components.SmallPillButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.Validators
import com.acm431.yeditepekulup.util.sortedAlphabetically

/** Öneri kutusu: Konu (kulüp), Etkinlik fikri, Kısa açıklama + "Gelen öneriler" ve "Ben de isterim". */
@Composable
fun SuggestScreen(
    viewModel: StudentViewModel,
    onOpenProfile: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val clubs by viewModel.clubs.collectAsStateWithLifecycle()
    val clubMap by viewModel.clubMap.collectAsStateWithLifecycle()
    val form by viewModel.suggestionForm.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()
    val uid = viewModel.currentUid

    val clubOptions = remember(clubs, language) {
        clubs.orEmpty()
            .map { club ->
                SelectionOption(
                    key = club.id,
                    label = club.displayName(language),
                    supporting = s.categoryLabel(club.category)
                )
            }
            .sortedAlphabetically(language) { it.label }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            YuniHeroHeader(
                showBrand = true,
                avatarText = profile?.initials ?: "…",
                onAvatarClick = onOpenProfile,
                title = s.suggestTitle,
                subtitle = s.suggestSubtitle,
                titleStyle = MaterialTheme.typography.headlineMedium
            )
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SelectionField(
                    label = s.topic,
                    placeholder = s.topicPlaceholder,
                    searchPlaceholder = s.searchClub,
                    options = clubOptions,
                    selectedKey = form.clubId,
                    onSelect = { option -> viewModel.onSuggestionClubChange(option.key) },
                    errorText = form.errors[SuggestionField.TOPIC]?.let { s.fieldError(it) }
                )
                YuniTextField(
                    value = form.idea,
                    onValueChange = viewModel::onSuggestionIdeaChange,
                    label = s.idea,
                    placeholder = s.ideaPlaceholder,
                    capitalization = KeyboardCapitalization.Sentences,
                    maxLength = 120,
                    errorText = form.errors[SuggestionField.IDEA]?.let { s.fieldError(it) }
                )
                YuniTextField(
                    value = form.description,
                    onValueChange = viewModel::onSuggestionDescriptionChange,
                    label = s.shortDescription,
                    placeholder = s.shortDescriptionPlaceholder,
                    capitalization = KeyboardCapitalization.Sentences,
                    singleLine = false,
                    minLines = 3,
                    imeAction = ImeAction.Default,
                    maxLength = Validators.MAX_DESCRIPTION_LENGTH,
                    supportingText = "${form.description.length}/${Validators.MAX_DESCRIPTION_LENGTH}",
                    errorText = form.errors[SuggestionField.DESCRIPTION]?.let { s.fieldError(it) }
                )
                PrimaryButton(
                    text = s.sendSuggestion,
                    onClick = viewModel::submitSuggestion,
                    loading = form.sending,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Row(
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader(title = s.incomingSuggestions, modifier = Modifier.weight(1f))
                Text(
                    text = s.suggestionCount(suggestions.orEmpty().size),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
        }
        when {
            suggestions == null -> item { LoadingView(modifier = Modifier.height(140.dp)) }
            suggestions.orEmpty().isEmpty() -> item {
                EmptyStateView(title = s.noSuggestionsTitle, message = s.noSuggestionsMessage)
            }
            else -> items(suggestions.orEmpty(), key = { it.id }) { suggestion ->
                SuggestionCard(
                    suggestion = suggestion,
                    clubName = clubMap[suggestion.clubId]?.displayName(language) ?: suggestion.clubName,
                    isMine = suggestion.authorUid == uid,
                    supported = suggestion.isSupportedBy(uid),
                    busy = busy.contains("suggestion_${suggestion.id}"),
                    onToggleSupport = { viewModel.toggleSupport(suggestion) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    suggestion: Suggestion,
    clubName: String,
    isMine: Boolean,
    supported: Boolean,
    busy: Boolean,
    onToggleSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = strings()
    val colors = LocalAppColors.current
    YuniCard(modifier = modifier.fillMaxWidth()) {
        Text(text = suggestion.idea, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Text(text = clubName, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        if (suggestion.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = suggestion.description, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusBadge(text = s.peopleWant(suggestion.supportCount), kind = BadgeKind.NEUTRAL)
            Spacer(modifier = Modifier.weight(1f))
            if (isMine) {
                StatusBadge(text = s.yourSuggestion, kind = BadgeKind.WARNING)
            } else {
                Spacer(modifier = Modifier.width(8.dp))
                SmallPillButton(
                    text = if (supported) s.removeSupport else s.meToo,
                    onClick = onToggleSupport,
                    style = if (supported) PillButtonStyle.TONAL else PillButtonStyle.OUTLINED,
                    enabled = !busy
                )
            }
        }
    }
}
