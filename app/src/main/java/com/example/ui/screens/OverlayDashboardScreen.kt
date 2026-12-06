package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBanner
import com.example.ui.theme.LocalPonyXColors
import com.example.viewmodel.PonyXUiState
import java.util.Locale

@Composable
fun OverlayDashboardScreen(
    uiState: PonyXUiState,
    isWideScreen: Boolean,
    onToggleOverlay: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onNavigateToSpeed: () -> Unit,
    onNavigateToEsp: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val colors = LocalPonyXColors.current
    val isOverlayActive = uiState.isOverlayServiceRunning || uiState.settings.overlayEnabled

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroOverlayCard(
                isOverlayActive = isOverlayActive,
                hasOverlayPermission = uiState.hasOverlayPermission,
                onToggleOverlay = onToggleOverlay,
                onRequestOverlayPermission = onRequestOverlayPermission
            )
        }

        if (!uiState.hasOverlayPermission || !uiState.hasNotificationPermission) {
            item {
                PermissionsCard(
                    hasOverlayPermission = uiState.hasOverlayPermission,
                    hasNotificationPermission = uiState.hasNotificationPermission,
                    onRequestOverlayPermission = onRequestOverlayPermission,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
        }

        item {
            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickMetricTile(
                        icon = Icons.Rounded.Speed,
                        label = "Speed Preset",
                        value = String.format(Locale.US, "%.2fx", uiState.settings.speedMultiplier),
                        subtitle = uiState.settings.speedPreset.label,
                        onClick = onNavigateToSpeed,
                        modifier = Modifier.weight(1f)
                    )
                    QuickMetricTile(
                        icon = Icons.Rounded.Visibility,
                        label = "Player ESP",
                        value = if (uiState.settings.espEnabled) "SIAGA" else "OFF",
                        subtitle = "${uiState.settings.espTargets.size} target",
                        onClick = onNavigateToEsp,
                        modifier = Modifier.weight(1f)
                    )
                    QuickMetricTile(
                        icon = Icons.Rounded.Tune,
                        label = "Panel Overlay",
                        value = "${(uiState.settings.panelOpacity * 100).toInt()}%",
                        subtitle = uiState.settings.panelSize.label,
                        onClick = onNavigateToSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickMetricTile(
                            icon = Icons.Rounded.Speed,
                            label = "Speed Preset",
                            value = String.format(Locale.US, "%.2fx", uiState.settings.speedMultiplier),
                            subtitle = uiState.settings.speedPreset.label,
                            onClick = onNavigateToSpeed,
                            modifier = Modifier.weight(1f)
                        )
                        QuickMetricTile(
                            icon = Icons.Rounded.Visibility,
                            label = "Player ESP",
                            value = if (uiState.settings.espEnabled) "SIAGA" else "OFF",
                            subtitle = "${uiState.settings.espTargets.size} target",
                            onClick = onNavigateToEsp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    QuickMetricTile(
                        icon = Icons.Rounded.Tune,
                        label = "Tampilan Panel",
                        value = "${uiState.settings.panelSize.label} • ${(uiState.settings.panelOpacity * 100).toInt()}%",
                        subtitle = uiState.settings.themeMode.displayName,
                        onClick = onNavigateToSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            GlassCard(glowBorder = false) {
                SectionHeader(
                    icon = Icons.Rounded.Security,
                    title = "Transparansi Integrasi",
                    badgeText = "COMPANION",
                    badgeColor = colors.warning
                )
                Spacer(modifier = Modifier.height(12.dp))
                StatusBanner(
                    icon = Icons.Rounded.WarningAmber,
                    title = "Tidak Ada Akses API Game Pony Town",
                    message = "PonyX berjalan sebagai floating companion panel native menggunakan WindowManager & Foreground Service. Fitur Speed, Teleport, dan ESP menyiapkan kontrol & arsitektur tanpa memalsukan data game.",
                    accentColor = colors.warning
                )
            }
        }
    }
}

@Composable
private fun HeroOverlayCard(
    isOverlayActive: Boolean,
    hasOverlayPermission: Boolean,
    onToggleOverlay: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    val colors = LocalPonyXColors.current
    val statusColor by animateColorAsState(
        targetValue = if (isOverlayActive) colors.success else colors.neonSecondary,
        animationSpec = spring(),
        label = "hero_status_color"
    )
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(colors.neonAccent.copy(alpha = 0.7f), Color.White.copy(alpha = 0.16f))
                ),
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.ponyx_hero_banner_1796528151419),
            contentDescription = "PonyX futuristic neon horizon banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.voidBackground.copy(alpha = 0.45f),
                            colors.voidBackground.copy(alpha = 0.88f),
                            colors.voidBackground.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.neonAccent.copy(alpha = 0.25f))
                            .border(1.dp, colors.neonAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.neonSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.tagline),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Text(
                            text = if (isOverlayActive) "AKTIF" else "STANDBY",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.overlay_drag_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            if (hasOverlayPermission) {
                Button(
                    onClick = { onToggleOverlay(!isOverlayActive) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("toggle_overlay_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverlayActive) colors.danger else colors.neonAccent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PowerSettingsNew,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOverlayActive) {
                            stringResource(R.string.overlay_disable_action)
                        } else {
                            stringResource(R.string.overlay_enable_action)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Button(
                    onClick = onRequestOverlayPermission,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("grant_overlay_permission_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.neonAccent,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.overlay_grant_permission),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionsCard(
    hasOverlayPermission: Boolean,
    hasNotificationPermission: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val colors = LocalPonyXColors.current
    GlassCard {
        SectionHeader(
            icon = Icons.Rounded.Layers,
            title = "Izin Sistem Diperlukan",
            badgeText = "SETUP",
            badgeColor = colors.neonSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (!hasOverlayPermission) {
            StatusBanner(
                icon = Icons.Rounded.Layers,
                title = stringResource(R.string.overlay_permission_title),
                message = stringResource(R.string.overlay_permission_missing),
                accentColor = colors.neonSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRequestOverlayPermission,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.neonAccent)
            ) {
                Text(stringResource(R.string.overlay_grant_permission), color = colors.textPrimary)
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.overlay_permission_granted), style = MaterialTheme.typography.bodyMedium, color = colors.success)
            }
        }

        if (!hasNotificationPermission) {
            Spacer(modifier = Modifier.height(12.dp))
            StatusBanner(
                icon = Icons.Rounded.NotificationsActive,
                title = stringResource(R.string.overlay_notification_title),
                message = stringResource(R.string.overlay_notification_desc),
                accentColor = colors.warning
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRequestNotificationPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("grant_notification_permission_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.warning)
            ) {
                Text(stringResource(R.string.overlay_notification_grant), color = colors.textPrimary)
            }
        }
    }
}

@Composable
private fun QuickMetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPonyXColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = colors.glassSurface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, colors.neonAccent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.neonSecondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.neonSecondary
            )
        }
    }
}
