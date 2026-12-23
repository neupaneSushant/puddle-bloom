package com.puddlebloom.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.R
import com.puddlebloom.game.engine.TileColor

/**
 * Plump, joyful casual-game typography matching the Puddle Bloom art direction:
 * - CartoonTitleFont (Lilita One): Chunky 3D outlined titles, ribbons, numbers & candy buttons
 * - GameBodyFont (Poppins): Clean, friendly rounded body & card labels
 */
val CartoonTitleFont = FontFamily(
    Font(R.font.lilita_one, FontWeight.Normal),
    Font(R.font.lilita_one, FontWeight.Bold),
    Font(R.font.lilita_one, FontWeight.ExtraBold),
    Font(R.font.lilita_one, FontWeight.Black)
)

val GameBodyFont = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_bold, FontWeight.ExtraBold)
)

/**
 * Complete glossy 3D Candy / Royal-Match colour palette matching the official Puddle Bloom graphics.
 */
object PuddlePalette {

    // Cream Parchment Cards & Ivory Puzzle Board Tray
    val CreamCardTop = Color(0xFFFFF4DF)
    val CreamCardMid = Color(0xFFFCE4C0)
    val CreamCardBottom = Color(0xFFF4D19E)
    val CreamCardLip = Color(0xFFC89B62)
    val CreamCardBorder = Color(0xFFE6BC84)
    val CreamDivider = Color(0xFFD6AD79)

    val BoardTrayOuter = Color(0xFFFAF0DF)
    val BoardTrayInner = Color(0xFFF2DEC0)
    val BoardTrayLip = Color(0xFFC49A68)
    val BoardCellSocket = Color(0xFFDFC49E)

    // Carved Walnut Wooden Palette Tray
    val WoodTop = Color(0xFFA86D36)
    val WoodMid = Color(0xFF8C5626)
    val WoodBottom = Color(0xFF6E3F16)
    val WoodLip = Color(0xFF4D290B)
    val WoodRimHighlight = Color(0xFFC98E55)

    // Royal Purple Ribbons & Action Buttons
    val PurpleTop = Color(0xFFB36BFF)
    val PurpleMid = Color(0xFF8E42E8)
    val PurpleBottom = Color(0xFF6F28C7)
    val PurpleLip = Color(0xFF4A148C)
    val PurpleOutline = Color(0xFF3A0E70)

    // Juicy Play Green Candy Buttons
    val GreenBtnTop = Color(0xFF8DF244)
    val GreenBtnMid = Color(0xFF5BD424)
    val GreenBtnBottom = Color(0xFF3BA811)
    val GreenBtnLip = Color(0xFF237006)
    val GreenBtnOutline = Color(0xFF1A5704)

    // Sky Blue Candy Buttons
    val BlueBtnTop = Color(0xFF5CC4FF)
    val BlueBtnMid = Color(0xFF2994F2)
    val BlueBtnBottom = Color(0xFF1670CC)
    val BlueBtnLip = Color(0xFF0B498C)
    val BlueBtnOutline = Color(0xFF07366B)

    // Berry Pink Achievements Candy Button
    val PinkBtnTop = Color(0xFFFF7AA8)
    val PinkBtnMid = Color(0xFFF24682)
    val PinkBtnBottom = Color(0xFFD12863)
    val PinkBtnLip = Color(0xFF941340)
    val PinkBtnOutline = Color(0xFF700B2E)

    // Golden Stars, Badges & Text Inks
    val StarGoldTop = Color(0xFFFFF275)
    val StarGoldMid = Color(0xFFFFC926)
    val StarGoldBottom = Color(0xFFF2960C)
    val StarGoldOutline = Color(0xFFB86200)

    val BadgeRedTop = Color(0xFFFF5959)
    val BadgeRedBottom = Color(0xFFD91E1E)
    val BadgeRedOutline = Color(0xFF8F0B0B)

    val PlumInk = Color(0xFF4A1E66)
    val BrownInk = Color(0xFF5C3515)
    val MutedBrownInk = Color(0xFF8A5E36)

