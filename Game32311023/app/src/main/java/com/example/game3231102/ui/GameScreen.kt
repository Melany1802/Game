package com.example.game3231102.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.audio.SoundManager
import com.example.game3231102.game.GameManager
import com.example.game3231102.game.HudData
import com.example.game3231102.utils.GameConfig
import com.example.game3231102.utils.GameStatus

@Composable
fun GameScreen(manager: GameManager, sound: SoundManager, musicOn: Boolean, onExitToMenu: () -> Unit) {
    val frame = remember { mutableIntStateOf(0) }
    val scaleState = remember { mutableFloatStateOf(1f) }
    var hud by remember { mutableStateOf(manager.hud()) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else (now - last) / 1_000_000_000f
                last = now
                manager.update(dt)
                frame.intValue++
                hud = manager.hud()
            }
        }
    }

    LaunchedEffect(hud.status, musicOn) {
        if (hud.status == GameStatus.PLAYING && musicOn) sound.startMusic() else sound.stopMusic()
    }
    DisposableEffect(Unit) { onDispose { sound.stopMusic() } }

    BackHandler {
        when (hud.status) {
            GameStatus.PLAYING, GameStatus.PAUSED -> manager.togglePause()
            else -> onExitToMenu()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        GameCanvas(
            manager = manager,
            frame = { frame.intValue },
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { size ->
                    val sc = size.width / GameConfig.WORLD_WIDTH
                    scaleState.floatValue = sc
                    manager.setWorldSize(GameConfig.WORLD_WIDTH, size.height / sc)
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        val sc = scaleState.floatValue
                        manager.movePlayer(drag.x / sc, drag.y / sc)
                    }
                }
        )

        if (hud.status == GameStatus.PLAYING || hud.status == GameStatus.PAUSED) {
            Hud(hud, onPause = { manager.togglePause() }, modifier = Modifier.align(Alignment.TopCenter))
        }
        if (hud.status == GameStatus.PLAYING) {
            FireButton(manager)
            hud.banner?.let {
                Text(
                    it, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center)
                )
            }
        }
        when (hud.status) {
            GameStatus.PAUSED -> Overlay {
                Text("PAUSA", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                MenuButton("Reanudar") { manager.togglePause() }
                MenuButton("Reiniciar") { manager.startGame() }
                MenuButton("Menú principal") { manager.toMenu(); onExitToMenu() }
            }
            GameStatus.GAME_OVER, GameStatus.VICTORY -> Overlay {
                val won = hud.status == GameStatus.VICTORY
                Text(
                    if (won) "¡VICTORIA!" else "GAME OVER",
                    color = if (won) Color(0xFF69F0AE) else Color(0xFFFF5252),
                    fontSize = 36.sp, fontWeight = FontWeight.Bold
                )
                Text("Puntuación: ${hud.score}", color = Color.White, fontSize = 22.sp)
                Text("Récord: ${hud.best}", color = Color.White, fontSize = 18.sp)
                if (hud.newRecord) Text("¡Nuevo récord!", color = Color(0xFFFFEB3B), fontSize = 18.sp)
                Text("Nivel ${hud.level} · ${hud.kills} enemigos · ${hud.seconds} s", color = Color.White, fontSize = 16.sp)
                MenuButton("Jugar de nuevo") { manager.startGame() }
                MenuButton("Menú principal") { manager.toMenu(); onExitToMenu() }
            }
            else -> Unit
        }
    }
}

@Composable
private fun Hud(hud: HudData, onPause: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(Color(0x99000000), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("♥ ${hud.lives}", color = Color(0xFFFF8A80), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            val active = buildList {
                if (hud.shield) add("ESCUDO")
                if (hud.triple) add("TRIPLE")
                if (hud.rapid) add("RÁPIDO")
            }
            if (active.isNotEmpty()) Text(active.joinToString(" "), color = Color(0xFF80D8FF), fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${hud.score}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Récord ${hud.best}", color = Color(0xFFE0E0E0), fontSize = 12.sp)
        }
        Text("Nivel ${hud.level}", color = Color.White, fontSize = 16.sp)
        Button(
            onClick = onPause,
            modifier = Modifier.size(48.dp).semantics { contentDescription = "Pausar partida" },
            contentPadding = PaddingValues(0.dp)
        ) { Text("II", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun BoxScope.FireButton(manager: GameManager) {
    Box(
        Modifier
            .align(Alignment.BottomEnd)
            .navigationBarsPadding()
            .padding(24.dp)
            .size(80.dp)
            .clip(CircleShape)
            .background(Color(0xFFD32F2F))
            .semantics { contentDescription = "Botón de disparo" }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    manager.firing = true
                    manager.fire()
                    tryAwaitRelease()
                    manager.firing = false
                })
            },
        contentAlignment = Alignment.Center
    ) { Text("FUEGO", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}
