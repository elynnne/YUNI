package com.acm431.yeditepekulup.ui.student

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.profile.ChangePasswordViewModel
import com.acm431.yeditepekulup.ui.profile.ProfileMenuItem
import com.acm431.yeditepekulup.ui.profile.ProfileScreen
import com.acm431.yeditepekulup.ui.profile.ProfileStat

/**
 * Öğrenci profili. Tıklanabilir 3'lü istatistik:
 * Kulüp -> Kulüplerim (Üyeliklerim), Başvuru -> Başvurularım, Takip -> Kulüplerim (Takip).
 * Menü: Kulüplerim, Bekleyen Kulüp İsteklerim (doğrudan Bekleyenler sekmesi), Başvurularım, Şifre Değiştir.
 */
@Composable
fun StudentProfileRoute(
    viewModel: StudentViewModel,
    container: AppContainer,
    onBack: () -> Unit,
    onOpenMyClubs: (MyClubsTab) -> Unit,
    onOpenMyApplications: () -> Unit
) {
    val s = strings()
    val changePasswordViewModel: ChangePasswordViewModel = viewModel { ChangePasswordViewModel(container.authRepository) }
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val memberships by viewModel.myMemberships.collectAsStateWithLifecycle()
    val requests by viewModel.myRequests.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()

    val approvedCount = memberships.orEmpty().count { it.status == RequestStatus.APPROVED }
    val pendingClubCount = memberships.orEmpty().count { it.status == RequestStatus.PENDING }
    val pendingLabel = if (pendingClubCount > 0) "${s.pendingClubRequestsMenu} ($pendingClubCount)" else s.pendingClubRequestsMenu

    ProfileScreen(
        profile = profile,
        managedClubName = null,
        stats = listOf(
            ProfileStat(approvedCount.toString(), s.statClubs) { onOpenMyClubs(MyClubsTab.MEMBERSHIPS) },
            ProfileStat(requests.orEmpty().size.toString(), s.statApplications, onOpenMyApplications),
            ProfileStat(reminders.size.toString(), s.statFollowing) { onOpenMyClubs(MyClubsTab.FOLLOWING) }
        ),
        menuItems = listOf(
            ProfileMenuItem(s.myClubsTitle, Icons.Outlined.Groups) { onOpenMyClubs(MyClubsTab.MEMBERSHIPS) },
            ProfileMenuItem(pendingLabel, Icons.Outlined.HourglassTop) { onOpenMyClubs(MyClubsTab.PENDING) },
            ProfileMenuItem(s.myApplications, Icons.AutoMirrored.Outlined.Assignment, onOpenMyApplications)
        ),
        changePasswordViewModel = changePasswordViewModel,
        onBack = onBack,
        onLogout = viewModel::requestLogout
    )
}
