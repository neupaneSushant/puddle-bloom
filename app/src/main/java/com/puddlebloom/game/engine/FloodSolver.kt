package com.puddlebloom.game.engine

import java.util.BitSet

/**
 * Exact solver result: minimum drops needed ([par]) and an optimal colour sequence ([optimalMoves]).
 */
data class SolverResult(
    val par: Int,
    val optimalMoves: List<Int>
)

/**
 * Exact Puddle Bloom solver operating on a compressed monochromatic component graph.
 *
 * - Uses exact BFS for small boards (6x6, 7x7, or <= 18 components).
 * - Uses exact IDA* with bitmask graph-eccentricity + remaining-colour admissible heuristic
 *   and proven forced-colour dominance pruning for larger boards (8x8, 9x9, 10x10).
 * - Can solve from the initial starting region (for level par & verification) or from any
 *   mid-game bloomed state (for optimal Hint suggestions).
 */
object FloodSolver {

    private const val DEFAULT_MAX_DEPTH = 20
    private const val DEFAULT_NODE_BUDGET = 350_000

    /**
     * Solves [board] from its initial starting region (top-left connected component).
     */
    fun solve(
        board: Board,
        maxDepth: Int = DEFAULT_MAX_DEPTH,
        nodeBudget: Int = DEFAULT_NODE_BUDGET
    ): SolverResult? {
        return solveFromState(
            board = board,
            currentBloomed = board.computeStartingRegion(),
            maxDepth = maxDepth,
            nodeBudget = nodeBudget
        )
    }

    /**
     * Solves [board] starting from an arbitrary [currentBloomed] region.
     * Powers both level verification and live Hints.
     */
    fun solveFromState(
        board: Board,
        currentBloomed: Set<Int>,
        maxDepth: Int = DEFAULT_MAX_DEPTH,
        nodeBudget: Int = DEFAULT_NODE_BUDGET
    ): SolverResult? {
        if (currentBloomed.size >= board.totalTiles) {
            return SolverResult(par = 0, optimalMoves = emptyList())
        }
        val graph = ComponentGraph.build(board, currentBloomed)
        if (graph.numNodes <= 1) {
            return SolverResult(par = 0, optimalMoves = emptyList())
        }

        if (graph.numNodes <= 64) {
            val fast = graph.toFastBitmaskGraph()
            return if (board.size <= 7 || graph.numNodes <= 16) {
                solveFastBfs(fast, maxDepth)
            } else {
                solveFastIdaStar(fast, maxDepth, nodeBudget)
            }
        }

        return solveGeneralBfs(graph, maxDepth, nodeBudget)
    }

    /**
     * Returns the optimal next colour from [currentBloomed], or a strong greedy fallback
     * if the state exceeds [maxDepth] (e.g. a very fragmented late-game custom state).
     */
    fun bestNextColor(
        board: Board,
        currentBloomed: Set<Int>,
        maxDepth: Int = 18
    ): Int? {
        if (currentBloomed.size >= board.totalTiles) return null

        val exact = solveFromState(board, currentBloomed, maxDepth = maxDepth, nodeBudget = 250_000)
        if (exact != null && exact.optimalMoves.isNotEmpty()) {
            return exact.optimalMoves.first()
        }

        // Greedy fallback: pick the colour that captures the most tiles right now
        var bestColor: Int? = null
        var bestGain = 0
        for (c in 0 until board.colorCount) {
            val gain = board.applyMove(currentBloomed, c).capturedCount
            if (gain > bestGain) {
                bestGain = gain
                bestColor = c
            }
        }
        return bestColor
    }

    /**
     * Exposed internally for testing that BFS and IDA* always agree on exact par.
     */
    internal fun solveWithBfs(
        board: Board,
        currentBloomed: Set<Int> = board.computeStartingRegion(),
        maxDepth: Int = DEFAULT_MAX_DEPTH
    ): SolverResult? {
        if (currentBloomed.size >= board.totalTiles) return SolverResult(0, emptyList())
        val graph = ComponentGraph.build(board, currentBloomed)
        return if (graph.numNodes <= 64) {
            solveFastBfs(graph.toFastBitmaskGraph(), maxDepth)
        } else {
            solveGeneralBfs(graph, maxDepth, DEFAULT_NODE_BUDGET)
        }
    }

    /**
     * Exposed internally for testing that IDA* matches BFS exactness.
     */
    internal fun solveWithIdaStar(
        board: Board,
        currentBloomed: Set<Int> = board.computeStartingRegion(),
        maxDepth: Int = DEFAULT_MAX_DEPTH,
        nodeBudget: Int = DEFAULT_NODE_BUDGET
    ): SolverResult? {
        if (currentBloomed.size >= board.totalTiles) return SolverResult(0, emptyList())
        val graph = ComponentGraph.build(board, currentBloomed)
        require(graph.numNodes <= 64) { "Fast IDA* supports up to 64 components" }
        return solveFastIdaStar(graph.toFastBitmaskGraph(), maxDepth, nodeBudget)
    }

