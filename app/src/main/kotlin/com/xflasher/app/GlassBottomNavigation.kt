package com.xflasher.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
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
    val rim = Brush.verticalGradient(
        listOf(Color(0x85FFFFFF), Color(0x16FFFFFF), Color(0x40B3D6FF))
    )
    BoxWithConstraints(
        Modifier
            .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .shadow(12.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .hazeEffect(hazeState, style = HazeMaterials.ultraThin(Color(0xFF151924)))
            .background(Brush.verticalGradient(listOf(Color(0x23FFFFFF), Color(0x052A477E))))
            .border(1.dp, rim, CircleShape)
            .padding(6.dp)
    ) {
        val tabWidth = maxWidth / items.size
        val position = animateDpAsState(tabWidth * selectedIndex, label = "Selected tab")
        Box(
            Modifier.matchParentSize().wrapContentSize(Alignment.CenterStart)
                .offset(x = position.value)
                .width(tabWidth).fillMaxHeight()
                .background(Brush.verticalGradient(listOf(Color(0x5A92C4FF), Color(0x302C80FF))), CircleShape)
                .border(1.dp, rim, CircleShape)
        )
        Row(Modifier.fillMaxWidth().selectableGroup()) {
            items.forEachIndexed { index, item ->
                val selected = selectedIndex == index
                val tint = if (selected) Color.White else Color(0xFFCAD2E0)
                Column(
                    Modifier.weight(1f).heightIn(min = 56.dp).clip(CircleShape)
                        .selectable(selected, role = Role.Tab, onClick = { onSelected(index) })
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(item.icon, contentDescription = null, tint = tint)
                    Text(item.label, color = tint, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}
