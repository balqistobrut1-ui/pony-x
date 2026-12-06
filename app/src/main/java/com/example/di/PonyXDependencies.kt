package com.example.di

import android.content.Context
import com.example.data.SettingsRepository
import com.example.integration.DefaultPonyTownGameBridge
import com.example.integration.PonyTownGameBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PonyXDependencies {
    @Volatile
    private var settingsRepository: SettingsRepository? = null

    private val bridgeInstance: PonyTownGameBridge by lazy {
        DefaultPonyTownGameBridge()
    }

    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    fun getSettingsRepository(context: Context): SettingsRepository {
        return settingsRepository ?: synchronized(this) {
            settingsRepository ?: SettingsRepository(context.applicationContext).also {
                settingsRepository = it
            }
        }
    }

    fun getGameBridge(): PonyTownGameBridge = bridgeInstance

    fun updateServiceRunning(running: Boolean) {
        _isServiceRunning.value = running
    }
}
