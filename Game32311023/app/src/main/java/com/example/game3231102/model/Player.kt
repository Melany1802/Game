package com.example.game3231102.model

import com.example.game3231102.utils.GameConfig

class Player(x: Float, y: Float) : GameObject(x, y, WIDTH, HEIGHT) {
    var lives = GameConfig.START_LIVES
    var invulnerableTime = 0f
    var fireCooldown = 0f
    var baseFireInterval = GameConfig.BASE_FIRE_INTERVAL
    var bulletSpeed = GameConfig.BASE_BULLET_SPEED
    var shieldTime = 0f
    var tripleShotTime = 0f
    var rapidFireTime = 0f

    val isInvulnerable: Boolean get() = invulnerableTime > 0f
    val hasShield: Boolean get() = shieldTime > 0f
    val fireInterval: Float
        get() = if (rapidFireTime > 0f) maxOf(GameConfig.MIN_FIRE_INTERVAL, baseFireInterval * 0.5f)
        else maxOf(GameConfig.MIN_FIRE_INTERVAL, baseFireInterval)

    companion object {
        const val WIDTH = 42f
        const val HEIGHT = 35f
    }
}
