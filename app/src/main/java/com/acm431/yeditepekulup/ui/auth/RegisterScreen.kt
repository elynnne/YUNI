package com.acm431.yeditepekulup.ui.auth

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.data.seed.SeedClubs
import com.acm431.yeditepekulup.data.seed.YeditepeDepartments
import com.acm431.yeditepekulup.i18n.AppLanguage
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SelectionField
import com.acm431.yeditepekulup.ui.components.SelectionOption
import com.acm431.yeditepekulup.ui.components.YuniCard
import com.acm431.yeditepekulup.ui.components.YuniTextField
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import com.acm431.yeditepekulup.util.sortedAlphabetically

/**
 * Hesap oluştur: Ad Soyad (2+ kelime), 11 haneli öğrenci no (mükerrer kontrolü), 71 bölümlük kaydırılabilir liste,
 * @std.yeditepe.edu.tr e-posta, 6+ karakter şifre ve opsiyonel "Kulüp başkanı mısın?" (57 kulüpten seçim; kod gerekmez).
 */
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val s = strings()
    val colors = LocalAppColors.current
    val language = LocalAppLanguage.current
    val state by viewModel.register.collectAsStateWithLifecycle()

    // Bölüm listesi: key = standart Türkçe ad (Firestore'a yazılır), label = seçili dile göre ad.
    val departmentOptions = remember(language) {
        YeditepeDepartments.all.map { department ->
            SelectionOption(
                key = department.tr,
                label = if (language == AppLanguage.TR) department.tr else department.en,
                supporting = null
            )
        }
    }
    // Kayıt anında kullanıcı henüz doğrulanmadığı için kulüpler Firestore'dan değil yerel listeden gelir.
    val clubOptions = remember(language) {
        SeedClubs.all
            .map { club ->
                SelectionOption(
                    key = club.id,
                    label = if (language == AppLanguage.TR) club.nameTr else club.nameEn,
                    supporting = s.categoryLabel(club.category)
                )
            }
            .sortedAlphabetically(language) { it.label }
    }

    AuthScaffold {
        AuthTopBar(onBack = onBack)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = s.registerTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = s.registerSubtitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = colors.linkText)
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            YuniTextField(
                value = state.fullName,
                onValueChange = viewModel::onRegisterNameChange,
                label = s.fullName,
                placeholder = s.fullNamePlaceholder,
                capitalization = KeyboardCapitalization.Words,
                maxLength = 100,
                errorText = state.errors[RegisterField.NAME]?.let { s.fieldError(it) }
            )
            YuniTextField(
                value = state.studentNumber,
                onValueChange = viewModel::onRegisterStudentNumberChange,
                label = s.studentNumber,
                placeholder = s.studentNumberPlaceholder,
                keyboardType = KeyboardType.Number,
                errorText = state.errors[RegisterField.STUDENT_NUMBER]?.let { s.fieldError(it) },
                supportingText = "${state.studentNumber.length}/11"
            )
            SelectionField(
                label = s.department,
                placeholder = s.selectDepartment,
                searchPlaceholder = s.searchDepartment,
                options = departmentOptions,
                selectedKey = state.department,
                onSelect = { option -> viewModel.onRegisterDepartmentChange(option.key) },
                errorText = state.errors[RegisterField.DEPARTMENT]?.let { s.fieldError(it) }
            )
            YuniTextField(
                value = state.email,
                onValueChange = viewModel::onRegisterEmailChange,
                label = s.schoolEmail,
                placeholder = s.emailPlaceholder,
                keyboardType = KeyboardType.Email,
                errorText = state.errors[RegisterField.EMAIL]?.let { s.fieldError(it) }
            )
            YuniTextField(
                value = state.password,
                onValueChange = viewModel::onRegisterPasswordChange,
                label = s.password,
                placeholder = s.passwordCreatePlaceholder,
                isPassword = true,
                imeAction = ImeAction.Done,
                errorText = state.errors[RegisterField.PASSWORD]?.let { s.fieldError(it) }
            )

            YuniCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = s.isPresidentQuestion, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        Text(text = s.isPresidentHint, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.isPresident,
                        onCheckedChange = viewModel::onRegisterPresidentToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.primary,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.surfaceVariant,
                            uncheckedBorderColor = colors.cardBorder
                        )
                    )
                }
                AnimatedVisibility(visible = state.isPresident) {
                    Column(modifier = Modifier.padding(top = 14.dp)) {
                        SelectionField(
                            label = s.managedClub,
                            placeholder = s.selectClub,
                            searchPlaceholder = s.searchClub,
                            options = clubOptions,
                            selectedKey = state.clubId,
                            onSelect = { option -> viewModel.onRegisterClubChange(option.key) },
                            errorText = state.errors[RegisterField.CLUB]?.let { s.fieldError(it) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        PrimaryButton(
            text = s.signUp,
            onClick = viewModel::submitRegistration,
            loading = state.loading,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = s.haveAccount, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = s.signIn,
                style = MaterialTheme.typography.labelLarge,
                color = colors.linkText,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onGoToLogin)
                    .padding(6.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    AuthDialogHost(viewModel = viewModel)
}
