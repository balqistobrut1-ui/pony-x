package com.example.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocationDisabled
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.integration.EspTelemetryStatus
import com.example.integration.PlayerSearchResult
import com.example.integration.TeleportExecutionResult
import com.example.model.PonyXSettings
import com.example.model.SpeedPreset
import com.example.ui.theme.LocalPonyXColors
import java.util.Locale

private enum class OverlayTab(val label: String, val icon: ImageVector) {
    SPEED("Speed", Icons.Rounded.Speed),
    TELEPORT("Teleport", Icons.Rounded.LocationDisabled),
    ESP("ESP", Icons.Rounded.Visibility),
    PANEL("Panel", Icons.Rounded.Tune)
}

@Composable
fun FloatingOverlayContent(
    settings: PonyXSettings,
    isExpanded: Boolean,
    isInputFocusable: Boolean,
    teleportQuery: String,
    searchResult: PlayerSearchResult,
    teleportResult: TeleportExecutionResult,
    espNicknameInput: String,
    espTelemetry: EspTelemetryStatus,
    onDrag: (Float, Float) -> Unit,
    onToggleExpanded: (Boolean) -> Unit,
    onCloseOverlay: () -> Unit,
    onToggleInputFocus: (Boolean) -> Unit,
    onSelectSpeedPreset: (SpeedPreset) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTeleportQueryChange: (String) -> Unit,
    onSearchPlayer: () -> Unit,
    onTriggerTeleport: () -> Unit,
    onEspMasterToggle: (Boolean) -> Unit,
    onEspNicknameChange: (String) -> Unit,
    onAddEspTarget: () -> Unit,
    onRemoveEspTarget: (String) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onOpenMainApp: () -> Unit
) {
    AnimatedContent(
        targetState = isExpanded,
        transitionSpec = {
            (fadeIn(spring()) + scaleIn(initialScale = 0.88f, animationSpec = spring()))
                .togetherWith(fadeOut(spring()) + scaleOut(targetScale = 0.88f, animationSpec = spring()))
        },
        label = "overlay_expand_collapse"
    ) { expanded ->
        if (!expanded) {
            CollapsedFloatingOrb(
                settings = settings,
                onDrag = onDrag,
                onExpand = { onToggleExpanded(true) }
            )
        } else {
            ExpandedFloatingPanel(
                settings = settings,
                isInputFocusable = isInputFocusable,
                teleportQuery = teleportQuery,
                searchResult = searchResult,
                teleportResult = teleportResult,
                espNicknameInput = espNicknameInput,
                espTelemetry = espTelemetry,
                onDrag = onDrag,
                onMinimize = { onToggleExpanded(false) },
                onCloseOverlay = onCloseOverlay,
                onToggleInputFocus = onToggleInputFocus,
                onSelectSpeedPreset = onSelectSpeedPreset,
                onSpeedChange = onSpeedChange,
                onTeleportQueryChange = onTeleportQueryChange,
                onSearchPlayer = onSearchPlayer,
                onTriggerTeleport = onTriggerTeleport,
                onEspMasterToggle = onEspMasterToggle,
                onEspNicknameChange = onEspNicknameChange,
                onAddEspTarget = onAddEspTarget,
                onRemoveEspTarget = onRemoveEspTarget,
                onOpacityChange = onOpacityChange,
                onOpenMainApp = onOpenMainApp
            )
        }
    }
}

@Composable
private fun CollapsedFloatingOrb(
    settings: PonyXSettings,
    onDrag: (Float, Float) -> Unit,
    onExpand: () -> Unit
) {
    val colors = LocalPonyXColors.current
    Surface(
        modifier = Modifier
            .graphicsLayer { alpha = settings.panelOpacity.coerceAtLeast(0.6f) }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onExpand)
            .testTag("overlay_collapsed_orb"),
        shape = RoundedCornerShape(28.dp),
        color = colors.voidBackground.copy(alpha = 0.92f),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(colors.neonAccent, colors.neonSecondary))
        ),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(colors.neonAccent, colors.neonAccent.copy(alpha = 0.25f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.panel_expand),
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = "PonyX",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = String.format(Locale.US, "%.2fx", settings.speedMultiplier),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (settings.espEnabled) colors.success else colors.neonSecondary
                )
            }
        }
    }
}

