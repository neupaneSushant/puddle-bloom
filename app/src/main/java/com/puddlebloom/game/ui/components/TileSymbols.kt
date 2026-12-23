package com.puddlebloom.game.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a plump, glossy 3D rounded-square jelly cushion tile matching the reference graphics:
 * - Red = Droplet, Yellow = Sun, Green = Leaf, Blue = Star, Purple = Moon.
 * - [isBloomed] adds a luminous warm cream-gold outer aura and richer glossy sheen while
 *   keeping the tile's original colour!
 */
fun DrawScope.drawGlossyJellyTile(
    tileColor: TileColor,
    swatch: PuddlePalette.JellySwatch,
    left: Float,
    top: Float,
    side: Float,
    isBloomed: Boolean,
    isHinted: Boolean = false,
    isPreviewed: Boolean = false,
    highContrastSymbol: Boolean = false,
    pulse: Float = 0.5f
) {
    val corner = side * 0.24f
    val cr = CornerRadius(corner, corner)
    val lipH = (side * 0.095f).coerceIn(2.2f, 6.5f)
    val faceH = side - lipH

    // 1. Soft drop shadow in the ivory tray socket
    drawRoundRect(
        color = Color(0x38593512),
        topLeft = Offset(left + 1f, top + lipH + 2f),
        size = Size(side, faceH),
        cornerRadius = cr
    )

    // 2. Luminous outer glow aura for bloomed territory / hinted / previewed tiles
    if (isBloomed || isHinted || isPreviewed) {
        val glowColor = when {
            isHinted -> Color(0xFFFFF36B).copy(alpha = 0.75f + 0.25f * pulse)
            isPreviewed -> Color.White.copy(alpha = 0.85f)
            else -> Color.White.copy(alpha = 0.72f + 0.16f * pulse)
        }
        val expand = side * if (isHinted) 0.075f else 0.055f
        drawRoundRect(
            color = glowColor,
            topLeft = Offset(left - expand, top - expand),
            size = Size(side + expand * 2f, side + expand * 2f),
            cornerRadius = CornerRadius(corner + expand, corner + expand)
        )
    }

    // 3. Thick 3D darker jelly bottom bevel lip
    drawRoundRect(
        color = swatch.jellyLip,
        topLeft = Offset(left, top + lipH),
        size = Size(side, faceH),
        cornerRadius = cr
    )

    // 4. Main plump jelly cushion gradient body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                swatch.jellyTop,
                swatch.jellyMid,
                swatch.jellyBottom
            ),
            startY = top,
            endY = top + faceH
        ),
        topLeft = Offset(left, top),
        size = Size(side, faceH),
        cornerRadius = cr
    )

    // 5. Crisp inner rim outline
    drawRoundRect(
        color = if (isBloomed) Color.White.copy(alpha = 0.70f) else swatch.jellyTop.copy(alpha = 0.55f),
        topLeft = Offset(left + 0.8f, top + 0.8f),
        size = Size(side - 1.6f, faceH - 1.6f),
        cornerRadius = cr,
        style = Stroke(width = if (isBloomed) 2.0f else 1.2f)
    )

    // 6. Signature glossy candy top-half shine + specular oval glint
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isBloomed) 0.52f else 0.38f),
                Color.White.copy(alpha = 0.04f)
            ),
            startY = top + faceH * 0.05f,
            endY = top + faceH * 0.46f
        ),
        topLeft = Offset(left + side * 0.09f, top + faceH * 0.06f),
        size = Size(side * 0.82f, faceH * 0.38f),
        cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f)
    )

    // Tiny angled candy highlight pill at top-left
    rotate(degrees = -28f, pivot = Offset(left + side * 0.22f, top + faceH * 0.17f)) {
        drawOval(
            color = Color.White.copy(alpha = 0.62f),
            topLeft = Offset(left + side * 0.15f, top + faceH * 0.12f),
            size = Size(side * 0.15f, faceH * 0.08f)
        )
    }

    // 7. Sculpted 3D embossed symbol inside the jelly cushion
    val symCenter = Offset(left + side * 0.5f, top + faceH * 0.53f)
    val symRadius = side * 0.27f

    // Recessed darker jelly shadow offset slightly down
    drawEmbossedTileSymbol(
        tileColor = tileColor,
        center = Offset(symCenter.x, symCenter.y + side * 0.028f),
        radius = symRadius,
        fillColor = swatch.symbolRecessedStroke,
        strokeColor = swatch.symbolRecessedStroke
    )

    // Raised bright 3D symbol face
    val mainSymFill = if (highContrastSymbol) Color.White else swatch.symbolFillLight
    drawEmbossedTileSymbol(
        tileColor = tileColor,
        center = symCenter,
        radius = symRadius,
        fillColor = mainSymFill,
        strokeColor = swatch.symbolRecessedStroke
    )
}