    // -------------------------------------------------------------------------
    // Component graph construction
    // -------------------------------------------------------------------------

    private class ComponentGraph(
        val numNodes: Int,
        val colorCount: Int,
        val nodeColor: IntArray,     // node 0 = -1 (already bloomed)
        val nodeSize: IntArray,      // tile count per component
        val neighbors: Array<IntArray>
    ) {
        fun toFastBitmaskGraph(): FastBitmaskGraph {
            require(numNodes <= 64)
            val adj = LongArray(numNodes)
            for (i in 0 until numNodes) {
                var mask = 0L
                for (n in neighbors[i]) {
                    mask = mask or (1L shl n)
                }
                adj[i] = mask
            }
            val colorMask = LongArray(colorCount)
            for (i in 1 until numNodes) {
                val c = nodeColor[i]
                colorMask[c] = colorMask[c] or (1L shl i)
            }
            val allMask = if (numNodes == 64) -1L else (1L shl numNodes) - 1L
            return FastBitmaskGraph(
                numNodes = numNodes,
                colorCount = colorCount,
                adj = adj,
                colorMask = colorMask,
                nodeSize = nodeSize,
                allMask = allMask
            )
        }

        companion object {
            fun build(board: Board, currentBloomed: Set<Int>): ComponentGraph {
                val n = board.totalTiles
                val compOfTile = IntArray(n) { -1 }
                val colors = ArrayList<Int>()
                val sizes = ArrayList<Int>()

                // Node 0 represents the entire currently bloomed territory
                colors.add(-1)
                sizes.add(currentBloomed.size)
                for (idx in currentBloomed) {
                    compOfTile[idx] = 0
                }

                // Flood-fill each remaining unbloomed monochromatic connected component
                val queue = IntArray(n)
                var nextComp = 1
                for (i in 0 until n) {
                    if (compOfTile[i] != -1) continue
                    val color = board.colorAt(i)
                    val compId = nextComp++
                    var head = 0
                    var tail = 0
                    compOfTile[i] = compId
                    queue[tail++] = i
                    var count = 0
                    while (head < tail) {
                        val u = queue[head++]
                        count++
                        board.forEachOrthogonalNeighbor(u) { v ->
                            if (compOfTile[v] == -1 && board.colorAt(v) == color) {
                                compOfTile[v] = compId
                                queue[tail++] = v
                            }
                        }
                    }
                    colors.add(color)
                    sizes.add(count)
                }

                val adjSets = Array(nextComp) { LinkedHashSet<Int>() }
                for (i in 0 until n) {
                    val ci = compOfTile[i]
                    board.forEachOrthogonalNeighbor(i) { j ->
                        val cj = compOfTile[j]
                        if (ci != cj) {
                            adjSets[ci].add(cj)
                        }
                    }
                }

                val neighbors = Array(nextComp) { idx -> adjSets[idx].toIntArray() }
                return ComponentGraph(
                    numNodes = nextComp,
                    colorCount = board.colorCount,
                    nodeColor = colors.toIntArray(),
                    nodeSize = sizes.toIntArray(),
                    neighbors = neighbors
                )
            }
        }
    }

    private class FastBitmaskGraph(
        val numNodes: Int,
        val colorCount: Int,
        val adj: LongArray,
        val colorMask: LongArray,
        val nodeSize: IntArray,
        val allMask: Long
    ) {
        /**
         * Admissible lower bound on remaining moves from [owned]:
         * max(distinct remaining unowned colours, max shortest-path distance in component graph).
         */
        fun heuristic(owned: Long, frontier: Long): Int {
            if (owned == allMask) return 0
            val unowned = owned.inv() and allMask

            // h1: number of distinct colours still present among unowned components
            var distinctColors = 0
            for (c in 0 until colorCount) {
                if ((colorMask[c] and unowned) != 0L) {
                    distinctColors++
                }
            }

            // h2: bitmask BFS eccentricity from owned to farthest unowned component
            var reached = owned or frontier
            var current = frontier
            var dist = 1
            while (reached != allMask && current != 0L) {
                var next = 0L
                var f = current
                while (f != 0L) {
                    val bit = java.lang.Long.numberOfTrailingZeros(f)
                    next = next or adj[bit]
                    f = f and (f - 1L)
                }
                next = next and reached.inv() and allMask
                if (next == 0L) break
                reached = reached or next
                current = next
                dist++
            }

            return if (distinctColors > dist) distinctColors else dist
        }

        fun expandFrontier(owned: Long, currentFrontier: Long, newlyOwned: Long): Long {
            var nextFrontier = currentFrontier and newlyOwned.inv()
            var added = newlyOwned
            while (added != 0L) {
                val bit = java.lang.Long.numberOfTrailingZeros(added)
                nextFrontier = nextFrontier or adj[bit]
                added = added and (added - 1L)
            }
            return nextFrontier and owned.inv() and allMask
        }

        fun tileGain(mask: Long): Int {
            var total = 0
            var m = mask
            while (m != 0L) {
                val bit = java.lang.Long.numberOfTrailingZeros(m)
                total += nodeSize[bit]
                m = m and (m - 1L)
            }
            return total
        }
    }

