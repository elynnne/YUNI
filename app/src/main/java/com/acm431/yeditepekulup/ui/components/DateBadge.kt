package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.DateUtils

/**
 * Sol tarafta yuvarlatılmış tarih rozeti: "23 / EKİ" ("23 / OCT").
 * Etkinlik bugün veya yarınsa alt satır "BUGÜN"/"YARIN" ("TODAY"/"TOMORROW") olur.
 */
@Composable
fun DateBadge(
    date: String,
    nowMillis: Long,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val relative = DateUtils.relativeDayLabel(date, language, nowMillis)
    Column(
        modifier = modifier
            .size(width = 56.dp, height = 60.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(colors.dateBadgeBackground),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = DateUtils.dayOfMonth(date),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = colors.dateBadgeText
        )
        Text(
            text = relative ?: DateUtils.monthShort(date, language),
            style = MaterialTheme.typography.labelSmall,
            fontSize = if (relative != null && relative.length > 5) 8.sp else 10.sp,
            fontWeight = FontWeight.Bold,
            color = colors.dateBadgeText,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
