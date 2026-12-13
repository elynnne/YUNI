package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** Rozet türleri; renkler tema rollerinden gelir (tüm kombinasyonlar >= 4.5:1 kontrast). */
enum class BadgeKind { PENDING, APPROVED, REJECTED, EXPIRED, WARNING, NEUTRAL, ON_HERO }

fun RequestStatus.badgeKind(): BadgeKind = when (this) {
    RequestStatus.PENDING -> BadgeKind.PENDING
    RequestStatus.APPROVED -> BadgeKind.APPROVED
    RequestStatus.REJECTED -> BadgeKind.REJECTED
}

@Composable
fun StatusBadge(
    text: String,
    kind: BadgeKind,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val (background, foreground) = when (kind) {
        BadgeKind.PENDING -> colors.pendingBackground to colors.pendingText
        BadgeKind.APPROVED -> colors.approvedBackground to colors.approvedText
        BadgeKind.REJECTED -> colors.rejectedBackground to colors.rejectedText
        BadgeKind.EXPIRED -> colors.expiredBackground to colors.expiredText
        BadgeKind.WARNING -> colors.warningBackground to colors.warningText
        BadgeKind.NEUTRAL -> colors.chipUnselectedBackground to colors.chipUnselectedText
        BadgeKind.ON_HERO -> colors.heroChipBackground to colors.heroBackground
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = foreground,
        maxLines = 1,
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
