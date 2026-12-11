package com.example.game3231102.model

enum class MovementPattern { VERTICAL, HORIZONTAL, DIAGONAL, CHASER }

enum class EnemyType(
    val maxHealth: Int, val speed: Float, val points: Int, val damage: Int,
    val width: Float, val height: Float, val pattern: MovementPattern
) {
    BASIC(1, 90f, 10, 1, 30f, 30f, MovementPattern.VERTICAL),
    FAST(1, 170f, 20, 1, 24f, 28f, MovementPattern.VERTICAL),
    TANK(4, 55f, 50, 1, 40f, 40f, MovementPattern.VERTICAL),
    SWEEPER(2, 110f, 30, 1, 34f, 26f, MovementPattern.HORIZONTAL),
    DIAGONAL(2, 100f, 30, 1, 30f, 30f, MovementPattern.DIAGONAL),
    CHASER(3, 85f, 40, 1, 32f, 32f, MovementPattern.CHASER)
}

class Enemy(x: Float, y: Float, val type: EnemyType, val speedMultiplier: Float = 1f, var dirX: Float = 1f) :
    GameObject(x, y, type.width, type.height) {
    var health = type.maxHealth
    var destroyed = false
    val points: Int get() = type.points
}
