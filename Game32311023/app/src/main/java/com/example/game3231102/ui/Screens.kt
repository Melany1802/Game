package com.example.game3231102.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game3231102.data.GameRecord
import com.example.game3231102.data.GameSettings
import com.example.game3231102.data.ranking
import com.example.game3231102.data.toStats
import com.example.game3231102.utils.GameConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun Overlay(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .pointerInput(Unit) {}
            .safeDrawingPadding()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
internal fun MenuButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth(0.8f).heightIn(min = 52.dp)) {
        Text(text, fontSize = 18.sp)
    }
}

@Composable
private fun ScreenBase(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF050818), Color(0xFF1A237E))))
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
fun MenuScreen(
    best: Int, onPlay: () -> Unit, onInstructions: () -> Unit, onSettings: () -> Unit, onRecords: () -> Unit
) = ScreenBase {
    Text("SPACE SHOOTER", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    Text("Récord: $best", color = Color(0xFFFFEB3B), fontSize = 18.sp)
    Spacer(Modifier.height(16.dp))
    MenuButton("Jugar", onPlay)
    MenuButton("Instrucciones", onInstructions)
    MenuButton("Configuración", onSettings)
    MenuButton("Récords", onRecords)
}

@Composable
fun InstructionsScreen(onBack: () -> Unit) = ScreenBase {
    Text("Instrucciones", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    val lines = listOf(
        "Arrastra el dedo por la pantalla para mover la nave.",
        "Mantén pulsado FUEGO para disparar (o activa el disparo automático en Configuración).",
        "Destruye enemigos para sumar puntos y avanzar de nivel.",
        "Power-ups: verde = vida extra, azul = escudo, amarillo = disparo triple, naranja = disparo rápido.",
        "En el nivel 5 te espera el jefe final: apunta al círculo amarillo para hacerle doble daño.",
        "Tienes 3 vidas. Tras un impacto eres invulnerable por un instante."
    )
    lines.forEach { Text("• $it", color = Color.White, fontSize = 16.sp) }
    MenuButton("Volver", onBack)
}

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onMusic: (Boolean) -> Unit, onEffects: (Boolean) -> Unit,
    onAutoFire: (Boolean) -> Unit, onBulletSpeed: (Float) -> Unit, onBack: () -> Unit
) = ScreenBase {
    Text("Configuración", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    SettingRow("Música", settings.music, onMusic)
    SettingRow("Efectos de sonido", settings.effects, onEffects)
    SettingRow("Disparo automático", settings.autoFire, onAutoFire)
    Text("Velocidad de los proyectiles: ${settings.bulletSpeed.toInt()}", color = Color.White, fontSize = 16.sp)
    Slider(
        value = settings.bulletSpeed,
        onValueChange = onBulletSpeed,
        valueRange = GameConfig.MIN_BULLET_SPEED..GameConfig.MAX_BULLET_SPEED,
        modifier = Modifier.fillMaxWidth(0.9f)
    )
    MenuButton("Volver", onBack)
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(0.9f).heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White, fontSize = 18.sp)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun RecordsScreen(records: List<GameRecord>, onBack: () -> Unit) = ScreenBase {
    val stats = records.toStats()
    Text("Récords", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
    Text(
        "Partidas: ${stats.gamesPlayed} · Mejor: ${stats.bestScore} · Nivel máx.: ${stats.maxLevel}",
        color = Color(0xFFFFEB3B), fontSize = 15.sp, textAlign = TextAlign.Center
    )
    val top = records.ranking().take(10)
    if (top.isEmpty()) {
        Text("Aún no hay partidas registradas.", color = Color.White, fontSize = 16.sp)
    } else {
        val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        LazyColumn(Modifier.weight(1f, fill = false).fillMaxWidth()) {
            itemsIndexed(top) { i, r ->
                Text(
                    "${i + 1}. ${r.score} pts · Nv ${r.level} · ${r.enemiesKilled} kills · ${r.durationSeconds}s\n${fmt.format(Date(r.dateMillis))}",
                    color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
    MenuButton("Volver", onBack)
}