    // -------------------------------------------------------------------------
    // Exact BFS (used for 6x6 / 7x7 and small component graphs)
    // -------------------------------------------------------------------------

    private fun solveFastBfs(graph: FastBitmaskGraph, maxDepth: Int): SolverResult? {
        val startOwned = 1L
        if (startOwned == graph.allMask) return SolverResult(0, emptyList())

        val startFrontier = graph.adj[0] and startOwned.inv() and graph.allMask

        // Parent reconstruction maps
        val parentState = HashMap<Long, Long>(4096)
        val parentMove = HashMap<Long, Int>(4096)
        parentState[startOwned] = 0L

        var currentLevelOwned = LongArray(64)
        var currentLevelFrontier = LongArray(64)
        var currentSize = 1
        currentLevelOwned[0] = startOwned
        currentLevelFrontier[0] = startFrontier

        for (depth in 1..maxDepth) {
            var nextOwnedBuf = LongArray((currentSize * graph.colorCount).coerceAtLeast(64))
            var nextFrontierBuf = LongArray(nextOwnedBuf.size)
            var nextSize = 0

            for (i in 0 until currentSize) {
                val owned = currentLevelOwned[i]
                val frontier = currentLevelFrontier[i]

                for (c in 0 until graph.colorCount) {
                    val captured = frontier and graph.colorMask[c]
                    if (captured == 0L) continue
                    val nextOwned = owned or captured
                    if (parentState.containsKey(nextOwned)) continue

                    parentState[nextOwned] = owned
                    parentMove[nextOwned] = c

                    if (nextOwned == graph.allMask) {
                        return SolverResult(
                            par = depth,
                            optimalMoves = reconstructPath(nextOwned, startOwned, parentState, parentMove)
                        )
                    }

                    if (nextSize == nextOwnedBuf.size) {
                        nextOwnedBuf = nextOwnedBuf.copyOf(nextOwnedBuf.size * 2)
                        nextFrontierBuf = nextFrontierBuf.copyOf(nextFrontierBuf.size * 2)
                    }
                    nextOwnedBuf[nextSize] = nextOwned
                    nextFrontierBuf[nextSize] = graph.expandFrontier(nextOwned, frontier, captured)
                    nextSize++
                }
            }

            if (nextSize == 0) return null
            currentLevelOwned = nextOwnedBuf
            currentLevelFrontier = nextFrontierBuf
            currentSize = nextSize
        }

        return null
    }

    private fun reconstructPath(
        goal: Long,
        start: Long,
        parentState: Map<Long, Long>,
        parentMove: Map<Long, Int>
    ): List<Int> {
        val moves = ArrayList<Int>()
        var cur = goal
        while (cur != start) {
            val move = parentMove[cur] ?: break
            moves.add(move)
            cur = parentState[cur] ?: break
        }
        moves.reverse()
        return moves
    }

    // -------------------------------------------------------------------------
    // Exact IDA* (used for 8x8, 9x9, 10x10 boards)
    // -------------------------------------------------------------------------