@Composable
private fun ExpandedFloatingPanel(
    settings: PonyXSettings,
    isInputFocusable: Boolean,
    teleportQuery: String,
    searchResult: PlayerSearchResult,
    teleportResult: TeleportExecutionResult,
    espNicknameInput: String,
    espTelemetry: EspTelemetryStatus,
    onDrag: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onCloseOverlay: () -> Unit,
    onToggleInputFocus: (Boolean) -> Unit,
    onSelectSpeedPreset: (SpeedPreset) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onTeleportQueryChange: (String) -> Unit,
    onSearchPlayer: () -> Unit,
    onTriggerTeleport: () -> Unit,
    onEspMasterToggle: (Boolean) -> Unit,
    onEspNicknameChange: (String) -> Unit,
    onAddEspTarget: () -> Unit,
    onRemoveEspTarget: (String) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onOpenMainApp: () -> Unit
) {
    val colors = LocalPonyXColors.current
    var activeTab by remember { mutableStateOf(OverlayTab.SPEED) }
    val shape = RoundedCornerShape(22.dp)

    Surface(
        modifier = Modifier
            .width(settings.panelSize.widthDp.dp)
            .heightIn(max = settings.panelSize.maxHeightDp.dp)
            .graphicsLayer { alpha = settings.panelOpacity }
            .clip(shape)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        colors.neonAccent.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.16f),
                        colors.neonSecondary.copy(alpha = 0.50f)
                    )
                ),
                shape = shape
            ),
        shape = shape,
        color = colors.voidBackground.copy(alpha = 0.92f),
        shadowElevation = 14.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Draggable Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                colors.neonAccent.copy(alpha = 0.24f),
                                colors.glassSurface.copy(alpha = 0.65f)
                            )
                        )
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    }
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragIndicator,
                        contentDescription = stringResource(R.string.panel_drag),
                        tint = colors.neonSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "PonyX",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.neonAccent.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "COMPANION",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.neonSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenMainApp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.fgs_action_open),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onMinimize,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("overlay_minimize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = stringResource(R.string.panel_minimize),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onCloseOverlay,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("overlay_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.panel_close),
                            tint = colors.danger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Compact Tab Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OverlayTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                activeTab = tab
                                if (tab == OverlayTab.SPEED || tab == OverlayTab.PANEL) {
                                    onToggleInputFocus(false)
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.neonAccent.copy(alpha = 0.25f) else colors.glassSurface.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) colors.neonAccent else Color.White.copy(alpha = 0.08f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) colors.neonSecondary else colors.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.textPrimary else colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            ) {
                when (activeTab) {
                    OverlayTab.SPEED -> OverlaySpeedTab(
                        settings = settings,
                        onSelectPreset = onSelectSpeedPreset,
                        onSpeedChange = onSpeedChange
                    )

                    OverlayTab.TELEPORT -> OverlayTeleportTab(
                        isInputFocusable = isInputFocusable,
                        query = teleportQuery,
                        searchResult = searchResult,
                        teleportResult = teleportResult,
                        onToggleInputFocus = onToggleInputFocus,
                        onQueryChange = onTeleportQueryChange,
                        onSearchPlayer = onSearchPlayer,
                        onTriggerTeleport = onTriggerTeleport
                    )

                    OverlayTab.ESP -> OverlayEspTab(
                        settings = settings,
                        isInputFocusable = isInputFocusable,
                        nicknameInput = espNicknameInput,
                        espTelemetry = espTelemetry,
                        onToggleInputFocus = onToggleInputFocus,
                        onMasterToggle = onEspMasterToggle,
                        onNicknameChange = onEspNicknameChange,
                        onAddTarget = onAddEspTarget,
                        onRemoveTarget = onRemoveEspTarget
                    )

                    OverlayTab.PANEL -> OverlayPanelTab(
                        settings = settings,
                        onOpacityChange = onOpacityChange,
                        onCloseOverlay = onCloseOverlay
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlaySpeedTab(
    settings: PonyXSettings,
    onSelectPreset: (SpeedPreset) -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    val colors = LocalPonyXColors.current
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kecepatan Companion",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textSecondary
            )
            Text(
                text = String.format(Locale.US, "%.2fx", settings.speedMultiplier),
                style = MaterialTheme.typography.titleLarge,
                color = colors.neonSecondary
            )
        }

        Slider(
            value = settings.speedMultiplier,
            onValueChange = onSpeedChange,
            valueRange = 0.5f..3.0f,
            colors = SliderDefaults.colors(
                thumbColor = colors.neonSecondary,
                activeTrackColor = colors.neonAccent,
                inactiveTrackColor = colors.glassSurfaceElevated
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(SpeedPreset.NORMAL, SpeedPreset.FAST, SpeedPreset.VERY_FAST).forEach { preset ->
                val selected = settings.speedPreset == preset
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectPreset(preset) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) colors.neonAccent.copy(alpha = 0.25f) else colors.glassSurface.copy(alpha = 0.6f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.neonAccent else Color.White.copy(alpha = 0.1f)
                    )
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) colors.textPrimary else colors.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        OverlayInfoPill(
            text = "Preset tersimpan. Tidak mengubah kecepatan in-game tanpa API resmi.",
            accent = colors.warning
        )
    }
}

@Composable
private fun OverlayTeleportTab(
    isInputFocusable: Boolean,
    query: String,
    searchResult: PlayerSearchResult,
    teleportResult: TeleportExecutionResult,
    onToggleInputFocus: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearchPlayer: () -> Unit,
    onTriggerTeleport: () -> Unit
) {
    val colors = LocalPonyXColors.current
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OverlayKeyboardFocusChip(
            isInputFocusable = isInputFocusable,
            onToggle = { onToggleInputFocus(!isInputFocusable) }
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            label = { Text("Nickname Pemain", style = MaterialTheme.typography.bodySmall) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.neonAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onSearchPlayer,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonAccent)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Search", style = MaterialTheme.typography.labelMedium)
            }
            Button(
                onClick = onTriggerTeleport,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.glassSurfaceElevated,
                    contentColor = colors.textPrimary
                )
            ) {
                Text("Teleport", style = MaterialTheme.typography.labelMedium)
            }
        }

        val statusText = when {
            teleportResult is TeleportExecutionResult.IntegrationUnsupported -> teleportResult.reason
            searchResult is PlayerSearchResult.IntegrationUnsupported -> searchResult.reason
            searchResult is PlayerSearchResult.ValidationError -> searchResult.message
            else -> stringResource(R.string.teleport_unsupported_status)
        }
        OverlayInfoPill(text = statusText, accent = colors.warning)
    }
}

