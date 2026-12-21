package com.puddlebloom.game.engine

/**
 * Difficulty curve matching the Puddle Bloom progression ramp:
 * - Levels 1–5:    6x6, 4 colours, +4 slack
 * - Levels 6–15:   7x7, 4 colours, +3 slack
 * - Levels 16–30:  8x8, 5 colours, +3 slack
 * - Levels 31–60:  8x8, 5 colours, +2 slack
 * - Levels 61–100: 9x9, 5 colours, +2 slack
 * - Levels 101+:   9x9–10x10, 5 colours, +1 slack
 */
data class DifficultyConfig(
    val boardSize: Int,
    val colorCount: Int,
    val slackOverPar: Int,
    val tierName: String
) {
    companion object {
        fun forLevel(levelNumber: Int): DifficultyConfig {
            val lvl = levelNumber.coerceAtLeast(1)
            return when (lvl) {
                in 1..5 -> DifficultyConfig(
                    boardSize = 6,
                    colorCount = 4,
                    slackOverPar = 4,
                    tierName = "Dewdrop Meadow"
                )
                in 6..15 -> DifficultyConfig(
                    boardSize = 7,
                    colorCount = 4,
                    slackOverPar = 3,
                    tierName = "Fern Creek"
                )
                in 16..30 -> DifficultyConfig(
                    boardSize = 8,
                    colorCount = 5,
                    slackOverPar = 3,
                    tierName = "Lotus Pond"
                )
                in 31..60 -> DifficultyConfig(
                    boardSize = 8,
                    colorCount = 5,
                    slackOverPar = 2,
                    tierName = "Twilight Shower"
                )
                in 61..100 -> DifficultyConfig(
                    boardSize = 9,
                    colorCount = 5,
                    slackOverPar = 2,
                    tierName = "Monsoon Garden"
                )
                else -> DifficultyConfig(
                    boardSize = if (lvl % 2 == 1) 9 else 10,
                    colorCount = 5,
                    slackOverPar = 1,
                    tierName = "Tempest Bloom"
                )
            }
        }

        fun forDaily(): DifficultyConfig = DifficultyConfig(
            boardSize = 8,
            colorCount = 5,
            slackOverPar = 2,
            tierName = "Daily Bloom"
        )
    }
}
