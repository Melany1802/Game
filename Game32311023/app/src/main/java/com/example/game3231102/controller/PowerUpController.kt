package com.example.game3231102.controller

import com.example.game3231102.model.PowerUp
import com.example.game3231102.model.PowerUpType
import kotlin.random.Random

class PowerUpController {

    fun create(x: Float, y: Float, rng: Random): PowerUp {
        val type = PowerUpType.entries[rng.nextInt(PowerUpType.entries.size)]
        return PowerUp(x - 11f, y - 11f, type)
    }

    fun update(powerUps: MutableList<PowerUp>, dt: Float, worldH: Float) {
        val it = powerUps.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.y += FALL_SPEED * dt
            if (p.y > worldH || !p.active) it.remove()
        }
    }

    companion object { const val FALL_SPEED = 80f }
}
