package com.puddlebloom.game.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyChallengeTest {

    @Test
    fun streakIncrementsOnConsecutiveDaysPlayedAndResetsOnGap() {
        val (s1, d1) = DailyChallenge.recordDailyPlay(0, null, "2026-12-20")
        assertEquals(1, s1)
        assertEquals("2026-12-20", d1)

        // Same day again: idempotent
        val (s1Again, d1Again) = DailyChallenge.recordDailyPlay(s1, d1, "2026-12-20")
        assertEquals(1, s1Again)
        assertEquals("2026-12-20", d1Again)

        // Next consecutive day: increments
        val (s2, d2) = DailyChallenge.recordDailyPlay(s1Again, d1Again, "2026-12-21")
        assertEquals(2, s2)
        assertEquals("2026-12-21", d2)

        // Skip a day: resets to 1
        val (sReset, dReset) = DailyChallenge.recordDailyPlay(s2, d2, "2026-12-23")
        assertEquals(1, sReset)
        assertEquals("2026-12-23", dReset)
    }

    @Test
    fun shareTextIncludesPercentDropsParStreakAndEmojiGrid() {
        val daily = LevelGenerator.generateDailyLevel("2026-12-21")
        var session = GameSession.create(daily, GameMode.DAILY)
        for (color in daily.optimalMoves) {
            session = session.tapColor(color).first
        }

        val share = DailyChallenge.formatShareText(session, dailyStreak = 5)
        assertTrue(share.contains("2026-12-21"))
        assertTrue(share.contains("100% Bloomed"))
        assertTrue(share.contains("${daily.par}/${daily.dropLimit} drops (Par ${daily.par})"))
        assertTrue(share.contains("Streak: 5 days"))

        // Last 8 lines should be the 8x8 emoji grid
        val lines = share.lines()
        val gridLines = lines.takeLast(daily.board.size)
        assertEquals(8, gridLines.size)
        assertTrue(gridLines.all { it.isNotEmpty() })
    }
}
