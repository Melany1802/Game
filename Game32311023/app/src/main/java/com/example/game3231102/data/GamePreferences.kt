package com.example.game3231102.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game3231102.utils.GameConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "space_shooter")

data class GameSettings(
    val music: Boolean = true,
    val effects: Boolean = true,
    val autoFire: Boolean = false,
    val bulletSpeed: Float = GameConfig.BASE_BULLET_SPEED
)

class GamePreferences(private val context: Context) {
    private val recordsKey = stringPreferencesKey("records")
    private val musicKey = booleanPreferencesKey("music")
    private val effectsKey = booleanPreferencesKey("effects")
    private val autoFireKey = booleanPreferencesKey("auto_fire")
    private val bulletSpeedKey = floatPreferencesKey("bullet_speed")

    val records: Flow<List<GameRecord>> = context.dataStore.data.map { prefs ->
        (prefs[recordsKey] ?: "").lines().mapNotNull { GameRecord.parse(it) }
    }

    val settings: Flow<GameSettings> = context.dataStore.data.map { prefs ->
        GameSettings(
            music = prefs[musicKey] ?: true,
            effects = prefs[effectsKey] ?: true,
            autoFire = prefs[autoFireKey] ?: false,
            bulletSpeed = prefs[bulletSpeedKey] ?: GameConfig.BASE_BULLET_SPEED
        )
    }

    suspend fun saveRecord(record: GameRecord) {
        context.dataStore.edit { prefs ->
            val current = (prefs[recordsKey] ?: "").lines().mapNotNull { GameRecord.parse(it) }
            val updated = (current + record).takeLast(GameConfig.MAX_STORED_RECORDS)
            prefs[recordsKey] = updated.joinToString("\n") { it.serialize() }
        }
    }

    suspend fun setMusic(value: Boolean) { context.dataStore.edit { it[musicKey] = value } }
    suspend fun setEffects(value: Boolean) { context.dataStore.edit { it[effectsKey] = value } }
    suspend fun setAutoFire(value: Boolean) { context.dataStore.edit { it[autoFireKey] = value } }
    suspend fun setBulletSpeed(value: Float) { context.dataStore.edit { it[bulletSpeedKey] = value } }
}
