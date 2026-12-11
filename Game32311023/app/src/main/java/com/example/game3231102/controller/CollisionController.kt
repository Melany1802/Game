package com.example.game3231102.controller

import com.example.game3231102.model.Boss
import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Enemy
import com.example.game3231102.model.Player
import com.example.game3231102.model.PowerUp

data class BulletEnemyHit(val bullet: Bullet, val enemy: Enemy)

class CollisionController {

    fun bulletsVsEnemies(bullets: List<Bullet>, enemies: List<Enemy>): List<BulletEnemyHit> {
        val hits = mutableListOf<BulletEnemyHit>()
        for (b in bullets) {
            if (!b.active) continue
            for (e in enemies) {
                if (e.health > 0 && b.intersects(e)) {
                    hits += BulletEnemyHit(b, e)
                    b.active = false
                    break
                }
            }
        }
        return hits
    }

    fun enemiesVsPlayer(enemies: List<Enemy>, player: Player): List<Enemy> =
        enemies.filter { it.health > 0 && it.intersects(player) }

    fun bulletsVsPlayer(bullets: List<Bullet>, player: Player): List<Bullet> {
        val hits = bullets.filter { it.active && it.intersects(player) }
        hits.forEach { it.active = false }
        return hits
    }

    fun bulletsVsBoss(bullets: List<Bullet>, boss: Boss): List<Bullet> {
        val hits = bullets.filter { it.active && it.intersects(boss) }
        hits.forEach { it.active = false }
        return hits
    }

    fun powerUpsVsPlayer(powerUps: List<PowerUp>, player: Player): List<PowerUp> {
        val got = powerUps.filter { it.active && it.intersects(player) }
        got.forEach { it.active = false }
        return got
    }
}
