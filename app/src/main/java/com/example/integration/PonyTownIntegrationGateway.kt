package com.example.integration

import com.example.model.EspTarget
import java.util.Locale

enum class IntegrationConnectionState {
    NO_OFFICIAL_API
}

data class ResolvedGamePlayer(
    val playerId: String,
    val nickname: String,
    val mapRegion: String
)

sealed interface SpeedIntegrationResult {
    data class CompanionOnlySaved(
        val multiplier: Float,
        val message: String
    ) : SpeedIntegrationResult
}

sealed interface PlayerSearchResult {
    data object Idle : PlayerSearchResult
    data class ValidationError(val message: String) : PlayerSearchResult
    data class IntegrationUnsupported(
        val queriedNickname: String,
        val reason: String
    ) : PlayerSearchResult
    data class Resolved(val player: ResolvedGamePlayer) : PlayerSearchResult
}

sealed interface TeleportExecutionResult {
    data object Idle : TeleportExecutionResult
    data class IntegrationUnsupported(
        val targetNickname: String,
        val reason: String
    ) : TeleportExecutionResult
}

sealed interface EspTelemetryStatus {
    data object Disabled : EspTelemetryStatus
    data class AwaitingValidGameData(
        val enabledTargetsCount: Int,
        val totalTargetsCount: Int,
        val message: String
    ) : EspTelemetryStatus
}

interface PonyTownGameBridge {
    val connectionState: IntegrationConnectionState
    fun applySpeedSetting(multiplier: Float): SpeedIntegrationResult
    fun searchPlayer(nickname: String): PlayerSearchResult
    fun requestTeleport(targetNickname: String): TeleportExecutionResult
    fun evaluateEspState(espEnabled: Boolean, targets: List<EspTarget>): EspTelemetryStatus
}

/**
 * Cleanly isolated integration boundary for Pony Town.
 *
 * Because Pony Town does not provide an official Android SDK or public telemetry/control API,
 * all operations strictly avoid simulated coordinates, fake player matches, or deceptive speed claims.
 */
class DefaultPonyTownGameBridge : PonyTownGameBridge {

    override val connectionState: IntegrationConnectionState =
        IntegrationConnectionState.NO_OFFICIAL_API

    override fun applySpeedSetting(multiplier: Float): SpeedIntegrationResult {
        val formatted = String.format(Locale.US, "%.2fx", multiplier)
        return SpeedIntegrationResult.CompanionOnlySaved(
            multiplier = multiplier,
            message = "Preset $formatted disimpan di companion panel. Kecepatan di dalam game tidak berubah karena tidak ada integrasi API resmi Pony Town."
        )
    }

    override fun searchPlayer(nickname: String): PlayerSearchResult {
        val cleaned = nickname.trim()
        if (cleaned.isEmpty()) {
            return PlayerSearchResult.ValidationError("Masukkan nickname pemain terlebih dahulu.")
        }
        return PlayerSearchResult.IntegrationUnsupported(
            queriedNickname = cleaned,
            reason = "Pencarian pemain '$cleaned' belum didukung. Pony Town tidak menyediakan API resmi atau akses server langsung."
        )
    }

    override fun requestTeleport(targetNickname: String): TeleportExecutionResult {
        val label = targetNickname.trim().ifEmpty { "Target" }
        return TeleportExecutionResult.IntegrationUnsupported(
            targetNickname = label,
            reason = "Teleport ke '$label' belum didukung: tidak ada API resmi atau protokol integrasi game yang terhubung."
        )
    }

    override fun evaluateEspState(espEnabled: Boolean, targets: List<EspTarget>): EspTelemetryStatus {
        if (!espEnabled) {
            return EspTelemetryStatus.Disabled
        }
        val activeCount = targets.count { it.isEnabled }
        return EspTelemetryStatus.AwaitingValidGameData(
            enabledTargetsCount = activeCount,
            totalTargetsCount = targets.size,
            message = "ESP aktif dalam mode siaga ($activeCount/${targets.size} target dipantau). Menunggu data game yang valid — tidak ada lokasi palsu yang ditampilkan."
        )
    }
}
