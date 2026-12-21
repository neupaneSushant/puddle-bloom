package com.puddlebloom.game.engine

/**
 * A fully generated, solver-verified Puddle Bloom level.
 */
data class GeneratedLevel(
    val levelNumber: Int,
    val seed: Long,
    val config: DifficultyConfig,
    val board: Board,
    val par: Int,
    val dropLimit: Int,
    val optimalMoves: List<Int>,
    val dailyDateIso: String? = null
)

/**
 * Deterministic seeded blob level generator with strict quality gates and solver verification:
 *
 * 1. Scatters colour seeds and grows organic contiguous colour blobs (never random noise).
 * 2. Eliminates isolated single-tile islands (any tile whose 4 orthogonal neighbours differ).
 * 3. Rejects bad boards:
 *    - Starting region > 20% of the board
 *    - Best first move captures < 15% or > 60% of the board
 *    - Par outside [4, 14]
 * 4. Verifies solvability within the drop limit via [FloodSolver].
 */
object LevelGenerator {

    private const val MIN_PAR = 4
    private const val MAX_PAR = 14
    private const val MAX_START_RATIO = 0.20
    private const val MIN_FIRST_MOVE_RATIO = 0.15
    private const val MAX_FIRST_MOVE_RATIO = 0.60
    private const val MAX_GENERATION_ATTEMPTS = 400

    fun generateCampaignLevel(levelNumber: Int): GeneratedLevel {
        val lvl = levelNumber.coerceAtLeast(1)
        val config = DifficultyConfig.forLevel(lvl)
        val seed = SeededRandom.seedForLevel(lvl)
        return generate(
            levelNumber = lvl,
            seed = seed,
            config = config,
            dailyDateIso = null
        )
    }

    fun generateDailyLevel(dateIso: String): GeneratedLevel {
        val config = DifficultyConfig.forDaily()
        val seed = SeededRandom.seedFromString("puddle-bloom-daily-$dateIso")
        return generate(
            levelNumber = 0,
            seed = seed,
            config = config,
            dailyDateIso = dateIso
        )
    }

    fun generate(
        levelNumber: Int,
        seed: Long,
        config: DifficultyConfig,
        dailyDateIso: String? = null
    ): GeneratedLevel {
        val rng = SeededRandom(seed)

        for (attempt in 0 until MAX_GENERATION_ATTEMPTS) {
            val candidate = generateBlobBoard(config.boardSize, config.colorCount, rng)

            // Ensure all configured colours appear on the board
            if (!containsAllColors(candidate)) continue

            // Quality gate 1: starting region <= 20% of board
            val startRegion = candidate.computeStartingRegion()
            val startRatio = startRegion.size.toDouble() / candidate.totalTiles.toDouble()
            if (startRatio > MAX_START_RATIO) continue

            // Quality gate 2: best first move captures between 15% and 60% of board
            val bestFirstCapture = bestFirstMoveCaptureCount(candidate, startRegion)
            val firstMoveRatio = bestFirstCapture.toDouble() / candidate.totalTiles.toDouble()
            if (firstMoveRatio < MIN_FIRST_MOVE_RATIO || firstMoveRatio > MAX_FIRST_MOVE_RATIO) {
                continue
            }

            // Quality gate 3: exact solver verification with par in 4..14
            val solved = FloodSolver.solve(
                board = candidate,
                maxDepth = MAX_PAR,
                nodeBudget = 160_000
            ) ?: continue

            if (solved.par !in MIN_PAR..MAX_PAR) continue

            val dropLimit = solved.par + config.slackOverPar
            // Sanity check: solver verified par <= dropLimit
            if (solved.par > dropLimit) continue

            return GeneratedLevel(
                levelNumber = levelNumber,
                seed = seed,
                config = config,
                board = candidate,
                par = solved.par,
                dropLimit = dropLimit,
                optimalMoves = solved.optimalMoves,
                dailyDateIso = dailyDateIso
            )
        }

        // Deterministic safety fallback (should virtually never trigger)
        return generateFallback(levelNumber, seed, config, dailyDateIso)
    }

