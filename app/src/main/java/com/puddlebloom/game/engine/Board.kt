package com.puddlebloom.game.engine

/**
 * Result of tapping a colour button from a given bloomed region.
 * Owned tiles always keep their original colour; only their bloomed membership changes.
 */
data class FloodMoveResult(
    val colorId: Int,
    val newBloomed: Set<Int>,
    val newlyCaptured: Set<Int>,
    /**
     * BFS hop distance (1, 2, 3...) from the previous bloomed frontier for each newly captured tile,
     * used to drive cascading wave ripples and ascending chimes.
     */
    val waveDistances: Map<Int, Int>
) {
    val capturedCount: Int get() = newlyCaptured.size
    val isNoOp: Boolean get() = newlyCaptured.isEmpty()
}

/**
 * Immutable square puzzle grid. Tiles connect strictly orthogonally (up/down/left/right).
 * Diagonals never connect.
 */
class Board(
    val size: Int,
    val colorCount: Int,
    tiles: IntArray
) {
    val totalTiles: Int = size * size
    private val _tiles: IntArray = tiles.copyOf()

    init {
        require(size >= 2) { "Board size must be >= 2" }
        require(colorCount in 2..TileColor.entries.size) { "Invalid colorCount: $colorCount" }
        require(tiles.size == totalTiles) { "Expected $totalTiles tiles, got ${tiles.size}" }
        for (c in tiles) {
            require(c in 0 until colorCount) { "Tile colour $c out of range 0..${colorCount - 1}" }
        }
    }

    val tiles: IntArray get() = _tiles.copyOf()

    fun colorAt(index: Int): Int = _tiles[index]

    fun colorAt(row: Int, col: Int): Int = _tiles[row * size + col]

    fun indexOf(row: Int, col: Int): Int = row * size + col

    fun rowOf(index: Int): Int = index / size

    fun colOf(index: Int): Int = index % size

    /**
     * Iterates over the up to 4 orthogonal neighbours (up, down, left, right).
     */
    inline fun forEachOrthogonalNeighbor(index: Int, action: (Int) -> Unit) {
        val r = index / size
        val c = index % size
        if (r > 0) action(index - size)
        if (r + 1 < size) action(index + size)
        if (c > 0) action(index - 1)
        if (c + 1 < size) action(index + 1)
    }

    fun orthogonalNeighbors(index: Int): IntArray {
        val result = IntArray(4)
        var count = 0
        forEachOrthogonalNeighbor(index) { result[count++] = it }
        return result.copyOf(count)
    }

    /**
     * Computes the initial bloomed territory: top-left tile (0, 0) plus every tile
     * orthogonally connected to it sharing the top-left tile's colour.
     */
    fun computeStartingRegion(): Set<Int> {
        val startColor = _tiles[0]
        val visited = BooleanArray(totalTiles)
        val queue = IntArray(totalTiles)
        var head = 0
        var tail = 0

        visited[0] = true
        queue[tail++] = 0
        val region = LinkedHashSet<Int>()

        while (head < tail) {
            val u = queue[head++]
            region.add(u)
            forEachOrthogonalNeighbor(u) { v ->
                if (!visited[v] && _tiles[v] == startColor) {
                    visited[v] = true
                    queue[tail++] = v
                }
            }
        }
        return region
    }

    /**
     * Executes one move: every unowned tile of [targetColor] touching [currentBloomed]
     * becomes owned, chaining outward through same-colour orthogonal neighbours in one wave.
     */
    fun applyMove(currentBloomed: Set<Int>, targetColor: Int): FloodMoveResult {
        require(targetColor in 0 until colorCount) { "Invalid targetColor: $targetColor" }

        val owned = BooleanArray(totalTiles)
        for (idx in currentBloomed) {
            owned[idx] = true
        }

        val visited = BooleanArray(totalTiles)
        val queue = IntArray(totalTiles)
        val dist = IntArray(totalTiles)
        var head = 0
        var tail = 0

        // Seed frontier with unowned tiles of targetColor orthogonally adjacent to currentBloomed
        for (u in currentBloomed) {
            forEachOrthogonalNeighbor(u) { v ->
                if (!owned[v] && !visited[v] && _tiles[v] == targetColor) {
                    visited[v] = true
                    dist[v] = 1
                    queue[tail++] = v
                }
            }
        }

        if (tail == 0) {
            return FloodMoveResult(
                colorId = targetColor,
                newBloomed = currentBloomed,
                newlyCaptured = emptySet(),
                waveDistances = emptyMap()
            )
        }

        val captured = LinkedHashSet<Int>()
        val waveDistances = LinkedHashMap<Int, Int>()

        while (head < tail) {
            val u = queue[head++]
            val d = dist[u]
            captured.add(u)
            waveDistances[u] = d
            forEachOrthogonalNeighbor(u) { v ->
                if (!owned[v] && !visited[v] && _tiles[v] == targetColor) {
                    visited[v] = true
                    dist[v] = d + 1
                    queue[tail++] = v
                }
            }
        }

        val updated = LinkedHashSet<Int>(currentBloomed.size + captured.size)
        updated.addAll(currentBloomed)
        updated.addAll(captured)

        return FloodMoveResult(
            colorId = targetColor,
            newBloomed = updated,
            newlyCaptured = captured,
            waveDistances = waveDistances
        )
    }

    /**
     * Returns true if any tile has all of its orthogonal neighbours a different colour.
     */
    fun hasIsolatedTiles(): Boolean {
        for (i in 0 until totalTiles) {
            val c = _tiles[i]
            var hasSameNeighbor = false
            forEachOrthogonalNeighbor(i) { n ->
                if (_tiles[n] == c) hasSameNeighbor = true
            }
            if (!hasSameNeighbor) return true
        }
        return false
    }

    /**
     * Fixes isolated singletons: any tile whose orthogonal neighbours are all a different
     * colour is recoloured to match one of its neighbours.
     */
    fun fixIsolatedTiles(rng: SeededRandom): Board {
        val copy = _tiles.copyOf()
        var changed = true
        while (changed) {
            changed = false
            for (i in 0 until totalTiles) {
                val c = copy[i]
                var hasSame = false
                val neighbors = IntArray(4)
                var nCount = 0
                forEachOrthogonalNeighbor(i) { n ->
                    neighbors[nCount++] = n
                    if (copy[n] == c) hasSame = true
                }
                if (!hasSame && nCount > 0) {
                    val chosenNeighbor = neighbors[rng.nextInt(nCount)]
                    copy[i] = copy[chosenNeighbor]
                    changed = true
                }
            }
        }
        return Board(size, colorCount, copy)
    }

    /**
     * Returns the set of unbloomed tiles currently orthogonally adjacent to [bloomed].
     */
    fun frontierTiles(bloomed: Set<Int>): Set<Int> {
        val owned = BooleanArray(totalTiles)
        for (idx in bloomed) owned[idx] = true
        val frontier = LinkedHashSet<Int>()
        for (u in bloomed) {
            forEachOrthogonalNeighbor(u) { v ->
                if (!owned[v]) frontier.add(v)
            }
        }
        return frontier
    }

    /**
     * Returns the set of colour IDs that would capture at least 1 tile from [bloomed].
     */
    fun productiveColors(bloomed: Set<Int>): Set<Int> {
        val owned = BooleanArray(totalTiles)
        for (idx in bloomed) owned[idx] = true
        val colors = LinkedHashSet<Int>()
        for (u in bloomed) {
            forEachOrthogonalNeighbor(u) { v ->
                if (!owned[v]) colors.add(_tiles[v])
            }
        }
        return colors
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Board) return false
        return size == other.size && colorCount == other.colorCount && _tiles.contentEquals(other._tiles)
    }

    override fun hashCode(): Int {
        var result = size
        result = 31 * result + colorCount
        result = 31 * result + _tiles.contentHashCode()
        return result
    }
}
