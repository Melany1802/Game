package com.example.game3231102.controller

import com.example.game3231102.model.Boss
import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Player
import kotlin.math.atan2

class BossController(private val bulletController: BulletController) {

    fun update(boss: Boss, player: Player, dt: Float, worldW: Float, out: MutableList<Bullet>) {
        if (boss.entering) {
            boss.y += ENTER_SPEED * dt
            if (boss.y >= boss.targetY) { boss.y = boss.targetY; boss.entering = false }
            return
        }
        val speed = when (boss.phase) { 1 -> 70f; 2 -> 100f; else -> 140f }
        boss.x += boss.dir * speed * dt
        if (boss.x < 0f) { boss.x = 0f; boss.dir = 1f }
        if (boss.x + boss.width > worldW) { boss.x = worldW - boss.width; boss.dir = -1f }

        boss.shootTimer -= dt
        if (boss.shootTimer <= 0f) {
            attack(boss, player, out)
            boss.shootTimer = when (boss.phase) { 1 -> 1.3f; 2 -> 1.0f; else -> 0.8f }
        }
    }

    private fun attack(boss: Boss, player: Player, out: MutableList<Bullet>) {
        val cx = boss.centerX
        val cy = boss.y + boss.height
        val angles: List<Float> = when (boss.phase) {
            1 -> listOf(0f)
            2 -> listOf(-0.35f, 0f, 0.35f)
            else -> listOf(-0.6f, -0.3f, 0f, 0.3f, 0.6f, atan2(player.centerX - cx, player.centerY - cy))
        }
        angles.forEach { out += bulletController.createEnemyBullet(cx, cy, it, BOSS_BULLET_SPEED) }
    }

    companion object {
        const val ENTER_SPEED = 60f
        const val BOSS_BULLET_SPEED = 220f
    }
}
