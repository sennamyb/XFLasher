package com.xflasher.app

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info

private data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
internal fun GlassBottomNavigation(
    selectedIndex: Int,
    backdrop: Backdrop?,
    onSelected: (Int) -> Unit,
) {
    val items = listOf(
        NavItem(Lang.t("Home", "Beranda"), Icons.Filled.Home),
        NavItem(Lang.t("Flash", "Flash"), Icons.Filled.FlashOn),
        NavItem(Lang.t("Backup", "Backup"), Icons.Filled.Backup),
        NavItem(Lang.t("About", "Tentang"), Icons.Filled.Info),
    )
    val presses = remember { List(items.size) { MutableInteractionSource() } }
    var dragTab by remember { mutableIntStateOf(-1) }
    val held = presses.map { it.collectIsPressedAsState().value }.indexOf(true)
    val pressed = if (dragTab >= 0) dragTab else held
    val haptics = LocalHapticFeedback.current
    val lift = animateFloatAsState(
        if (backdrop != null && pressed >= 0) 1f else 0f, spring(0.66f, 250f), label = "Glass lift"
    )
    BoxWithConstraints(
        Modifier.padding(start = 19.dp, end = 19.dp, bottom = 6.dp)
            .widthIn(max = 480.dp).fillMaxWidth()
    ) {
        val surface = Modifier.matchParentSize()
        if (backdrop == null) {
            Box(surface.shadow(10.dp, CircleShape).background(Color(0xFF1A1A22), CircleShape))
        } else {
            Box(surface.drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    blur(8.dp.toPx())
                    lens(24.dp.toPx(), 24.dp.toPx(), depthEffect = true)
                },
                onDrawSurface = {
                    drawRect(if (Build.VERSION.SDK_INT >= 31) Color(0x66121212) else Color(0xE6121212))
                },
            ))
        }
        val width = (maxWidth - 8.dp) / items.size
        val position = animateDpAsState(
            width * (if (pressed >= 0) pressed else selectedIndex),
            spring(0.94f, 280f), label = "Tab position"
        )
        val pill = Modifier.matchParentSize().padding(4.dp).wrapContentSize(Alignment.CenterStart)
            .offset(x = position.value).width(width).fillMaxHeight()
            .graphicsLayer {
                scaleX = 1f + lift.value * 0.10f
                scaleY = 1f + lift.value * 9.dp.toPx() / size.height.coerceAtLeast(1f)
            }
        if (backdrop != null && pressed >= 0) {
            Box(pill.drawBackdrop(
                backdrop = backdrop,
                shape = { CircleShape },
                effects = {
                    blur(3.dp.toPx())
                    lens(12.dp.toPx(), 14.dp.toPx(), chromaticAberration = true)
                },
                onDrawSurface = { drawRect(Color(0x33FFFFFF)) },
            ))
        } else {
            val indicator = if (backdrop == null) Color(0xFF254779) else Color.White.copy(alpha = 0.14f)
            Box(pill.background(indicator, CircleShape))
        }
        val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
        val select by rememberUpdatedState(onSelected)
        Row(Modifier.fillMaxWidth().padding(4.dp).selectableGroup()
            .pointerInput(items.size, direction) {
                detectHorizontalDragGestures(
                    onDragCancel = { dragTab = -1 },
                    onDragEnd = {
                        if (dragTab >= 0) select(dragTab)
                        dragTab = -1
                    },
                ) { change, _ ->
                    change.consume()
                    val slot = (change.position.x * items.size / size.width).toInt()
                        .coerceIn(items.indices)
                    dragTab = if (direction == androidx.compose.ui.unit.LayoutDirection.Rtl)
                        items.lastIndex - slot else slot
                }
            }
        ) {
            items.forEachIndexed { index, item ->
                val selected = selectedIndex == index
                val highlighted = if (pressed >= 0) pressed == index else selected
                val tint = if (highlighted) Color.White else Color.White.copy(alpha = 0.74f)
                val zoom = animateFloatAsState(if (highlighted) 1.08f else 1f, label = "Icon")
                Column(
                    Modifier.weight(1f).clip(CircleShape)
                        .selectable(
                            selected = selected, role = Role.Tab,
                            interactionSource = presses[index], indication = null,
                            onClick = {
                                if (!selected) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelected(index)
                            },
                        )
                        .padding(vertical = 6.5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Icon(item.icon, null, Modifier.size(28.dp).graphicsLayer {
                        scaleX = zoom.value
                        scaleY = zoom.value
                    }, tint)
                    Text(item.label, color = tint, fontSize = 10.sp, lineHeight = 14.sp,
                        letterSpacing = 0.5.sp, maxLines = 1)
                }
            }
        }
    }
}
