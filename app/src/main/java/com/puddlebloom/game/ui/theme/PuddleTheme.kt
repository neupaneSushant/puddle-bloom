package com.puddlebloom.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.R
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.TileColor

/**
 * Editorial & artisanal typography pairing:
 * - DM Serif Display for poetic titles, level numbers, and calligraphic banners
 * - Poppins geometric rounded sans for tactile HUD clarity
 */
val EditorialSerifFont = FontFamily(
    Font(R.font.dm_serif_display, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.dm_serif_display_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.dm_serif_display, FontWeight.Bold, FontStyle.Normal)
)

val ArtisanalSansFont = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold),
    Font(R.font.poppins_bold, FontWeight.ExtraBold),
    Font(R.font.poppins_bold, FontWeight.Black)
)

/**
 * Each chapter of Puddle Bloom takes place in its own handcrafted Japanese botanical biome.
 */
data class GardenBiome(
    val id: Int,
    val name: String,
    val subtitle: String,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val bloomTop: Color,
    val bloomMid: Color,
    val bloomBottom: Color,
    val basinRimOuter: Color,
    val basinRimInner: Color,
    val basinBed: Color,
    val waterDeep: Color,
    val waterShallow: Color,
    val waterCaustic: Color,
    val shoreMeniscus: Color,
    val kintsugiGold: Color,
    val foliageTint: Color,
    val ambientPetalTint: Color,
    val koiTint: Color
)

object PuddlePalette {
    // Shared artisanal lacquer, parchment & kintsugi gold UI tokens
    val LacquerSurface = Color(0xE6142A27)
    val LacquerElevated = Color(0xF21B3733)
    val LacquerDeep = Color(0xFF0C1B19)
    val KintsugiGold = Color(0xFFF0C36D)
    val KintsugiGoldBright = Color(0xFFFFDF94)
    val KintsugiAmber = Color(0xFFD99438)
    val PorcelainCream = Color(0xFFFAF6EE)
    val RicePaper = Color(0xFFF2ECE1)
    val CeladonMist = Color(0xFFBBD4CE)
    val MossMuted = Color(0xFF7FA39B)
    val JadeAccent = Color(0xFF47C4A3)
    val LotusCoral = Color(0xFFF2738C)
    val VermilionSeal = Color(0xFFE75A5A)
    val DewAqua = Color(0xFF5DD3CB)
    val GlassRim = Color(0x3DF0E6D2)

    // Backward-compatible semantic aliases
    val NightSkyTop = LacquerDeep
    val GlassSurface = LacquerSurface
    val GlassSurfaceElevated = LacquerElevated
    val GlassBorder = GlassRim
    val DewCyan = DewAqua
    val SunGold = KintsugiGold
    val BlossomPink = LotusCoral
    val CoralAlert = VermilionSeal
    val MintGlow = JadeAccent
    val CreamWhite = PorcelainCream
    val MistText = CeladonMist
    val SubtleText = MossMuted

