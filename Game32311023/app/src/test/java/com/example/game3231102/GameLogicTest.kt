package com.example.game3231102

import com.example.game3231102.data.GameRecord
import com.example.game3231102.data.ranking
import com.example.game3231102.data.toStats
import com.example.game3231102.game.EnemyFactory
import com.example.game3231102.game.GameManager
import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.EnemyType
import com.example.game3231102.utils.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameLogicTest {

    private fun newGame(): GameManager {
        val g = GameManager(Random(7))
        g.setWorldSize(360f, 640f)
        g.startGame()
        return g
    }

    private fun shotAt(e: Enemy, damage: Int = 1) =
        Bullet(e.centerX - 2f, e.centerY - 6f, 4f, 12f, 0f, -520f, damage)

    @Test fun bulletDestroysEnemyAndGivesPoints() {
        val g = newGame()
        val e = Enemy(100f, 100f, EnemyType.BASIC)
        g.state.enemies += e
        g.state.bullets += shotAt(e)
        g.update(0f)
        assertTrue(g.state.enemies.isEmpty())
        assertTrue(g.state.bullets.isEmpty())
        assertEquals(10, g.state.score.current)
    }

    @Test fun oneBulletDestroysOnlyOneEnemy() {
        val g = newGame()
        val a = Enemy(100f, 100f, EnemyType.BASIC)
        val b = Enemy(105f, 100f, EnemyType.BASIC)
        g.state.enemies += listOf(a, b)
        g.state.bullets += shotAt(a)
        g.update(0f)
        assertEquals(1, g.state.enemies.size)
        assertEquals(10, g.state.score.current)
    }

    @Test fun twoBulletsOnSameEnemyScoreOnlyOnce() {
        val g = newGame()
        val a = Enemy(100f, 100f, EnemyType.BASIC)
        g.state.enemies += a
        g.state.bullets += shotAt(a)
        g.state.bullets += shotAt(a)
        g.update(0f)
        assertEquals(10, g.state.score.current)
        assertEquals(1, g.state.enemiesKilled)
    }

    @Test fun tankNeedsFourHits() {
        val g = newGame()
        val t = Enemy(100f, 100f, EnemyType.TANK)
        g.state.enemies += t
        repeat(3) { g.state.bullets += shotAt(t); g.update(0f) }
        assertEquals(1, g.state.enemies.size)
        assertEquals(0, g.state.score.current)
        g.state.bullets += shotAt(t); g.update(0f)
        assertTrue(g.state.enemies.isEmpty())
        assertEquals(50, g.state.score.current)
    }

    @Test fun multipleSimultaneousCollisions() {
        val g = newGame()
        repeat(5) { i ->
            val e = Enemy(10f + i * 60f, 100f, EnemyType.BASIC)
            g.state.enemies += e
            g.state.bullets += shotAt(e)
        }
        g.update(0f)
        assertTrue(g.state.enemies.isEmpty())
        assertEquals(50, g.state.score.current)
    }

    @Test fun enemyHittingPlayerCostsExactlyOneLife() {
        val g = newGame()
        val p = g.state.player
        g.state.enemies += Enemy(p.x, p.y, EnemyType.BASIC)
        g.update(0f)
        assertEquals(2, p.lives)
        g.state.enemies += Enemy(p.x, p.y, EnemyType.BASIC)
        g.update(0f)
        assertEquals(2, p.lives)
    }

    @Test fun zeroLivesEndsGameOnce() {
        val g = newGame()
        var finished = 0
        g.onFinished = { finished++ }
        val p = g.state.player
        repeat(3) {
            p.invulnerableTime = 0f
            g.state.enemies += Enemy(p.x, p.y, EnemyType.BASIC)
            g.update(0f)
        }
        assertEquals(GameStatus.GAME_OVER, g.state.status)
        assertEquals(1, finished)
    }

    @Test fun bulletsLeavingScreenAreRemoved() {
        val g = newGame()
        g.state.bullets += Bullet(100f, -50f, 4f, 12f, 0f, -520f)
        g.update(0.016f)
        assertTrue(g.state.bullets.isEmpty())
    }

    @Test fun fireRateIsLimited() {
        val g = newGame()
        g.fire(); g.fire()
        assertEquals(1, g.state.bullets.size)
        g.update(0.05f); g.fire()
        assertEquals(1, g.state.bullets.size)
        repeat(7) { g.update(0.05f) }
        g.fire()
        assertEquals(2, g.state.bullets.size)
    }

    @Test fun bulletsMoveUp() {
        val g = newGame()
        g.fire()
        val y0 = g.state.bullets[0].y
        g.update(0.05f)
        assertTrue(g.state.bullets[0].y < y0)
    }

    @Test fun spawnsStayInsideWorld() {
        val f = EnemyFactory(Random(1))
        repeat(500) {
            val type = EnemyType.entries[it % EnemyType.entries.size]
            val e = f.create(type, 360f, 1f)
            assertTrue(e.x >= 0f && e.x + e.width <= 360f)
        }
    }

    @Test fun playerStaysInsideWorld() {
        val g = newGame()
        g.movePlayer(-9999f, -9999f)
        assertEquals(0f, g.state.player.x, 0.001f)
        assertEquals(0f, g.state.player.y, 0.001f)
        g.movePlayer(9999f, 9999f)
        assertEquals(360f - g.state.player.width, g.state.player.x, 0.001f)
        assertEquals(640f - g.state.player.height, g.state.player.y, 0.001f)
    }

    @Test fun moveToKeepsShipInsideLimits() {
        val g = newGame()
        val pc = com.example.game3231102.controller.PlayerController(com.example.game3231102.controller.BulletController())
        val p = g.state.player
        pc.moveTo(p, -50f, -50f, 360f, 640f)
        assertEquals(0f, p.x, 0.001f); assertEquals(0f, p.y, 0.001f)
        pc.moveTo(p, 9999f, 9999f, 360f, 640f)
        assertEquals(360f - p.width, p.x, 0.001f); assertEquals(640f - p.height, p.y, 0.001f)
        pc.moveTo(p, 100f, 200f, 360f, 640f)
        assertEquals(100f, p.x, 0.001f); assertEquals(200f, p.y, 0.001f)
    }

    @Test fun movementPatternsBehaveDifferently() {
        val g = newGame()
        val v = Enemy(50f, 50f, EnemyType.BASIC)
        val h = Enemy(50f, 50f, EnemyType.SWEEPER, 1f, 1f)
        val c = Enemy(300f, 50f, EnemyType.CHASER)
        g.state.enemies += listOf(v, h, c)
        g.state.player.x = 20f
        g.update(0.05f)
        assertEquals(50f, v.x, 0.001f)
        assertTrue(h.x > 50f)
        assertTrue(c.x < 300f)
    }

    @Test fun pauseFreezesTheGame() {
        val g = newGame()
        val e = Enemy(100f, 100f, EnemyType.BASIC)
        g.state.enemies += e
        g.togglePause()
        g.update(0.05f)
        assertEquals(100f, e.y, 0.001f)
        g.togglePause()
        g.update(0.05f)
        assertTrue(e.y > 100f)
    }

    @Test fun restartResetsEverything() {
        val g = newGame()
        g.state.score.add(120)
        g.state.player.lives = 0
        g.state.enemies += Enemy(10f, 10f, EnemyType.BASIC)
        g.startGame()
        assertEquals(3, g.state.player.lives)
        assertEquals(0, g.state.score.current)
        assertTrue(g.state.enemies.isEmpty())
        assertEquals(GameStatus.PLAYING, g.state.status)
    }

    @Test fun levelAdvancesWhenKillTargetReached() {
        val g = newGame()
        g.state.levelKills = 10
        g.update(0f)
        assertEquals(2, g.state.level)
        assertEquals(0, g.state.levelKills)
    }

    @Test fun bossAppearsAndCanBeDefeated() {
        val g = newGame()
        g.state.level = 4
        g.state.levelKills = 25
        g.update(0f)
        val boss = g.state.boss!!
        assertEquals(5, g.state.level)
        assertTrue(boss.entering)
        boss.entering = false
        boss.y = boss.targetY
        boss.health = 1
        g.state.bullets += Bullet(boss.centerX, boss.centerY, 4f, 12f, 0f, -520f)
        g.update(0f)
        assertEquals(GameStatus.VICTORY, g.state.status)
        assertTrue(g.state.score.current >= 1000)
    }

    @Test fun bossWeakSpotDoublesDamage() {
        val g = newGame()
        g.state.level = 4; g.state.levelKills = 25
        g.update(0f)
        val boss = g.state.boss!!
        boss.entering = false
        boss.y = boss.targetY
        val before = boss.health
        g.state.bullets += Bullet(boss.centerX - 2f, boss.y + boss.height * 0.55f - 6f, 4f, 12f, 0f, -520f)
        g.update(0f)
        assertEquals(before - 2, boss.health)
    }

    @Test fun invulnerableBossPhasesChangeWithHealth() {
        val g = newGame()
        g.state.level = 4; g.state.levelKills = 25
        g.update(0f)
        val boss = g.state.boss!!
        assertEquals(1, boss.phase)
        boss.health = 30; assertEquals(2, boss.phase)
        boss.health = 10; assertEquals(3, boss.phase)
    }

    @Test fun powerUpExtraLifeIsCapped() {
        val g = newGame()
        val p = g.state.player
        p.lives = 5
        g.state.powerUps += com.example.game3231102.model.PowerUp(p.x, p.y, com.example.game3231102.model.PowerUpType.EXTRA_LIFE)
        g.update(0f)
        assertEquals(5, p.lives)
        assertTrue(g.state.powerUps.isEmpty())
    }

    @Test fun recordsSerializeAndRank() {
        val a = GameRecord(1L, 100, 2, 10, 60)
        val b = GameRecord(2L, 300, 4, 30, 120)
        assertEquals(a, GameRecord.parse(a.serialize()))
        assertEquals(300, listOf(a, b).ranking().first().score)
        assertEquals(2, listOf(a, b).toStats().gamesPlayed)
        assertEquals(4, listOf(a, b).toStats().maxLevel)
        assertFalse(GameRecord.parse("basura") != null)
    }
}
