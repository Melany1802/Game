package com.example.game3231102

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.game3231102.audio.SoundManager
import com.example.game3231102.data.GamePreferences
import com.example.game3231102.game.GameManager
import com.example.game3231102.ui.SpaceShooterApp
import com.example.game3231102.ui.theme.Game3231102Theme

class MainActivity : ComponentActivity() {
    private val manager = GameManager()
    private val sound = SoundManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = GamePreferences(applicationContext)
        setContent {
            Game3231102Theme {
                SpaceShooterApp(manager, prefs, sound)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        manager.pauseIfPlaying()
        sound.stopMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) sound.release()
    }
}
