package com.example.game3231102.model

enum class PowerUpType(val duration: Float) {
    EXTRA_LIFE(0f), SHIELD(8f), TRIPLE_SHOT(10f), RAPID_FIRE(10f)
}

class PowerUp(x: Float, y: Float, val type: PowerUpType) : GameObject(x, y, 22f, 22f) {
    var active = true
}
