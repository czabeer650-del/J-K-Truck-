package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "jk_highway_prefs")

data class SavedGameProgress(
    val coins: Int = 750,
    val piggyBankCoins: Int = 180,
    val selectedBusId: String = "jksrtc_express",
    val unlockedBusIds: Set<String> = setOf("jksrtc_express"),
    val upgradesByBusId: Map<String, BusUpgradeLevels> = emptyMap(),
    val selectedRouteId: String = "nh44_express",
    val bestDistanceKm: Float = 0f,
    val tripsCompleted: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val steeringMode: SteeringMode = SteeringMode.BUTTONS
)

class GamePreferencesRepository(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val PIGGY_COINS = intPreferencesKey("piggy_coins")
        val SELECTED_BUS = stringPreferencesKey("selected_bus")
        val UNLOCKED_BUSES = stringSetPreferencesKey("unlocked_buses")
        val UPGRADES_ENCODED = stringPreferencesKey("upgrades_encoded")
        val SELECTED_ROUTE = stringPreferencesKey("selected_route")
        val BEST_DISTANCE = floatPreferencesKey("best_distance")
        val TRIPS_COMPLETED = intPreferencesKey("trips_completed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val STEERING_MODE = stringPreferencesKey("steering_mode")
    }

    val progressFlow: Flow<SavedGameProgress> = context.gameDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val steeringName = prefs[Keys.STEERING_MODE] ?: SteeringMode.BUTTONS.name
            SavedGameProgress(
                coins = prefs[Keys.COINS] ?: 750,
                piggyBankCoins = prefs[Keys.PIGGY_COINS] ?: 180,
                selectedBusId = prefs[Keys.SELECTED_BUS] ?: "jksrtc_express",
                unlockedBusIds = prefs[Keys.UNLOCKED_BUSES] ?: setOf("jksrtc_express"),
                upgradesByBusId = decodeUpgrades(prefs[Keys.UPGRADES_ENCODED].orEmpty()),
                selectedRouteId = prefs[Keys.SELECTED_ROUTE] ?: "nh44_express",
                bestDistanceKm = prefs[Keys.BEST_DISTANCE] ?: 0f,
                tripsCompleted = prefs[Keys.TRIPS_COMPLETED] ?: 0,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                steeringMode = SteeringMode.entries.firstOrNull { it.name == steeringName }
                    ?: SteeringMode.BUTTONS
            )
        }

    suspend fun saveProgress(state: GameUiState) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.COINS] = state.coins
            prefs[Keys.PIGGY_COINS] = state.piggyBankCoins
            prefs[Keys.SELECTED_BUS] = state.selectedBusId
            prefs[Keys.UNLOCKED_BUSES] = state.unlockedBusIds
            prefs[Keys.UPGRADES_ENCODED] = encodeUpgrades(state.upgradesByBusId)
            prefs[Keys.SELECTED_ROUTE] = state.selectedRouteId
            prefs[Keys.BEST_DISTANCE] = state.bestDistanceKm
            prefs[Keys.TRIPS_COMPLETED] = state.tripsCompleted
            prefs[Keys.SOUND_ENABLED] = state.soundEnabled
            prefs[Keys.HAPTICS_ENABLED] = state.hapticsEnabled
            prefs[Keys.STEERING_MODE] = state.steeringMode.name
        }
    }

    private fun encodeUpgrades(map: Map<String, BusUpgradeLevels>): String {
        return map.entries.joinToString(";") { (id, level) ->
            "$id:${level.engine},${level.brakes},${level.handling}"
        }
    }

    private fun decodeUpgrades(raw: String): Map<String, BusUpgradeLevels> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size != 2) return@mapNotNull null
            val levels = parts[1].split(",")
            if (levels.size != 3) return@mapNotNull null
            parts[0] to BusUpgradeLevels(
                engine = levels[0].toIntOrNull()?.coerceIn(0, 3) ?: 0,
                brakes = levels[1].toIntOrNull()?.coerceIn(0, 3) ?: 0,
                handling = levels[2].toIntOrNull()?.coerceIn(0, 3) ?: 0
            )
        }.toMap()
    }
}
