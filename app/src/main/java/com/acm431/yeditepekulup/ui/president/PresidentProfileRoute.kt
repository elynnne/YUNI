package com.acm431.yeditepekulup.ui.president

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.acm431.yeditepekulup.data.model.RequestStatus
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.i18n.LocalAppLanguage
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.profile.ChangePasswordViewModel
import com.acm431.yeditepekulup.ui.profile.ProfileMenuItem
import com.acm431.yeditepekulup.ui.profile.ProfileScreen
import com.acm431.yeditepekulup.ui.profile.ProfileStat

/**
 * Kulüp başkanı profili (alt menüdeki "Profil" sekmesi). Tıklanabilir 3'lü istatistik:
 * Bekleyen -> İstekler (Bekleyen filtresi), Üye -> İstekler (Kulüp Üyelikleri), Etkinlik -> Etkinlikler.
 * Menü: İstekler, Etkinlikler, Şifre Değiştir; Karanlık Mod ve dil kartları; onaylı çıkış.
 */
@Composable
fun PresidentProfileRoute(
    viewModel: PresidentViewModel,
    container: AppContainer,
    onOpenRequests: (RequestsTab, RequestsStatusFilter) -> Unit,
    onOpenEvents: () -> Unit
) {
    val s = strings()
    val language = LocalAppLanguage.current
    val changePasswordViewModel: ChangePasswordViewModel = viewModel { ChangePasswordViewModel(container.authRepository) }
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val club by viewModel.club.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val eventRequests by viewModel.eventRequests.collectAsStateWithLifecycle()
    val memberships by viewModel.memberships.collectAsStateWithLifecycle()

    val pendingEventRequests = eventRequests.orEmpty().count { it.status == RequestStatus.PENDING }
    val pendingMemberships = memberships.orEmpty().count { it.status == RequestStatus.PENDING }
    val pendingCount = pendingEventRequests + pendingMemberships
    // Bekleyen kutusu: bekleyen etkinlik isteği yoksa ama bekleyen üyelik varsa doğrudan üyelik sekmesini aç.
    val pendingTab = if (pendingEventRequests == 0 && pendingMemberships > 0) RequestsTab.MEMBERSHIPS else RequestsTab.EVENT_REQUESTS

    ProfileScreen(
        profile = profile,
        managedClubName = club?.displayName(language) ?: profile?.managedClubId,
        stats = listOf(
            ProfileStat(pendingCount.toString(), s.statPending) {
                onOpenRequests(pendingTab, RequestsStatusFilter.PENDING)
            },
            ProfileStat((club?.memberCount ?: 0L).toString(), s.statMembers) {
                onOpenRequests(RequestsTab.MEMBERSHIPS, RequestsStatusFilter.ALL)
            },
            ProfileStat(events.orEmpty().size.toString(), s.statEvents, onOpenEvents)
        ),
        menuItems = listOf(
            ProfileMenuItem(s.requestsTitle, Icons.Outlined.Inbox) {
                onOpenRequests(pendingTab, RequestsStatusFilter.PENDING)
            },
            ProfileMenuItem(s.clubEventsTitle, Icons.Outlined.Event, onOpenEvents)
        ),
        changePasswordViewModel = changePasswordViewModel,
        onBack = null,
        onLogout = viewModel::requestLogout
    )
}
