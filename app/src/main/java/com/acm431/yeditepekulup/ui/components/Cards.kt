package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** Beyaz (koyu modda #201D31) kart: 1dp ince kenarlık + hafif gölge, 18dp köşe. */
@Composable
fun YuniCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .shadow(
                elevation = if (colors.isDark) 0.dp else 3.dp,
                shape = shape,
                clip = false,
                ambientColor = colors.primary.copy(alpha = 0.10f),
                spotColor = colors.primary.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(colors.cardBackground)
            .border(1.dp, colors.cardBorder, shape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}

/** Bölüm başlığı + sağda opsiyonel "Tümünü gör" bağlantısı. */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.linkText,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            )
        }
    }
}

/** Kontenjan çubuğu: approvedCount / capacity. */
@Composable
fun CapacityBar(
    approved: Long,
    capacity: Long,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val ratio = if (capacity <= 0L) 0f else (approved.toFloat() / capacity.toFloat()).coerceIn(0f, 1f)
    val fillColor = if (ratio >= 0.8f) colors.accentYellow else colors.progressFill
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(colors.progressTrack)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(ratio)
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(fillColor)
        )
    }
}

/** Yönetici panelindeki / profildeki sayaç kartı. */
@Composable
fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    YuniCard(modifier = modifier, onClick = onClick, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary, maxLines = 2)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.textPrimary
        )
    }
}

/** Kesikli çerçeveli bilgi kutusu (ör. "Yönetici onayı bekleniyor…"). */
@Composable
fun DashedInfoBox(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 1.5.dp.toPx()
            val inset = strokeWidth / 2f
            drawRoundRect(
                color = colors.dashedBorder,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 5.dp.toPx()), 0f))
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

/** Etiket + değer kutusu (etkinlik detayındaki "Tarih" ve "Yer"). */
@Composable
fun InfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    YuniCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}
