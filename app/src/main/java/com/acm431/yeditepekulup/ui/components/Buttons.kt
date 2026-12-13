package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** Mor (#6D5EC8) tam yuvarlak birincil buton. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val colors = LocalAppColors.current
    val content = contentColor ?: colors.onPrimary
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = 50.dp),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor ?: colors.primary,
            contentColor = content,
            disabledContainerColor = colors.disabledBackground,
            disabledContentColor = colors.disabledText
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = content,
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

/** Çerçeveli ikincil buton (açık modda mor, koyu modda #739FEB çizgi). */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    borderColor: Color? = null,
    contentColor: Color? = null
) {
    val colors = LocalAppColors.current
    val lineColor = borderColor ?: if (colors.isDark) colors.secondary else colors.primary
    val textColor = contentColor ?: if (colors.isDark) colors.secondary else colors.primary
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.heightIn(min = 50.dp),
        shape = CircleShape,
        border = BorderStroke(1.5.dp, if (enabled) lineColor else colors.disabledBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = textColor,
            disabledContentColor = colors.disabledText
        )
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = textColor, strokeWidth = 2.dp)
        } else {
            Text(text = text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

enum class PillButtonStyle { FILLED, OUTLINED, TONAL, DANGER }

/** Liste satırlarındaki küçük kapsül butonlar ("Katıl", "Ayrıl", "Geri çek", "Onayla", "Reddet"). */
@Composable
fun SmallPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PillButtonStyle = PillButtonStyle.OUTLINED,
    enabled: Boolean = true
) {
    val colors = LocalAppColors.current
    val accent = if (colors.isDark) colors.secondary else colors.primary
    val (background, foreground, border) = when (style) {
        PillButtonStyle.FILLED -> Triple(colors.primary, colors.onPrimary, colors.primary)
        PillButtonStyle.OUTLINED -> Triple(Color.Transparent, accent, accent)
        PillButtonStyle.TONAL -> Triple(colors.chipUnselectedBackground, colors.chipUnselectedText, colors.chipUnselectedBackground)
        PillButtonStyle.DANGER -> Triple(colors.rejectedBackground, colors.rejectedText, colors.rejectedBackground)
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(if (enabled) background else colors.disabledBackground)
            .border(1.5.dp, if (enabled) border else colors.disabledBackground, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) foreground else colors.disabledText,
            maxLines = 1
        )
    }
}
