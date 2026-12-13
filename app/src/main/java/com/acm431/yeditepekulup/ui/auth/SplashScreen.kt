package com.acm431.yeditepekulup.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.acm431.yeditepekulup.R
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.components.LanguageTogglePill
import com.acm431.yeditepekulup.ui.components.PrimaryButton
import com.acm431.yeditepekulup.ui.components.SecondaryButton
import com.acm431.yeditepekulup.ui.components.StatusBarIcons
import com.acm431.yeditepekulup.ui.components.ThemeToggleButton
import com.acm431.yeditepekulup.ui.theme.LocalAppColors
import kotlinx.coroutines.launch

/**
 * Açılış ekranı: mor zemin (koyu modda #3F3680), en az 1.5 sn fade-in + scale animasyonu.
 * "Beni hatırla" açık ve oturum varsa butonlar hiç gösterilmeden profil yüklenip yönlendirilir.
 */
@Composable
fun SplashScreen(
    viewModel: AuthViewModel,
    onSignIn: () -> Unit,
    onSignUp: () -> Unit
) {
    val colors = LocalAppColors.current
    val s = strings()
    val state by viewModel.splash.collectAsStateWithLifecycle()
    val fadeAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.82f) }

    StatusBarIcons(darkIcons = false)

    LaunchedEffect(Unit) {
        viewModel.startSplash()
    }
    LaunchedEffect(Unit) {
        launch { fadeAlpha.animateTo(1f, animationSpec = tween(durationMillis = 900)) }
        logoScale.animateTo(1f, animationSpec = tween(durationMillis = 1300, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.splashBackground)
            .systemBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeToggleButton(onHero = true)
            Spacer(modifier = Modifier.width(8.dp))
            LanguageTogglePill(onHero = true)
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = fadeAlpha.value
                    scaleX = logoScale.value
                    scaleY = logoScale.value
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.mascot_cloud),
                contentDescription = s.mascotDescription,
                modifier = Modifier.size(150.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Image(
                painter = painterResource(id = R.drawable.logo_yuni),
                contentDescription = s.logoDescription,
                modifier = Modifier.height(44.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = s.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.heroContent,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = state.showButtons,
                enter = fadeIn(animationSpec = tween(400)) + slideInVertically(animationSpec = tween(400)) { it / 3 }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PrimaryButton(
                        text = s.signIn,
                        onClick = onSignIn,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = colors.splashButtonBackground,
                        contentColor = colors.splashButtonText
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SecondaryButton(
                        text = s.signUp,
                        onClick = onSignUp,
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = colors.splashOutline,
                        contentColor = colors.splashOutline
                    )
                }
            }
            if (!state.showButtons && state.checkingSession) {
                CircularProgressIndicator(
                    color = colors.heroContent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.loadingProfile,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.heroContent
                )
            }
        }
    }

    val sessionStillOpen = !state.showButtons
    AuthDialogHost(
        viewModel = viewModel,
        onErrorConfirm = if (sessionStillOpen) viewModel::retrySplash else null,
        onErrorSecondary = if (sessionStillOpen) viewModel::confirmLogout else null
    )
}
