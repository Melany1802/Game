package com.example.game3231102.model

abstract class GameObject(var x: Float, var y: Float, val width: Float, val height: Float) {
    val centerX: Float get() = x + width / 2f
    val centerY: Float get() = y + height / 2f

    fun intersects(o: GameObject): Boolean =
        x < o.x + o.width && x + width > o.x && y < o.y + o.height && y + height > o.y
}
