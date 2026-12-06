package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.di.PonyXDependencies
import com.example.integration.EspTelemetryStatus
import com.example.integration.IntegrationConnectionState
import com.example.integration.PlayerSearchResult
import com.example.integration.SpeedIntegrationResult
import com.example.integration.TeleportExecutionResult
import com.example.model.PanelSize
import com.example.model.PonyXSettings
import com.example.model.PonyXThemeMode
import com.example.model.SpeedPreset
import com.example.overlay.PonyXOverlayService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PonyXUiState(
    val settings: PonyXSettings = PonyXSettings(),
    val isOverlayServiceRunning: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val connectionState: IntegrationConnectionState = IntegrationConnectionState.NO_OFFICIAL_API,
    val speedStatusMessage: String = "",
    val teleportQueryInput: String = "",
    val selectedTeleportTarget: String? = null,
    val playerSearchResult: PlayerSearchResult = PlayerSearchResult.Idle,
    val teleportResult: TeleportExecutionResult = TeleportExecutionResult.Idle,
    val espNicknameInput: String = "",
    val espAliasInput: String = "",
    val espTelemetryStatus: EspTelemetryStatus = EspTelemetryStatus.Disabled,
    val snackbarMessage: String? = null
)

class PonyXViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = PonyXDependencies.getSettingsRepository(application)
    private val gameBridge = PonyXDependencies.getGameBridge()

    private val _hasOverlayPermission = MutableStateFlow(false)
    private val _hasNotificationPermission = MutableStateFlow(true)
    private val _teleportQueryInput = MutableStateFlow("")
    private val _selectedTeleportTarget = MutableStateFlow<String?>(null)
    private val _playerSearchResult = MutableStateFlow<PlayerSearchResult>(PlayerSearchResult.Idle)
    private val _teleportResult = MutableStateFlow<TeleportExecutionResult>(TeleportExecutionResult.Idle)
    private val _espNicknameInput = MutableStateFlow("")
    private val _espAliasInput = MutableStateFlow("")
    private val _speedStatusMessage = MutableStateFlow("")
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private data class PermissionAndInputState(
        val hasOverlayPerm: Boolean,
        val hasNotifPerm: Boolean,
        val tpQuery: String,
        val selectedTarget: String?,
        val searchResult: PlayerSearchResult,
        val tpResult: TeleportExecutionResult,
        val espNick: String,
        val espAlias: String,
        val speedMsg: String,
        val snackbar: String?
    )

    private val inputFlow = combine(
        _hasOverlayPermission,
        _hasNotificationPermission,
        _teleportQueryInput,
        _selectedTeleportTarget,
        _playerSearchResult
    ) { hasOverlay, hasNotif, tpQuery, selected, searchRes ->
        PermissionAndInputState(
            hasOverlayPerm = hasOverlay,
            hasNotifPerm = hasNotif,
            tpQuery = tpQuery,
            selectedTarget = selected,
            searchResult = searchRes,
            tpResult = TeleportExecutionResult.Idle,
            espNick = "",
            espAlias = "",
            speedMsg = "",
            snackbar = null
        )
    }.combine(_teleportResult) { acc, tpRes ->
        acc.copy(tpResult = tpRes)
    }.combine(_espNicknameInput) { acc, nick ->
        acc.copy(espNick = nick)
    }.combine(_espAliasInput) { acc, alias ->
        acc.copy(espAlias = alias)
    }.combine(_speedStatusMessage) { acc, speedMsg ->
        acc.copy(speedMsg = speedMsg)
    }.combine(_snackbarMessage) { acc, snackbar ->
        acc.copy(snackbar = snackbar)
    }

    val uiState: StateFlow<PonyXUiState> = combine(
        settingsRepository.settingsFlow,
        PonyXDependencies.isServiceRunning,
        inputFlow
    ) { settings, serviceRunning, inputs ->
        val speedFeedback = inputs.speedMsg.ifEmpty {
            when (val res = gameBridge.applySpeedSetting(settings.speedMultiplier)) {
                is SpeedIntegrationResult.CompanionOnlySaved -> res.message
            }
        }
        val espStatus = gameBridge.evaluateEspState(settings.espEnabled, settings.espTargets)

        PonyXUiState(
            settings = settings,
            isOverlayServiceRunning = serviceRunning,
            hasOverlayPermission = inputs.hasOverlayPerm,
            hasNotificationPermission = inputs.hasNotifPerm,
            connectionState = gameBridge.connectionState,
            speedStatusMessage = speedFeedback,
            teleportQueryInput = inputs.tpQuery,
            selectedTeleportTarget = inputs.selectedTarget,
            playerSearchResult = inputs.searchResult,
            teleportResult = inputs.tpResult,
            espNicknameInput = inputs.espNick,
            espAliasInput = inputs.espAlias,
            espTelemetryStatus = espStatus,
            snackbarMessage = inputs.snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PonyXUiState()
    )

    fun refreshPermissions(context: Context, notificationGranted: Boolean) {
        _hasOverlayPermission.value = Settings.canDrawOverlays(context)
        _hasNotificationPermission.value = notificationGranted
    }

    fun setOverlayEnabled(context: Context, enabled: Boolean) {
        if (enabled) {
            if (!Settings.canDrawOverlays(context)) {
                _hasOverlayPermission.value = false
                _snackbarMessage.value = "Berikan izin 'Tampil di atas aplikasi lain' terlebih dahulu."
                return
            }
            val intent = Intent(context, PonyXOverlayService::class.java).apply {
                action = PonyXOverlayService.ACTION_START_OVERLAY
            }
            ContextCompat.startForegroundService(context, intent)
            viewModelScope.launch {
                settingsRepository.setOverlayEnabled(true)
            }
        } else {
            val intent = Intent(context, PonyXOverlayService::class.java).apply {
                action = PonyXOverlayService.ACTION_STOP_OVERLAY
            }
            context.startService(intent)
            viewModelScope.launch {
                settingsRepository.setOverlayEnabled(false)
            }
        }
    }

    fun selectSpeedPreset(preset: SpeedPreset) {
        updateSpeed(preset.multiplier, preset)
    }

    fun updateSpeed(multiplier: Float, preset: SpeedPreset = SpeedPreset.fromMultiplier(multiplier)) {
        viewModelScope.launch {
            settingsRepository.setSpeed(multiplier, preset)
            when (val result = gameBridge.applySpeedSetting(multiplier)) {
                is SpeedIntegrationResult.CompanionOnlySaved -> {
                    _speedStatusMessage.value = result.message
                }
            }
        }
    }

    fun onTeleportQueryChanged(value: String) {
        _teleportQueryInput.value = value
    }

    fun searchPlayer() {
        val result = gameBridge.searchPlayer(_teleportQueryInput.value)
        _playerSearchResult.value = result
        _selectedTeleportTarget.value = when (result) {
            is PlayerSearchResult.IntegrationUnsupported -> result.queriedNickname
            is PlayerSearchResult.Resolved -> result.player.nickname
            else -> null
        }
        _teleportResult.value = TeleportExecutionResult.Idle
    }

    fun triggerTeleport() {
        val target = _selectedTeleportTarget.value ?: _teleportQueryInput.value.trim()
        _teleportResult.value = gameBridge.requestTeleport(target)
    }

    fun onEspNicknameChanged(value: String) {
        _espNicknameInput.value = value
    }

    fun onEspAliasChanged(value: String) {
        _espAliasInput.value = value
    }

    fun addEspTarget() {
        val nickname = _espNicknameInput.value.trim()
        if (nickname.isEmpty()) {
            _snackbarMessage.value = "Masukkan nickname pemain sebelum menambahkan target."
            return
        }
        val alias = _espAliasInput.value.trim()
        viewModelScope.launch {
            settingsRepository.addEspTarget(nickname = nickname, alias = alias)
            _espNicknameInput.value = ""
            _espAliasInput.value = ""
            _snackbarMessage.value = "Target '$nickname' disimpan ke daftar ESP."
        }
    }

    fun toggleEspMaster(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setEspEnabled(enabled)
        }
    }

    fun toggleEspTarget(targetId: String) {
        viewModelScope.launch {
            settingsRepository.toggleEspTarget(targetId)
        }
    }

    fun removeEspTarget(targetId: String) {
        viewModelScope.launch {
            settingsRepository.removeEspTarget(targetId)
        }
    }

    fun updatePanelOpacity(opacity: Float) {
        viewModelScope.launch {
            settingsRepository.setPanelOpacity(opacity)
        }
    }

    fun updatePanelSize(size: PanelSize) {
        viewModelScope.launch {
            settingsRepository.setPanelSize(size)
        }
    }

    fun updateThemeMode(themeMode: PonyXThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(themeMode)
        }
    }

    fun resetAllSettings(context: Context) {
        viewModelScope.launch {
            settingsRepository.resetSettings()
            val stopIntent = Intent(context, PonyXOverlayService::class.java).apply {
                action = PonyXOverlayService.ACTION_STOP_OVERLAY
            }
            context.startService(stopIntent)
            _teleportQueryInput.value = ""
            _selectedTeleportTarget.value = null
            _playerSearchResult.value = PlayerSearchResult.Idle
            _teleportResult.value = TeleportExecutionResult.Idle
            _speedStatusMessage.value = ""
            _snackbarMessage.value = "Semua pengaturan PonyX telah dikembalikan ke default."
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
