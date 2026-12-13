package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * Kulüp avatarı: `logoUrl` doluysa Coil ile uzaktan yüklenir, değilse baş harf gösterilir.
 */
@Composable
fun ClubAvatar(
    initial: String,
    logoUrl: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    onHero: Boolean = false
) {
    val colors = LocalAppColors.current
    val background = if (onHero) colors.heroContent else colors.avatarBackground
    val foreground = if (onHero) colors.heroBackground else colors.avatarText
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        if (logoUrl.isNotBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Text(
                text = initial,
                style = if (size >= 60.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = foreground
            )
        }
    }
}
