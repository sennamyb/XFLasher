package com.xflasher.app

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info

private data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
internal fun GlassBottomNavigation(
    selectedIndex: Int,
    hazeState: HazeState?,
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
        if (hazeState != null && pressed >= 0) 1f else 0f, spring(0.66f, 250f), label = "Glass lift"
    )
    val rim = Brush.verticalGradient(
        listOf(Color(0x72FFFFFF), Color(0x19FFFFFF), Color(0x45FFFFFF))
    )
    BoxWithConstraints(
        Modifier.padding(start = 19.dp, end = 19.dp, bottom = 6.dp)
            .widthIn(max = 480.dp).fillMaxWidth()
    ) {
        val surface = Modifier.matchParentSize().shadow(10.dp, CircleShape).clip(CircleShape)
        if (hazeState == null) {
            Box(surface.background(Color(0xFF1A1A22)))
        } else {
            Box(
                surface.border(0.5.dp, rim, CircleShape)
                    .glassLens()
                    .hazeEffect(hazeState, style = HazeStyle(
                        backgroundColor = Color(0xFF121212),
                        tint = HazeTint(Color(0x80121824)),
                        blurRadius = 10.dp,
                    ))
            )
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
        val indicator = if (hazeState == null) Color(0xFF254779) else Color.White.copy(alpha = 0.17f)
        Box(pill.background(indicator, CircleShape))
        if (hazeState != null && pressed >= 0) {
            Box(
                pill
                    .clip(CircleShape).border(1.dp, rim, CircleShape)
                    .glassLens()
                    .hazeEffect(hazeState, style = HazeStyle(
                        backgroundColor = Color(0xFF121212),
                        tint = HazeTint(Color(0x44121212)), blurRadius = 3.dp,
                    ))
            )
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

// Only the backdrop is refracted. Labels and icons stay sharp.
@Composable
private fun Modifier.glassLens(): Modifier {
    if (Build.VERSION.SDK_INT < 33) return this
    val shader = remember {
        android.graphics.RuntimeShader("""
            uniform shader source;
            uniform float2 bounds;
            half4 main(float2 p) {
                float radius = bounds.y * 0.5;
                float2 center = float2(clamp(p.x, radius, max(radius, bounds.x - radius)), radius);
                float2 delta = p - center;
                float distanceToEdge = radius - length(delta);
                float edge = 1.0 - smoothstep(0.0, radius * 0.75, distanceToEdge);
                float2 normal = delta / max(length(delta), 0.001);
                float2 samplePoint = p - normal * radius * 0.42 * edge * edge;
                half4 color = source.eval(samplePoint);
                float light = abs(dot(normal, float2(0.45, -0.89)));
                return half4(color.rgb + half3(0.16 * edge * light * light), color.a);
            }
        """.trimIndent())
    }
    return graphicsLayer {
        shader.setFloatUniform("bounds", size.width, size.height)
        renderEffect = android.graphics.RenderEffect
            .createRuntimeShaderEffect(shader, "source").asComposeRenderEffect()
    }
}
