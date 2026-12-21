package com.puddlebloom.game.engine

import kotlin.math.roundToInt

enum class GameMode {
    LEVEL,
    DAILY
}

enum class GameStatus {
    PLAYING,
    WON,
    LOST
}

/**
 * Snapshot stored on the undo stack to cleanly restore territory and refund the drop.
 */
data class UndoSnapshot(
    val bloomed: Set<Int>
)

/**
 * Complete, immutable game state for an active Puddle Bloom puzzle.
 *
 * Captures every required state field:
 * board tiles[], bloomed set, drops left, drops used, par, undo stack, level number/seed.
 */
data class GameSession(
    val level: GeneratedLevel,
    val mode: GameMode,
    val bloomed: Set<Int>,
    val dropsLeft: Int,
    val dropsUsed: Int,
    val undoStack: List<UndoSnapshot>,
    val freeUndoRemaining: Int,
    val status: GameStatus,
    val lastMoveResult: FloodMoveResult? = null,
    val moveSequenceId: Long = 0L,
    val rescueCount: Int = 0
) {
    val board: Board get() = level.board
    val par: Int get() = level.par
    val dropLimit: Int get() = level.dropLimit
    val levelNumber: Int get() = level.levelNumber
    val seed: Long get() = level.seed

    val bloomedCount: Int get() = bloomed.size
    val totalTiles: Int get() = board.totalTiles
    val bloomFraction: Float get() = bloomedCount.toFloat() / totalTiles.toFloat()
    val bloomPercent: Int
        get() = if (bloomedCount >= totalTiles) 100
        else (bloomFraction * 100f).roundToInt().coerceIn(0, 99)

    val canUndo: Boolean get() = undoStack.isNotEmpty() && status != GameStatus.WON
    val isUndoFree: Boolean get() = freeUndoRemaining > 0

    /**
     * Star rating on win:
     * - <= par drops: 3 stars ("Perfect")
     * - par + 1 drops: 2 stars
     * - any other win: 1 star
     */
    val earnedStars: Int
        get() = when {
            status != GameStatus.WON -> 0
            dropsUsed <= par -> 3
            dropsUsed == par + 1 -> 2
            else -> 1
        }

    val winRatingLabel: String
        get() = when (earnedStars) {
            3 -> "Perfect!"
            2 -> "Radiant!"
            1 -> "Bloomed!"
            else -> ""
        }

    /**
     * Executes a player tap on [colorId].
     * - Capturing >= 1 tile costs 1 raindrop and pushes previous bloomed set to undo stack.
     * - Capturing 0 tiles costs 0 drops (no-op tap never punishes).
     */
    fun tapColor(colorId: Int): Pair<GameSession, FloodMoveResult> {
        if (status != GameStatus.PLAYING) {
            val empty = FloodMoveResult(colorId, bloomed, emptySet(), emptyMap())
            return this to empty
        }

        val move = board.applyMove(bloomed, colorId)
        if (move.isNoOp) {
            // Never punish a useless tap: 0 drops spent, undo stack untouched
            return this to move
        }

        val nextDropsLeft = (dropsLeft - 1).coerceAtLeast(0)
        val nextDropsUsed = dropsUsed + 1
        val nextStatus = when {
            move.newBloomed.size >= totalTiles -> GameStatus.WON
            nextDropsLeft == 0 -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }

        val updated = copy(
            bloomed = move.newBloomed,
            dropsLeft = nextDropsLeft,
            dropsUsed = nextDropsUsed,
            undoStack = undoStack + UndoSnapshot(bloomed),
            status = nextStatus,
            lastMoveResult = move,
            moveSequenceId = moveSequenceId + 1L
        )
        return updated to move
    }

    /**
     * Undoes the last move, restoring the previous bloomed region and refunding 1 raindrop.
     * [viaRewardedAd] must be true when [freeUndoRemaining] is 0.
     */
    fun undo(viaRewardedAd: Boolean = false): GameSession {
        if (undoStack.isEmpty() || status == GameStatus.WON) return this
        if (!viaRewardedAd && freeUndoRemaining <= 0) return this

        val snapshot = undoStack.last()
        return copy(
            bloomed = snapshot.bloomed,
            dropsLeft = dropsLeft + 1,
            dropsUsed = (dropsUsed - 1).coerceAtLeast(0),
            undoStack = undoStack.dropLast(1),
            freeUndoRemaining = if (viaRewardedAd) freeUndoRemaining else (freeUndoRemaining - 1).coerceAtLeast(0),
            status = GameStatus.PLAYING,
            lastMoveResult = null,
            moveSequenceId = moveSequenceId + 1L
        )
    }

    /**
     * Free and unlimited restart: resets bloomed region, drops, undo stack, and free undo.
     */
    fun restart(): GameSession = create(level, mode)

    /**
     * Fail rescue via rewarded ad: grants +3 raindrops and resumes play from the lost state.
     */
    fun applyFailRescue(extraDrops: Int = FAIL_RESCUE_DROPS): GameSession {
        if (status != GameStatus.LOST) return this
        return copy(
            dropsLeft = dropsLeft + extraDrops,
            status = GameStatus.PLAYING,
            rescueCount = rescueCount + 1
        )
    }

    companion object {
        const val FREE_UNDOS_PER_LEVEL = 1
        const val FAIL_RESCUE_DROPS = 3

        fun create(level: GeneratedLevel, mode: GameMode): GameSession {
            val startRegion = level.board.computeStartingRegion()
            return GameSession(
                level = level,
                mode = mode,
                bloomed = startRegion,
                dropsLeft = level.dropLimit,
                dropsUsed = 0,
                undoStack = emptyList(),
                freeUndoRemaining = FREE_UNDOS_PER_LEVEL,
                status = if (startRegion.size >= level.board.totalTiles) GameStatus.WON else GameStatus.PLAYING
            )
        }
    }
}
