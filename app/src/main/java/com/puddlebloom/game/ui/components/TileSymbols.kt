package com.puddlebloom.game.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a multi-layered botanical blossom that unfurls petal-by-petal ([unfurl] in 0f..1f),
 * gently sways on the water ([swayRad]), and cradles its colour-blind emblem at the heart.
 *
 * Each of the 5 colours has its own distinct botanical species silhouette:
 * - AZURE_DROPLET: 8-petal Water Lotus
 * - MARIGOLD_SUN:  10-petal Calendula Sun-Marigold
 * - EMERALD_LEAF:  4-lobe Jade Clover / Ginkgo Rosette
 * - SAKURA_STAR:   5-petal Notched Japanese Sakura Blossom
 * - WISTERIA_MOON: 6-petal Tapered Night-Iris / Bellflower
 */
fun DrawScope.drawBloomingFlower(
    tileColor: TileColor,
    swatch: PuddlePalette.TileSwatch,
    center: Offset,
    maxRadius: Float,
    unfurl: Float,
    swayAngleDeg: Float,
    highContrastSymbol: Boolean = false
) {
    val u = unfurl.coerceIn(0f, 1.25f)
    if (u <= 0.01f) return

    val r = maxRadius * u

    // Soft floating shadow cast onto the water bed below the flower
    drawCircle(
        color = Color(0x38041210),
        radius = r * 0.96f,
        center = Offset(center.x + r * 0.06f, center.y + r * 0.11f)
    )

    // Subtle floating lily-leaf cushion beneath larger blooms
    drawCircle(
        color = Color(0x331D5E4A),
        radius = r * 0.92f,
        center = center
    )

    withTransform({
        rotate(degrees = swayAngleDeg, pivot = center)
    }) {
        when (tileColor) {
            TileColor.AZURE_DROPLET -> drawLotusPetals(center, r, swatch)
            TileColor.MARIGOLD_SUN -> drawMarigoldPetals(center, r, swatch)
            TileColor.EMERALD_LEAF -> drawCloverRosette(center, r, swatch)
            TileColor.SAKURA_STAR -> drawSakuraPetals(center, r, swatch)
            TileColor.WISTERIA_MOON -> drawIrisPetals(center, r, swatch)
        }
    }

    // Porcelain & Kintsugi-rimmed central medallion holding the colour-blind emblem
    val coreR = r * 0.44f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                swatch.petalDeep.copy(alpha = 0.95f),
                swatch.stoneLipShadow.copy(alpha = 0.92f)
            ),
            center = center,
            radius = coreR * 1.15f
        ),
        radius = coreR,
        center = center
    )
    drawCircle(
        color = if (highContrastSymbol) Color.White else PuddlePalette.KintsugiGoldBright.copy(alpha = 0.78f),
        radius = coreR,
        center = center,
        style = Stroke(width = (r * 0.055f).coerceAtLeast(1.1f))
    )

    // Crisp colour-blind accessibility symbol at the flower's heart
    drawTileSymbol(
        tileColor = tileColor,
        center = center,
        radius = coreR * if (highContrastSymbol) 0.72f else 0.65f,
        color = if (highContrastSymbol) Color.White else swatch.symbolOnBloom,
        alpha = 1f
    )
}

private fun DrawScope.drawLotusPetals(center: Offset, r: Float, swatch: PuddlePalette.TileSwatch) {
    // Outer ring of 4 pointed water-lotus petals
    for (i in 0 until 4) {
        rotate(degrees = i * 90f, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.36f, center.y - r * 0.34f,
                    center.x - r * 0.28f, center.y - r * 0.78f,
                    center.x, center.y - r * 1.02f
                )
                cubicTo(
                    center.x + r * 0.28f, center.y - r * 0.78f,
                    center.x + r * 0.36f, center.y - r * 0.34f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(swatch.petalHighlight, swatch.petalMain, swatch.petalDeep),
                    startY = center.y - r,
                    endY = center.y
                )
            )
        }
    }
    // Inner rotated ring of 4 luminous petals
    for (i in 0 until 4) {
        rotate(degrees = 45f + i * 90f, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.32f, center.y - r * 0.30f,
                    center.x - r * 0.24f, center.y - r * 0.72f,
                    center.x, center.y - r * 0.92f
                )
                cubicTo(
                    center.x + r * 0.24f, center.y - r * 0.72f,
                    center.x + r * 0.32f, center.y - r * 0.30f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f), swatch.petalHighlight, swatch.petalMain),
                    startY = center.y - r * 0.92f,
                    endY = center.y
                )
            )
        }
    }
}

