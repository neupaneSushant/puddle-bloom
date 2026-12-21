package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.sin

private data class RainStreak(
    val xFraction: Float,
    val yOffset: Float,
    val lengthFactor: Float,
    val speed: Float,
    val alpha: Float
)

private data class PollenOrb(
    val xFraction: Float,
    val yFraction: Float,
    val radius: Float,
    val phase: Float,
    val warmTint: Boolean
)

/**
 * Living rain-garden backdrop that transitions organically from a misty twilight shower
 * into a warm golden-hour sunbreak as the board blooms from 0% to 100%.
 */
@Composable
fun RainGardenBackground(
    bloomFraction: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val smoothBloom by animateFloatAsState(
        targetValue = bloomFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "bloomAtmosphere"
    )

    val infinite = rememberInfiniteTransition(label = "rainGardenLoop")
    val rainClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainClock"
    )
    val bokehClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bokehClock"
    )

    val streaks = remember {
        List(28) { idx ->
            val seed = (idx * 7919 + 104729) % 1000
            RainStreak(
                xFraction = ((idx * 37 + 13) % 100) / 100f,
                yOffset = (seed % 100) / 100f,
                lengthFactor = 0.03f + ((seed % 17) / 400f),
                speed = 0.85f + ((idx % 5) * 0.14f),
                alpha = 0.08f + ((idx % 4) * 0.035f)
            )
        }
    }

    val orbs = remember {
        List(14) { idx ->
            PollenOrb(
                xFraction = ((idx * 53 + 19) % 94 + 3) / 100f,
                yFraction = ((idx * 31 + 11) % 86 + 7) / 100f,
                radius = 12f + (idx % 5) * 9f,
                phase = idx * 0.75f,
                warmTint = idx % 2 == 0
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val top = lerp(PuddlePalette.NightSkyTop, PuddlePalette.BloomSkyTop, smoothBloom)
        val mid = lerp(PuddlePalette.NightSkyMid, PuddlePalette.BloomSkyMid, smoothBloom)
        val bottom = lerp(PuddlePalette.NightSkyBottom, PuddlePalette.BloomSkyBottom, smoothBloom)

        // Vertical twilight-to-sunbreak gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to top,
                    0.52f to mid,
                    1.0f to bottom
                )
            )
        )

        // Ambient radial bloom halo behind the puzzle board
        val centerHalo = Offset(size.width * 0.5f, size.height * 0.44f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.16f + 0.12f * smoothBloom),
                    PuddlePalette.SunGold.copy(alpha = 0.08f * smoothBloom),
                    Color.Transparent
                ),
                center = centerHalo,
                radius = size.minDimension * 0.78f
            ),
            radius = size.minDimension * 0.78f,
            center = centerHalo
        )

        // Subtle falling twilight rain streaks (soften as the sun breaks through near 100%)
        val rainIntensity = (1f - smoothBloom * 0.65f).coerceIn(0.25f, 1f)
        for (s in streaks) {
            val yFrac = (s.yOffset + rainClock * s.speed) % 1.15f - 0.1f
            val xStart = s.xFraction * size.width
            val yStart = yFrac * size.height
            val len = s.lengthFactor * size.height
            drawLine(
                color = Color(0xFFBDE8FF).copy(alpha = s.alpha * rainIntensity),
                start = Offset(xStart, yStart),
                end = Offset(xStart - len * 0.16f, yStart + len),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )
        }

        // Floating botanical fireflies / golden pollen bokeh (brighten as bloom grows!)
        val orbBoost = 0.45f + 0.85f * smoothBloom
        for (orb in orbs) {
            val driftX = sin(bokehClock + orb.phase) * 18f
            val driftY = sin(bokehClock * 0.7f + orb.phase * 1.4f) * 14f
            val pulse = 0.65f + 0.35f * sin(bokehClock * 1.3f + orb.phase)
            val orbCenter = Offset(
                orb.xFraction * size.width + driftX,
                orb.yFraction * size.height + driftY
            )
            val tint = if (orb.warmTint) PuddlePalette.SunGold else PuddlePalette.DewCyan
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tint.copy(alpha = (0.14f * orbBoost * pulse).coerceAtMost(0.32f)),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = orb.radius * 2.2f
                ),
                radius = orb.radius * 2.2f,
                center = orbCenter
            )
        }
    }
}
