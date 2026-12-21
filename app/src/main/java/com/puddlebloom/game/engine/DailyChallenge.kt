package com.puddlebloom.game.engine

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Daily Challenge utilities:
 * - Worldwide identical board keyed by ISO date string (YYYY-MM-DD), zero server needed.
 * - Streak counts consecutive days PLAYED (not won).
 * - Share formatter outputs % bloomed, drops used vs par, streak, and an emoji grid of the final board.
 */
object DailyChallenge {

    private val ISO_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayIso(date: LocalDate = LocalDate.now()): String = date.format(ISO_FORMATTER)

    /**
     * Updates the consecutive-days-played streak when the player plays today's Daily board.
     * Playing on consecutive dates increments the streak; replaying the same day keeps it unchanged;
     * missing a day resets the streak to 1.
     */
    fun recordDailyPlay(
        currentStreak: Int,
        lastPlayedDateIso: String?,
        todayIso: String
    ): Pair<Int, String> {
        if (lastPlayedDateIso == todayIso) {
            return currentStreak.coerceAtLeast(1) to todayIso
        }
        if (lastPlayedDateIso.isNullOrBlank()) {
            return 1 to todayIso
        }
        return try {
            val prev = LocalDate.parse(lastPlayedDateIso, ISO_FORMATTER)
            val today = LocalDate.parse(todayIso, ISO_FORMATTER)
            val daysBetween = ChronoUnit.DAYS.between(prev, today)
            when {
                daysBetween == 1L -> (currentStreak.coerceAtLeast(0) + 1) to todayIso
                daysBetween == 0L -> currentStreak.coerceAtLeast(1) to todayIso
                daysBetween < 0L -> currentStreak.coerceAtLeast(1) to lastPlayedDateIso
                else -> 1 to todayIso
            }
        } catch (_: Exception) {
            1 to todayIso
        }
    }

    /**
     * Formats a shareable text summary for social posts and messaging apps:
     * includes % bloomed, drops used vs par, streak, and the final board as an emoji grid.
     */
    fun formatShareText(
        session: GameSession,
        dailyStreak: Int
    ): String {
        val sb = StringBuilder()
        val header = if (session.mode == GameMode.DAILY) {
            val dateLabel = session.level.dailyDateIso ?: todayIso()
            "\uD83C\uDF27\uFE0F Puddle Bloom Daily \u00B7 $dateLabel"
        } else {
            "\uD83C\uDF27\uFE0F Puddle Bloom \u00B7 Level ${session.levelNumber}"
        }
        sb.appendLine(header)

        val starsText = if (session.status == GameStatus.WON) {
            " " + "\u2B50".repeat(session.earnedStars)
        } else {
            ""
        }
        sb.appendLine(
            "\uD83C\uDF38 ${session.bloomPercent}% Bloomed \u00B7 ${session.dropsUsed}/${session.dropLimit} drops (Par ${session.par})$starsText"
        )
        if (session.mode == GameMode.DAILY && dailyStreak > 0) {
            val dayWord = if (dailyStreak == 1) "day" else "days"
            sb.appendLine("\uD83D\uDD25 Streak: $dailyStreak $dayWord")
        }

        sb.appendLine()
        val board = session.board
        for (r in 0 until board.size) {
            for (c in 0 until board.size) {
                val idx = board.indexOf(r, c)
                if (idx in session.bloomed) {
                    sb.append(TileColor.fromId(board.colorAt(idx)).emoji)
                } else {
                    sb.append(TileColor.UNBLOOMED_EMOJI)
                }
            }
            if (r < board.size - 1) sb.appendLine()
        }
        return sb.toString()
    }
}
