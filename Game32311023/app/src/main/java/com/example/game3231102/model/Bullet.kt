package com.example.game3231102.model

class Bullet(
    x: Float, y: Float, width: Float, height: Float,
    val vx: Float, val vy: Float,
    val damage: Int = 1,
    val fromPlayer: Boolean = true
) : GameObject(x, y, width, height) {
    var active = true
}
