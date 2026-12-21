package com.puddlebloom.game.engine

/**
 * Cross-platform deterministic SplitMix64 PRNG so a given level or daily date seed
 * always produces the exact same board on every device.
 */
class SeededRandom(initialSeed: Long) {
    private var state: Long = initialSeed

    fun nextLong(): Long {
        state += -0x61c8864680b583ebL // 0x9E3779B97F4A7C15
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L // 0xBF58476D1CE4E5B9
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L // 0x94D049BB133111EB
        return z xor (z ushr 31)
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        val r = nextLong() ushr 1
        return (r % bound.toLong()).toInt()
    }

    fun nextInt(minInclusive: Int, maxExclusive: Int): Int {
        require(maxExclusive > minInclusive) { "maxExclusive must be > minInclusive" }
        return minInclusive + nextInt(maxExclusive - minInclusive)
    }

    fun nextDouble(): Double {
        return ((nextLong() ushr 11).toDouble()) / (1L shl 53).toDouble()
    }

    fun <T> shuffle(list: MutableList<T>) {
        for (i in list.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
    }

    companion object {
        /**
         * Stable FNV-1a 64-bit hash to turn date strings (e.g. "2026-12-21") into deterministic seeds.
         */
        fun seedFromString(text: String): Long {
            var hash = -0x340d631b7bdddcdbL // 0xcbf29ce484222325
            val prime = 0x100000001b3L
            for (ch in text) {
                hash = hash xor ch.code.toLong()
                hash *= prime
            }
            return hash
        }

        fun seedForLevel(levelNumber: Int): Long {
            return seedFromString("puddle-bloom-v1-level-$levelNumber")
        }
    }
}
