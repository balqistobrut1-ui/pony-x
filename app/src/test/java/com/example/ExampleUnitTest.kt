package com.example

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.data.SettingsRepository
import com.example.integration.DefaultPonyTownGameBridge
import com.example.integration.EspTelemetryStatus
import com.example.integration.PlayerSearchResult
import com.example.integration.SpeedIntegrationResult
import com.example.integration.TeleportExecutionResult
import com.example.model.PanelSize
import com.example.model.PonyXThemeMode
import com.example.model.SpeedPreset
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExampleUnitTest {

    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    @Test
    fun settingsRepositoryPersistsAndResetsCorrectly() = runTest {
        val dataStoreFile = File(tmpFolder.root, "test_ponyx.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { dataStoreFile }
        )
        val repo = SettingsRepository(dataStore)

        repo.setPanelOpacity(0.65f)
        repo.setPanelSize(PanelSize.LARGE)
        repo.setThemeMode(PonyXThemeMode.CYBER_AMETHYST)
        repo.setSpeed(1.5f, SpeedPreset.FAST)
        repo.setEspEnabled(true)
        repo.addEspTarget("StarlightNova", "Leader")

        val updated = repo.settingsFlow.first()
        assertEquals(0.65f, updated.panelOpacity, 0.001f)
        assertEquals(PanelSize.LARGE, updated.panelSize)
        assertEquals(PonyXThemeMode.CYBER_AMETHYST, updated.themeMode)
        assertEquals(1.5f, updated.speedMultiplier, 0.001f)
        assertEquals(SpeedPreset.FAST, updated.speedPreset)
        assertTrue(updated.espEnabled)
        assertEquals(1, updated.espTargets.size)
        assertEquals("StarlightNova", updated.espTargets.first().nickname)
        assertEquals("Leader", updated.espTargets.first().alias)

        val targetId = updated.espTargets.first().id
        repo.toggleEspTarget(targetId)
        assertFalse(repo.settingsFlow.first().espTargets.first().isEnabled)

        repo.removeEspTarget(targetId)
        assertTrue(repo.settingsFlow.first().espTargets.isEmpty())

        repo.resetSettings()
        val reset = repo.settingsFlow.first()
        assertFalse(reset.espEnabled)
        assertEquals(0.90f, reset.panelOpacity, 0.001f)
        assertEquals(PanelSize.MEDIUM, reset.panelSize)
        assertEquals(PonyXThemeMode.NEON_VOID, reset.themeMode)
    }

    @Test
    fun gameBridgeReportsHonestUnsupportedStates() {
        val bridge = DefaultPonyTownGameBridge()

        val speedRes = bridge.applySpeedSetting(2.25f)
        assertTrue(speedRes is SpeedIntegrationResult.CompanionOnlySaved)

        val emptySearch = bridge.searchPlayer("   ")
        assertTrue(emptySearch is PlayerSearchResult.ValidationError)

        val validSearch = bridge.searchPlayer("MoonDancer")
        assertTrue(validSearch is PlayerSearchResult.IntegrationUnsupported)

        val tpRes = bridge.requestTeleport("MoonDancer")
        assertTrue(tpRes is TeleportExecutionResult.IntegrationUnsupported)

        val espOff = bridge.evaluateEspState(espEnabled = false, targets = emptyList())
        assertEquals(EspTelemetryStatus.Disabled, espOff)

        val espOn = bridge.evaluateEspState(espEnabled = true, targets = emptyList())
        assertTrue(espOn is EspTelemetryStatus.AwaitingValidGameData)
    }
}
