package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val selectedPlaneId: String = "xem_01",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("xem_squadron_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun load(): AppSettings = AppSettings(
        selectedPlaneId = prefs.getString(KEY_PLANE_ID, "xem_01").orEmpty().ifBlank { "xem_01" },
        soundEnabled = prefs.getBoolean(KEY_SOUND, true),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true)
    )

    fun setSelectedPlane(planeId: String) {
        prefs.edit().putString(KEY_PLANE_ID, planeId).apply()
        _settings.value = load()
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = load()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS, enabled).apply()
        _settings.value = load()
    }

    companion object {
        private const val KEY_PLANE_ID = "selected_plane_id"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_HAPTICS = "haptics_enabled"
    }
}
