package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.EqualizerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "brisa_player_prefs")

class PlayerPreferences(private val context: Context) {

    private object Keys {
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BAND_0 = floatPreferencesKey("eq_band_0")
        val EQ_BAND_1 = floatPreferencesKey("eq_band_1")
        val EQ_BAND_2 = floatPreferencesKey("eq_band_2")
        val EQ_BAND_3 = floatPreferencesKey("eq_band_3")
        val EQ_BAND_4 = floatPreferencesKey("eq_band_4")
        val BASS_BOOST = intPreferencesKey("bass_boost")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val equalizerFlow: Flow<EqualizerState> = context.dataStore.data.map { prefs ->
        EqualizerState(
            enabled = prefs[Keys.EQ_ENABLED] ?: true,
            presetName = prefs[Keys.EQ_PRESET] ?: "Natural",
            bandLevelsDb = listOf(
                prefs[Keys.EQ_BAND_0] ?: 0f,
                prefs[Keys.EQ_BAND_1] ?: 0f,
                prefs[Keys.EQ_BAND_2] ?: 0f,
                prefs[Keys.EQ_BAND_3] ?: 0f,
                prefs[Keys.EQ_BAND_4] ?: 0f
            ),
            bassBoostStrength = prefs[Keys.BASS_BOOST] ?: 280
        )
    }

    val themeModeFlow: Flow<AppThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: AppThemeMode.PASTEL_LIGHT.name
        AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.PASTEL_LIGHT
    }

    suspend fun saveEqualizer(state: EqualizerState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.EQ_ENABLED] = state.enabled
            prefs[Keys.EQ_PRESET] = state.presetName
            val bands = state.bandLevelsDb
            if (bands.size >= 5) {
                prefs[Keys.EQ_BAND_0] = bands[0]
                prefs[Keys.EQ_BAND_1] = bands[1]
                prefs[Keys.EQ_BAND_2] = bands[2]
                prefs[Keys.EQ_BAND_3] = bands[3]
                prefs[Keys.EQ_BAND_4] = bands[4]
            }
            prefs[Keys.BASS_BOOST] = state.bassBoostStrength
        }
    }

    suspend fun saveThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
