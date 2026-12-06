package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PanelSize
import com.example.model.PonyXThemeMode
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalPonyXColors
import com.example.viewmodel.PonyXUiState

@Composable
fun SettingsScreen(
    uiState: PonyXUiState,
    onToggleOverlay: (Boolean) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onPanelSizeSelect: (PanelSize) -> Unit,
    onThemeModeSelect: (PonyXThemeMode) -> Unit,
    onResetSettings: () -> Unit
) {
    val colors = LocalPonyXColors.current
    val isOverlayActive = uiState.isOverlayServiceRunning || uiState.settings.overlayEnabled

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                SectionHeader(
                    icon = Icons.Rounded.Layers,
                    title = stringResource(R.string.settings_overlay_toggle)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOverlayActive) "Overlay Aktif" else "Overlay Nonaktif",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Menampilkan panel mengambang di atas game",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = isOverlayActive,
                        onCheckedChange = onToggleOverlay,
                        modifier = Modifier.testTag("settings_overlay_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.neonAccent
                        )
                    )
                }
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    icon = Icons.Rounded.Opacity,
                    title = stringResource(R.string.settings_opacity_label),
                    badgeText = "${(uiState.settings.panelOpacity * 100).toInt()}%"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = uiState.settings.panelOpacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.35f..1.0f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_opacity_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = colors.neonSecondary,
                        activeTrackColor = colors.neonAccent,
                        inactiveTrackColor = colors.voidBackground.copy(alpha = 0.7f)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))
                SectionHeader(
                    icon = Icons.Rounded.AspectRatio,
                    title = stringResource(R.string.settings_size_label),
                    badgeText = "${uiState.settings.panelSize.widthDp}dp"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PanelSize.entries.forEach { size ->
                        NeonPillChip(
                            label = size.label,
                            selected = uiState.settings.panelSize == size,
                            onClick = { onPanelSizeSelect(size) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("panel_size_${size.name.lowercase()}")
                        )
                    }
                }
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_theme_label)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PonyXThemeMode.entries.forEach { mode ->
                        val selected = uiState.settings.themeMode == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onThemeModeSelect(mode) }
                                .testTag("theme_option_${mode.name.lowercase()}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) {
                                Color(mode.accentHex).copy(alpha = 0.18f)
                            } else {
                                colors.voidBackground.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) Color(mode.accentHex) else Color.White.copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(mode.backgroundHex))
                                            .border(3.dp, Color(mode.accentHex), CircleShape)
                                    )
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Terpilih",
                                        tint = Color(mode.accentHex)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(glowBorder = false) {
                StatusBanner(
                    icon = Icons.Rounded.Storage,
                    title = "Penyimpanan Permanen",
                    message = stringResource(R.string.settings_datastore_note),
                    accentColor = colors.success
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onResetSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reset_settings_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = colors.danger,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_reset_btn),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.danger
                    )
                }
            }
        }
    }
}