private fun DrawScope.drawMarigoldPetals(center: Offset, r: Float, swatch: PuddlePalette.TileSwatch) {
    // 10 lush rounded calendula petals
    val count = 10
    for (i in 0 until count) {
        val isInner = i % 2 == 1
        val len = if (isInner) r * 0.92f else r * 1.0f
        rotate(degrees = i * (360f / count), pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.26f, center.y - len * 0.45f,
                    center.x - r * 0.24f, center.y - len * 0.98f,
                    center.x, center.y - len
                )
                cubicTo(
                    center.x + r * 0.24f, center.y - len * 0.98f,
                    center.x + r * 0.26f, center.y - len * 0.45f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = if (isInner) {
                        listOf(swatch.petalHighlight, swatch.petalMain)
                    } else {
                        listOf(swatch.petalMain, swatch.petalDeep)
                    },
                    startY = center.y - len,
                    endY = center.y
                )
            )
        }
    }
}

private fun DrawScope.drawCloverRosette(center: Offset, r: Float, swatch: PuddlePalette.TileSwatch) {
    // 4 heart-cleft botanical ginkgo/clover fronds + 4 small inner dew-leaves
    for (i in 0 until 4) {
        rotate(degrees = 45f + i * 90f, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.50f, center.y - r * 0.35f,
                    center.x - r * 0.48f, center.y - r * 0.96f,
                    center.x - r * 0.08f, center.y - r * 0.94f
                )
                lineTo(center.x, center.y - r * 0.80f)
                lineTo(center.x + r * 0.08f, center.y - r * 0.94f)
                cubicTo(
                    center.x + r * 0.48f, center.y - r * 0.96f,
                    center.x + r * 0.50f, center.y - r * 0.35f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(swatch.petalHighlight, swatch.petalMain, swatch.petalDeep),
                    startY = center.y - r,
                    endY = center.y
                )
            )
        }
    }
}

private fun DrawScope.drawSakuraPetals(center: Offset, r: Float, swatch: PuddlePalette.TileSwatch) {
    // Authentic 5-petal Japanese cherry blossom with notched tips
    for (i in 0 until 5) {
        rotate(degrees = i * 72f, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.42f, center.y - r * 0.32f,
                    center.x - r * 0.38f, center.y - r * 0.94f,
                    center.x - r * 0.09f, center.y - r * 1.00f
                )
                // Signature Sakura V-notch at tip
                lineTo(center.x, center.y - r * 0.86f)
                lineTo(center.x + r * 0.09f, center.y - r * 1.00f)
                cubicTo(
                    center.x + r * 0.38f, center.y - r * 0.94f,
                    center.x + r * 0.42f, center.y - r * 0.32f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(swatch.petalHighlight, swatch.petalMain, swatch.petalDeep),
                    startY = center.y - r,
                    endY = center.y
                )
            )
        }
    }
}

private fun DrawScope.drawIrisPetals(center: Offset, r: Float, swatch: PuddlePalette.TileSwatch) {
    // 6 graceful tapered night-iris petals
    for (i in 0 until 6) {
        val inner = i % 2 == 1
        val tip = if (inner) r * 0.92f else r * 1.02f
        rotate(degrees = i * 60f, pivot = center) {
            val path = Path().apply {
                moveTo(center.x, center.y)
                cubicTo(
                    center.x - r * 0.30f, center.y - tip * 0.40f,
                    center.x - r * 0.20f, center.y - tip * 0.82f,
                    center.x, center.y - tip
                )
                cubicTo(
                    center.x + r * 0.20f, center.y - tip * 0.82f,
                    center.x + r * 0.30f, center.y - tip * 0.40f,
                    center.x, center.y
                )
                close()
            }
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = if (inner) {
                        listOf(Color.White.copy(alpha = 0.88f), swatch.petalHighlight, swatch.petalMain)
                    } else {
                        listOf(swatch.petalHighlight, swatch.petalMain, swatch.petalDeep)
                    },
                    startY = center.y - tip,
                    endY = center.y
                )
            )
        }
    }
}

/**
 * Draws a graceful top-down watercolor Koi fish silhouette gliding smoothly beneath the water
 * with an oscillating sine-wave tail.
 */
