package com.example.game3231102.model

class Explosion(val x: Float, val y: Float, val maxRadius: Float, val duration: Float = 0.4f) {
    var age = 0f
    val finished: Boolean get() = age >= duration
}

class Star(var x: Float, var y: Float, val speed: Float, val size: Float)
