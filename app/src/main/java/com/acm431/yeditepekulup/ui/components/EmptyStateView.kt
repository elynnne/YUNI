package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.R
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

/** Beyaz YUNI logosunu istenen renge boyayarak gösterir. */
@Composable
fun YuniWordmark(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    tint: Color = LocalAppColors.current.logoTint
) {
    Image(
        painter = painterResource(id = R.drawable.logo_yuni),
        contentDescription = strings().logoDescription,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.height(height)
    )
}

/** Bulut maskot + YUNI yazısı (rol seçimi, giriş/kayıt üst köşesi). */
@Composable
fun MascotWithWordmark(
    modifier: Modifier = Modifier,
    mascotSize: Dp = 96.dp,
    wordmarkHeight: Dp = 20.dp
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = R.drawable.mascot_cloud),
            contentDescription = strings().mascotDescription,
            modifier = Modifier.size(mascotSize)
        )
        Spacer(modifier = Modifier.height(4.dp))
        YuniWordmark(height = wordmarkHeight)
    }
}

/** Boş liste / sonuçsuz arama görünümü: ortalanmış mascot_cloud + başlık + açıklama. */
@Composable
fun EmptyStateView(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MascotWithWordmark(mascotSize = 88.dp, wordmarkHeight = 16.dp)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton(text = actionText, onClick = onAction)
        }
    }
}

/** Ortalanmış yükleniyor göstergesi. */
@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = colors.primary)
    }
}
