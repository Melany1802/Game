package com.example.game3231102.controller

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Player

class PlayerController(private val bulletController: BulletController) {

    // Tu moveTo original: coloca la nave y la mantiene dentro del área de juego
    fun moveTo(player: Player, x: Float, y: Float, worldWidth: Float, worldHeight: Float): Player {
        val maxX = (worldWidth - player.width).coerceAtLeast(0f)
        val maxY = (worldHeight - player.height).coerceAtLeast(0f)
        player.x = x.coerceIn(0f, maxX)
        player.y = y.coerceIn(0f, maxY)
        return player
    }

    fun moveBy(player: Player, dx: Float, dy: Float, worldW: Float, worldH: Float) {
        moveTo(player, player.x + dx, player.y + dy, worldW, worldH)
    }

    fun update(player: Player, dt: Float) {
        player.fireCooldown = (player.fireCooldown - dt).coerceAtLeast(0f)
        player.invulnerableTime = (player.invulnerableTime - dt).coerceAtLeast(0f)
        player.shieldTime = (player.shieldTime - dt).coerceAtLeast(0f)
        player.tripleShotTime = (player.tripleShotTime - dt).coerceAtLeast(0f)
        player.rapidFireTime = (player.rapidFireTime - dt).coerceAtLeast(0f)
    }

    fun tryFire(player: Player): List<Bullet> {
        if (player.fireCooldown > 0f) return emptyList()
        player.fireCooldown = player.fireInterval
        return bulletController.createPlayerShots(player, player.tripleShotTime > 0f)
    }
}
