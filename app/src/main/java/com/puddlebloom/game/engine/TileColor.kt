package com.puddlebloom.game.engine

/**
 * The five botanical tile colours, each paired with a distinct accessibility symbol
 * (droplet, sun, leaf, star, moon) so colour-blind players can play effortlessly.
 */
enum class TileColor(
    val id: Int,
    val displayName: String,
    val symbolName: String,
    val emoji: String
) {
    AZURE_DROPLET(0, "Azure", "Droplet", "\uD83D\uDCA7"),      // 💧
    MARIGOLD_SUN(1, "Marigold", "Sun", "\u2600\uFE0F"),        // ☀️
    EMERALD_LEAF(2, "Emerald", "Leaf", "\uD83C\uDF43"),        // 🍃
    SAKURA_STAR(3, "Sakura", "Star", "\u2B50"),                // ⭐
    WISTERIA_MOON(4, "Wisteria", "Moon", "\uD83C\uDF19");      // 🌙

    companion object {
        const val UNBLOOMED_EMOJI = "\u2B1B" // ⬛

        fun fromId(id: Int): TileColor = entries[id]

        fun paletteFor(colorCount: Int): List<TileColor> {
            require(colorCount in 2..entries.size) { "colorCount must be between 2 and ${entries.size}" }
            return entries.subList(0, colorCount)
        }
    }
}
