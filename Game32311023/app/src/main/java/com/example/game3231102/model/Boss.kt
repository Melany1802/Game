package com.example.game3231102.model

import kotlin.math.abs

class Boss(x: Float, y: Float) : GameObject(x, y, 120f, 70f) {
    val maxHealth = 60
    var health = maxHealth
    var dir = 1f
    var entering = true
    var shootTimer = 1.5f
    val targetY = 70f

    val healthFraction: Float get() = (health.coerceAtLeast(0)).toFloat() / maxHealth
    val phase: Int
        get() = when {
            healthFraction > 0.66f -> 1
            healthFraction > 0.33f -> 2
            else -> 3
        }

    fun inWeakSpot(px: Float, py: Float): Boolean =
        abs(px - centerX) <= width * 0.15f && abs(py - (y + height * 0.55f)) <= height * 0.2f
}
