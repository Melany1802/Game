package com.example.game3231102.controller

import com.example.game3231102.model.Enemy
import com.example.game3231102.model.MovementPattern
import com.example.game3231102.model.Player
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sign

class EnemyController {

    fun update(enemies: MutableList<Enemy>, player: Player, dt: Float, worldW: Float, worldH: Float) {
        val it = enemies.iterator()
        while (it.hasNext()) {
            val e = it.next()
            val speed = e.type.speed * e.speedMultiplier
            when (e.type.pattern) {
                MovementPattern.VERTICAL -> e.y += speed * dt
                MovementPattern.HORIZONTAL -> {
                    e.x += e.dirX * speed * dt
                    e.y += SWEEPER_DESCENT * e.speedMultiplier * dt
                    bounce(e, worldW)
                }
                MovementPattern.DIAGONAL -> {
                    e.x += e.dirX * speed * 0.8f * dt
                    e.y += speed * dt
                    bounce(e, worldW)
                }
                MovementPattern.CHASER -> {
                    e.y += speed * dt
                    val dx = player.centerX - e.centerX
                    e.x += sign(dx) * min(abs(dx), CHASE_SPEED * e.speedMultiplier * dt)
                }
            }
            if (e.y > worldH) it.remove()
        }
    }

    private fun bounce(e: Enemy, worldW: Float) {
        if (e.x < 0f) { e.x = 0f; e.dirX = 1f }
        if (e.x + e.width > worldW) { e.x = worldW - e.width; e.dirX = -1f }
    }

    companion object {
        const val SWEEPER_DESCENT = 35f
        const val CHASE_SPEED = 70f
    }
}