    private fun solveFastIdaStar(
        graph: FastBitmaskGraph,
        maxDepth: Int,
        nodeBudget: Int
    ): SolverResult? {
        val startOwned = 1L
        if (startOwned == graph.allMask) return SolverResult(0, emptyList())
        val startFrontier = graph.adj[0] and startOwned.inv() and graph.allMask

        val initialH = graph.heuristic(startOwned, startFrontier)
        if (initialH > maxDepth) return null

        val path = IntArray(maxDepth + 1)
        var nodesVisited = 0
        var budgetExceeded = false

        val bestG = HashMap<Long, Int>(4096)

        fun dfs(owned: Long, frontier: Long, g: Int, limit: Int): Int {
            if (budgetExceeded) return Int.MAX_VALUE
            nodesVisited++
            if (nodesVisited > nodeBudget) {
                budgetExceeded = true
                return Int.MAX_VALUE
            }

            val h = graph.heuristic(owned, frontier)
            val f = g + h
            if (f > limit) return f
            if (owned == graph.allMask) return -1 // FOUND

            val prevBest = bestG[owned]
            if (prevBest != null && prevBest <= g) {
                return Int.MAX_VALUE
            }
            bestG[owned] = g

            // Proven exact dominance rule: if any colour has ALL its remaining unowned
            // components touching the current frontier, capturing it immediately is always
            // part of an optimal solution.
            val unowned = owned.inv() and graph.allMask
            for (c in 0 until graph.colorCount) {
                val remOfColor = graph.colorMask[c] and unowned
                if (remOfColor != 0L && (remOfColor and frontier) == remOfColor) {
                    val nextOwned = owned or remOfColor
                    val nextFrontier = graph.expandFrontier(nextOwned, frontier, remOfColor)
                    path[g] = c
                    return dfs(nextOwned, nextFrontier, g + 1, limit)
                }
            }

            // Collect productive moves and sort descending by tiles captured for fast goal discovery
            val moveColors = IntArray(graph.colorCount)
            val moveCaptures = LongArray(graph.colorCount)
            val moveScores = IntArray(graph.colorCount)
            var moveCount = 0

            for (c in 0 until graph.colorCount) {
                val captured = frontier and graph.colorMask[c]
                if (captured != 0L) {
                    moveColors[moveCount] = c
                    moveCaptures[moveCount] = captured
                    moveScores[moveCount] = graph.tileGain(captured)
                    moveCount++
                }
            }

            // Tiny insertion sort (at most 5 elements) descending by score
            for (i in 1 until moveCount) {
                val sc = moveScores[i]
                val col = moveColors[i]
                val cap = moveCaptures[i]
                var j = i - 1
                while (j >= 0 && moveScores[j] < sc) {
                    moveScores[j + 1] = moveScores[j]
                    moveColors[j + 1] = moveColors[j]
                    moveCaptures[j + 1] = moveCaptures[j]
                    j--
                }
                moveScores[j + 1] = sc
                moveColors[j + 1] = col
                moveCaptures[j + 1] = cap
            }

            var minNextLimit = Int.MAX_VALUE
            for (i in 0 until moveCount) {
                val c = moveColors[i]
                val captured = moveCaptures[i]
                val nextOwned = owned or captured
                val nextFrontier = graph.expandFrontier(nextOwned, frontier, captured)
                path[g] = c
                val res = dfs(nextOwned, nextFrontier, g + 1, limit)
                if (res == -1) return -1
                if (res < minNextLimit) minNextLimit = res
                if (budgetExceeded) return Int.MAX_VALUE
            }
            return minNextLimit
        }

        var limit = initialH
        while (limit <= maxDepth) {
            bestG.clear()
            val result = dfs(startOwned, startFrontier, 0, limit)
            if (result == -1) {
                return SolverResult(
                    par = limit,
                    optimalMoves = path.copyOf(limit).toList()
                )
            }
            if (budgetExceeded || result == Int.MAX_VALUE) {
                return null
            }
            limit = result
        }
        return null
    }

    // -------------------------------------------------------------------------
    // General fallback BFS for exotic boards with > 64 components
    // -------------------------------------------------------------------------

    private fun solveGeneralBfs(
        graph: ComponentGraph,
        maxDepth: Int,
        nodeBudget: Int
    ): SolverResult? {
        val start = BitSet(graph.numNodes).apply { set(0) }
        val visited = HashMap<BitSet, Pair<BitSet?, Int>>()
        visited[start] = null to -1

        var frontier = ArrayList<BitSet>().apply { add(start) }
        var explored = 0

        for (depth in 1..maxDepth) {
            val next = ArrayList<BitSet>()
            for (state in frontier) {
                for (c in 0 until graph.colorCount) {
                    val nextState = state.clone() as BitSet
                    var capturedAny = false
                    var bit = state.nextSetBit(0)
                    while (bit >= 0) {
                        for (nb in graph.neighbors[bit]) {
                            if (!state.get(nb) && graph.nodeColor[nb] == c) {
                                nextState.set(nb)
                                capturedAny = true
                            }
                        }
                        bit = state.nextSetBit(bit + 1)
                    }
                    if (!capturedAny) continue
                    if (visited.containsKey(nextState)) continue
                    visited[nextState] = state to c
                    explored++
                    if (nextState.cardinality() == graph.numNodes) {
                        val moves = ArrayList<Int>()
                        var cur: BitSet? = nextState
                        while (cur != null) {
                            val entry = visited[cur] ?: break
                            if (entry.second >= 0) moves.add(entry.second)
                            cur = entry.first
                        }
                        moves.reverse()
                        return SolverResult(par = depth, optimalMoves = moves)
                    }
                    if (explored > nodeBudget) return null
                    next.add(nextState)
                }
            }
            if (next.isEmpty()) return null
            frontier = next
        }
        return null
    }
}