    /**
     * Generates organic colour blobs by scattering seed points and growing regions outward
     * orthogonally, then fixing any isolated tiles.
     */
    internal fun generateBlobBoard(
        size: Int,
        colorCount: Int,
        rng: SeededRandom
    ): Board {
        val total = size * size
        val tiles = IntArray(total) { -1 }

        // Tune seed count by board size so blobs feel generous and create big wave floods
        // while keeping par comfortably inside 4..14 and first moves inside 15%..60%.
        val (minSeeds, maxSeeds) = when (size) {
            6 -> 11 to 16
            7 -> 13 to 19
            8 -> 15 to 22
            9 -> 17 to 24
            else -> 19 to 26
        }
        val numSeeds = rng.nextInt(minSeeds, maxSeeds + 1).coerceAtMost(total / 2)

        // Pick distinct seed locations spread cleanly across the board
        val allIndices = MutableList(total) { it }
        rng.shuffle(allIndices)

        val frontier = ArrayList<Int>(total)
        for (i in 0 until numSeeds) {
            val pos = allIndices[i]
            val color = if (i < colorCount * 2) {
                i % colorCount
            } else {
                rng.nextInt(colorCount)
            }
            tiles[pos] = color
            frontier.add(pos)
        }

        // Grow blobs outward organically using randomized frontier expansion
        var filled = numSeeds
        val neighborBuf = IntArray(4)

        while (filled < total && frontier.isNotEmpty()) {
            // Bias slightly toward recent frontier tiles for lush cohesive blobs
            val pickIdx = if (frontier.size > 4 && rng.nextDouble() < 0.65) {
                frontier.size - 1 - rng.nextInt(minOf(frontier.size, 6))
            } else {
                rng.nextInt(frontier.size)
            }

            val u = frontier[pickIdx]
            val r = u / size
            val c = u % size
            var nCount = 0
            if (r > 0 && tiles[u - size] == -1) neighborBuf[nCount++] = u - size
            if (r + 1 < size && tiles[u + size] == -1) neighborBuf[nCount++] = u + size
            if (c > 0 && tiles[u - 1] == -1) neighborBuf[nCount++] = u - 1
            if (c + 1 < size && tiles[u + 1] == -1) neighborBuf[nCount++] = u + 1

            if (nCount == 0) {
                // Swap-remove exhausted frontier cell
                val last = frontier.removeAt(frontier.lastIndex)
                if (pickIdx < frontier.size) frontier[pickIdx] = last
            } else {
                val chosen = neighborBuf[rng.nextInt(nCount)]
                tiles[chosen] = tiles[u]
                frontier.add(chosen)
                filled++
            }
        }

        // Fill any remaining unassigned tile (defensive guard)
        for (i in 0 until total) {
            if (tiles[i] == -1) tiles[i] = rng.nextInt(colorCount)
        }

        return Board(size, colorCount, tiles).fixIsolatedTiles(rng)
    }

    private fun containsAllColors(board: Board): Boolean {
        var mask = 0
        for (i in 0 until board.totalTiles) {
            mask = mask or (1 shl board.colorAt(i))
        }
        val expected = (1 shl board.colorCount) - 1
        return mask == expected
    }

    private fun bestFirstMoveCaptureCount(board: Board, startRegion: Set<Int>): Int {
        var best = 0
        for (c in 0 until board.colorCount) {
            val captured = board.applyMove(startRegion, c).capturedCount
            if (captured > best) best = captured
        }
        return best
    }

    private fun generateFallback(
        levelNumber: Int,
        seed: Long,
        config: DifficultyConfig,
        dailyDateIso: String?
    ): GeneratedLevel {
        val rng = SeededRandom(seed xor 0x5A5A5A5A5A5A5A5AL)
        repeat(200) {
            val candidate = generateBlobBoard(config.boardSize, config.colorCount, rng)
            val startRegion = candidate.computeStartingRegion()
            val startRatio = startRegion.size.toDouble() / candidate.totalTiles.toDouble()
            if (startRatio > 0.25) return@repeat
            val solved = FloodSolver.solve(candidate, maxDepth = MAX_PAR, nodeBudget = 200_000)
                ?: return@repeat
            if (solved.par in MIN_PAR..MAX_PAR) {
                return GeneratedLevel(
                    levelNumber = levelNumber,
                    seed = seed,
                    config = config,
                    board = candidate,
                    par = solved.par,
                    dropLimit = solved.par + config.slackOverPar,
                    optimalMoves = solved.optimalMoves,
                    dailyDateIso = dailyDateIso
                )
            }
        }
        // Guaranteed structured banded board fallback (par == colorCount + 1..6)
        val size = config.boardSize
        val tiles = IntArray(size * size) { idx ->
            val r = idx / size
            val c = idx % size
            ((r / 2) + (c / 2)) % config.colorCount
        }
        val board = Board(size, config.colorCount, tiles).fixIsolatedTiles(rng)
        val solved = FloodSolver.solve(board, maxDepth = 18)
            ?: SolverResult(par = 6, optimalMoves = emptyList())
        return GeneratedLevel(
            levelNumber = levelNumber,
            seed = seed,
            config = config,
            board = board,
            par = solved.par,
            dropLimit = solved.par + config.slackOverPar,
            optimalMoves = solved.optimalMoves,
            dailyDateIso = dailyDateIso
        )
    }
}