    val biomes: List<GardenBiome> = listOf(
        // 0: Levels 1-5 — Morning Moss Courtyard
        GardenBiome(
            id = 0,
            name = "Dewdrop Meadow",
            subtitle = "Morning Moss Courtyard",
            skyTop = Color(0xFF142E2A),
            skyMid = Color(0xFF1D423B),
            skyBottom = Color(0xFF285549),
            bloomTop = Color(0xFF1E4942),
            bloomMid = Color(0xFF2C6659),
            bloomBottom = Color(0xFF467D66),
            basinRimOuter = Color(0xFF3E352B),
            basinRimInner = Color(0xFF5C4E3E),
            basinBed = Color(0xFF102320),
            waterDeep = Color(0xFF0F4C4B),
            waterShallow = Color(0xFF1D7874),
            waterCaustic = Color(0x5995F2E8),
            shoreMeniscus = Color(0xFFE8FBF7),
            kintsugiGold = Color(0xFFF2C977),
            foliageTint = Color(0xFF2E6B55),
            ambientPetalTint = Color(0xFFFFE5B4),
            koiTint = Color(0xFFF27F5C)
        ),
        // 1: Levels 6-15 — Misty Bamboo Creek
        GardenBiome(
            id = 1,
            name = "Fern Creek",
            subtitle = "Misty Bamboo Stream",
            skyTop = Color(0xFF122730),
            skyMid = Color(0xFF1B3B47),
            skyBottom = Color(0xFF254D59),
            bloomTop = Color(0xFF1B3F4D),
            bloomMid = Color(0xFF285C6B),
            bloomBottom = Color(0xFF3E777E),
            basinRimOuter = Color(0xFF313B3D),
            basinRimInner = Color(0xFF4A595C),
            basinBed = Color(0xFF0E1E24),
            waterDeep = Color(0xFF0E4459),
            waterShallow = Color(0xFF1C728C),
            waterCaustic = Color(0x5598E9FA),
            shoreMeniscus = Color(0xFFE8FAFF),
            kintsugiGold = Color(0xFFEFC46E),
            foliageTint = Color(0xFF285F63),
            ambientPetalTint = Color(0xFFC7F5E8),
            koiTint = Color(0xFFF49D49)
        ),
        // 2: Levels 16-30 — Sunlit Koi Veranda
        GardenBiome(
            id = 2,
            name = "Lotus Pond",
            subtitle = "Sunlit Hinoki Veranda",
            skyTop = Color(0xFF1A2D2C),
            skyMid = Color(0xFF264440),
            skyBottom = Color(0xFF3B5A4E),
            bloomTop = Color(0xFF264B47),
            bloomMid = Color(0xFF386C62),
            bloomBottom = Color(0xFF637C5F),
            basinRimOuter = Color(0xFF4D3627),
            basinRimInner = Color(0xFF70503A),
            basinBed = Color(0xFF142422),
            waterDeep = Color(0xFF115152),
            waterShallow = Color(0xFF22837F),
            waterCaustic = Color(0x5CFCE8A6),
            shoreMeniscus = Color(0xFFFFF8EA),
            kintsugiGold = Color(0xFFF5C76B),
            foliageTint = Color(0xFF3B7358),
            ambientPetalTint = Color(0xFFFFB5C5),
            koiTint = Color(0xFFEF6B52)
        ),
        // 3: Levels 31-60 — Paper Lantern Dusk
        GardenBiome(
            id = 3,
            name = "Twilight Shower",
            subtitle = "Paper Lantern Dusk",
            skyTop = Color(0xFF1A1D33),
            skyMid = Color(0xFF292E4D),
            skyBottom = Color(0xFF423C5E),
            bloomTop = Color(0xFF282B4D),
            bloomMid = Color(0xFF433F6B),
            bloomBottom = Color(0xFF6E536E),
            basinRimOuter = Color(0xFF3B2E3B),
            basinRimInner = Color(0xFF594657),
            basinBed = Color(0xFF131526),
            waterDeep = Color(0xFF1C355E),
            waterShallow = Color(0xFF2E5B8A),
            waterCaustic = Color(0x55FFD699),
            shoreMeniscus = Color(0xFFFFF2E2),
            kintsugiGold = Color(0xFFFFCA6B),
            foliageTint = Color(0xFF3C446E),
            ambientPetalTint = Color(0xFFFFCF96),
            koiTint = Color(0xFFFF8E6E)
        ),
        // 4: Levels 61-100 — Sakura Rain Terrace
        GardenBiome(
            id = 4,
            name = "Monsoon Garden",
            subtitle = "Sakura Rain Terrace",
            skyTop = Color(0xFF241B2B),
            skyMid = Color(0xFF382942),
            skyBottom = Color(0xFF523957),
            bloomTop = Color(0xFF372845),
            bloomMid = Color(0xFF563B63),
            bloomBottom = Color(0xFF7D506D),
            basinRimOuter = Color(0xFF3D2D37),
            basinRimInner = Color(0xFF5E4554),
            basinBed = Color(0xFF191320),
            waterDeep = Color(0xFF213C59),
            waterShallow = Color(0xFF346785),
            waterCaustic = Color(0x59FFC4D6),
            shoreMeniscus = Color(0xFFFFF0F5),
            kintsugiGold = Color(0xFFF7C97E),
            foliageTint = Color(0xFF5C3E5E),
            ambientPetalTint = Color(0xFFFFA8C2),
            koiTint = Color(0xFFFFB55A)
        ),
        // 5: Levels 101+ — Starlit Kintsugi Sanctuary
        GardenBiome(
            id = 5,
            name = "Tempest Bloom",
            subtitle = "Starlit Kintsugi Basin",
            skyTop = Color(0xFF0E1821),
            skyMid = Color(0xFF162836),
            skyBottom = Color(0xFF203B4C),
            bloomTop = Color(0xFF152C3D),
            bloomMid = Color(0xFF21485E),
            bloomBottom = Color(0xFF33687A),
            basinRimOuter = Color(0xFF363126),
            basinRimInner = Color(0xFF6B5B3E),
            basinBed = Color(0xFF0B141C),
            waterDeep = Color(0xFF0F3D4C),
            waterShallow = Color(0xFF1C6B7A),
            waterCaustic = Color(0x66F5D487),
            shoreMeniscus = Color(0xFFFFF7E0),
            kintsugiGold = Color(0xFFFFD479),
            foliageTint = Color(0xFF244F5E),
            ambientPetalTint = Color(0xFFFFE29A),
            koiTint = Color(0xFFF77E5E)
        )
    )

