package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.integration.EspTelemetryStatus
import com.example.model.EspTarget
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalPonyXColors
import com.example.viewmodel.PonyXUiState

@Composable
fun PlayerEspScreen(
    uiState: PonyXUiState,
    onToggleEspMaster: (Boolean) -> Unit,
    onNicknameChange: (String) -> Unit,
    onAliasChange: (String) -> Unit,
    onAddTarget: () -> Unit,
    onToggleTarget: (String) -> Unit,
    onRemoveTarget: (String) -> Unit
) {
    val colors = LocalPonyXColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("esp_targets_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.settings.espEnabled) {
                                        colors.neonAccent.copy(alpha = 0.25f)
                                    } else {
                                        colors.voidBackground.copy(alpha = 0.6f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.settings.espEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = if (uiState.settings.espEnabled) colors.neonSecondary else colors.textMuted
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.esp_toggle_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = if (uiState.settings.espEnabled) "Siaga (Menunggu Telemetry Valid)" else "Nonaktif",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.settings.espEnabled) colors.warning else colors.textSecondary
                            )
                        }
                    }

                    Switch(
                        checked = uiState.settings.espEnabled,
                        onCheckedChange = onToggleEspMaster,
                        modifier = Modifier.testTag("esp_master_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.neonAccent
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                val statusMsg = when (val telemetry = uiState.espTelemetryStatus) {
                    is EspTelemetryStatus.Disabled -> stringResource(R.string.esp_integration_waiting)
                    is EspTelemetryStatus.AwaitingValidGameData -> telemetry.message
                }
                StatusBanner(
                    icon = Icons.Rounded.WarningAmber,
                    title = "Arsitektur Deteksi Pemain",
                    message = statusMsg,
                    accentColor = if (uiState.settings.espEnabled) colors.warning else colors.neonSecondary
                )
            }
        }

        item {
            GlassCard {
                SectionHeader(
                    icon = Icons.Rounded.Radar,
                    title = stringResource(R.string.esp_title),
                    badgeText = "${uiState.settings.espTargets.size} TARGET"
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = uiState.espNicknameInput,
                    onValueChange = onNicknameChange,
                    singleLine = true,
                    label = { Text(stringResource(R.string.esp_nickname_label)) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Tag, contentDescription = null, tint = colors.neonSecondary)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.neonAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("esp_nickname_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.espAliasInput,
                    onValueChange = onAliasChange,
                    singleLine = true,
                    label = { Text(stringResource(R.string.esp_alias_label)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.neonAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("esp_alias_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onAddTarget,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_esp_target_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.neonAccent)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.esp_add_target_btn), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.esp_saved_targets),
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (uiState.settings.espTargets.isEmpty()) {
            item {
                GlassCard(glowBorder = false) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = stringResource(R.string.esp_empty_targets),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        } else {
            items(uiState.settings.espTargets, key = { it.id }) { target ->
                EspTargetRow(
                    target = target,
                    onToggle = { onToggleTarget(target.id) },
                    onRemove = { onRemoveTarget(target.id) }
                )
            }
        }
    }
}

@Composable
private fun EspTargetRow(
    target: EspTarget,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalPonyXColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.glassSurface.copy(alpha = 0.78f),
        border = BorderStroke(
            1.dp,
            if (target.isEnabled) colors.neonAccent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.1f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = target.isEnabled,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.neonAccent,
                    uncheckedColor = colors.textMuted
                )
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = target.nickname,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (target.alias.isNotBlank()) {
                    Text(
                        text = "Alias: ${target.alias}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.neonSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_esp_target_${target.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Hapus ${target.nickname}",
                    tint = colors.danger
                )
            }
        }
    }
}
