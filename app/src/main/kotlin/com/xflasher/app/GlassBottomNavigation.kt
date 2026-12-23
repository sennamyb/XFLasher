package com.xflasher.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info

private data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
@OptIn(ExperimentalHazeMaterialsApi::class)
internal fun GlassBottomNavigation(
    selectedIndex: Int,
    hazeState: HazeState,
    onSelected: (Int) -> Unit,
) {
    val items = listOf(
        NavItem(Lang.t("Home", "Beranda"), Icons.Filled.Home),
        NavItem(Lang.t("Flash", "Flash"), Icons.Filled.FlashOn),
        NavItem(Lang.t("Backup", "Backup"), Icons.Filled.Backup),
        NavItem(Lang.t("About", "Tentang"), Icons.Filled.Info),
    )
    val shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp)
            .clip(shape)
            .hazeEffect(
                state = hazeState,
                style = HazeMaterials.thin(containerColor = Color(0xFF171A22)),
            ),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color(0x38FFFFFF)),
        shadowElevation = 10.dp,
        shape = shape,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEachIndexed { index, item ->
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onSelected(index) },
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF93C5FD),
                        selectedTextColor = Color(0xFF93C5FD),
                        unselectedIconColor = Color(0xFF9CA3AF),
                        unselectedTextColor = Color(0xFF9CA3AF),
                        indicatorColor = Color(0x332563EB),
                    ),
                )
            }
        }
    }
}
