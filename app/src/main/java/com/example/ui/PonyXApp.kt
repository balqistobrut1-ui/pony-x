package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.OverlayDashboardScreen
import com.example.ui.screens.PlayerEspScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedAndTeleportScreen
import com.example.ui.theme.LocalPonyXColors
import com.example.ui.theme.PonyXTheme
import com.example.viewmodel.PonyXViewModel

enum class MainTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    OVERLAY(R.string.nav_overlay, Icons.Rounded.Layers, Icons.Outlined.Layers),
    CONTROLS(R.string.nav_controls, Icons.Rounded.Speed, Icons.Outlined.Speed),
    ESP(R.string.nav_esp, Icons.Rounded.Visibility, Icons.Outlined.Visibility),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun PonyXApp(
    viewModel: PonyXViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(MainTab.OVERLAY) }
    val snackbarHostState = remember { SnackbarHostState() }

    val checkNotificationPermission: () -> Boolean = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshPermissions(context, granted)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshPermissions(context, checkNotificationPermission())
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    BackHandler(enabled = currentTab != MainTab.OVERLAY) {
        currentTab = MainTab.OVERLAY
    }

    val openOverlayPermissionSettings: () -> Unit = {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    PonyXTheme(themeMode = uiState.settings.themeMode) {
        val colors = LocalPonyXColors.current
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colors.neonAccent.copy(alpha = 0.22f),
                            colors.voidBackground,
                            colors.voidBackground
                        )
                    )
                )
        ) {
            val isWideScreen = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = colors.glassSurface.copy(alpha = 0.92f),
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.titleRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.titleRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.neonSecondary,
                                        selectedTextColor = colors.textPrimary,
                                        indicatorColor = colors.neonAccent.copy(alpha = 0.25f),
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isWideScreen) {
                        NavigationRail(
                            containerColor = colors.glassSurface.copy(alpha = 0.82f)
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.titleRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tab.titleRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = colors.neonSecondary,
                                        selectedTextColor = colors.textPrimary,
                                        indicatorColor = colors.neonAccent.copy(alpha = 0.25f),
                                        unselectedIconColor = colors.textMuted,
                                        unselectedTextColor = colors.textMuted
                                    )
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 960.dp)
                        ) {
                            Crossfade(
                                targetState = currentTab,
                                label = "main_tab_crossfade"
                            ) { tab ->
                                when (tab) {
                                    MainTab.OVERLAY -> OverlayDashboardScreen(
                                        uiState = uiState,
                                        isWideScreen = isWideScreen,
                                        onToggleOverlay = { enabled ->
                                            viewModel.setOverlayEnabled(context, enabled)
                                        },
                                        onRequestOverlayPermission = openOverlayPermissionSettings,
                                        onRequestNotificationPermission = requestNotificationPermission,
                                        onNavigateToSpeed = { currentTab = MainTab.CONTROLS },
                                        onNavigateToEsp = { currentTab = MainTab.ESP },
                                        onNavigateToSettings = { currentTab = MainTab.SETTINGS }
                                    )

                                    MainTab.CONTROLS -> SpeedAndTeleportScreen(
                                        uiState = uiState,
                                        isWideScreen = isWideScreen,
                                        onSelectSpeedPreset = viewModel::selectSpeedPreset,
                                        onSpeedSliderChange = { value ->
                                            viewModel.updateSpeed(value)
                                        },
                                        onTeleportQueryChange = viewModel::onTeleportQueryChanged,
                                        onSearchPlayer = viewModel::searchPlayer,
                                        onTriggerTeleport = viewModel::triggerTeleport
                                    )

                                    MainTab.ESP -> PlayerEspScreen(
                                        uiState = uiState,
                                        onToggleEspMaster = viewModel::toggleEspMaster,
                                        onNicknameChange = viewModel::onEspNicknameChanged,
                                        onAliasChange = viewModel::onEspAliasChanged,
                                        onAddTarget = viewModel::addEspTarget,
                                        onToggleTarget = viewModel::toggleEspTarget,
                                        onRemoveTarget = viewModel::removeEspTarget
                                    )

                                    MainTab.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        onToggleOverlay = { enabled ->
                                            viewModel.setOverlayEnabled(context, enabled)
                                        },
                                        onOpacityChange = viewModel::updatePanelOpacity,
                                        onPanelSizeSelect = viewModel::updatePanelSize,
                                        onThemeModeSelect = viewModel::updateThemeMode,
                                        onResetSettings = {
                                            viewModel.resetAllSettings(context)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
