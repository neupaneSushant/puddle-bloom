package com.puddlebloom.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.TileColor

/**
 * Viral "Studio-Ghibli Rain Garden + Dewdrop Glass" color palette.
 * High-contrast, jewel-toned, and colour-blind friendly when paired with bespoke tile symbols.
 */
object PuddlePalette {
    // Twilight sky -> golden-hour bloom background colors
    val NightSkyTop = Color(0xFF081421)
    val NightSkyMid = Color(0xFF10273B)
    val NightSkyBottom = Color(0xFF18374E)

    val BloomSkyTop = Color(0xFF132D42)
    val BloomSkyMid = Color(0xFF1F475E)
    val BloomSkyBottom = Color(0xFF39565E)

    // Frosted botanical glass surfaces
    val GlassSurface = Color(0xCC102233)
    val GlassSurfaceElevated = Color(0xE6162E44)
    val GlassBorder = Color(0x3D9AD8FF)
    val BoardWell = Color(0xFF0A1622)

    // Accent / HUD tokens
    val DewCyan = Color(0xFF4CE0F5)
    val SunGold = Color(0xFFFFCA45)
    val BlossomPink = Color(0xFFFF6B96)
    val CoralAlert = Color(0xFFFF5A6E)
    val MintGlow = Color(0xFF3BE3A2)
    val CreamWhite = Color(0xFFF6FAFF)
    val MistText = Color(0xFFA9C5DC)
    val SubtleText = Color(0xFF7091AD)

    data class TileSwatch(
        val bloomedFill: Color,
        val bloomedHighlight: Color,
        val bloomedDeep: Color,
        val unbloomedFill: Color,
        val unbloomedRim: Color,
        val symbolOnBloomed: Color,
        val symbolOnUnbloomed: Color
    )

    private val swatches = mapOf(
        TileColor.AZURE_DROPLET to TileSwatch(
            bloomedFill = Color(0xFF22B8F8),
            bloomedHighlight = Color(0xFF9CE8FF),
            bloomedDeep = Color(0xFF0A7EC2),
            unbloomedFill = Color(0xFF163A52),
            unbloomedRim = Color(0xFF285F82),
            symbolOnBloomed = Color(0xFFF3FCFF),
            symbolOnUnbloomed = Color(0xFF69B5DC)
        ),
        TileColor.MARIGOLD_SUN to TileSwatch(
            bloomedFill = Color(0xFFFFB627),
            bloomedHighlight = Color(0xFFFFE594),
            bloomedDeep = Color(0xFFD97706),
            unbloomedFill = Color(0xFF473618),
            unbloomedRim = Color(0xFF785A26),
            symbolOnBloomed = Color(0xFFFFFCF0),
            symbolOnUnbloomed = Color(0xFFD6A854)
        ),
        TileColor.EMERALD_LEAF to TileSwatch(
            bloomedFill = Color(0xFF22C98A),
            bloomedHighlight = Color(0xFF9AF2CC),
            bloomedDeep = Color(0xFF0E875B),
            unbloomedFill = Color(0xFF153D34),
            unbloomedRim = Color(0xFF266B5B),
            symbolOnBloomed = Color(0xFFF0FFF8),
            symbolOnUnbloomed = Color(0xFF64BE9C)
        ),
        TileColor.SAKURA_STAR to TileSwatch(
            bloomedFill = Color(0xFFFF5C8A),
            bloomedHighlight = Color(0xFFFFB3CA),
            bloomedDeep = Color(0xFFC9285A),
            unbloomedFill = Color(0xFF4A1F31),
            unbloomedRim = Color(0xFF7D3452),
            symbolOnBloomed = Color(0xFFFFF2F6),
            symbolOnUnbloomed = Color(0xFFD97C99)
        ),
        TileColor.WISTERIA_MOON to TileSwatch(
            bloomedFill = Color(0xFF9C6BFF),
            bloomedHighlight = Color(0xFFD5BEFF),
            bloomedDeep = Color(0xFF6538CC),
            unbloomedFill = Color(0xFF2F234F),
            unbloomedRim = Color(0xFF533D87),
            symbolOnBloomed = Color(0xFFF8F4FF),
            symbolOnUnbloomed = Color(0xFFA78FE0)
        )
    )

    fun swatchFor(color: TileColor): TileSwatch = swatches.getValue(color)
    fun swatchForId(colorId: Int): TileSwatch = swatchFor(TileColor.fromId(colorId))
}

private val PuddleColorScheme = darkColorScheme(
    primary = PuddlePalette.DewCyan,
    onPrimary = PuddlePalette.NightSkyTop,
    secondary = PuddlePalette.SunGold,
    onSecondary = PuddlePalette.NightSkyTop,
    tertiary = PuddlePalette.BlossomPink,
    background = PuddlePalette.NightSkyTop,
    onBackground = PuddlePalette.CreamWhite,
    surface = PuddlePalette.GlassSurface,
    onSurface = PuddlePalette.CreamWhite,
    surfaceVariant = PuddlePalette.GlassSurfaceElevated,
    onSurfaceVariant = PuddlePalette.MistText
)

private val PuddleTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.4.sp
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
