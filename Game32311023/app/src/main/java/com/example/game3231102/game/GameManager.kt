package com.example.game3231102.game

import com.example.game3231102.controller.BossController
import com.example.game3231102.controller.BulletController
import com.example.game3231102.controller.CollisionController
import com.example.game3231102.controller.EnemyController
import com.example.game3231102.controller.PlayerController
import com.example.game3231102.controller.PowerUpController
import com.example.game3231102.data.GameRecord
import com.example.game3231102.model.Boss
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.Explosion
import com.example.game3231102.model.GameState
import com.example.game3231102.model.PowerUp
import com.example.game3231102.model.PowerUpType
import com.example.game3231102.model.Star
import com.example.game3231102.utils.GameConfig
import com.example.game3231102.utils.GameStatus
import kotlin.random.Random

data class HudData(
    val status: GameStatus, val score: Int, val best: Int, val lives: Int, val level: Int,
    val kills: Int, val seconds: Int, val bossFraction: Float,
    val shield: Boolean, val triple: Boolean, val rapid: Boolean,
    val banner: String?, val newRecord: Boolean
)

class GameManager(private val rng: Random = Random.Default) {

    val state = GameState()
    var worldW = GameConfig.WORLD_WIDTH; private set
    var worldH = 640f; private set

    var autoFire = false
    var firing = false
    var bulletSpeed = GameConfig.BASE_BULLET_SPEED
        set(value) { field = value.coerceIn(GameConfig.MIN_BULLET_SPEED, GameConfig.MAX_BULLET_SPEED) }

    var onEvent: (GameEvent) -> Unit = {}
    var onFinished: (GameRecord) -> Unit = {}

    private val bulletController = BulletController()
    private val playerController = PlayerController(bulletController)
    private val enemyController = EnemyController()
    private val powerUpController = PowerUpController()
    private val collisionController = CollisionController()
    private val bossController = BossController(bulletController)
    private val enemyFactory = EnemyFactory(rng)

    fun setWorldSize(w: Float, h: Float) {
        worldW = w; worldH = h
        if (state.stars.isEmpty()) {
            repeat(45) {
                state.stars += Star(rng.nextFloat() * w, rng.nextFloat() * h, 20f + rng.nextFloat() * 70f, 1f + rng.nextFloat() * 1.5f)
            }
        }
        playerController.moveBy(state.player, 0f, 0f, w, h)
        if (state.elapsed == 0f) {
            state.player.x = (w - state.player.width) / 2f
            state.player.y = h - state.player.height - 70f
        }
    }

    fun setHighScore(value: Int) { if (value > state.score.best) state.score.best = value }

    fun startGame() {
        state.reset(worldW, worldH)
        state.player.bulletSpeed = bulletSpeed
        state.status = GameStatus.PLAYING
        firing = false
        showBanner("Nivel 1")
    }

    fun toMenu() { state.status = GameStatus.MENU; firing = false }

    fun togglePause() {
        when (state.status) {
            GameStatus.PLAYING -> { state.status = GameStatus.PAUSED; firing = false }
            GameStatus.PAUSED -> state.status = GameStatus.PLAYING
            else -> Unit
        }
    }

    fun pauseIfPlaying() { if (state.status == GameStatus.PLAYING) togglePause() }

    fun movePlayer(dx: Float, dy: Float) {
        if (state.status == GameStatus.PLAYING) playerController.moveBy(state.player, dx, dy, worldW, worldH)
    }

    fun fire() {
        if (state.status != GameStatus.PLAYING) return
        val shots = playerController.tryFire(state.player)
        if (shots.isNotEmpty()) { state.bullets += shots; onEvent(GameEvent.SHOOT) }
    }

    fun update(dt: Float) {
        if (state.status != GameStatus.PLAYING) return
        val d = dt.coerceIn(0f, 0.05f)
        updateStars(d)
        state.elapsed += d
        if (state.bannerTimer > 0f) {
            state.bannerTimer -= d
            if (state.bannerTimer <= 0f) state.banner = null
        }
        val p = state.player
        playerController.update(p, d)
        if (firing || autoFire) fire()
        bulletController.update(state.bullets, d, worldW, worldH)
        bulletController.update(state.enemyBullets, d, worldW, worldH)
        enemyController.update(state.enemies, p, d, worldW, worldH)
        powerUpController.update(state.powerUps, d, worldH)
        spawnEnemies(d)
        state.boss?.let { bossController.update(it, p, d, worldW, state.enemyBullets) }
        resolveCollisions()
        state.explosions.forEach { it.age += d }
        state.explosions.removeAll { it.finished }
        if (state.status == GameStatus.PLAYING) checkLevelProgress()
    }

    fun hud(): HudData {
        val p = state.player
        return HudData(
            state.status, state.score.current, state.score.best, p.lives, state.level,
            state.enemiesKilled, state.elapsed.toInt(), state.boss?.healthFraction ?: -1f,
            p.hasShield, p.tripleShotTime > 0f, p.rapidFireTime > 0f, state.banner, state.newRecord
        )
    }

    private fun updateStars(d: Float) {
        for (s in state.stars) {
            s.y += s.speed * d
            if (s.y > worldH) { s.y = 0f; s.x = rng.nextFloat() * worldW }
        }
    }

    private fun spawnEnemies(d: Float) {
        if (state.boss?.entering == true) return
        state.spawnTimer -= d
        if (state.spawnTimer > 0f) return
        val cfg = LevelManager.configFor(state.level)
        state.spawnTimer = cfg.spawnInterval
        if (state.enemies.size < GameConfig.MAX_ENEMIES_ON_SCREEN) {
            state.enemies += enemyFactory.randomEnemy(cfg.enemyTypes, worldW, cfg.speedMultiplier)
        }
    }

