package com.acm431.yeditepekulup.ui.president

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.acm431.yeditepekulup.ui.navigation.PresidentRoutes
import com.acm431.yeditepekulup.ui.student.navigateToTab
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/**
 * Kulüp başkanı kökü (role == "club_president"): Panel, İstekler, Öneriler, Etkinlik ve Profil sekmeleri.
 * Profil kendi sekmesidir (PresidentRoutes.PROFILE); başka bir sekmenin yığınına eklenmediği için
 * "İstekler" sekmesi her zaman RequestsScreen'i, "Profil" sekmesi her zaman PresidentProfileRoute'u açar.
 * Öğrenci sekmeleri burada gösterilmez; öğrenciler de bu ekranlara yönlendirilemez.
 */
@Composable
fun PresidentMainScreen(
    container: AppContainer,
    onLoggedOut: () -> Unit
) {
    val viewModel: PresidentViewModel = viewModel { PresidentViewModel(container) }
    val loggedOut by viewModel.loggedOut.collectAsStateWithLifecycle()
    val colors = LocalAppColors.current
    val s = strings()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedTab = PresidentRoutes.tabFor(backStackEntry?.destination?.route)

    LaunchedEffect(loggedOut) {
        if (loggedOut) onLoggedOut()
    }

    StatusBarIcons(darkIcons = false)

    val tabs = listOf(
        BottomTab(PresidentRoutes.PANEL, s.navPanel, Icons.Outlined.Dashboard),
        BottomTab(PresidentRoutes.REQUESTS, s.navRequests, Icons.Outlined.Inbox),
        BottomTab(PresidentRoutes.SUGGESTIONS, s.navSuggestions, Icons.Outlined.Lightbulb),
        BottomTab(PresidentRoutes.EVENTS, s.navEvents, Icons.Outlined.Event),
        BottomTab(PresidentRoutes.PROFILE, s.profileTab, Icons.Outlined.Person)
    )
    val selectTab: (String) -> Unit = { route -> navController.navigateToTab(route) }
    val openProfile: () -> Unit = { navController.navigateToTab(PresidentRoutes.PROFILE) }
    val openRequests: (RequestsTab, RequestsStatusFilter) -> Unit = { tab, filter ->
        viewModel.showRequests(tab, filter)
        navController.navigateToTab(PresidentRoutes.REQUESTS, restoreState = false)
    }
    val openEventForm: (String?) -> Unit = { eventId -> navController.navigate(PresidentRoutes.eventForm(eventId)) }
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
            startDestination = PresidentRoutes.PANEL,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(PresidentRoutes.PANEL) {
                PanelScreen(
                    viewModel = viewModel,
                    onOpenProfile = openProfile,
                    onOpenRequests = openRequests,
                    onOpenEvents = { navController.navigateToTab(PresidentRoutes.EVENTS, restoreState = false) },
                    onSeeAllSuggestions = { selectTab(PresidentRoutes.SUGGESTIONS) },
                    onAddEvent = { openEventForm(null) }
                )
            }
            composable(PresidentRoutes.REQUESTS) {
                RequestsScreen(viewModel = viewModel, onOpenProfile = openProfile)
            }
            composable(PresidentRoutes.SUGGESTIONS) {
                PresidentSuggestionsScreen(viewModel = viewModel, onOpenProfile = openProfile)
            }
            composable(PresidentRoutes.EVENTS) {
                PresidentEventsScreen(
                    viewModel = viewModel,
                    onOpenProfile = openProfile,
                    onCreateEvent = { openEventForm(null) },
                    onEditEvent = { eventId -> openEventForm(eventId) }
                )
            }
            composable(
                route = PresidentRoutes.EVENT_FORM,
                arguments = listOf(
                    navArgument(PresidentRoutes.ARG_EVENT_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                EventFormScreen(
                    viewModel = viewModel,
                    eventId = entry.arguments?.getString(PresidentRoutes.ARG_EVENT_ID),
                    onBack = goBack
                )
            }
            composable(PresidentRoutes.PROFILE) {
                PresidentProfileRoute(
                    viewModel = viewModel,
                    container = container,
                    onOpenRequests = openRequests,
                    onOpenEvents = { navController.navigateToTab(PresidentRoutes.EVENTS, restoreState = false) }
                )
            }
        }
    }

    PresidentDialogHost(viewModel = viewModel)
}
