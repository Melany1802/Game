package com.example.game3231102.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.geometry.CornerRadius
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.EnemyType
import com.example.game3231102.model.GameState
import com.example.game3231102.model.PowerUpType
import com.example.game3231102.game.GameManager

private val scratch = Path()

@Composable
fun GameCanvas(manager: GameManager, frame: () -> Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        frame()
        val sc = size.width / manager.worldW
        withTransform({ scale(sc, sc, Offset.Zero) }) {
            drawWorld(manager.state, manager.worldW, manager.worldH)
        }
    }
}

private fun DrawScope.drawWorld(s: GameState, w: Float, h: Float) {
    drawRect(Color.Black, size = Size(w, h))
    for (st in s.stars) drawCircle(Color.White.copy(alpha = 0.8f), st.size, Offset(st.x, st.y))

    for (pu in s.powerUps) {
        val c = when (pu.type) {
            PowerUpType.EXTRA_LIFE -> Color(0xFF4CAF50)
            PowerUpType.SHIELD -> Color(0xFF29B6F6)
            PowerUpType.TRIPLE_SHOT -> Color(0xFFFFEB3B)
            PowerUpType.RAPID_FIRE -> Color(0xFFFF9800)
        }
        drawCircle(c, pu.width / 2f, Offset(pu.centerX, pu.centerY))
        drawCircle(Color.White, pu.width / 2f, Offset(pu.centerX, pu.centerY), style = Stroke(2f))
    }

    for (e in s.enemies) drawEnemy(e)

    s.boss?.let { b ->
        drawRoundRect(Color(0xFFB71C1C), Offset(b.x, b.y), Size(b.width, b.height), CornerRadius(14f, 14f))
        drawRoundRect(Color(0xFFFF8A80), Offset(b.x, b.y), Size(b.width, b.height), CornerRadius(14f, 14f), style = Stroke(3f))
        drawCircle(Color(0xFFFFEB3B), b.width * 0.1f, Offset(b.centerX, b.y + b.height * 0.55f))
        drawRect(Color(0x66FFFFFF), Offset(40f, 54f), Size(w - 80f, 8f))
        drawRect(Color(0xFFE53935), Offset(40f, 54f), Size((w - 80f) * b.healthFraction, 8f))
    }

    for (b in s.bullets) {
        drawRoundRect(Color(0xFF80F0FF), Offset(b.x, b.y), Size(b.width, b.height), CornerRadius(2f, 2f))
    }
    for (b in s.enemyBullets) drawCircle(Color(0xFFFF5252), b.width / 2f, Offset(b.centerX, b.centerY))

    val p = s.player
    val blink = p.isInvulnerable && (p.invulnerableTime * 10f).toInt() % 2 == 0
    if (!blink) {
        scratch.reset()
        scratch.moveTo(p.x + p.width / 2f, p.y)
        scratch.lineTo(p.x + p.width, p.y + p.height)
        scratch.lineTo(p.x, p.y + p.height)
        scratch.close()
        drawPath(scratch, Color(0xFF4FC3F7))
        drawCircle(Color(0xFFFF9800), 4f, Offset(p.centerX, p.y + p.height * 0.85f))
    }
    if (p.hasShield) {
        drawCircle(Color(0x6629B6F6), p.width * 0.85f, Offset(p.centerX, p.centerY))
        drawCircle(Color(0xFF29B6F6), p.width * 0.85f, Offset(p.centerX, p.centerY), style = Stroke(2f))
    }

    for (ex in s.explosions) {
        val t = (ex.age / ex.duration).coerceIn(0f, 1f)
        drawCircle(Color(0xFFFFB300).copy(alpha = 1f - t), ex.maxRadius * (0.3f + t), Offset(ex.x, ex.y))
        drawCircle(Color(0xFFFF5722).copy(alpha = 1f - t), ex.maxRadius * (0.3f + t), Offset(ex.x, ex.y), style = Stroke(3f))
    }
}

private fun DrawScope.drawEnemy(e: Enemy) {
    val color = enemyColor(e.type)
    when (e.type) {
        EnemyType.BASIC, EnemyType.FAST -> {
            scratch.reset()
            scratch.moveTo(e.x, e.y); scratch.lineTo(e.x + e.width, e.y); scratch.lineTo(e.centerX, e.y + e.height)
            scratch.close()
            drawPath(scratch, color)
        }
        EnemyType.TANK ->
            drawRoundRect(color, Offset(e.x, e.y), Size(e.width, e.height), CornerRadius(8f, 8f))
        EnemyType.SWEEPER -> drawOval(color, Offset(e.x, e.y), Size(e.width, e.height))
        EnemyType.DIAGONAL -> {
            scratch.reset()
            scratch.moveTo(e.centerX, e.y); scratch.lineTo(e.x + e.width, e.centerY)
            scratch.lineTo(e.centerX, e.y + e.height); scratch.lineTo(e.x, e.centerY)
            scratch.close()
            drawPath(scratch, color)
        }
        EnemyType.CHASER -> drawCircle(color, e.width / 2f, Offset(e.centerX, e.centerY))
    }
    if (e.type.maxHealth > 1) {
        drawRect(Color(0x66FFFFFF), Offset(e.x, e.y - 6f), Size(e.width, 3f))
        drawRect(Color(0xFF66BB6A), Offset(e.x, e.y - 6f), Size(e.width * e.health.coerceAtLeast(0) / e.type.maxHealth, 3f))
    }
}

private fun enemyColor(t: EnemyType) = when (t) {
    EnemyType.BASIC -> Color(0xFFEF5350)
    EnemyType.FAST -> Color(0xFFFF9800)
    EnemyType.TANK -> Color(0xFF8E24AA)
    EnemyType.SWEEPER -> Color(0xFF43A047)
    EnemyType.DIAGONAL -> Color(0xFFFDD835)
    EnemyType.CHASER -> Color(0xFFEC407A)
}
