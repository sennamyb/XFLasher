package com.xflasher.app.ui

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.xflasher.app.AppController
import com.xflasher.app.Lang
import com.xflasher.app.TerminalState

private data class NavDestination(
    val en: String,
    val id: String,
    val icon: ImageVector
)

private val destinations = listOf(
    NavDestination("Home", "Beranda", Icons.Outlined.Home),
    NavDestination("Flash", "Flash", FlashIcon),
    NavDestination("Backup", "Backup", BackupIcon),
    NavDestination("Tools", "Alat", ToolsIcon),
    NavDestination("About", "Tentang", Icons.Outlined.Info)
)

@Composable
fun XFlasherApp(controller: AppController) {
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val wide = LocalConfiguration.current.screenWidthDp >= 600

    val terminalRunning = controller.terminal?.running == true
    val keepScreen = controller.keepScreenOn

    DisposableEffect(terminalRunning, keepScreen) {
        val window = activity?.window
        if (window != null && terminalRunning && keepScreen) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(controller.message) {
        val m = controller.message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            controller.message = null
        }
    }

    BackHandler(enabled = controller.toolPage != null) {
        controller.toolPage = null
    }
    BackHandler(enabled = controller.toolPage == null && selectedTab != 0) {
        selectedTab = 0
    }

    fun selectTab(index: Int) {
        selectedTab = index
        if (index != 3) controller.toolPage = null
    }

    val content: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
            ) {
                key(controller.language) {
                    when (selectedTab) {
                        0 -> HomeScreen(controller, onNavigate = { selectTab(it) })
                        1 -> FlashScreen(controller)
                        2 -> BackupScreen(controller)
                        3 -> ToolsScreen(controller)
                        else -> AboutScreen(controller)
                    }
                }
            }
        }
    }

    if (wide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            MuiNavigationRail(
                selected = selectedTab,
                onSelect = { selectTab(it) }
            )
            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    content = { inner ->
                        Box(Modifier.fillMaxSize().padding(inner)) { content() }
                    }
                )
            }
        }
    } else {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                MuiBottomNav(
                    selected = selectedTab,
                    onSelect = { selectTab(it) }
                )
            }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner)) { content() }
        }
    }

    val terminal = controller.terminal
    if (terminal != null) {
        TerminalDialog(controller, terminal)
    }
}

@Composable
private fun MuiBottomNav(selected: Int, onSelect: (Int) -> Unit) {
    val animatedSelected by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = tween(durationMillis = 240),
        label = "bottomNavGlass"
    )
    val highlightFraction = (animatedSelected + 0.5f) / destinations.size
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassBar(highlightFraction = highlightFraction)
        ) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEachIndexed { index, item ->
                    val isSelected = selected == index
                    val tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                role = Role.Tab,
                                onClick = { onSelect(index) }
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 26.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .liquidGlassLens(active = isSelected, radius = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = Lang.t(item.en, item.id),
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.fillMaxWidth().windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun MuiNavigationRail(selected: Int, onSelect: (Int) -> Unit) {
    val animatedSelected by animateFloatAsState(
        targetValue = selected.toFloat(),
        animationSpec = tween(durationMillis = 240),
        label = "railGlass"
    )
    val highlightFraction = 0.13f + 0.34f * (animatedSelected / (destinations.size - 1).coerceAtLeast(1))
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(
                modifier = Modifier
                    .width(88.dp)
                    .fillMaxHeight()
                    .liquidGlassBar(highlightFraction = highlightFraction, vertical = true)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "XF",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    destinations.forEachIndexed { index, item ->
                        val isSelected = selected == index
                        val tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        Column(
                            modifier = Modifier
                                .width(72.dp)
                                .height(58.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .selectable(
                                    selected = isSelected,
                                    role = Role.Tab,
                                    onClick = { onSelect(index) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 44.dp, height = 26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                        else Color.Transparent
                                    )
                                    .liquidGlassLens(active = isSelected, radius = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = Lang.t(item.en, item.id),
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}

@Composable
private fun TerminalDialog(controller: AppController, state: TerminalState) {
    Dialog(
        onDismissRequest = {
            if (!state.running) controller.dismissTerminal()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        StatusChip(
                            text = state.badge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    val statusText = when {
                        state.running -> Lang.t("Operation in progress", "Operasi sedang berjalan")
                        state.success == true -> Lang.t("Completed", "Selesai")
                        else -> Lang.t("Failed", "Gagal")
                    }
                    val statusColor = when {
                        state.running -> MaterialTheme.colorScheme.primary
                        state.success == true -> StatusOk
                        else -> StatusDanger
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor
                    )
                    Spacer(Modifier.height(10.dp))
                    val p = state.progress
                    if (state.running) {
                        if (p != null && p.second > 0) {
                            val ratio = (p.first.toFloat() / p.second.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                drawStopIndicator = {}
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${(ratio * 100).toInt()}%  ${formatBytes(p.first)} / ${formatBytes(p.second)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else if (controller.enableAnim) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        } else {
                            Text(
                                text = Lang.t("Processing...", "Memproses..."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (!state.resultText.isNullOrBlank()) {
                        Text(
                            text = state.resultText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.success == true) StatusOk else StatusDanger
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    if (state.lines.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.running) {
                                    Lang.t("Waiting for command output...", "Menunggu keluaran perintah...")
                                } else {
                                    Lang.t("No log output was produced.", "Tidak ada log yang ditampilkan.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val verticalScroll = rememberScrollState()
                        val horizontalScroll = rememberScrollState()
                        LaunchedEffect(state.lines.size, verticalScroll.maxValue) {
                            verticalScroll.scrollTo(verticalScroll.maxValue)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .horizontalScroll(horizontalScroll)
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(verticalScroll)
                                    .padding(horizontal = 6.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                state.lines.forEach { line ->
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = controller.terminalFontSize.sp,
                                            lineHeight = (controller.terminalFontSize + 5).sp
                                        ),
                                        color = when {
                                            line.startsWith("ERROR") || line.contains("FAILED", ignoreCase = true) -> StatusDanger
                                            line.startsWith("WARNING") || line.startsWith("SKIP") -> StatusWarn
                                            line.startsWith("VERIFY OK") || line.startsWith("[OK]") -> StatusOk
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        softWrap = false,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                controller.copyText("XFLasher Log", state.lines.joinToString("\n"))
                            },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                        ) {
                            Text(Lang.t("Copy Log", "Salin log"), style = MaterialTheme.typography.labelLarge)
                        }
                        if (!state.running && state.success == true) {
                            OutlinedButton(
                                onClick = { controller.rebootDevice() },
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                            ) {
                                Text(Lang.t("Reboot", "Mulai ulang"), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { controller.dismissTerminal() },
                        enabled = !state.running,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                    ) {
                        Text(
                            style = MaterialTheme.typography.labelLarge,
                            text = if (state.running) {
                                Lang.t("Please wait...", "Mohon tunggu...")
                            } else {
                                Lang.t("Done", "Selesai")
                            }
                        )
                    }
                }
            }
        }
    }
}
