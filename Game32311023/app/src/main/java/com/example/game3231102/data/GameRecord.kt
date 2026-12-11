package com.example.game3231102.data

data class GameRecord(
    val dateMillis: Long, val score: Int, val level: Int, val enemiesKilled: Int, val durationSeconds: Int
) {
    fun serialize() = "$dateMillis|$score|$level|$enemiesKilled|$durationSeconds"

    companion object {
        fun parse(line: String): GameRecord? {
            val p = line.split("|")
            if (p.size != 5) return null
            return try {
                GameRecord(p[0].toLong(), p[1].toInt(), p[2].toInt(), p[3].toInt(), p[4].toInt())
            } catch (e: NumberFormatException) { null }
        }
    }
}

data class GameStats(val gamesPlayed: Int, val bestScore: Int, val maxLevel: Int)

fun List<GameRecord>.toStats() = GameStats(size, maxOfOrNull { it.score } ?: 0, maxOfOrNull { it.level } ?: 0)
fun List<GameRecord>.ranking() = sortedByDescending { it.score }
