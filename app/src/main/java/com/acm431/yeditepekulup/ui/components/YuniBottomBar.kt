package com.acm431.yeditepekulup.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.acm431.yeditepekulup.ui.theme.LocalAppColors

data class BottomTab(val route: String, val label: String, val icon: ImageVector)

/** Alt navigasyon çubuğu: aktif sekme mor (#6D5EC8) pill dolgulu. */
@Composable
fun YuniBottomBar(
    tabs: List<BottomTab>,
    selectedRoute: String?,
    onSelect: (String) -> Unit
) {
    val colors = LocalAppColors.current
    Column {
        HorizontalDivider(color = colors.divider)
        NavigationBar(
            containerColor = colors.bottomBarBackground,
            tonalElevation = 0.dp
        ) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = tab.route == selectedRoute,
                    onClick = { onSelect(tab.route) },
                    icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                    label = { Text(text = tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.bottomBarSelectedIcon,
                        selectedTextColor = colors.bottomBarSelectedLabel,
                        indicatorColor = colors.bottomBarIndicator,
                        unselectedIconColor = colors.bottomBarUnselected,
                        unselectedTextColor = colors.bottomBarUnselected
                    )
                )
            }
        }
    }
}
