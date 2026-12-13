package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.acm431.yeditepekulup.R
import com.acm431.yeditepekulup.i18n.strings
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

private val DialogMascotSize = 96.dp

/**
 * Uygulamanın tek merkezi dialog bileşeni.
 * Yuvarlatılmış kartın üst kenarının ortasına mascot_bird görseli yarısı dışarı taşacak şekilde oturur;
 * altında YUNI yazısı, kalın başlık, açıklama, mor birincil buton ve opsiyonel çerçeveli ikincil buton bulunur.
 * Görünürlük durumu her zaman ViewModel'deki dialog state'inden gelir.
 * [content] verilirse açıklama ile butonlar arasına form alanları gibi ek içerik yerleştirilir
 * (ör. Şifre Değiştir penceresi); [confirmEnabled] birincil butonu devre dışı bırakır.
 */
@Composable
fun AppDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
    confirmLoading: Boolean = false,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val s = strings()
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .padding(top = DialogMascotSize / 2)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(colors.dialogSurface)
                    .padding(start = 22.dp, end = 22.dp, top = DialogMascotSize / 2 + 4.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_yuni),
                    contentDescription = s.logoDescription,
                    colorFilter = ColorFilter.tint(colors.logoTint),
                    modifier = Modifier.height(20.dp)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                if (content != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        content = content
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                PrimaryButton(
                    text = confirmText,
                    onClick = onConfirm,
                    enabled = confirmEnabled,
                    loading = confirmLoading,
                    modifier = Modifier.fillMaxWidth()
                )
                if (dismissText != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SecondaryButton(
                        text = dismissText,
                        onClick = onDismiss ?: onDismissRequest,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Image(
                painter = painterResource(id = R.drawable.mascot_bird),
                contentDescription = s.mascotDescription,
                modifier = Modifier.size(DialogMascotSize)
            )
        }
    }
}
