package com.acm431.yeditepekulup.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.data.model.UserRole
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.MascotWithWordmark
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** "Nasıl giriş yapacaksın?" — Öğrenci / Kulüp yöneticisi seçimi. Gerçek rol girişte Firestore'dan doğrulanır. */
@Composable
fun RoleSelectScreen(
    onBack: () -> Unit,
    onContinue: (UserRole) -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    var selectedRoleKey by rememberSaveable { mutableStateOf(UserRole.STUDENT.key) }

    AuthScaffold {
        AuthTopBar(onBack = onBack, showMascot = false)
        Spacer(modifier = Modifier.height(24.dp))
        MascotWithWordmark(
            mascotSize = 104.dp,
            wordmarkHeight = 22.dp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = s.roleTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.textPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = s.roleSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            RoleCard(
                title = s.roleStudent,
                description = s.roleStudentDescription,
                selected = selectedRoleKey == UserRole.STUDENT.key,
                onClick = { selectedRoleKey = UserRole.STUDENT.key }
            )
            RoleCard(
                title = s.roleManager,
                description = s.roleManagerDescription,
                selected = selectedRoleKey == UserRole.CLUB_PRESIDENT.key,
                onClick = { selectedRoleKey = UserRole.CLUB_PRESIDENT.key }
            )
        }
        Spacer(modifier = Modifier.height(40.dp))
        PrimaryButton(
            text = s.continueLabel,
            onClick = { onContinue(UserRole.fromKey(selectedRoleKey)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun RoleCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.cardBackground)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.cardBorder, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title.take(1),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) colors.onPrimary else colors.textPrimary
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
    }
}
