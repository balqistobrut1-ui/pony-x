package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationDisabled
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.integration.PlayerSearchResult
import com.example.integration.TeleportExecutionResult
import com.example.model.SpeedPreset
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonPillChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalPonyXColors
import com.example.viewmodel.PonyXUiState
import java.util.Locale

@Composable
fun SpeedAndTeleportScreen(
    uiState: PonyXUiState,
    isWideScreen: Boolean,
    onSelectSpeedPreset: (SpeedPreset) -> Unit,
    onSpeedSliderChange: (Float) -> Unit,
    onTeleportQueryChange: (String) -> Unit,
    onSearchPlayer: () -> Unit,
    onTriggerTeleport: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isWideScreen) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    SpeedControlCard(
                        uiState = uiState,
                        onSelectSpeedPreset = onSelectSpeedPreset,
                        onSpeedSliderChange = onSpeedSliderChange,
                        modifier = Modifier.weight(1f)
                    )
                    PlayerTeleportCard(
                        uiState = uiState,
                        onTeleportQueryChange = onTeleportQueryChange,
                        onSearchPlayer = onSearchPlayer,
                        onTriggerTeleport = onTriggerTeleport,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                SpeedControlCard(
                    uiState = uiState,
                    onSelectSpeedPreset = onSelectSpeedPreset,
                    onSpeedSliderChange = onSpeedSliderChange
                )
            }
            item {
                PlayerTeleportCard(
                    uiState = uiState,
                    onTeleportQueryChange = onTeleportQueryChange,
                    onSearchPlayer = onSearchPlayer,
                    onTriggerTeleport = onTriggerTeleport
                )
            }
        }
    }
}

@Composable
private fun SpeedControlCard(
    uiState: PonyXUiState,
    onSelectSpeedPreset: (SpeedPreset) -> Unit,
    onSpeedSliderChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPonyXColors.current
    GlassCard(modifier = modifier) {
        SectionHeader(
            icon = Icons.Rounded.Speed,
            title = stringResource(R.string.speed_control_title),
            badgeText = uiState.settings.speedPreset.label.uppercase(Locale.US),
            badgeColor = colors.neonSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.voidBackground.copy(alpha = 0.65f))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.speed_current_label),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
                Text(
                    text = "Preset: ${uiState.settings.speedPreset.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.neonSecondary
                )
            }
            Text(
                text = String.format(Locale.US, "%.2fx", uiState.settings.speedMultiplier),
                style = MaterialTheme.typography.displaySmall,
                color = colors.neonAccent,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Slider(
            value = uiState.settings.speedMultiplier,
            onValueChange = onSpeedSliderChange,
            valueRange = 0.5f..3.0f,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("speed_slider"),
            colors = SliderDefaults.colors(
                thumbColor = colors.neonSecondary,
                activeTrackColor = colors.neonAccent,
                inactiveTrackColor = colors.voidBackground.copy(alpha = 0.7f)
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(SpeedPreset.NORMAL, SpeedPreset.FAST, SpeedPreset.VERY_FAST).forEach { preset ->
                NeonPillChip(
                    label = preset.label,
                    selected = uiState.settings.speedPreset == preset,
                    onClick = { onSelectSpeedPreset(preset) },
                    icon = Icons.Rounded.Bolt,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("speed_preset_${preset.name.lowercase(Locale.US)}")
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        StatusBanner(
            icon = Icons.Rounded.Info,
            title = "Pengaturan Lokal",
            message = uiState.speedStatusMessage.ifEmpty {
                stringResource(R.string.speed_integration_notice)
            },
            accentColor = colors.warning
        )
    }
}

@Composable
private fun PlayerTeleportCard(
    uiState: PonyXUiState,
    onTeleportQueryChange: (String) -> Unit,
    onSearchPlayer: () -> Unit,
    onTriggerTeleport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPonyXColors.current
    GlassCard(modifier = modifier) {
        SectionHeader(
            icon = Icons.Rounded.MyLocation,
            title = stringResource(R.string.teleport_title),
            badgeText = "NO API",
            badgeColor = colors.warning
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.teleportQueryInput,
            onValueChange = onTeleportQueryChange,
            singleLine = true,
            label = { Text(stringResource(R.string.teleport_nickname_label)) },
            placeholder = { Text(stringResource(R.string.teleport_nickname_hint)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.PersonSearch,
                    contentDescription = null,
                    tint = colors.neonSecondary
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.neonAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedLabelColor = colors.neonSecondary
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("teleport_nickname_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSearchPlayer,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("search_player_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.neonAccent)
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.teleport_search_btn), style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onTriggerTeleport,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("teleport_execute_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.7f))
            ) {
                Icon(
                    Icons.Rounded.LocationDisabled,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.teleport_btn),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.voidBackground.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.teleport_selected_target),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textMuted
                )
                Text(
                    text = uiState.selectedTeleportTarget ?: stringResource(R.string.teleport_no_target),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (uiState.selectedTeleportTarget != null) colors.neonSecondary else colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val bannerTitle: String
        val bannerMessage: String
        val bannerColor: Color

        when (val tpRes = uiState.teleportResult) {
            is TeleportExecutionResult.IntegrationUnsupported -> {
                bannerTitle = "Teleport Belum Didukung"
                bannerMessage = tpRes.reason
                bannerColor = colors.danger
            }
            TeleportExecutionResult.Idle -> {
                when (val searchRes = uiState.playerSearchResult) {
                    is PlayerSearchResult.ValidationError -> {
                        bannerTitle = "Input Kosong"
                        bannerMessage = searchRes.message
                        bannerColor = colors.warning
                    }
                    is PlayerSearchResult.IntegrationUnsupported -> {
                        bannerTitle = "Pencarian Tidak Tersedia"
                        bannerMessage = searchRes.reason
                        bannerColor = colors.warning
                    }
                    is PlayerSearchResult.Resolved -> {
                        bannerTitle = "Target Ditemukan"
                        bannerMessage = "${searchRes.player.nickname} (${searchRes.player.mapRegion})"
                        bannerColor = colors.success
                    }
                    PlayerSearchResult.Idle -> {
                        bannerTitle = "Status Integrasi"
                        bannerMessage = stringResource(R.string.teleport_unsupported_status)
                        bannerColor = colors.warning
                    }
                }
            }
        }

        StatusBanner(
            icon = Icons.Rounded.WarningAmber,
            title = bannerTitle,
            message = bannerMessage,
            accentColor = bannerColor
        )
    }
}