/**
 * Draws the 5 bespoke symbols (Droplet, Sun, Leaf, Star, Moon) with chunky rounded 3D contours.
 */
fun DrawScope.drawEmbossedTileSymbol(
    tileColor: TileColor,
    center: Offset,
    radius: Float,
    fillColor: Color,
    strokeColor: Color
) {
    when (tileColor) {
        TileColor.RED_DROPLET -> drawPlumpDroplet(center, radius, fillColor, strokeColor)
        TileColor.YELLOW_SUN -> drawPlumpSun(center, radius, fillColor, strokeColor)
        TileColor.GREEN_LEAF -> drawPlumpLeaf(center, radius, fillColor, strokeColor)
        TileColor.BLUE_STAR -> drawPlumpRoundedStar(center, radius, fillColor, strokeColor)
        TileColor.PURPLE_MOON -> drawPlumpMoon(center, radius, fillColor, strokeColor)
    }
}

/**
 * Compatibility helper for simple flat symbol rendering.
 */
fun DrawScope.drawTileSymbol(
    tileColor: TileColor,
    center: Offset,
    radius: Float,
    color: Color,
    alpha: Float = 1f
) {
    val c = color.copy(alpha = color.alpha * alpha)
    drawEmbossedTileSymbol(tileColor, center, radius, c, c.copy(alpha = c.alpha * 0.5f))
}

