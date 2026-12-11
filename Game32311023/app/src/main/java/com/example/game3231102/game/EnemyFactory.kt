package com.example.game3231102.game

import com.example.game3231102.model.Enemy
import com.example.game3231102.model.EnemyType
import kotlin.random.Random

class EnemyFactory(private val rng: Random = Random.Default) {

    fun create(type: EnemyType, worldW: Float, speedMultiplier: Float): Enemy {
        val x = rng.nextFloat() * (worldW - type.width).coerceAtLeast(0f)
        val dir = if (rng.nextBoolean()) 1f else -1f
        return Enemy(x, -type.height, type, speedMultiplier, dir)
    }

    fun randomEnemy(allowed: List<EnemyType>, worldW: Float, speedMultiplier: Float): Enemy =
        create(allowed[rng.nextInt(allowed.size)], worldW, speedMultiplier)
}
