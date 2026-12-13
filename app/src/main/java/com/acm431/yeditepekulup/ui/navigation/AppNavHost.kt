package com.acm431.yeditepekulup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.acm431.yeditepekulup.data.model.UserRole
import com.acm431.yeditepekulup.di.AppContainer
import com.acm431.yeditepekulup.ui.auth.AuthDestination
import com.acm431.yeditepekulup.ui.auth.AuthViewModel
import com.acm431.yeditepekulup.ui.auth.EmailVerificationScreen
import com.acm431.yeditepekulup.ui.auth.ForgotPasswordScreen
import com.acm431.yeditepekulup.ui.auth.LoginScreen
import com.acm431.yeditepekulup.ui.auth.RegisterScreen
import com.acm431.yeditepekulup.ui.auth.RoleSelectScreen
import com.acm431.yeditepekulup.ui.auth.SplashScreen
import com.acm431.yeditepekulup.ui.president.PresidentMainScreen
import com.acm431.yeditepekulup.ui.student.StudentMainScreen

/**
 * Üst düzey navigasyon: Splash -> (Rol seçimi -> Giriş) / Kayıt -> E-posta doğrulama -> rol köküne yönlendirme.
 * Rol kökleri (öğrenci / başkan) geri yığını temizlenerek açılır; çıkışta Splash'a dönülür.
 */
@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel { AuthViewModel(container) }

    LaunchedEffect(authViewModel) {
        authViewModel.destinations.collect { destination ->
            when (destination) {
                AuthDestination.StudentHome -> navController.navigateClearingBackStack(Routes.STUDENT_ROOT)
                AuthDestination.PresidentHome -> navController.navigateClearingBackStack(Routes.PRESIDENT_ROOT)
                AuthDestination.VerifyEmail -> navController.navigateClearingBackStack(Routes.VERIFY_EMAIL)
                AuthDestination.Splash -> navController.navigateClearingBackStack(Routes.SPLASH)
            }
        }
    }

    val onLoggedOut: () -> Unit = {
        authViewModel.onLoggedOut()
        navController.navigateClearingBackStack(Routes.SPLASH)
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                viewModel = authViewModel,
                onSignIn = { navController.navigate(Routes.ROLE_SELECT) },
                onSignUp = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.ROLE_SELECT) {
            RoleSelectScreen(
                onBack = { navController.popBackStack() },
                onContinue = { role -> navController.navigate(Routes.login(role.key)) }
            )
        }
        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument(Routes.ARG_ROLE) { type = NavType.StringType })
        ) { entry ->
            val role = UserRole.fromKey(entry.arguments?.getString(Routes.ARG_ROLE))
            LoginScreen(
                viewModel = authViewModel,
                selectedRole = role,
                onBack = { navController.popBackStack() },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onGoToLogin = {
                    navController.navigate(Routes.ROLE_SELECT) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.VERIFY_EMAIL) {
            EmailVerificationScreen(viewModel = authViewModel)
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.STUDENT_ROOT) {
            StudentMainScreen(container = container, onLoggedOut = onLoggedOut)
        }
        composable(Routes.PRESIDENT_ROOT) {
            PresidentMainScreen(container = container, onLoggedOut = onLoggedOut)
        }
    }
}

/** Hedefe giderken tüm geri yığınını temizler (ör. giriş sonrası geri tuşu girişe dönmesin). */
private fun NavHostController.navigateClearingBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
