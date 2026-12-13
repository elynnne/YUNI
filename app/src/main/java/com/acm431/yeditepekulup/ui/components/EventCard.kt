package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.data.model.ClubEvent
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Tarih rozetli etkinlik kartı. Günü/saati geçmiş etkinliklerde "Tarihi Geçmiş" rozeti,
 * yaklaşan ve %80+ dolu etkinliklerde "Kontenjan Dolmak Üzere" rozeti otomatik gösterilir.
 */
@Composable
fun EventCard(
    event: ClubEvent,
    clubName: String,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showClubName: Boolean = true,
    extraBadges: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val colors = LocalAppColors.current
    val s = strings()
    val language = LocalAppLanguage.current
    val expired = DateUtils.isEventExpired(event, nowMillis)
    YuniCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DateBadge(date = event.date, nowMillis = nowMillis)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (showClubName) {
                        "$clubName · ${event.startTime}"
                    } else {
                        "${DateUtils.formatDayAndTime(event.date, event.startTime, language)} · ${event.location}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (expired) {
                        StatusBadge(text = s.expired, kind = BadgeKind.EXPIRED)
                    } else if (event.isAlmostFull) {
                        StatusBadge(text = s.almostFull, kind = BadgeKind.WARNING)
                    }
                    extraBadges()
                }
            }
            trailing()
        }
    }
}
