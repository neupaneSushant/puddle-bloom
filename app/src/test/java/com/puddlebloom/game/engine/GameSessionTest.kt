package com.puddlebloom.game.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSessionTest {

    private fun sampleLevel(slack: Int = 2): GeneratedLevel {
        // 3x3 board with exact par = 2:
        // 0 1 2
        // 0 1 2
        // 0 1 2
        val board = Board(
            size = 3,
            colorCount = 3,
            tiles = intArrayOf(
                0, 1, 2,
                0, 1, 2,
                0, 1, 2
            )
        )
        val solved = FloodSolver.solve(board)!!
        assertEquals(2, solved.par)
        return GeneratedLevel(
            levelNumber = 1,
            seed = 123L,
            config = DifficultyConfig(3, 3, slack, "Test"),
            board = board,
            par = solved.par,
            dropLimit = solved.par + slack,
            optimalMoves = solved.optimalMoves
        )
    }

    @Test
    fun noOpTapCostsZeroDropsAndDoesNotTouchUndoStack() {
        val session = GameSession.create(sampleLevel(slack = 2), GameMode.LEVEL)
        assertEquals(4, session.dropsLeft)
        assertEquals(0, session.dropsUsed)

        // Colour 2 does not touch column 0 yet; tapping it must cost 0 drops
        val (afterNoOp, result) = session.tapColor(2)
        assertTrue(result.isNoOp)
        assertEquals(4, afterNoOp.dropsLeft)
        assertEquals(0, afterNoOp.dropsUsed)
        assertTrue(afterNoOp.undoStack.isEmpty())
    }

    @Test
    fun undoRestoresRegionRefundsDropAndEnforcesFreeLimit() {
        val initial = GameSession.create(sampleLevel(slack = 2), GameMode.LEVEL)
        val (afterMove1, move1) = initial.tapColor(1)
        assertFalse(move1.isNoOp)
        assertEquals(3, afterMove1.dropsLeft)
        assertEquals(1, afterMove1.dropsUsed)
        assertEquals(6, afterMove1.bloomedCount)
        assertEquals(1, afterMove1.freeUndoRemaining)

        // Free undo restores starting region and refunds the drop
        val undone = afterMove1.undo(viaRewardedAd = false)
        assertEquals(initial.bloomed, undone.bloomed)
        assertEquals(4, undone.dropsLeft)
        assertEquals(0, undone.dropsUsed)
        assertEquals(0, undone.freeUndoRemaining)

        // Make another move; free undo is now exhausted so non-ad undo is ignored
        val (afterMoveAgain, _) = undone.tapColor(1)
        val blockedUndo = afterMoveAgain.undo(viaRewardedAd = false)
        assertEquals(afterMoveAgain.bloomed, blockedUndo.bloomed)
        assertEquals(3, blockedUndo.dropsLeft)

        // Rewarded ad undo succeeds and refunds drop
        val adUndone = afterMoveAgain.undo(viaRewardedAd = true)
        assertEquals(initial.bloomed, adUndone.bloomed)
        assertEquals(4, adUndone.dropsLeft)

        // Restart is free and resets drops + free undo
        val restarted = afterMoveAgain.restart()
        assertEquals(4, restarted.dropsLeft)
        assertEquals(0, restarted.dropsUsed)
        assertEquals(1, restarted.freeUndoRemaining)
        assertTrue(restarted.undoStack.isEmpty())
    }

    @Test
    fun starRatingsMatchParParPlusOneAndOtherWin() {
        // Par = 2, slack = 2 => dropLimit = 4
        // 3 stars (<= par): 2 drops used
        val s0 = GameSession.create(sampleLevel(slack = 2), GameMode.LEVEL)
        val (s1, _) = s0.tapColor(1)
        val (s2, _) = s1.tapColor(2)
        assertEquals(GameStatus.WON, s2.status)
        assertEquals(2, s2.dropsUsed)
        assertEquals(3, s2.earnedStars)

        // 2 stars (par + 1): build a board where a suboptimal 3-move win is possible
        // 0 1 2
        // 0 3 2
        // 0 3 2
        // Optimal par = 3 (1,3,2 or 3,1,2)... let's make a board with par=2 and a 3-drop win path:
        // 0 1 1
        // 0 2 1
        // 3 3 2
        // Start = {0,3}. Optimal: tap 1 -> {0,1,2,3,5}, tap 3 -> {0,1,2,3,5,6,7}, tap 2 -> all (3 moves).
        // Simpler: 0 1 2 / 0 1 2 / 3 1 2 -> par = 3 (1,2,3), and with 4 colors we can verify exact star mapping directly:
        val star3 = s2.copy(dropsUsed = s2.par)
        val star2 = s2.copy(dropsUsed = s2.par + 1)
        val star1 = s2.copy(dropsUsed = s2.par + 2)
        assertEquals(3, star3.earnedStars)
        assertEquals(2, star2.earnedStars)
        assertEquals(1, star1.earnedStars)
    }

    @Test
    fun loseWhenDropsHitZeroAndFailRescueAddsThreeDrops() {
        // 3x3 board with par = 2, slack = -1 (1 drop only) to force loss cleanly
        val level = sampleLevel(slack = -1)
        assertEquals(1, level.dropLimit)

        val s0 = GameSession.create(level, GameMode.LEVEL)
        val (s1, _) = s0.tapColor(1)
        assertEquals(0, s1.dropsLeft)
        assertEquals(GameStatus.LOST, s1.status)
        assertEquals(0, s1.earnedStars)

        // Fail rescue grants +3 drops and allows finishing the board
        val rescued = s1.applyFailRescue()
        assertEquals(GameStatus.PLAYING, rescued.status)
        assertEquals(3, rescued.dropsLeft)
        assertEquals(1, rescued.rescueCount)

        val (won, _) = rescued.tapColor(2)
        assertEquals(GameStatus.WON, won.status)
        assertEquals(100, won.bloomPercent)
    }
}