private fun DrawScope.drawPlumpDroplet(center: Offset, r: Float, fill: Color, rim: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r * 1.02f)
        cubicTo(
            center.x + r * 0.68f, center.y - r * 0.18f,
            center.x + r * 0.84f, center.y + r * 0.34f,
            center.x + r * 0.68f, center.y + r * 0.66f
        )
        cubicTo(
            center.x + r * 0.48f, center.y + r * 1.04f,
            center.x - r * 0.48f, center.y + r * 1.04f,
            center.x - r * 0.68f, center.y + r * 0.66f
        )
        cubicTo(
            center.x - r * 0.84f, center.y + r * 0.34f,
            center.x - r * 0.68f, center.y - r * 0.18f,
            center.x, center.y - r * 1.02f
        )
        close()
    }
    drawPath(path, color = fill)
    drawPath(path, color = rim.copy(alpha = 0.45f), style = Stroke(width = (r * 0.10f).coerceAtLeast(1.1f), join = StrokeJoin.Round))
    // Cute curved left highlight glint inside droplet
    val glint = Path().apply {
        moveTo(center.x - r * 0.30f, center.y + r * 0.12f)
        quadraticTo(center.x - r * 0.46f, center.y + r * 0.42f, center.x - r * 0.24f, center.y + r * 0.64f)
    }
    drawPath(
        path = glint,
        color = Color.White.copy(alpha = 0.55f),
        style = Stroke(width = (r * 0.14f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawPlumpSun(center: Offset, r: Float, fill: Color, rim: Color) {
    // 8 plump triangular/petal sun rays around central sun disc
    val rayCount = 8
    for (i in 0 until rayCount) {
        rotate(degrees = i * 45f, pivot = center) {
            val ray = Path().apply {
                moveTo(center.x - r * 0.18f, center.y - r * 0.62f)
                quadraticTo(center.x, center.y - r * 1.12f, center.x + r * 0.18f, center.y - r * 0.62f)
                close()
            }
            drawPath(ray, color = fill)
            drawPath(ray, color = rim.copy(alpha = 0.4f), style = Stroke(width = 1f, join = StrokeJoin.Round))
        }
    }
    drawCircle(color = fill, radius = r * 0.52f, center = center)
    drawCircle(
        color = rim.copy(alpha = 0.48f),
        radius = r * 0.52f,
        center = center,
        style = Stroke(width = (r * 0.10f).coerceAtLeast(1.1f))
    )
}

private fun DrawScope.drawPlumpLeaf(center: Offset, r: Float, fill: Color, rim: Color) {
    val path = Path().apply {
        moveTo(center.x - r * 0.76f, center.y + r * 0.74f)
        cubicTo(
            center.x - r * 0.88f, center.y - r * 0.42f,
            center.x + r * 0.08f, center.y - r * 0.94f,
            center.x + r * 0.84f, center.y - r * 0.80f
        )
        cubicTo(
            center.x + r * 0.92f, center.y - r * 0.06f,
            center.x + r * 0.42f, center.y + r * 0.88f,
            center.x - r * 0.76f, center.y + r * 0.74f
        )
        close()
    }
    drawPath(path, color = fill)
    drawPath(path, color = rim.copy(alpha = 0.48f), style = Stroke(width = (r * 0.10f).coerceAtLeast(1.1f), join = StrokeJoin.Round))
    // Curved center leaf midrib vein
    val vein = Path().apply {
        moveTo(center.x - r * 0.62f, center.y + r * 0.62f)
        quadraticTo(center.x - r * 0.06f, center.y + r * 0.08f, center.x + r * 0.50f, center.y - r * 0.48f)
    }
    drawPath(
        path = vein,
        color = rim.copy(alpha = 0.55f),
        style = Stroke(width = (r * 0.13f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawPlumpRoundedStar(center: Offset, r: Float, fill: Color, rim: Color) {
    val path = buildPlumpStarPath(center, outerR = r * 1.04f, innerR = r * 0.54f)
    drawPath(path, color = fill)
    drawPath(
        path = path,
        color = rim.copy(alpha = 0.48f),
        style = Stroke(width = (r * 0.11f).coerceAtLeast(1.1f), join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawPlumpMoon(center: Offset, r: Float, fill: Color, rim: Color) {
    val path = Path().apply {
        moveTo(center.x + r * 0.30f, center.y - r * 0.88f)
        cubicTo(
            center.x - r * 0.94f, center.y - r * 0.82f,
            center.x - r * 0.94f, center.y + r * 0.82f,
            center.x + r * 0.30f, center.y + r * 0.88f
        )
        cubicTo(
            center.x + r * 0.64f, center.y + r * 0.82f,
            center.x + r * 0.80f, center.y + r * 0.60f,
            center.x + r * 0.76f, center.y + r * 0.50f
        )
        cubicTo(
            center.x - r * 0.05f, center.y + r * 0.50f,
            center.x - r * 0.05f, center.y - r * 0.50f,
            center.x + r * 0.76f, center.y - r * 0.50f
        )
        cubicTo(
            center.x + r * 0.80f, center.y - r * 0.60f,
            center.x + r * 0.64f, center.y - r * 0.82f,
            center.x + r * 0.30f, center.y - r * 0.88f
        )
        close()
    }
    drawPath(path, color = fill)
    drawPath(path, color = rim.copy(alpha = 0.48f), style = Stroke(width = (r * 0.10f).coerceAtLeast(1.1f), join = StrokeJoin.Round))
}

/**
 * Builds a plump, friendly rounded-tip 5-point cartoon star path (like Royal Match / Supercell stars).
 */
fun buildPlumpStarPath(center: Offset, outerR: Float, innerR: Float): Path {
    val pts = Array(10) { i ->
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val rad = if (i % 2 == 0) outerR else innerR
        Offset(
            center.x + (cos(angle) * rad).toFloat(),
            center.y + (sin(angle) * rad).toFloat()
        )
    }
    val path = Path()
    for (i in 0 until 10) {
        val prev = pts[(i + 9) % 10]
        val curr = pts[i]
        val next = pts[(i + 1) % 10]
        val p1 = Offset(curr.x + (prev.x - curr.x) * 0.22f, curr.y + (prev.y - curr.y) * 0.22f)
        val p2 = Offset(curr.x + (next.x - curr.x) * 0.22f, curr.y + (next.y - curr.y) * 0.22f)
        if (i == 0) path.moveTo(p1.x, p1.y) else path.lineTo(p1.x, p1.y)
        path.quadraticTo(curr.x, curr.y, p2.x, p2.y)
    }
    path.close()
    return path
}

/**
 * Draws a plump glossy 3D Golden Star (used in HUD, Win Popup, and Level Map).
 */
fun DrawScope.drawGlossy3DStar(
    center: Offset,
    radius: Float,
    earned: Boolean
) {
    if (!earned) {
        val emptyPath = buildPlumpStarPath(center, radius, radius * 0.54f)
        drawPath(emptyPath, color = Color(0x408C5E2A))
        drawPath(
            path = emptyPath,
            color = Color(0x75A6753F),
            style = Stroke(width = (radius * 0.12f).coerceAtLeast(1.4f), join = StrokeJoin.Round)
        )
        return
    }

    // Drop shadow
    val shadowPath = buildPlumpStarPath(Offset(center.x, center.y + radius * 0.12f), radius, radius * 0.54f)
    drawPath(shadowPath, color = Color(0x556E3B00))

    val starPath = buildPlumpStarPath(center, radius, radius * 0.54f)
    drawPath(
        path = starPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                PuddlePalette.StarGoldTop,
                PuddlePalette.StarGoldMid,
                PuddlePalette.StarGoldBottom
            ),
            startY = center.y - radius,
            endY = center.y + radius
        )
    )
    drawPath(
        path = starPath,
        color = PuddlePalette.StarGoldOutline,
        style = Stroke(width = (radius * 0.13f).coerceAtLeast(1.6f), join = StrokeJoin.Round)
    )

    // Inner creamy shine star
    val innerShine = buildPlumpStarPath(
        Offset(center.x, center.y - radius * 0.06f),
        radius * 0.62f,
        radius * 0.34f
    )
    drawPath(
        path = innerShine,
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
            startY = center.y - radius * 0.7f,
            endY = center.y + radius * 0.2f
        )
    )
}

/**
 * Draws the adorable Sad Blue Raindrop Mascot from the "Out of Drops!" panel
 * (glossy 3D blue teardrop body, little green leaf sprout on top, worried eyebrows,
 * big shiny eyes with white catchlights, and cute sad frown).
 */
fun DrawScope.drawSadRaindropMascot(
    center: Offset,
    radius: Float
) {
    // Ground contact shadow
    drawOval(
        color = Color(0x44120A2A),
        topLeft = Offset(center.x - radius * 0.75f, center.y + radius * 0.78f),
        size = Size(radius * 1.5f, radius * 0.34f)
    )

    // Cute green leaf sprout curling off top-left of head
    val leafOrigin = Offset(center.x - radius * 0.12f, center.y - radius * 0.96f)
    val leafPath = Path().apply {
        moveTo(leafOrigin.x, leafOrigin.y)
        cubicTo(
            leafOrigin.x - radius * 0.65f, leafOrigin.y - radius * 0.35f,
            leafOrigin.x - radius * 0.78f, leafOrigin.y + radius * 0.18f,
            leafOrigin.x - radius * 0.15f, leafOrigin.y + radius * 0.12f
        )
        close()
    }
    drawPath(leafPath, color = Color(0xFF5CE036))
    drawPath(leafPath, color = Color(0xFF1F7A0A), style = Stroke(width = 2.4f, join = StrokeJoin.Round))

    // Plump 3D Blue Teardrop Body
    val bodyPath = Path().apply {
        moveTo(center.x, center.y - radius * 1.08f)
        cubicTo(
            center.x + radius * 0.76f, center.y - radius * 0.22f,
            center.x + radius * 0.96f, center.y + radius * 0.36f,
            center.x + radius * 0.76f, center.y + radius * 0.72f
        )
        cubicTo(
            center.x + radius * 0.50f, center.y + radius * 1.04f,
            center.x - radius * 0.50f, center.y + radius * 1.04f,
            center.x - radius * 0.76f, center.y + radius * 0.72f
        )
        cubicTo(
            center.x - radius * 0.96f, center.y + radius * 0.36f,
            center.x - radius * 0.76f, center.y - radius * 0.22f,
            center.x, center.y - radius * 1.08f
        )
        close()
    }
    drawPath(
        path = bodyPath,
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF8CD9FF),
                Color(0xFF339CFF),
                Color(0xFF1360C4)
            ),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.15f),
            radius = radius * 1.35f
        )
    )
    drawPath(
        path = bodyPath,
        color = Color(0xFF0A3A82),
        style = Stroke(width = 3.2f, join = StrokeJoin.Round)
    )

    // Glossy left water shine
    rotate(degrees = -18f, pivot = Offset(center.x - radius * 0.42f, center.y - radius * 0.12f)) {
        drawOval(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = Offset(center.x - radius * 0.52f, center.y - radius * 0.30f),
            size = Size(radius * 0.22f, radius * 0.42f)
        )
    }

    // Big glossy cartoon eyes
    val eyeY = center.y + radius * 0.18f
    val leftEye = Offset(center.x - radius * 0.26f, eyeY)
    val rightEye = Offset(center.x + radius * 0.26f, eyeY)
    val eyeR = radius * 0.135f

    for (eye in listOf(leftEye, rightEye)) {
        drawCircle(color = Color(0xFF14224A), radius = eyeR, center = eye)
        drawCircle(
            color = Color.White,
            radius = eyeR * 0.38f,
            center = Offset(eye.x - eyeR * 0.28f, eye.y - eyeR * 0.28f)
        )
    }

    // Worried upward-slanted eyebrows
    drawLine(
        color = Color(0xFF14224A),
        start = Offset(leftEye.x - eyeR * 1.1f, leftEye.y - eyeR * 1.25f),
        end = Offset(leftEye.x + eyeR * 0.7f, leftEye.y - eyeR * 1.75f),
        strokeWidth = (radius * 0.07f).coerceAtLeast(2.2f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF14224A),
        start = Offset(rightEye.x - eyeR * 0.7f, rightEye.y - eyeR * 1.75f),
        end = Offset(rightEye.x + eyeR * 1.1f, rightEye.y - eyeR * 1.25f),
        strokeWidth = (radius * 0.07f).coerceAtLeast(2.2f),
        cap = StrokeCap.Round
    )

    // Rosy cheeks
    drawOval(
        color = Color(0x55FF6B9D),
        topLeft = Offset(leftEye.x - eyeR * 1.4f, eyeY + eyeR * 0.85f),
        size = Size(eyeR * 1.5f, eyeR * 0.85f)
    )
    drawOval(
        color = Color(0x55FF6B9D),
        topLeft = Offset(rightEye.x - eyeR * 0.1f, eyeY + eyeR * 0.85f),
        size = Size(eyeR * 1.5f, eyeR * 0.85f)
    )

    // Cute sad curved frown
    val frown = Path().apply {
        moveTo(center.x - radius * 0.17f, center.y + radius * 0.52f)
        quadraticTo(
            center.x, center.y + radius * 0.36f,
            center.x + radius * 0.17f, center.y + radius * 0.52f
        )
    }
    drawPath(
        path = frown,
        color = Color(0xFF14224A),
        style = Stroke(width = (radius * 0.075f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
    )
}

/**
 * Draws the cute cartoon white-gloved tutorial pointer hand from the Gameplay panel.
 */
fun DrawScope.drawCartoonPointerHand(
    tipPosition: Offset,
    sizePx: Float
) {
    val s = sizePx
    rotate(degrees = -22f, pivot = tipPosition) {
        val handPath = Path().apply {
            // Index fingertip at tipPosition
            moveTo(tipPosition.x - s * 0.13f, tipPosition.y + s * 0.42f)
            lineTo(tipPosition.x - s * 0.13f, tipPosition.y + s * 0.08f)
            quadraticTo(tipPosition.x, tipPosition.y - s * 0.06f, tipPosition.x + s * 0.13f, tipPosition.y + s * 0.08f)
            lineTo(tipPosition.x + s * 0.13f, tipPosition.y + s * 0.34f)
            // Curled middle/ring/pinky knuckles
            quadraticTo(tipPosition.x + s * 0.36f, tipPosition.y + s * 0.28f, tipPosition.x + s * 0.42f, tipPosition.y + s * 0.46f)
            quadraticTo(tipPosition.x + s * 0.54f, tipPosition.y + s * 0.56f, tipPosition.x + s * 0.46f, tipPosition.y + s * 0.78f)
            // Rounded palm down to wrist cuff
            quadraticTo(tipPosition.x + s * 0.38f, tipPosition.y + s * 0.98f, tipPosition.x + s * 0.04f, tipPosition.y + s * 0.98f)
            quadraticTo(tipPosition.x - s * 0.28f, tipPosition.y + s * 0.96f, tipPosition.x - s * 0.34f, tipPosition.y + s * 0.68f)
            // Thumb tucked out left
            quadraticTo(tipPosition.x - s * 0.42f, tipPosition.y + s * 0.46f, tipPosition.x - s * 0.24f, tipPosition.y + s * 0.40f)
            close()
        }

        // Drop shadow
        drawCircle(
            color = Color(0x451F0F05),
            radius = s * 0.38f,
            center = Offset(tipPosition.x + s * 0.10f, tipPosition.y + s * 0.62f)
        )
        drawPath(
            path = handPath,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFEBDED5)),
                start = tipPosition,
                end = Offset(tipPosition.x + s * 0.3f, tipPosition.y + s)
            )
        )
        drawPath(
            path = handPath,
            color = Color(0xFF3B2418),
            style = Stroke(width = (s * 0.065f).coerceAtLeast(2.2f), join = StrokeJoin.Round)
        )
    }
}

/**
 * Draws a plump blooming pink cartoon lotus flower on two lime lily pads (used in Logo & Win Garland).
 */
fun DrawScope.drawCartoonPinkLotus(
    center: Offset,
    radius: Float
) {
    // Left & right green lily leaves
    val leftLeaf = Path().apply {
        moveTo(center.x, center.y + radius * 0.36f)
        cubicTo(
            center.x - radius * 1.25f, center.y + radius * 0.62f,
            center.x - radius * 1.38f, center.y - radius * 0.16f,
            center.x - radius * 0.42f, center.y + radius * 0.04f
        )
        close()
    }
    val rightLeaf = Path().apply {
        moveTo(center.x, center.y + radius * 0.36f)
        cubicTo(
            center.x + radius * 1.25f, center.y + radius * 0.62f,
            center.x + radius * 1.38f, center.y - radius * 0.16f,
            center.x + radius * 0.42f, center.y + radius * 0.04f
        )
        close()
    }
    drawPath(leftLeaf, color = Color(0xFF45C722))
    drawPath(leftLeaf, color = Color(0xFF1F730A), style = Stroke(width = 2.2f, join = StrokeJoin.Round))
    drawPath(rightLeaf, color = Color(0xFF5CE032))
    drawPath(rightLeaf, color = Color(0xFF1F730A), style = Stroke(width = 2.2f, join = StrokeJoin.Round))

    // 5 layered pink lotus petals
    val angles = listOf(-46f, 46f, -22f, 22f, 0f)
    val colors = listOf(
        Color(0xFFF55897),
        Color(0xFFF55897),
        Color(0xFFFF7EB3),
        Color(0xFFFF7EB3),
        Color(0xFFFFA6CC)
    )
    for (i in angles.indices) {
        rotate(degrees = angles[i], pivot = Offset(center.x, center.y + radius * 0.32f)) {
            val petal = Path().apply {
                moveTo(center.x, center.y + radius * 0.32f)
                cubicTo(
                    center.x - radius * 0.36f, center.y + radius * 0.02f,
                    center.x - radius * 0.30f, center.y - radius * 0.62f,
                    center.x, center.y - radius * 0.88f
                )
                cubicTo(
                    center.x + radius * 0.30f, center.y - radius * 0.62f,
                    center.x + radius * 0.36f, center.y + radius * 0.02f,
                    center.x, center.y + radius * 0.32f
                )
                close()
            }
            drawPath(
                path = petal,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFD6E8), colors[i], Color(0xFFD93678)),
                    startY = center.y - radius * 0.9f,
                    endY = center.y + radius * 0.32f
                )
            )
            drawPath(
                path = petal,
                color = Color(0xFFA81D58),
                style = Stroke(width = 1.8f, join = StrokeJoin.Round)
            )
        }
    }
}
