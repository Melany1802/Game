package com.example.game3231102.model

import com.example.game3231102.utils.GameStatus

class GameState {
    var status = GameStatus.MENU
    var player = Player(0f, 0f)
    val enemies = mutableListOf<Enemy>()
    val bullets = mutableListOf<Bullet>()
    val enemyBullets = mutableListOf<Bullet>()
    val powerUps = mutableListOf<PowerUp>()
    val explosions = mutableListOf<Explosion>()
    val stars = mutableListOf<Star>()
    var boss: Boss? = null
    val score = Score()
    var level = 1
    var levelKills = 0
    var enemiesKilled = 0
    var elapsed = 0f
    var spawnTimer = 1f
    var banner: String? = null
    var bannerTimer = 0f
    var previousBest = 0
    var newRecord = false

    fun reset(worldW: Float, worldH: Float) {
        player = Player(0f, 0f).also {
            it.x = (worldW - it.width) / 2f
            it.y = worldH - it.height - 70f
        }
        enemies.clear(); bullets.clear(); enemyBullets.clear(); powerUps.clear(); explosions.clear()
        boss = null
        score.reset()
        previousBest = score.best
        newRecord = false
        level = 1; levelKills = 0; enemiesKilled = 0; elapsed = 0f; spawnTimer = 1f
        banner = null; bannerTimer = 0f
    }
}
