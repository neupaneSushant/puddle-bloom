package com.puddlebloom.game.engine

/**
 * The five glossy jelly tile colours matching the official Puddle Bloom visual design:
 * 0: Red    — Droplet
 * 1: Yellow — Sun
 * 2: Green  — Leaf
 * 3: Blue   — Star
 * 4: Purple — Moon
 */
enum class TileColor(
    val id: Int,
    val displayName: String,
    val symbolName: String,
    val emoji: String
) {
    RED_DROPLET(0, "Red", "Droplet", "\uD83D\uDFE5"),       // 🟥
    YELLOW_SUN(1, "Yellow", "Sun", "\uD83D\uDFE8"),         // 🟨
    GREEN_LEAF(2, "Green", "Leaf", "\uD83D\uDFE9"),         // 🟩
    BLUE_STAR(3, "Blue", "Star", "\uD83D\uDFE6"),           // 🟦
    PURPLE_MOON(4, "Purple", "Moon", "\uD83D\uDFEA");       // 🟪

    companion object {
        const val UNBLOOMED_EMOJI = "\u2B1C" // ⬜

        fun fromId(id: Int): TileColor = entries[id]

        fun paletteFor(colorCount: Int): List<TileColor> {
            require(colorCount in 2..entries.size) { "colorCount must be between 2 and ${entries.size}" }
            return entries.subList(0, colorCount)
        }
    }
}
