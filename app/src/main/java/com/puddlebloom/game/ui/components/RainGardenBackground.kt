package com.puddlebloom.game.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientRainDrop(
    val xFrac: Float,
    val phaseOffset: Float,
    val lengthFrac: Float,
    val speed: Float,
    val splashYFrac: Float
)

private data class DriftingPetal(
    val startX: Float,
    val startY: Float,
    val sizeDp: Float,
    val phase: Float,
    val driftSpeed: Float,
    val spinSpeed: Float,
    val isGold: Boolean
)

/**
 * Multi-biome living watercolor rain-garden diorama:
 * - Cross-fades organically between the 6 handcrafted botanical biomes.
 * - Casts warm diagonal Komorebi sunbeams as the player blooms the pond toward 100%.
 * - Renders gentle rain threads that trigger soft concentric water-drop splash rings.
 * - Frames the courtyard with swaying bamboo/fern fronds and drifting botanical petals.
 */
@Composable
fun RainGardenBackground(
    bloomFraction: Float,
    accentColor: Color,
    biome: GardenBiome = PuddlePalette.biomes[0],
    modifier: Modifier = Modifier
) {
    val smoothBloom by animateFloatAsState(
        targetValue = bloomFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750),
        label = "bloomAtmosphere"
    )

    val targetTop = lerp(biome.skyTop, biome.bloomTop, smoothBloom)
    val targetMid = lerp(biome.skyMid, biome.bloomMid, smoothBloom)
    val targetBot = lerp(biome.skyBottom, biome.bloomBottom, smoothBloom)

    val animTop by animateColorAsState(targetTop, tween(650), label = "bgTop")
    val animMid by animateColorAsState(targetMid, tween(650), label = "bgMid")
    val animBot by animateColorAsState(targetBot, tween(650), label = "bgBot")
    val animFoliage by animateColorAsState(biome.foliageTint, tween(650), label = "foliage")
    val animPetal by animateColorAsState(biome.ambientPetalTint, tween(650), label = "petal")
    val animAccent by animateColorAsState(accentColor, tween(500), label = "accent")

    val infinite = rememberInfiniteTransition(label = "gardenDiorama")
    val rainClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainClock"
    )
    val windPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "windPhase"
    )

    val rainDrops = remember {
        List(22) { i ->
            val h = (i * 7919 + 31337) % 1000
            AmbientRainDrop(
                xFrac = ((i * 43 + 11) % 96 + 2) / 100f,
                phaseOffset = (h % 100) / 100f,
                lengthFrac = 0.028f + (h % 13) / 500f,
                speed = 0.8f + (i % 4) * 0.15f,
                splashYFrac = 0.14f + ((i * 29 + 17) % 78) / 100f
            )
        }
    }

    val petals = remember {
        List(15) { i ->
            DriftingPetal(
                startX = ((i * 61 + 9) % 94 + 3) / 100f,
                startY = ((i * 37 + 15) % 90 + 5) / 100f,
                sizeDp = 7f + (i % 4) * 3.2f,
                phase = i * 0.85f,
                driftSpeed = 0.55f + (i % 3) * 0.2f,
                spinSpeed = if (i % 2 == 0) 1f else -1f,
                isGold = i % 3 == 0
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // 1. Multi-stop watercolor wash sky/pond backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to animTop,
                    0.50f to animMid,
                    1.0f to animBot
                )
            )
        )

        // 2. Diagonal Komorebi sunbeams breaking through as bloom climbs
        if (smoothBloom > 0.08f) {
            val sunAlpha = (smoothBloom * 0.16f).coerceAtMost(0.18f)
            val beamPath1 = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.48f, 0f)
                lineTo(size.width * 0.95f, size.height * 0.82f)
                lineTo(size.width * 0.22f, size.height * 0.95f)
                close()
            }
            drawPath(
                path = beamPath1,
                brush = Brush.linearGradient(
                    colors = listOf(
                        biome.kintsugiGold.copy(alpha = sunAlpha),
                        animPetal.copy(alpha = sunAlpha * 0.45f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.85f, size.height * 0.85f)
                )
            )
        }

        // 3. Soft radial reflection glow behind the basin
        val haloCenter = Offset(size.width * 0.5f, size.height * 0.47f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animAccent.copy(alpha = 0.13f + 0.10f * smoothBloom),
                    biome.kintsugiGold.copy(alpha = 0.07f * smoothBloom),
                    Color.Transparent
                ),
                center = haloCenter,
                radius = size.minDimension * 0.82f
            ),
            radius = size.minDimension * 0.82f,
            center = haloCenter
        )

        // 4. Delicate rain threads + ambient surface splash rings
        val rainFade = (1f - smoothBloom * 0.68f).coerceIn(0.20f, 1f)
        for (d in rainDrops) {
            val cycle = (d.phaseOffset + rainClock * d.speed) % 1f
            val x = d.xFrac * size.width
            if (cycle < 0.72f) {
                // Falling thread
                val fallT = cycle / 0.72f
                val y = fallT * d.splashYFrac * size.height
                val len = d.lengthFrac * size.height
                drawLine(
                    color = biome.shoreMeniscus.copy(alpha = 0.11f * rainFade),
                    start = Offset(x + len * 0.14f, y - len),
                    end = Offset(x, y),
                    strokeWidth = 1.3f,
                    cap = StrokeCap.Round
                )
            } else {
                // Concentric surface ripple where raindrop touched the courtyard water
                val splashT = (cycle - 0.72f) / 0.28f
                val splashY = d.splashYFrac * size.height
                drawCircle(
                    color = biome.shoreMeniscus.copy(alpha = (1f - splashT) * 0.14f * rainFade),
                    radius = 4f + splashT * 24f,
                    center = Offset(x, splashY),
                    style = Stroke(width = 1.1f)
                )
            }
        }

        // 5. Swaying courtyard bamboo & botanical leaves in corners
        drawCourtyardFoliage(
            windPhase = windPhase,
            foliageColor = animFoliage,
            highlightColor = biome.kintsugiGold.copy(alpha = 0.18f * smoothBloom)
        )

        // 6. Drifting curved sakura/botanical petals & golden pollen motes
        val petalBoost = 0.55f + 0.65f * smoothBloom
        for (p in petals) {
            val swayX = sin(windPhase + p.phase) * 26f
            val floatY = ((p.startY + (windPhase / (2f * PI.toFloat())) * p.driftSpeed * 0.35f) % 1.08f - 0.04f) * size.height
            val px = (p.startX * size.width + swayX).coerceIn(-20f, size.width + 20f)
            val tint = if (p.isGold) biome.kintsugiGold else animPetal

            if (p.isGold) {
                val pulse = 0.6f + 0.4f * sin(windPhase * 2f + p.phase)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tint.copy(alpha = (0.28f * petalBoost * pulse).coerceAtMost(0.42f)),
                            Color.Transparent
                        ),
                        center = Offset(px, floatY),
                        radius = p.sizeDp * 2.2f
                    ),
                    radius = p.sizeDp * 2.2f,
                    center = Offset(px, floatY)
                )
            } else {
                val rotDeg = ((windPhase * 180f / PI.toFloat()) * p.spinSpeed + p.phase * 50f) % 360f
                rotate(degrees = rotDeg, pivot = Offset(px, floatY)) {
                    val r = p.sizeDp
                    val petalPath = Path().apply {
                        moveTo(px, floatY - r)
                        cubicTo(px + r * 0.85f, floatY - r * 0.3f, px + r * 0.6f, floatY + r * 0.8f, px, floatY + r)
                        cubicTo(px - r * 0.6f, floatY + r * 0.8f, px - r * 0.85f, floatY - r * 0.3f, px, floatY - r)
                        close()
                    }
                    drawPath(
                        path = petalPath,
                        color = tint.copy(alpha = (0.20f * petalBoost).coerceAtMost(0.32f))
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCourtyardFoliage(
    windPhase: Float,
    foliageColor: Color,
    highlightColor: Color
) {
    val swayDeg = sin(windPhase) * 3.8f
    val w = size.width
    val h = size.height

    // Top-left overhanging bamboo leaves
    val leftLeaves = listOf(
        Triple(Offset(-12f, -8f), 115f, 32f),
        Triple(Offset(28f, -14f), 96f, 58f),
        Triple(Offset(-16f, 38f), 102f, 14f)
    )
    for ((origin, length, baseAngle) in leftLeaves) {
        rotate(degrees = baseAngle + swayDeg, pivot = origin) {
            val leaf = Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo(origin.x + length * 0.52f, origin.y - length * 0.18f, origin.x + length, origin.y)
                quadraticTo(origin.x + length * 0.52f, origin.y + length * 0.18f, origin.x, origin.y)
                close()
            }
            drawPath(leaf, color = foliageColor.copy(alpha = 0.34f))
            drawPath(leaf, color = highlightColor)
        }
    }

    // Top-right overhanging bamboo leaves
    val rightLeaves = listOf(
        Triple(Offset(w + 12f, -6f), 118f, 146f),
        Triple(Offset(w - 24f, -14f), 94f, 122f),
        Triple(Offset(w + 14f, 44f), 98f, 162f)
    )
    for ((origin, length, baseAngle) in rightLeaves) {
        rotate(degrees = baseAngle - swayDeg * 0.9f, pivot = origin) {
            val leaf = Path().apply {
                moveTo(origin.x, origin.y)
                quadraticTo(origin.x + length * 0.52f, origin.y - length * 0.17f, origin.x + length, origin.y)
                quadraticTo(origin.x + length * 0.52f, origin.y + length * 0.17f, origin.x, origin.y)
                close()
            }
            drawPath(leaf, color = foliageColor.copy(alpha = 0.30f))
        }
    }

    // Bottom corner soft fern silhouettes
    val bottomFernL = Offset(-10f, h + 10f)
    rotate(degrees = -42f + swayDeg * 0.7f, pivot = bottomFernL) {
        val leaf = Path().apply {
            moveTo(bottomFernL.x, bottomFernL.y)
            quadraticTo(bottomFernL.x + 70f, bottomFernL.y - 24f, bottomFernL.x + 135f, bottomFernL.y)
            quadraticTo(bottomFernL.x + 70f, bottomFernL.y + 24f, bottomFernL.x, bottomFernL.y)
            close()
        }
        drawPath(leaf, color = foliageColor.copy(alpha = 0.26f))
    }
}
