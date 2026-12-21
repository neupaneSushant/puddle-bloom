package com.puddlebloom.game.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolverAndGeneratorTest {

    @Test
    fun solverParMatchesHandPlayedOptimalRun() {
        // Hand-crafted 4x4 board:
        // 0 0 1 1
        // 0 2 1 3
        // 2 2 3 3
        // 2 1 3 3
        // Start: {0, 1, 4} (color 0)
        // Move 1 (color 1): captures {2, 3, 6} -> bloomed = {0,1,2,3,4,6}
        // Move 2 (color 2): captures {5, 8, 9, 12} -> bloomed = {0,1,2,3,4,5,6,8,9,12}
        // Move 3 (color 3): captures {7, 10, 11, 14, 15}
        // Move 4 (color 1): captures {13} -> 100% bloomed!
        // Can we do it in 3 moves?
        // Move 1 (color 2): captures {5, 8, 9, 12}
        // Move 2 (color 1): captures {2, 3, 6, 13} (both 1-blobs touch bloomed now!)
        // Move 3 (color 3): captures {7, 10, 11, 14, 15} -> 100% bloomed in 3 moves!!
        val board = Board(
            size = 4,
            colorCount = 4,
            tiles = intArrayOf(
                0, 0, 1, 1,
                0, 2, 1, 3,
                2, 2, 3, 3,
                2, 1, 3, 3
            )
        )

        val bfs = FloodSolver.solveWithBfs(board)!!
        val ida = FloodSolver.solveWithIdaStar(board)!!

        assertEquals(3, bfs.par)
        assertEquals(3, ida.par)

        // Verify replaying optimal moves blooms 100% in exact par moves
        var bloomed = board.computeStartingRegion()
        for (color in ida.optimalMoves) {
            val res = board.applyMove(bloomed, color)
            assertFalse("Optimal move must capture at least 1 tile", res.isNoOp)
            bloomed = res.newBloomed
        }
        assertEquals(board.totalTiles, bloomed.size)
    }

    @Test
    fun idaStarMatchesExactBfsAcrossGeneratedBoards() {
        val rng = SeededRandom(999_123L)
        for (trial in 0 until 25) {
            val size = if (trial % 2 == 0) 6 else 7
            val colors = if (trial % 3 == 0) 5 else 4
            val board = LevelGenerator.generateBlobBoard(size, colors, rng)

            val bfs = FloodSolver.solveWithBfs(board, maxDepth = 14)
            val ida = FloodSolver.solveWithIdaStar(board, maxDepth = 14)
            assertEquals("BFS and IDA* must agree on exact par (trial $trial)", bfs?.par, ida?.par)
            if (ida != null) {
                assertEquals(ida.par, ida.optimalMoves.size)
            }
        }
    }

    @Test
    fun generatedLevelsSatisfyAllQualityGatesAcrossEntireDifficultyRamp() {
        val sampleLevels = listOf(1, 2, 5, 6, 10, 15, 16, 25, 30, 31, 45, 60, 61, 80, 100, 101, 102, 105)

        for (lvl in sampleLevels) {
            val generated = LevelGenerator.generateCampaignLevel(lvl)
            val config = DifficultyConfig.forLevel(lvl)

            assertEquals("Board size for level $lvl", config.boardSize, generated.board.size)
            assertEquals("Color count for level $lvl", config.colorCount, generated.board.colorCount)
            assertEquals("Drop limit for level $lvl", generated.par + config.slackOverPar, generated.dropLimit)
            assertFalse("No isolated tiles on level $lvl", generated.board.hasIsolatedTiles())

            val startRegion = generated.board.computeStartingRegion()
            val startRatio = startRegion.size.toDouble() / generated.board.totalTiles.toDouble()
            assertTrue("Start region <= 20% on level $lvl (was $startRatio)", startRatio <= 0.20)

            val bestFirst = (0 until config.colorCount).maxOf { c ->
                generated.board.applyMove(startRegion, c).capturedCount
            }
            val firstRatio = bestFirst.toDouble() / generated.board.totalTiles.toDouble()
            assertTrue(
                "Best first move in 15%..60% on level $lvl (was $firstRatio)",
                firstRatio in 0.15..0.60
            )

            assertTrue("Par in 4..14 on level $lvl (was ${generated.par})", generated.par in 4..14)
            assertEquals(generated.par, generated.optimalMoves.size)

            // Replay optimal moves to confirm 100% completion within par
            var session = GameSession.create(generated, GameMode.LEVEL)
            for (color in generated.optimalMoves) {
                session = session.tapColor(color).first
            }
            assertEquals("Optimal sequence wins level $lvl", GameStatus.WON, session.status)
            assertEquals("Optimal sequence achieves 3 stars on level $lvl", 3, session.earnedStars)
            assertEquals(generated.par, session.dropsUsed)
        }
    }

    @Test
    fun deterministicGenerationProducesIdenticalBoards() {
        val a = LevelGenerator.generateCampaignLevel(42)
        val b = LevelGenerator.generateCampaignLevel(42)
        assertEquals(a.board, b.board)
        assertEquals(a.par, b.par)
        assertEquals(a.dropLimit, b.dropLimit)

        val d1 = LevelGenerator.generateDailyLevel("2026-12-21")
        val d2 = LevelGenerator.generateDailyLevel("2026-12-21")
        assertEquals(d1.board, d2.board)
        assertEquals(d1.par, d2.par)
    }

    @Test
    fun hintAlwaysReturnsProductiveOptimalMoveFromMidGame() {
        val level = LevelGenerator.generateCampaignLevel(20)
        var session = GameSession.create(level, GameMode.LEVEL)

        // Play the entire level solely by following live hints
        var steps = 0
        while (session.status == GameStatus.PLAYING && steps < 25) {
            val hint = FloodSolver.bestNextColor(session.board, session.bloomed)
            assertNotNull("Hint must exist while playing", hint)
            val (next, move) = session.tapColor(hint!!)
            assertFalse("Hint must always capture tiles", move.isNoOp)
            session = next
            steps++
        }
        assertEquals(GameStatus.WON, session.status)
        assertEquals("Following hints from start finishes in exact par", level.par, session.dropsUsed)
    }
}