    private fun resolveCollisions() {
        val p = state.player

        for (hit in collisionController.bulletsVsEnemies(state.bullets, state.enemies)) {
            val e = hit.enemy
            e.health -= hit.bullet.damage
            if (e.health <= 0 && !e.destroyed) { e.destroyed = true; destroyEnemy(e) }
            else if (e.health > 0) onEvent(GameEvent.ENEMY_HIT)
        }
        state.enemies.removeAll { it.health <= 0 }

        for (e in collisionController.enemiesVsPlayer(state.enemies, p)) {
            e.health = 0; e.destroyed = true
            addExplosion(e.centerX, e.centerY, e.width)
            damagePlayer(e.type.damage)
        }
        state.enemies.removeAll { it.health <= 0 }
        if (state.status != GameStatus.PLAYING) return

        for (b in collisionController.bulletsVsPlayer(state.enemyBullets, p)) damagePlayer(1)
        if (state.status != GameStatus.PLAYING) return

        state.boss?.let { boss ->
            if (!boss.entering) {
                for (b in collisionController.bulletsVsBoss(state.bullets, boss)) {
                    val mult = if (boss.inWeakSpot(b.centerX, b.centerY)) 2 else 1
                    boss.health -= b.damage * mult
                    onEvent(GameEvent.ENEMY_HIT)
                }
                if (boss.health <= 0) { defeatBoss(boss); return }
                if (boss.intersects(p)) damagePlayer(1)
            }
        }
        if (state.status != GameStatus.PLAYING) return

        for (pu in collisionController.powerUpsVsPlayer(state.powerUps, p)) applyPowerUp(pu)

        state.bullets.removeAll { !it.active }
        state.enemyBullets.removeAll { !it.active }
        state.powerUps.removeAll { !it.active }
    }

    private fun destroyEnemy(e: Enemy) {
        state.score.add(e.points)
        state.enemiesKilled++
        state.levelKills++
        addExplosion(e.centerX, e.centerY, e.width)
        if (rng.nextFloat() < GameConfig.POWER_UP_DROP_CHANCE) {
            state.powerUps += PowerUp(e.centerX - 11f, e.centerY - 11f, PowerUpType.entries[rng.nextInt(PowerUpType.entries.size)])
        }
    }

    private fun damagePlayer(amount: Int) {
        val p = state.player
        if (p.isInvulnerable || state.status != GameStatus.PLAYING) return
        if (p.hasShield) { p.invulnerableTime = 0.3f; onEvent(GameEvent.ENEMY_HIT); return }
        p.lives -= amount
        p.invulnerableTime = GameConfig.INVULNERABLE_SECONDS
        addExplosion(p.centerX, p.centerY, 30f)
        onEvent(GameEvent.PLAYER_HIT)
        if (p.lives <= 0) { p.lives = 0; finish(GameStatus.GAME_OVER) }
    }

    private fun applyPowerUp(pu: PowerUp) {
        val p = state.player
        when (pu.type) {
            PowerUpType.EXTRA_LIFE -> p.lives = minOf(GameConfig.MAX_LIVES, p.lives + 1)
            PowerUpType.SHIELD -> p.shieldTime = pu.type.duration
            PowerUpType.TRIPLE_SHOT -> p.tripleShotTime = pu.type.duration
            PowerUpType.RAPID_FIRE -> p.rapidFireTime = pu.type.duration
        }
        onEvent(GameEvent.POWER_UP)
    }

    private fun checkLevelProgress() {
        val cfg = LevelManager.configFor(state.level)
        if (cfg.hasBoss) return
        if (state.levelKills >= cfg.killTarget) nextLevel()
    }

    private fun nextLevel() {
        state.level++
        state.levelKills = 0
        state.enemyBullets.clear()
        if (LevelManager.configFor(state.level).hasBoss) spawnBoss()
        else { showBanner("Nivel ${state.level}"); onEvent(GameEvent.LEVEL_UP) }
    }

    private fun spawnBoss() {
        state.enemies.clear()
        state.boss = Boss((worldW - 120f) / 2f, -70f)
        state.spawnTimer = 3f
        showBanner("¡JEFE FINAL!", 2.5f)
        onEvent(GameEvent.BOSS_APPEAR)
    }

    private fun defeatBoss(boss: Boss) {
        state.score.add(GameConfig.BOSS_POINTS)
        state.enemiesKilled++
        for (i in 0 until 5) {
            addExplosion(boss.x + rng.nextFloat() * boss.width, boss.y + rng.nextFloat() * boss.height, 40f)
        }
        state.boss = null
        state.enemyBullets.clear()
        finish(GameStatus.VICTORY)
    }

    private fun finish(status: GameStatus) {
        state.status = status
        firing = false
        state.banner = null
        state.newRecord = state.score.current > state.previousBest
        onEvent(if (status == GameStatus.VICTORY) GameEvent.VICTORY else GameEvent.GAME_OVER)
        onFinished(
            GameRecord(System.currentTimeMillis(), state.score.current, state.level, state.enemiesKilled, state.elapsed.toInt())
        )
    }

    private fun addExplosion(x: Float, y: Float, size: Float) {
        state.explosions += Explosion(x, y, size)
        onEvent(GameEvent.EXPLOSION)
    }

    private fun showBanner(text: String, seconds: Float = 1.8f) {
        state.banner = text
        state.bannerTimer = seconds
    }
}