@Composable
private fun OverlayEspTab(
    settings: PonyXSettings,
    isInputFocusable: Boolean,
    nicknameInput: String,
    espTelemetry: EspTelemetryStatus,
    onToggleInputFocus: (Boolean) -> Unit,
    onMasterToggle: (Boolean) -> Unit,
    onNicknameChange: (String) -> Unit,
    onAddTarget: () -> Unit,
    onRemoveTarget: (String) -> Unit
) {
    val colors = LocalPonyXColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Player ESP",
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )
            Switch(
                checked = settings.espEnabled,
                onCheckedChange = onMasterToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.neonAccent
                )
            )
        }

        OverlayKeyboardFocusChip(
            isInputFocusable = isInputFocusable,
            onToggle = { onToggleInputFocus(!isInputFocusable) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = nicknameInput,
                onValueChange = onNicknameChange,
                singleLine = true,
                placeholder = { Text("Nickname target", style = MaterialTheme.typography.bodySmall) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.neonAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onAddTarget,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.neonAccent)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.esp_add_target_btn), tint = Color.White)
            }
        }

        if (settings.espTargets.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 96.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(settings.espTargets, key = { it.id }) { target ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.glassSurface.copy(alpha = 0.65f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (target.alias.isNotBlank()) "${target.nickname} (${target.alias})" else target.nickname,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onRemoveTarget(target.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Hapus target",
                                tint = colors.danger,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        val infoText = when (espTelemetry) {
            is EspTelemetryStatus.Disabled -> "ESP nonaktif. Target tersimpan di perangkat."
            is EspTelemetryStatus.AwaitingValidGameData -> espTelemetry.message
        }
        OverlayInfoPill(
            text = infoText,
            accent = if (settings.espEnabled) colors.warning else colors.textMuted
        )
    }
}

@Composable
private fun OverlayPanelTab(
    settings: PonyXSettings,
    onOpacityChange: (Float) -> Unit,
    onCloseOverlay: () -> Unit
) {
    val colors = LocalPonyXColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Opacity Panel", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            Text(
                text = "${(settings.panelOpacity * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = colors.neonSecondary
            )
        }
        Slider(
            value = settings.panelOpacity,
            onValueChange = onOpacityChange,
            valueRange = 0.35f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = colors.neonSecondary,
                activeTrackColor = colors.neonAccent
            )
        )
        Button(
            onClick = onCloseOverlay,
            colors = ButtonDefaults.buttonColors(containerColor = colors.danger.copy(alpha = 0.85f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Matikan Floating Overlay", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun OverlayKeyboardFocusChip(
    isInputFocusable: Boolean,
    onToggle: () -> Unit
) {
    val colors = LocalPonyXColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(10.dp),
        color = if (isInputFocusable) colors.success.copy(alpha = 0.16f) else colors.glassSurface.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (isInputFocusable) colors.success.copy(alpha = 0.5f) else colors.neonAccent.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Keyboard,
                contentDescription = null,
                tint = if (isInputFocusable) colors.success else colors.neonSecondary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (isInputFocusable) "Mode Ketik Aktif (Ketuk untuk sentuh game)" else "Ketuk untuk aktifkan keyboard input",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun OverlayInfoPill(text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = LocalPonyXColors.current.textSecondary
            )
        }
    }
}
