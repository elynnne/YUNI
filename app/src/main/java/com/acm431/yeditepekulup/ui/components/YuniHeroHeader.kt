package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.R
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * Alt köşeleri 28dp yuvarlatılmış mor başlık bandı.
 * Sağ üstte büyük yarı saydam dekoratif daire + sol üstünde küçük sarı nokta,
 * sol üstte YUNI markası veya geri oku, sağ üstte (opsiyonel) Karanlık/Aydınlık mod düğmesi, dil kapsülü
 * ve baş harfli avatar. [avatarLabel] verilirse avatarın yanında görünür bir etiket ("Profil") gösterilir.
 */
@Composable
fun YuniHeroHeader(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    showBrand: Boolean = false,
    avatarText: String? = null,
    avatarLabel: String? = null,
    onAvatarClick: (() -> Unit)? = null,
    showLanguageToggle: Boolean = false,
    showThemeToggle: Boolean = false,
    titleStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val colors = LocalAppColors.current
    val s = strings()
    val shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.heroBackground)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = 112.dp.toPx()
            val circleCenter = Offset(size.width - 28.dp.toPx(), 34.dp.toPx())
            drawCircle(color = colors.heroDecorCircle, radius = radius, center = circleCenter)
            drawCircle(
                color = colors.accentYellow,
                radius = 7.dp.toPx(),
                center = Offset(circleCenter.x - 74.dp.toPx(), circleCenter.y + 24.dp.toPx())
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    onBack != null -> BackLink(text = backLabel ?: s.back, onClick = onBack, color = colors.heroContent)
                    showBrand -> BrandMark(tint = colors.heroContent)
                }
                Spacer(modifier = Modifier.weight(1f))
                if (showThemeToggle) {
                    ThemeToggleButton(onHero = true)
                    if (showLanguageToggle || avatarText != null) Spacer(modifier = Modifier.width(8.dp))
                }
                if (showLanguageToggle) {
                    LanguageTogglePill(onHero = true)
                    if (avatarText != null) Spacer(modifier = Modifier.width(8.dp))
                }
                if (avatarText != null) {
                    if (avatarLabel != null) {
                        ProfileAvatarChip(text = avatarText, label = avatarLabel, onClick = onAvatarClick)
                    } else {
                        UserAvatar(text = avatarText, onClick = onAvatarClick, onHero = true)
                    }
                }
            }
            if (title != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = titleStyle,
                    color = colors.heroContent,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.heroContentSecondary
                )
            }
            content()
        }
    }
}

/** "← Geri" bağlantısı. */
@Composable
fun BackLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = LocalAppColors.current.textPrimary
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, style = MaterialTheme.typography.titleSmall, color = color)
    }
}

/** Küçük bulut maskotu + YUNI yazısı (başlık sol üstü). */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    tint: Color = LocalAppColors.current.logoTint
) {
    val s = strings()
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.mascot_cloud),
            contentDescription = s.mascotDescription,
            modifier = Modifier.size(30.dp)
        )
        Image(
            painter = painterResource(id = R.drawable.logo_yuni),
            contentDescription = s.logoDescription,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.height(9.dp)
        )
    }
}

/**
 * Mor bant üzerinde avatar + görünür etiket ("Profil") içeren kapsül; tamamı tek dokunma hedefidir.
 */
@Composable
fun ProfileAvatarChip(
    text: String,
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .border(1.dp, colors.heroContent, CircleShape)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
            )
            .padding(start = 3.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(text = text, onHero = true, size = 32.dp)
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.heroContent,
            maxLines = 1
        )
    }
}

/** Baş harfli yuvarlak profil avatarı. */
@Composable
fun UserAvatar(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onHero: Boolean = false,
    size: Dp = 40.dp
) {
    val colors = LocalAppColors.current
    val s = strings()
    val background = if (onHero) colors.heroContent else colors.avatarBackground
    val foreground = if (onHero) colors.heroBackground else colors.avatarText
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClickLabel = s.profileDescription, onClick = onClick)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = foreground
        )
    }
}
