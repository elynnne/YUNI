package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.LocalLanguageChanger
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * "TR | EN" dil geçiş kapsülü. Seçim SharedPreferences'a yazılır ve tüm ekranlara anında yansır.
 * [onHero] true ise mor bant/splash üzerinde (şeffaf zemin, açık kenarlık) çizilir.
 */
@Composable
fun LanguageTogglePill(
    modifier: Modifier = Modifier,
    onHero: Boolean = false
) {
    val colors = LocalAppColors.current
    val current = LocalAppLanguage.current
    val changeLanguage = LocalLanguageChanger.current
    val s = strings()

    val containerColor = if (onHero) Color.Transparent else colors.cardBackground
    val borderColor = if (onHero) colors.heroContent else colors.cardBorder
    val selectedBackground = if (onHero) colors.heroContent else colors.primary
    val selectedText = if (onHero) colors.heroBackground else colors.onPrimary
    val unselectedText = if (onHero) colors.heroContent else colors.textPrimary

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, borderColor, CircleShape)
            .padding(3.dp)
            .semantics { contentDescription = s.languageToggleDescription },
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppLanguage.entries.forEach { language ->
            val selected = language == current
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) selectedBackground else Color.Transparent)
                    .clickable(role = Role.Button) { changeLanguage(language) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = language.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) selectedText else unselectedText
                )
            }
        }
    }
}
