package com.example.game3231102.game

import com.example.game3231102.model.EnemyType

data class LevelConfig(
    val level: Int,
    val killTarget: Int,
    val spawnInterval: Float,
    val enemyTypes: List<EnemyType>,
    val speedMultiplier: Float,
    val hasBoss: Boolean = false
)

object LevelManager {
    const val MAX_LEVEL = 5

    private val levels = listOf(
        LevelConfig(1, 10, 1.4f, listOf(EnemyType.BASIC), 1.0f),
        LevelConfig(2, 15, 1.2f, listOf(EnemyType.BASIC, EnemyType.FAST, EnemyType.SWEEPER), 1.1f),
        LevelConfig(3, 20, 1.0f, listOf(EnemyType.BASIC, EnemyType.FAST, EnemyType.TANK, EnemyType.SWEEPER, EnemyType.DIAGONAL), 1.2f),
        LevelConfig(4, 25, 0.85f, EnemyType.entries.toList(), 1.3f),
        LevelConfig(5, 0, 3.0f, listOf(EnemyType.BASIC), 1.3f, hasBoss = true)
    )

    fun configFor(level: Int): LevelConfig = levels[(level - 1).coerceIn(0, levels.lastIndex)]
}