    val dailySanctuaryBiome = GardenBiome(
        id = 99,
        name = "Daily Sanctuary",
        subtitle = "Worldwide Lotus Reflection",
        skyTop = Color(0xFF17302C),
        skyMid = Color(0xFF234A43),
        skyBottom = Color(0xFF356356),
        bloomTop = Color(0xFF204D45),
        bloomMid = Color(0xFF347063),
        bloomBottom = Color(0xFF5A856B),
        basinRimOuter = Color(0xFF4F3B2B),
        basinRimInner = Color(0xFF785A40),
        basinBed = Color(0xFF112421),
        waterDeep = Color(0xFF115252),
        waterShallow = Color(0xFF228582),
        waterCaustic = Color(0x60FFE9A8),
        shoreMeniscus = Color(0xFFFFF9EB),
        kintsugiGold = Color(0xFFF7CA6D),
        foliageTint = Color(0xFF356E59),
        ambientPetalTint = Color(0xFFFFC2D1),
        koiTint = Color(0xFFF57E57)
    )

    fun biomeForLevel(levelNumber: Int, mode: GameMode = GameMode.LEVEL): GardenBiome {
        if (mode == GameMode.DAILY) return dailySanctuaryBiome
        return when (levelNumber.coerceAtLeast(1)) {
            in 1..5 -> biomes[0]
            in 6..15 -> biomes[1]
            in 16..30 -> biomes[2]
            in 31..60 -> biomes[3]
            in 61..100 -> biomes[4]
            else -> biomes[5]
        }
    }

    /**
     * Tactile Glazed Porcelain Stone & Botanical Blossom Swatch.
     * Covers both unbloomed carved ceramic stones and bloomed multi-petal water flowers.
     */
    data class TileSwatch(
        val stoneHighlight: Color,
        val stoneFace: Color,
        val stoneLipShadow: Color,
        val stoneRim: Color,
        val symbolOnStone: Color,
        val petalHighlight: Color,
        val petalMain: Color,
        val petalDeep: Color,
        val waterPoolTint: Color,
        val symbolOnBloom: Color,
        // Compatibility aliases
        val bloomedFill: Color = petalMain,
        val bloomedHighlight: Color = petalHighlight,
        val bloomedDeep: Color = petalDeep,
        val unbloomedFill: Color = stoneFace,
        val unbloomedRim: Color = stoneRim,
        val symbolOnBloomed: Color = symbolOnBloom,
        val symbolOnUnbloomed: Color = symbolOnStone
    )