fun DrawScope.drawSwimmingKoi(
    center: Offset,
    headingDeg: Float,
    bodyLength: Float,
    swimPhase: Float,
    bodyColor: Color,
    alpha: Float = 0.55f
) {
    val tailWag = sin(swimPhase) * bodyLength * 0.16f
    val finFlutter = sin(swimPhase * 1.3f) * bodyLength * 0.05f

    withTransform({
        rotate(degrees = headingDeg, pivot = center)
    }) {
        val headX = center.x + bodyLength * 0.45f
        val tailX = center.x - bodyLength * 0.55f
        val cy = center.y

        // Pectoral fins
        val leftFin = Path().apply {
            moveTo(center.x + bodyLength * 0.15f, cy - bodyLength * 0.10f)
            quadraticTo(
                center.x + bodyLength * 0.02f, cy - bodyLength * 0.34f - finFlutter,
                center.x - bodyLength * 0.12f, cy - bodyLength * 0.14f
            )
            close()
        }
        val rightFin = Path().apply {
            moveTo(center.x + bodyLength * 0.15f, cy + bodyLength * 0.10f)
            quadraticTo(
                center.x + bodyLength * 0.02f, cy + bodyLength * 0.34f + finFlutter,
                center.x - bodyLength * 0.12f, cy + bodyLength * 0.14f
            )
            close()
        }
        drawPath(leftFin, color = Color.White.copy(alpha = alpha * 0.55f))
        drawPath(rightFin, color = Color.White.copy(alpha = alpha * 0.55f))

        // Flowing bifurcated tail fin
        val tailPath = Path().apply {
            moveTo(center.x - bodyLength * 0.32f, cy + tailWag * 0.35f)
            quadraticTo(
                tailX, cy - bodyLength * 0.20f + tailWag,
                tailX - bodyLength * 0.14f, cy - bodyLength * 0.12f + tailWag * 1.15f
            )
            lineTo(tailX + bodyLength * 0.04f, cy + tailWag * 0.9f)
            lineTo(tailX - bodyLength * 0.14f, cy + bodyLength * 0.12f + tailWag * 1.15f)
            quadraticTo(
                tailX, cy + bodyLength * 0.20f + tailWag,
                center.x - bodyLength * 0.32f, cy + tailWag * 0.35f
            )
            close()
        }
        drawPath(tailPath, color = bodyColor.copy(alpha = alpha * 0.72f))

        // Teardrop koi body
        val bodyPath = Path().apply {
            moveTo(headX, cy)
            cubicTo(
                headX - bodyLength * 0.08f, cy - bodyLength * 0.21f,
                center.x - bodyLength * 0.12f, cy - bodyLength * 0.16f + tailWag * 0.15f,
                center.x - bodyLength * 0.36f, cy + tailWag * 0.38f
            )
            cubicTo(
                center.x - bodyLength * 0.12f, cy + bodyLength * 0.16f + tailWag * 0.15f,
                headX - bodyLength * 0.08f, cy + bodyLength * 0.21f,
                headX, cy
            )
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha * 0.85f),
                    bodyColor.copy(alpha = alpha),
                    bodyColor.copy(alpha = alpha * 0.95f)
                ),
                startX = tailX,
                endX = headX
            )
        )
    }
}

/**
 * Draws a floating notched botanical lily pad with subtle radial leaf veins.
 */
