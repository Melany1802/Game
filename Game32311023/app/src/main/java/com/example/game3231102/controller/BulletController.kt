package com.example.game3231102.controller

import com.example.game3231102.model.Bullet
import com.example.game3231102.model.Player
import kotlin.math.cos
import kotlin.math.sin

class BulletController {

    fun createPlayerShots(player: Player, triple: Boolean): List<Bullet> {
        val w = 4f; val h = 12f
        val cx = player.centerX - w / 2f
        val speed = player.bulletSpeed
        val list = mutableListOf(Bullet(cx, player.y - h, w, h, 0f, -speed))
        if (triple) {
            list += Bullet(cx - 10f, player.y - h + 6f, w, h, -speed * 0.15f, -speed)
            list += Bullet(cx + 10f, player.y - h + 6f, w, h, speed * 0.15f, -speed)
        }
        return list
    }

    fun createEnemyBullet(cx: Float, cy: Float, angle: Float, speed: Float): Bullet =
        Bullet(cx - 4f, cy - 4f, 8f, 8f, sin(angle) * speed, cos(angle) * speed, 1, false)

    fun update(bullets: MutableList<Bullet>, dt: Float, worldW: Float, worldH: Float) {
        val it = bullets.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.x += b.vx * dt
            b.y += b.vy * dt
            val out = b.y + b.height < 0f || b.y > worldH || b.x + b.width < 0f || b.x > worldW
            if (out || !b.active) it.remove()
        }
    }
}
