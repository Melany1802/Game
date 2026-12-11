package com.example.game3231102.model

class Score(var current: Int = 0, var best: Int = 0) {
    fun add(points: Int) { current += points; if (current > best) best = current }
    fun reset() { current = 0 }
}