    private val swatches = mapOf(
        // 0: Cerulean Water-Lily (Droplet)
        TileColor.AZURE_DROPLET to TileSwatch(
            stoneHighlight = Color(0xFF355C73),
            stoneFace = Color(0xFF27475B),
            stoneLipShadow = Color(0xFF172D3B),
            stoneRim = Color(0xFF497D9C),
            symbolOnStone = Color(0xFFA8DCFA),
            petalHighlight = Color(0xFFB8F0FF),
            petalMain = Color(0xFF38B6E8),
            petalDeep = Color(0xFF1275A8),
            waterPoolTint = Color(0xFF1C8EC4),
            symbolOnBloom = Color(0xFFF7FDFF)
        ),
        // 1: Golden Marigold (Sun)
        TileColor.MARIGOLD_SUN to TileSwatch(
            stoneHighlight = Color(0xFF6E5531),
            stoneFace = Color(0xFF564123),
            stoneLipShadow = Color(0xFF362712),
            stoneRim = Color(0xFF947341),
            symbolOnStone = Color(0xFFF7D188),
            petalHighlight = Color(0xFFFFECA8),
            petalMain = Color(0xFFF7B12A),
            petalDeep = Color(0xFFC9780B),
            waterPoolTint = Color(0xFFD99526),
            symbolOnBloom = Color(0xFFFFFDF5)
        ),
        // 2: Celadon Jade Ginkgo (Leaf)
        TileColor.EMERALD_LEAF to TileSwatch(
            stoneHighlight = Color(0xFF325E4E),
            stoneFace = Color(0xFF23473B),
            stoneLipShadow = Color(0xFF132B23),
            stoneRim = Color(0xFF46856E),
            symbolOnStone = Color(0xFF9FE6C9),
            petalHighlight = Color(0xFFB6F7D8),
            petalMain = Color(0xFF32C48E),
            petalDeep = Color(0xFF13825A),
            waterPoolTint = Color(0xFF209E72),
            symbolOnBloom = Color(0xFFF4FFF9)
        ),
        // 3: Camellia Sakura Blush (Star)
        TileColor.SAKURA_STAR to TileSwatch(
            stoneHighlight = Color(0xFF6B3949),
            stoneFace = Color(0xFF542B38),
            stoneLipShadow = Color(0xFF361923),
            stoneRim = Color(0xFF965167),
            symbolOnStone = Color(0xFFFFB8CE),
            petalHighlight = Color(0xFFFFC9DA),
            petalMain = Color(0xFFF5648D),
            petalDeep = Color(0xFFB82E58),
            waterPoolTint = Color(0xFFD44A73),
            symbolOnBloom = Color(0xFFFFF5F8)
        ),
        // 4: Wisteria Night-Iris (Moon)
        TileColor.WISTERIA_MOON to TileSwatch(
            stoneHighlight = Color(0xFF524273),
            stoneFace = Color(0xFF3E3159),
            stoneLipShadow = Color(0xFF261C3B),
            stoneRim = Color(0xFF755FA3),
            symbolOnStone = Color(0xFFD0BFFA),
            petalHighlight = Color(0xFFE0D1FF),
            petalMain = Color(0xFF9B72F7),
            petalDeep = Color(0xFF633BBF),
            waterPoolTint = Color(0xFF7C56D4),
            symbolOnBloom = Color(0xFFFAF7FF)
        )
    )

    fun swatchFor(color: TileColor): TileSwatch = swatches.getValue(color)
    fun swatchForId(colorId: Int): TileSwatch = swatchFor(TileColor.fromId(colorId))
}

private val PuddleColorScheme = darkColorScheme(
    primary = PuddlePalette.DewAqua,
    onPrimary = PuddlePalette.LacquerDeep,
    secondary = PuddlePalette.KintsugiGold,
    onSecondary = PuddlePalette.LacquerDeep,
    tertiary = PuddlePalette.LotusCoral,
    background = PuddlePalette.LacquerDeep,
    onBackground = PuddlePalette.PorcelainCream,
    surface = PuddlePalette.LacquerSurface,
    onSurface = PuddlePalette.PorcelainCream,
    surfaceVariant = PuddlePalette.LacquerElevated,
    onSurfaceVariant = PuddlePalette.CeladonMist
)

private val PuddleTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = EditorialSerifFont,
        fontWeight = FontWeight.Normal,
        fontSize = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = EditorialSerifFont,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = EditorialSerifFont,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = ArtisanalSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ArtisanalSansFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = ArtisanalSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ArtisanalSansFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp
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