fun DrawScope.drawLilyPad(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    padColor: Color,
    veinColor: Color,
    alpha: Float = 1f
) {
    withTransform({
        rotate(degrees = rotationDeg, pivot = center)
    }) {
        // Soft water shadow
        drawCircle(
            color = Color(0x3003110F),
            radius = radius * 1.03f,
            center = Offset(center.x + 2f, center.y + 4f)
        )
        val path = Path().apply {
            moveTo(center.x, center.y)
            val startAngle = 0.22
            val sweepSteps = 26
            val totalAngle = 2.0 * PI - 0.44
            for (i in 0..sweepSteps) {
                val a = startAngle + (totalAngle * i / sweepSteps)
                lineTo(
                    center.x + (cos(a) * radius).toFloat(),
                    center.y + (sin(a) * radius).toFloat()
                )
            }
            close()
        }
        drawPath(path, color = padColor.copy(alpha = alpha))

        // Subtle radial botanical veins
        for (i in 1..5) {
            val a = 0.6 + i * 0.85
            drawLine(
                color = veinColor.copy(alpha = alpha * 0.35f),
                start = center,
                end = Offset(
                    center.x + (cos(a) * radius * 0.78f).toFloat(),
                    center.y + (sin(a) * radius * 0.78f).toFloat()
                ),
                strokeWidth = 1.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws bespoke, high-contrast botanical symbols for colour-blind accessibility:
 * - Droplet (Azure)
 * - Sun (Marigold)
 * - Leaf (Emerald)
 * - Star (Sakura)
 * - Moon (Wisteria)
 */
fun DrawScope.drawTileSymbol(
    tileColor: TileColor,
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    val drawColor = color.copy(alpha = color.alpha * alpha)
    when (tileColor) {
        TileColor.AZURE_DROPLET -> drawDropletSymbol(center, radius, drawColor)
        TileColor.MARIGOLD_SUN -> drawSunSymbol(center, radius, drawColor)
        TileColor.EMERALD_LEAF -> drawLeafSymbol(center, radius, drawColor)
        TileColor.SAKURA_STAR -> drawStarSymbol(center, radius, drawColor)
        TileColor.WISTERIA_MOON -> drawMoonSymbol(center, radius, drawColor)
    }
}

private fun DrawScope.drawDropletSymbol(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r * 1.02f)
        cubicTo(
            center.x + r * 0.72f, center.y - r * 0.15f,
            center.x + r * 0.85f, center.y + r * 0.35f,
            center.x + r * 0.70f, center.y + r * 0.65f
        )
        cubicTo(
            center.x + r * 0.52f, center.y + r * 1.02f,
            center.x - r * 0.52f, center.y + r * 1.02f,
            center.x - r * 0.70f, center.y + r * 0.65f
        )
        cubicTo(
            center.x - r * 0.85f, center.y + r * 0.35f,
            center.x - r * 0.72f, center.y - r * 0.15f,
            center.x, center.y - r * 1.02f
        )
        close()
    }
    drawPath(path = path, color = color)
}

private fun DrawScope.drawSunSymbol(center: Offset, r: Float, color: Color) {
    drawCircle(color = color, radius = r * 0.48f, center = center)
    val rayStroke = (r * 0.19f).coerceAtLeast(1.5f)
    val inner = r * 0.68f
    val outer = r * 1.02f
    for (i in 0 until 8) {
        val angle = i * (PI / 4.0)
        val dx = cos(angle).toFloat()
        val dy = sin(angle).toFloat()
        drawLine(
            color = color,
            start = Offset(center.x + dx * inner, center.y + dy * inner),
            end = Offset(center.x + dx * outer, center.y + dy * outer),
            strokeWidth = rayStroke,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLeafSymbol(center: Offset, r: Float, color: Color) {
    val leafPath = Path().apply {
        moveTo(center.x - r * 0.72f, center.y + r * 0.72f)
        cubicTo(
            center.x - r * 0.85f, center.y - r * 0.45f,
            center.x + r * 0.10f, center.y - r * 0.92f,
            center.x + r * 0.82f, center.y - r * 0.82f
        )
        cubicTo(
            center.x + r * 0.92f, center.y - r * 0.10f,
            center.x + r * 0.45f, center.y + r * 0.85f,
            center.x - r * 0.72f, center.y + r * 0.72f
        )
        close()
    }
    drawPath(path = leafPath, color = color)

    drawLine(
        color = Color(0x66081A15),
        start = Offset(center.x - r * 0.54f, center.y + r * 0.54f),
        end = Offset(center.x + r * 0.42f, center.y - r * 0.42f),
        strokeWidth = (r * 0.15f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawStarSymbol(center: Offset, r: Float, color: Color) {
    val points = 5
    val outerR = r * 1.05f
    val innerR = r * 0.46f
    val path = Path()
    for (i in 0 until points * 2) {
        val angle = -PI / 2.0 + i * (PI / points)
        val rad = if (i % 2 == 0) outerR else innerR
        val x = center.x + (cos(angle) * rad).toFloat()
        val y = center.y + (sin(angle) * rad).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.drawMoonSymbol(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x + r * 0.28f, center.y - r * 0.92f)
        cubicTo(
            center.x - r * 0.96f, center.y - r * 0.84f,
            center.x - r * 0.96f, center.y + r * 0.84f,
            center.x + r * 0.28f, center.y + r * 0.92f
        )
        cubicTo(
            center.x + r * 0.62f, center.y + r * 0.86f,
            center.x + r * 0.78f, center.y + r * 0.64f,
            center.x + r * 0.78f, center.y + r * 0.54f
        )
        cubicTo(
            center.x - r * 0.08f, center.y + r * 0.55f,
            center.x - r * 0.08f, center.y - r * 0.55f,
            center.x + r * 0.78f, center.y - r * 0.54f
        )
        cubicTo(
            center.x + r * 0.78f, center.y - r * 0.64f,
            center.x + r * 0.62f, center.y - r * 0.86f,
            center.x + r * 0.28f, center.y - r * 0.92f
        )
        close()
    }
    drawPath(path = path, color = color)

    drawCircle(
        color = color.copy(alpha = color.alpha * 0.88f),
        radius = r * 0.14f,
        center = Offset(center.x + r * 0.44f, center.y)
    )
}
