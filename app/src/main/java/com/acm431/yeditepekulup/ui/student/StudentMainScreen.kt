package com.acm431.yeditepekulup.ui.student

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.BottomTab
import com.acm431.yeditepekulup.ui.components.StatusBarIcons
import com.acm431.yeditepekulup.ui.components.YuniBottomBar
import com.acm431.yeditepekulup.ui.navigation.StudentRoutes
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * Öğrenci kökü (role == "student"): 4 sekmeli alt menü (Ana sayfa, Yaklaşanlar, Kulüpler, Öner)
 * ve detay ekranları. Profil sağ üstteki baş harfli avatardan açılır (hiçbir sekmenin yığınına eklenmeden).
 */
@Composable
fun StudentMainScreen(
    container: AppContainer,
    onLoggedOut: () -> Unit
) {
    val viewModel: StudentViewModel = viewModel { StudentViewModel(container) }
    val loggedOut by viewModel.loggedOut.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    val s = strings()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTab = StudentRoutes.tabFor(backStackEntry?.destination?.route)

    LaunchedEffect(loggedOut) {
        if (loggedOut) onLoggedOut()
    }

    // Tüm öğrenci ekranlarında üstte mor bant bulunduğu için durum çubuğu ikonları açık renk.
    StatusBarIcons(darkIcons = false)

    val tabs = listOf(
        BottomTab(StudentRoutes.HOME, s.navHome, Icons.Outlined.Home),
        BottomTab(StudentRoutes.UPCOMING, s.navUpcoming, Icons.Outlined.CalendarMonth),
        BottomTab(StudentRoutes.CLUBS, s.navClubs, Icons.Outlined.Groups),
        BottomTab(StudentRoutes.SUGGEST, s.navSuggest, Icons.Outlined.Lightbulb)
    )
    val selectTab: (String) -> Unit = { route -> navController.navigateToTab(route) }
    val openEvent: (String) -> Unit = { eventId -> navController.navigate(StudentRoutes.event(eventId)) }
    val openClub: (String) -> Unit = { clubId -> navController.navigate(StudentRoutes.club(clubId)) }
    // Profil hiçbir sekmenin yığınına eklenmez; sekmeye geri dönüldüğünde o sekmenin kendi ekranı açılır.
    val openProfile: () -> Unit = { navController.navigateToTab(StudentRoutes.PROFILE, restoreState = false) }
    val openMyClubs: (MyClubsTab) -> Unit = { tab -> navController.navigate(StudentRoutes.myClubs(tab.key)) }
    val goBack: () -> Unit = { navController.popBackStack() }

    Scaffold(
        containerColor = colors.scaffoldBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            YuniBottomBar(tabs = tabs, selectedRoute = selectedTab, onSelect = selectTab)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = StudentRoutes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(StudentRoutes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenEvent = openEvent,
                    onOpenClub = openClub,
                    onSeeAllUpcoming = { selectTab(StudentRoutes.UPCOMING) },
                    onOpenMyClubs = { openMyClubs(MyClubsTab.MEMBERSHIPS) },
                    onSuggest = { selectTab(StudentRoutes.SUGGEST) },
                    onOpenProfile = openProfile
                )
            }
            composable(StudentRoutes.UPCOMING) {
                UpcomingScreen(viewModel = viewModel, onOpenEvent = openEvent, onOpenProfile = openProfile)
            }
            composable(StudentRoutes.CLUBS) {
                ClubsScreen(viewModel = viewModel, onOpenClub = openClub, onOpenProfile = openProfile)
            }
            composable(StudentRoutes.SUGGEST) {
                SuggestScreen(viewModel = viewModel, onOpenProfile = openProfile)
            }
            composable(
                route = StudentRoutes.EVENT_DETAIL,
                arguments = listOf(navArgument(StudentRoutes.ARG_EVENT_ID) { type = NavType.StringType })
            ) { entry ->
                val eventId = entry.arguments?.getString(StudentRoutes.ARG_EVENT_ID).orEmpty()
                EventDetailScreen(
                    studentViewModel = viewModel,
                    container = container,
                    eventId = eventId,
                    onBack = goBack,
                    onOpenClub = openClub
                )
            }
            composable(
                route = StudentRoutes.CLUB_DETAIL,
                arguments = listOf(navArgument(StudentRoutes.ARG_CLUB_ID) { type = NavType.StringType })
            ) { entry ->
                val clubId = entry.arguments?.getString(StudentRoutes.ARG_CLUB_ID).orEmpty()
                ClubDetailScreen(viewModel = viewModel, clubId = clubId, onBack = goBack, onOpenEvent = openEvent)
            }
            composable(StudentRoutes.PROFILE) {
                StudentProfileRoute(
                    viewModel = viewModel,
                    container = container,
                    onBack = goBack,
                    onOpenMyClubs = openMyClubs,
                    onOpenMyApplications = { navController.navigate(StudentRoutes.MY_APPLICATIONS) }
                )
            }
            composable(
                route = StudentRoutes.MY_CLUBS,
                arguments = listOf(
                    navArgument(StudentRoutes.ARG_TAB) {
                        type = NavType.StringType
                        defaultValue = MyClubsTab.MEMBERSHIPS.key
                    }
                )
            ) { entry ->
                MyClubsScreen(
                    viewModel = viewModel,
                    initialTab = MyClubsTab.fromKey(entry.arguments?.getString(StudentRoutes.ARG_TAB)),
                    onBack = goBack,
                    onOpenClub = openClub,
                    onOpenEvent = openEvent,
                    onDiscoverClubs = { selectTab(StudentRoutes.CLUBS) }
                )
            }
            composable(StudentRoutes.MY_APPLICATIONS) {
                MyApplicationsScreen(viewModel = viewModel, onBack = goBack, onOpenEvent = openEvent)
            }
        }
    }

    StudentDialogHost(viewModel = viewModel)
}

/**
 * Alt menü sekmesine geçiş: başlangıç hedefine kadar geri yığını kaydederek boşaltır, aynı sekmeyi tekrar açmaz.
 * [restoreState] true ise sekmenin önceki yığını geri yüklenir (normal sekme dokunuşu); false ise sekme her zaman
 * kendi kök ekranıyla açılır (profil kutuları gibi doğrudan bir ekranı hedefleyen kısayollar).
 * Profil gibi "sahte sekmeler" de bu fonksiyonla açılır; böylece başka bir sekmenin yığınına eklenip
 * o sekmeye dönüldüğünde yanlış ekranın (ör. İstekler yerine Profil) görünmesi engellenir.
 */
fun NavHostController.navigateToTab(route: String, restoreState: Boolean = true) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        this.restoreState = restoreState
    }
}
