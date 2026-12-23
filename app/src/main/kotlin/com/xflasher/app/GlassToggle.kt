package com.xflasher.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Switch
import com.xflasher.app.glass.LiquidButton
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.xflasher.app.glass.LiquidToggle

@Composable
internal fun GlassToggle(label: String, checked: Boolean, glass: Boolean, onChange: (Boolean) -> Unit) {
    val current by rememberUpdatedState(checked)
    val commit by rememberUpdatedState(onChange)
    val area = Modifier.size(64.dp, 48.dp).semantics { contentDescription = label }
    if (glass) {
        // The dialog is a separate window. Only its solid row and the track feed the lens.
        LiquidToggle(
            selected = { current },
            onSelect = { commit(it) },
            backdrop = rememberCanvasBackdrop { drawRect(Color(0xFF181A22)) },
            modifier = area.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                onClick { commit(!current); true }
            },
        )
    } else {
        Box(Modifier.size(64.dp, 48.dp), contentAlignment = Alignment.Center) {
            Switch(checked, onChange, Modifier.semantics { contentDescription = label },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = Color(0xFF3286FF),
                    checkedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFF454958),
                    uncheckedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color(0xFFE2E6EF),
                ))
        }
    }
}

@Composable
internal fun SettingsDoneButton(glass: Boolean, dismiss: () -> Unit) {
    val label = Lang.t("Done", "Selesai")
    if (glass) {
        LiquidButton(
            onClick = dismiss,
            backdrop = rememberCanvasBackdrop { drawRect(Color(0xFF13151D)) },
            tint = Color(0xFF2563EB),
        ) { Text(label, color = Color.White) }
    } else {
        Button(onClick = dismiss, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))) { Text(label) }
    }
}
