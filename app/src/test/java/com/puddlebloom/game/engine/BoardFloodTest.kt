package com.puddlebloom.game.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardFloodTest {

    @Test
    fun startingRegionIncludesOrthogonallyConnectedSameColorOnly() {
        // 3x3 board:
        // 0 0 1
        // 0 2 0  <- bottom-right '0' is diagonal to (1,0) and (0,1), NOT orthogonally connected
        // 1 2 0
        val board = Board(
            size = 3,
            colorCount = 3,
            tiles = intArrayOf(
                0, 0, 1,
                0, 2, 0,
                1, 2, 0
            )
        )

        val start = board.computeStartingRegion()
        assertEquals(setOf(0, 1, 3), start)
        assertFalse("Diagonal tiles must not connect", 5 in start)
        assertFalse("Diagonal tiles must not connect", 8 in start)
    }

    @Test
    fun floodChainsOutwardInOneWaveAndPreservesOriginalColors() {
        // 4x4 board:
        // 0 1 1 2
        // 2 2 1 1
        // 3 3 2 1
        // 3 1 1 1
        val originalTiles = intArrayOf(
            0, 1, 1, 2,
            2, 2, 1, 1,
            3, 3, 2, 1,
            3, 1, 1, 1
        )
        val board = Board(size = 4, colorCount = 4, tiles = originalTiles)
        val start = board.computeStartingRegion()
        assertEquals(setOf(0), start)

        val move = board.applyMove(start, targetColor = 1)

        // All chained '1' tiles reachable from (0,0) -> (0,1) -> (0,2) -> (1,2) -> (1,3) -> (2,3) -> (3,3) -> (3,2) -> (3,1)
        val expectedCaptured = setOf(1, 2, 6, 7, 11, 15, 14, 13)
        assertEquals(expectedCaptured, move.newlyCaptured)
        assertEquals(start + expectedCaptured, move.newBloomed)
        assertEquals(1, move.waveDistances[1])
        assertEquals(2, move.waveDistances[2])
        assertEquals(3, move.waveDistances[6])

        // Owned tiles keep their original colours
        assertArrayEquals(originalTiles, board.tiles)
    }

    @Test
    fun diagonalOnlyNeighborIsNeverCaptured() {
        // 2x2 checkerboard:
        // 0 1
        // 1 0
        val board = Board(
            size = 2,
            colorCount = 2,
            tiles = intArrayOf(
                0, 1,
                1, 0
            )
        )
        val start = board.computeStartingRegion()
        assertEquals(setOf(0), start)

        // Tapping color 0 must NOT capture bottom-right (1,1) diagonally
        val noOp = board.applyMove(start, targetColor = 0)
        assertTrue(noOp.isNoOp)
        assertEquals(start, noOp.newBloomed)
    }

    @Test
    fun fixIsolatedTilesEliminatesAllSingletons() {
        // Checkerboard where every tile is isolated
        val board = Board(
            size = 4,
            colorCount = 2,
            tiles = intArrayOf(
                0, 1, 0, 1,
                1, 0, 1, 0,
                0, 1, 0, 1,
                1, 0, 1, 0
            )
        )
        assertTrue(board.hasIsolatedTiles())
        val fixed = board.fixIsolatedTiles(SeededRandom(42L))
        assertFalse(fixed.hasIsolatedTiles())
    }
}
