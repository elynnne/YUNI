package com.acm431.yeditepekulup.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.R
import com.acm431.yeditepekulup.data.model.UserProfile
import com.acm431.yeditepekulup.data.preferences.ThemeMode
import com.acm431.yeditepekulup.data.seed.YeditepeDepartments
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.LanguageTogglePill
import com.acm431.yeditepekulup.ui.components.SecondaryButton
import com.acm431.yeditepekulup.ui.components.StatTile
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniHeroHeader
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.ui.theme.LocalDarkTheme
import com.acm431.yeditepekulup.ui.theme.LocalThemeChanger
import com.acm431.yeditepekulup.ui.theme.LocalThemeMode

/** Profil ekranındaki tıklanabilir satır. */
data class ProfileMenuItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/** Profil sayacı (değer + etiket); [onClick] verilirse kutu ilgili ekranı açar. */
data class ProfileStat(
    val value: String,
    val label: String,
    val onClick: (() -> Unit)? = null
)

/**
 * Öğrenci ve kulüp başkanı için ortak profil ekranı: mor başlıkta mascot_cloud avatarı, ad, e-posta, rol rozeti;
 * bölüm / öğrenci no / yönetilen kulüp; tıklanabilir 3'lü istatistik; menü satırları; "Şifre Değiştir";
 * Karanlık Mod anahtarı; TR | EN dil değiştirici; onaylı çıkış.
 * [onBack] null ise (ör. kulüp başkanının alt menüdeki Profil sekmesi) geri bağlantısı gösterilmez.
 */
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    managedClubName: String?,
    stats: List<ProfileStat>,
    menuItems: List<ProfileMenuItem>,
    changePasswordViewModel: ChangePasswordViewModel,
    onBack: (() -> Unit)?,
    onLogout: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val allMenuItems = menuItems + ProfileMenuItem(s.changePassword, Icons.Outlined.Lock, changePasswordViewModel::open)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        YuniHeroHeader(
            backLabel = s.back,
            onBack = onBack,
            showBrand = onBack == null
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(colors.heroContent),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mascot_cloud),
                        contentDescription = s.mascotDescription,
                        modifier = Modifier.size(76.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = profile?.fullName ?: s.loading,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.heroContent,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = profile?.email.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.heroContentSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                StatusBadge(
                    text = if (profile?.isPresident == true) s.roleBadgePresident else s.roleBadgeStudent,
                    kind = BadgeKind.ON_HERO
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            stats.forEach { stat ->
                StatTile(
                    value = stat.value,
                    label = stat.label,
                    onClick = stat.onClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        YuniCard(modifier = Modifier.padding(horizontal = 20.dp)) {
            InfoRow(
                icon = Icons.Outlined.School,
                label = s.department,
                value = profile?.department?.let { YeditepeDepartments.displayName(it, language) }.orEmpty()
            )
            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))
            InfoRow(
                icon = Icons.Outlined.Badge,
                label = s.studentNumberShort,
                value = profile?.studentNumber.orEmpty()
            )
            if (managedClubName != null) {
                HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))
                InfoRow(icon = Icons.Outlined.Groups, label = s.managedClubLabel, value = managedClubName)
            }
        }

        allMenuItems.forEach { item ->
            YuniCard(
                modifier = Modifier.padding(horizontal = 20.dp),
                onClick = item.onClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = item.icon, contentDescription = null, tint = colors.linkText)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textSecondary
                    )
                }
            }
        }

        DarkModeCard(modifier = Modifier.padding(horizontal = 20.dp))

        YuniCard(
            modifier = Modifier.padding(horizontal = 20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Outlined.Language, contentDescription = null, tint = colors.linkText)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.languageLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                LanguageTogglePill()
            }
        }

        SecondaryButton(
            text = s.logout,
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
    }

    ChangePasswordDialog(viewModel = changePasswordViewModel)
}

/**
 * Karanlık Mod kartı: ay/güneş ikonu, başlık, durum açıklaması ve Switch.
 * Switch açık/koyu temayı kalıcı olarak seçer; "Sistem temasını kullan" tercihi telefonun temasına geri döner.
 */
@Composable
private fun DarkModeCard(modifier: Modifier = Modifier) {
    val s = strings()
    val colors = LocalAppColors.current
    val darkTheme = LocalDarkTheme.current
    val themeMode = LocalThemeMode.current
    val changeTheme = LocalThemeChanger.current

    YuniCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = darkTheme,
                    role = Role.Switch,
                    onValueChange = { enabled -> changeTheme(if (enabled) ThemeMode.DARK else ThemeMode.LIGHT) }
                )
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (darkTheme) colors.primary else colors.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                    contentDescription = null,
                    tint = if (darkTheme) colors.onPrimary else colors.linkText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = s.darkModeTitle, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                Text(
                    text = when {
                        themeMode == ThemeMode.SYSTEM -> s.darkModeSystemSubtitle
                        darkTheme -> s.darkModeOnSubtitle
                        else -> s.darkModeOffSubtitle
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = darkTheme,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onPrimary,
                    checkedTrackColor = colors.primary,
                    uncheckedThumbColor = colors.textSecondary,
                    uncheckedTrackColor = colors.surfaceVariant,
                    uncheckedBorderColor = colors.cardBorder
                )
            )
        }
        if (themeMode != ThemeMode.SYSTEM) {
            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(vertical = 10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button) { changeTheme(ThemeMode.SYSTEM) }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SettingsBrightness,
                    contentDescription = null,
                    tint = colors.linkText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = s.useSystemTheme, style = MaterialTheme.typography.labelLarge, color = colors.linkText)
            }
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    val colors = LocalAppColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = colors.linkText)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}
