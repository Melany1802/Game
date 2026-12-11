package com.example.game3231102.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.game3231102.audio.SoundManager
import com.example.game3231102.data.GamePreferences
import com.example.game3231102.data.GameSettings
import com.example.game3231102.game.GameManager
import kotlinx.coroutines.launch

enum class Screen { MENU, GAME, INSTRUCTIONS, SETTINGS, RECORDS }

@Composable
fun SpaceShooterApp(manager: GameManager, prefs: GamePreferences, sound: SoundManager) {
    val scope = rememberCoroutineScope()
    val records by prefs.records.collectAsState(initial = emptyList())
    val settings by prefs.settings.collectAsState(initial = GameSettings())
    var screen by remember { mutableStateOf(Screen.MENU) }

    LaunchedEffect(records) { manager.setHighScore(records.maxOfOrNull { it.score } ?: 0) }
    LaunchedEffect(settings) {
        sound.effectsEnabled = settings.effects
        sound.musicEnabled = settings.music
        manager.autoFire = settings.autoFire
        manager.bulletSpeed = settings.bulletSpeed
        if (!settings.music) sound.stopMusic()
    }
    DisposableEffect(manager) {
        manager.onEvent = { sound.play(it) }
        manager.onFinished = { record -> scope.launch { prefs.saveRecord(record) } }
        onDispose { }
    }

    BackHandler(enabled = screen != Screen.MENU && screen != Screen.GAME) { screen = Screen.MENU }

    run {
        when (screen) {
            Screen.MENU -> MenuScreen(
                best = manager.state.score.best,
                onPlay = { manager.startGame(); screen = Screen.GAME },
                onInstructions = { screen = Screen.INSTRUCTIONS },
                onSettings = { screen = Screen.SETTINGS },
                onRecords = { screen = Screen.RECORDS }
            )
            Screen.GAME -> GameScreen(manager, sound, settings.music) { screen = Screen.MENU }
            Screen.INSTRUCTIONS -> InstructionsScreen { screen = Screen.MENU }
            Screen.SETTINGS -> SettingsScreen(
                settings,
                onMusic = { scope.launch { prefs.setMusic(it) } },
                onEffects = { scope.launch { prefs.setEffects(it) } },
                onAutoFire = { scope.launch { prefs.setAutoFire(it) } },
                onBulletSpeed = { scope.launch { prefs.setBulletSpeed(it) } },
                onBack = { screen = Screen.MENU }
            )
            Screen.RECORDS -> RecordsScreen(records) { screen = Screen.MENU }
        }
    }
}
