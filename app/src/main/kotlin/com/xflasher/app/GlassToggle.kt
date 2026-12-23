package com.xflasher.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens

@Composable
internal fun GlassToggle(
    label: String,
    checked: Boolean,
    glass: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val commit by rememberUpdatedState(onChange)
    val travel = with(LocalDensity.current) { 22.dp.toPx() }
    var fraction by remember { mutableFloatStateOf(-1f) }
    val dragging = fraction >= 0f
    val position by animateDpAsState(if (checked) 22.dp else 0.dp, spring(0.8f), label = "Toggle")
    val track by animateColorAsState(if (checked) Color(0xFF267BFF) else Color(0xFF484D59), label = "Track")
    val backdrop = if (glass) rememberLayerBackdrop() else null
    val thumbSize by animateDpAsState(
        if (glass && (pressed || dragging)) 34.dp else 26.dp, spring(0.7f), label = "Lens"
    )
    Box(
        Modifier.size(62.dp, 48.dp)
            .semantics { contentDescription = label }
            .toggleable(checked, interactions, indication = null, role = Role.Switch, onValueChange = onChange)
            .pointerInput(checked, rtl, travel) {
                detectHorizontalDragGestures(
                    onDragCancel = { fraction = -1f },
                    onDragEnd = {
                        if (fraction >= 0f) commit(fraction >= 0.5f)
                        fraction = -1f
                    },
                ) { change, _ ->
                    change.consume()
                    val offset = (change.position.x - size.width / 2f) / travel
                    fraction = (0.5f + if (rtl) -offset else offset).coerceIn(0f, 1f)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(54.dp, 32.dp)) {
            val rail = Modifier.matchParentSize()
            if (backdrop == null) {
                Box(rail.background(track, CircleShape))
            } else {
                Box(rail.layerBackdrop(backdrop)
                    .background(Brush.verticalGradient(listOf(track, track.copy(alpha = 0.55f))), CircleShape)
                    .border(1.dp, Color(0x40FFFFFF), CircleShape))
            }
            val x = if (dragging) 22.dp * fraction else position
            val thumb = Modifier.align(Alignment.CenterStart)
                .offset(x = x + (32.dp - thumbSize) / 2)
                .requiredSize(thumbSize)
            if (backdrop == null) {
                Box(thumb.background(Color.White, CircleShape))
            } else {
                Box(thumb.drawBackdrop(
                    backdrop = backdrop,
                    shape = { CircleShape },
                    effects = { lens(9.dp.toPx(), 12.dp.toPx(), depthEffect = true) },
                    onDrawSurface = {
                        drawRect(Brush.verticalGradient(listOf(Color(0xDEFFFFFF), Color(0x65FFFFFF))))
                    },
                ).border(1.dp, Color(0xBDFFFFFF), CircleShape))
            }
        }
    }
}
