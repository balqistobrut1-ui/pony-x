package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.EspTarget
import com.example.model.PanelSize
import com.example.model.PonyXSettings
import com.example.model.PonyXThemeMode
import com.example.model.SpeedPreset
import java.io.IOException
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.ponyXDataStore: DataStore<Preferences> by preferencesDataStore(name = "ponyx_settings")

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.ponyXDataStore)

    private object Keys {
        val OVERLAY_ENABLED = booleanPreferencesKey("overlay_enabled")
        val PANEL_OPACITY = floatPreferencesKey("panel_opacity")
        val PANEL_SIZE = stringPreferencesKey("panel_size")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SPEED_MULTIPLIER = floatPreferencesKey("speed_multiplier")
        val SPEED_PRESET = stringPreferencesKey("speed_preset")
        val ESP_ENABLED = booleanPreferencesKey("esp_enabled")
        val ESP_TARGETS = stringPreferencesKey("esp_targets")
    }

    val settingsFlow: Flow<PonyXSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val speedValue = (prefs[Keys.SPEED_MULTIPLIER] ?: SpeedPreset.NORMAL.multiplier)
                .coerceIn(0.5f, 3.0f)
            val storedPreset = prefs[Keys.SPEED_PRESET]?.let { raw ->
                runCatching { SpeedPreset.valueOf(raw) }.getOrNull()
            } ?: SpeedPreset.fromMultiplier(speedValue)

            PonyXSettings(
                overlayEnabled = prefs[Keys.OVERLAY_ENABLED] ?: false,
                panelOpacity = (prefs[Keys.PANEL_OPACITY] ?: 0.90f).coerceIn(0.35f, 1.0f),
                panelSize = prefs[Keys.PANEL_SIZE]?.let { raw ->
                    runCatching { PanelSize.valueOf(raw) }.getOrNull()
                } ?: PanelSize.MEDIUM,
                themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                    runCatching { PonyXThemeMode.valueOf(raw) }.getOrNull()
                } ?: PonyXThemeMode.NEON_VOID,
                speedMultiplier = speedValue,
                speedPreset = storedPreset,
                espEnabled = prefs[Keys.ESP_ENABLED] ?: false,
                espTargets = decodeTargets(prefs[Keys.ESP_TARGETS])
            )
        }

    suspend fun setOverlayEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.OVERLAY_ENABLED] = enabled
        }
    }

    suspend fun setPanelOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(0.35f, 1.0f)
        dataStore.edit { prefs ->
            prefs[Keys.PANEL_OPACITY] = clamped
        }
    }

    suspend fun setPanelSize(size: PanelSize) {
        dataStore.edit { prefs ->
            prefs[Keys.PANEL_SIZE] = size.name
        }
    }

    suspend fun setThemeMode(themeMode: PonyXThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun setSpeed(multiplier: Float, preset: SpeedPreset = SpeedPreset.fromMultiplier(multiplier)) {
        val clamped = multiplier.coerceIn(0.5f, 3.0f)
        dataStore.edit { prefs ->
            prefs[Keys.SPEED_MULTIPLIER] = clamped
            prefs[Keys.SPEED_PRESET] = preset.name
        }
    }

    suspend fun setEspEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ESP_ENABLED] = enabled
        }
    }

    suspend fun addEspTarget(nickname: String, alias: String) {
        val cleanNickname = nickname.trim()
        if (cleanNickname.isEmpty()) return
        val cleanAlias = alias.trim()

        dataStore.edit { prefs ->
            val current = decodeTargets(prefs[Keys.ESP_TARGETS]).toMutableList()
            val duplicateIndex = current.indexOfFirst {
                it.nickname.equals(cleanNickname, ignoreCase = true)
            }
            if (duplicateIndex >= 0) {
                val existing = current[duplicateIndex]
                current[duplicateIndex] = existing.copy(
                    alias = cleanAlias.ifEmpty { existing.alias },
                    isEnabled = true
                )
            } else {
                current.add(
                    0,
                    EspTarget(
                        id = UUID.randomUUID().toString(),
                        nickname = cleanNickname,
                        alias = cleanAlias,
                        isEnabled = true,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            prefs[Keys.ESP_TARGETS] = encodeTargets(current)
        }
    }

    suspend fun toggleEspTarget(targetId: String) {
        dataStore.edit { prefs ->
            val updated = decodeTargets(prefs[Keys.ESP_TARGETS]).map { target ->
                if (target.id == targetId) target.copy(isEnabled = !target.isEnabled) else target
            }
            prefs[Keys.ESP_TARGETS] = encodeTargets(updated)
        }
    }

    suspend fun removeEspTarget(targetId: String) {
        dataStore.edit { prefs ->
            val updated = decodeTargets(prefs[Keys.ESP_TARGETS]).filterNot { it.id == targetId }
            prefs[Keys.ESP_TARGETS] = encodeTargets(updated)
        }
    }

    suspend fun resetSettings() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun encodeTargets(targets: List<EspTarget>): String {
        return targets.joinToString(separator = "\n") { target ->
            val encId = URLEncoder.encode(target.id, Charsets.UTF_8.name())
            val encNick = URLEncoder.encode(target.nickname, Charsets.UTF_8.name())
            val encAlias = URLEncoder.encode(target.alias, Charsets.UTF_8.name())
            listOf(encId, encNick, encAlias, target.isEnabled.toString(), target.createdAt.toString())
                .joinToString("|")
        }
    }

    private fun decodeTargets(raw: String?): List<EspTarget> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.lineSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split("|")
                if (parts.size < 5) return@mapNotNull null
                runCatching {
                    EspTarget(
                        id = URLDecoder.decode(parts[0], Charsets.UTF_8.name()),
                        nickname = URLDecoder.decode(parts[1], Charsets.UTF_8.name()),
                        alias = URLDecoder.decode(parts[2], Charsets.UTF_8.name()),
                        isEnabled = parts[3].toBooleanStrictOrNull() ?: true,
                        createdAt = parts[4].toLongOrNull() ?: 0L
                    )
                }.getOrNull()
            }
            .toList()
    }
}