    // Glossy 3D Jelly Tile Swatches (Red, Yellow, Green, Blue, Purple)
    data class JellySwatch(
        val jellyTop: Color,
        val jellyMid: Color,
        val jellyBottom: Color,
        val jellyLip: Color,
        val symbolFillLight: Color,
        val symbolFillMain: Color,
        val symbolRecessedStroke: Color,
        val bloomGlowHalo: Color
    )

    private val jellySwatches = mapOf(
        // 0: Red Jelly + Droplet
        TileColor.RED_DROPLET to JellySwatch(
            jellyTop = Color(0xFFFF6B6B),
            jellyMid = Color(0xFFF23838),
            jellyBottom = Color(0xFFD61F1F),
            jellyLip = Color(0xFF9E1111),
            symbolFillLight = Color(0xFFFFA8A8),
            symbolFillMain = Color(0xFFFF7575),
            symbolRecessedStroke = Color(0xFFB01515),
            bloomGlowHalo = Color(0xFFFFE3B3)
        ),
        // 1: Yellow Jelly + Sun
        TileColor.YELLOW_SUN to JellySwatch(
            jellyTop = Color(0xFFFFEB66),
            jellyMid = Color(0xFFFFCA24),
            jellyBottom = Color(0xFFEB9E0C),
            jellyLip = Color(0xFFB56E04),
            symbolFillLight = Color(0xFFFFF7AD),
            symbolFillMain = Color(0xFFFFDF5C),
            symbolRecessedStroke = Color(0xFFC47A04),
            bloomGlowHalo = Color(0xFFFFF7C2)
        ),
        // 2: Green Jelly + Leaf
        TileColor.GREEN_LEAF to JellySwatch(
            jellyTop = Color(0xFF7DF04D),
            jellyMid = Color(0xFF49CC27),
            jellyBottom = Color(0xFF2EA314),
            jellyLip = Color(0xFF1B7008),
            symbolFillLight = Color(0xFFA8FA82),
            symbolFillMain = Color(0xFF6FE346),
            symbolRecessedStroke = Color(0xFF1E7D09),
            bloomGlowHalo = Color(0xFFD9FFBA)
        ),
        // 3: Blue Jelly + Star
        TileColor.BLUE_STAR to JellySwatch(
            jellyTop = Color(0xFF63C6FF),
            jellyMid = Color(0xFF2998F7),
            jellyBottom = Color(0xFF1572D4),
            jellyLip = Color(0xFF0A4B96),
            symbolFillLight = Color(0xFFA3DEFF),
            symbolFillMain = Color(0xFF5CB8FF),
            symbolRecessedStroke = Color(0xFF0E57AB),
            bloomGlowHalo = Color(0xFFC7F0FF)
        ),
        // 4: Purple Jelly + Moon
        TileColor.PURPLE_MOON to JellySwatch(
            jellyTop = Color(0xFFC785FF),
            jellyMid = Color(0xFF9C4DF5),
            jellyBottom = Color(0xFF7A2BD4),
            jellyLip = Color(0xFF511699),
            symbolFillLight = Color(0xFFE4C2FF),
            symbolFillMain = Color(0xFFBA78FF),
            symbolRecessedStroke = Color(0xFF5E1CAD),
            bloomGlowHalo = Color(0xFFEFD6FF)
        )
    )

    fun swatchFor(color: TileColor): JellySwatch = jellySwatches.getValue(color)
    fun swatchForId(colorId: Int): JellySwatch = swatchFor(TileColor.fromId(colorId))
}

private val PuddleColorScheme = lightColorScheme(
    primary = PuddlePalette.PurpleMid,
    onPrimary = Color.White,
    secondary = PuddlePalette.GreenBtnMid,
    onSecondary = Color.White,
    tertiary = PuddlePalette.StarGoldMid,
    background = Color(0xFF56BEFF),
    onBackground = PuddlePalette.PlumInk,
    surface = PuddlePalette.CreamCardMid,
    onSurface = PuddlePalette.PlumInk
)

private val PuddleTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = CartoonTitleFont,
        fontWeight = FontWeight.Normal,
        fontSize = 46.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = CartoonTitleFont,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = CartoonTitleFont,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = GameBodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = GameBodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = CartoonTitleFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp
    )
)

@Composable
fun PuddleBloomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PuddleColorScheme,
        typography = PuddleTypography,
        content = content
    )
}
