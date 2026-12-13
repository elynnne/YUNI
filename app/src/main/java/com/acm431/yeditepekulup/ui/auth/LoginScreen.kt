package com.acm431.yeditepekulup.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.model.UserRole
import com.acm431.yeditepekulup.data.seed.DemoAccounts
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BadgeKind
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.StatusBadge
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    selectedRole: UserRole,
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val state by viewModel.login.collectAsStateWithLifecycle()
    val roleLabel = if (selectedRole == UserRole.CLUB_PRESIDENT) s.roleManager else s.roleStudent

    AuthScaffold {
        AuthTopBar(onBack = onBack)
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = s.signIn, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = s.loginSubtitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.linkText)
        Spacer(modifier = Modifier.height(10.dp))
        StatusBadge(text = s.selectedRole(roleLabel), kind = BadgeKind.NEUTRAL)
        Spacer(modifier = Modifier.height(22.dp))

        YuniTextField(
            value = state.email,
            onValueChange = viewModel::onLoginEmailChange,
            label = s.schoolEmail,
            placeholder = s.emailPlaceholder,
            keyboardType = KeyboardType.Email,
            errorText = state.errors[LoginField.EMAIL]?.let { s.fieldError(it) }
        )
        Spacer(modifier = Modifier.height(14.dp))
        YuniTextField(
            value = state.password,
            onValueChange = viewModel::onLoginPasswordChange,
            label = s.password,
            placeholder = s.passwordPlaceholder,
            isPassword = true,
            imeAction = ImeAction.Done,
            onImeAction = { viewModel.signIn(selectedRole) },
            errorText = state.errors[LoginField.PASSWORD]?.let { s.fieldError(it) }
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Checkbox) { viewModel.onRememberMeChange(!state.rememberMe) }
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.rememberMe,
                    onCheckedChange = viewModel::onRememberMeChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = colors.primary,
                        uncheckedColor = colors.textSecondary,
                        checkmarkColor = colors.onPrimary
                    )
                )
                Text(text = s.rememberMe, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = s.forgotPassword,
                style = MaterialTheme.typography.labelMedium,
                color = colors.linkText,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onForgotPassword)
                    .padding(8.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton(
            text = s.signIn,
            onClick = { viewModel.signIn(selectedRole) },
            loading = state.loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = s.noAccount, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = s.signUp,
                style = MaterialTheme.typography.labelLarge,
                color = colors.linkText,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onRegister)
                    .padding(6.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        DemoAccountsBox(onPick = viewModel::fillDemoAccount)
        Spacer(modifier = Modifier.height(24.dp))
    }

    AuthDialogHost(viewModel = viewModel)
}

/** Tek tıkla doldurulan demo test hesapları kutusu. */
@Composable
private fun DemoAccountsBox(onPick: (String) -> Unit) {
    val s = strings()
    val colors = LocalAppColors.current
    YuniCard(modifier = Modifier.fillMaxWidth()) {
        Text(text = s.demoAccountsTitle, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
        Text(text = s.demoAccountsHint, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DemoAccountRow(
                label = s.demoStudentLabel,
                email = DemoAccounts.STUDENT_EMAIL,
                onClick = { onPick(DemoAccounts.STUDENT_EMAIL) }
            )
            DemoAccountRow(
                label = s.demoPresidentLabel,
                email = DemoAccounts.PRESIDENT_EMAIL,
                onClick = { onPick(DemoAccounts.PRESIDENT_EMAIL) }
            )
        }
    }
}

@Composable
private fun DemoAccountRow(label: String, email: String, onClick: () -> Unit) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.linkText)
        Text(
            text = "$email  /  ${DemoAccounts.PASSWORD}",
            style = MaterialTheme.typography.bodySmall,
            color = colors.textPrimary
        )
    }
}
