package com.example.game3231102.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import com.example.game3231102.game.GameEvent
import kotlin.math.PI
import kotlin.math.sin

class SoundManager {
    var effectsEnabled = true
    var musicEnabled = true

    private val shotTone: ToneGenerator? = createTone()
    private val fxTone: ToneGenerator? = createTone()
    private var track: AudioTrack? = null

    private fun createTone(): ToneGenerator? =
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 60) } catch (e: RuntimeException) { null }

    fun play(event: GameEvent) {
        if (!effectsEnabled) return
        when (event) {
            GameEvent.SHOOT -> shotTone?.startTone(ToneGenerator.TONE_DTMF_9, 30)
            GameEvent.ENEMY_HIT -> fxTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
            GameEvent.EXPLOSION -> fxTone?.startTone(ToneGenerator.TONE_DTMF_0, 120)
            GameEvent.POWER_UP -> fxTone?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            GameEvent.PLAYER_HIT -> fxTone?.startTone(ToneGenerator.TONE_SUP_ERROR, 250)
            GameEvent.LEVEL_UP -> fxTone?.startTone(ToneGenerator.TONE_PROP_PROMPT, 200)
            GameEvent.BOSS_APPEAR -> fxTone?.startTone(ToneGenerator.TONE_SUP_CALL_WAITING, 400)
            GameEvent.GAME_OVER -> fxTone?.startTone(ToneGenerator.TONE_SUP_ERROR, 600)
            GameEvent.VICTORY -> fxTone?.startTone(ToneGenerator.TONE_PROP_ACK, 500)
        }
    }

    fun startMusic() {
        if (!musicEnabled || track != null) return
        val rate = 22050
        val notes = doubleArrayOf(220.0, 261.63, 329.63, 261.63, 220.0, 261.63, 392.0, 329.63)
        val noteSamples = (rate * 0.22).toInt()
        val data = ShortArray(noteSamples * notes.size)
        var i = 0
        for (f in notes) {
            for (n in 0 until noteSamples) {
                val envelope = 1.0 - n.toDouble() / noteSamples
                data[i++] = (sin(2 * PI * f * n / rate) * envelope * Short.MAX_VALUE * 0.4).toInt().toShort()
            }
        }
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(data.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        t.write(data, 0, data.size)
        t.setLoopPoints(0, data.size, -1)
        t.setVolume(0.3f)
        t.play()
        track = t
    }

    fun stopMusic() {
        track?.let { it.stop(); it.release() }
        track = null
    }

    fun release() {
        stopMusic()
        shotTone?.release()
        fxTone?.release()
    }
}
