package com.puddlebloom.game.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.puddlebloom.game.engine.TileColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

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
    val rayStroke = (r * 0.19f).coerceAtLeast(1.6f)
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

    // Subtle dark vein line cut across leaf
    drawLine(
        color = Color(0x550B1C18),
        start = Offset(center.x - r * 0.56f, center.y + r * 0.56f),
        end = Offset(center.x + r * 0.45f, center.y - r * 0.45f),
        strokeWidth = (r * 0.15f).coerceAtLeast(1.3f),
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
    // Smooth crescent moon constructed via two cubic arcs (no BlendMode/SaveLayer needed)
    val path = Path().apply {
        // Start at top horn
        moveTo(center.x + r * 0.28f, center.y - r * 0.92f)
        // Outer convex left arc down to bottom horn
        cubicTo(
            center.x - r * 0.96f, center.y - r * 0.84f,
            center.x - r * 0.96f, center.y + r * 0.84f,
            center.x + r * 0.28f, center.y + r * 0.92f
        )
        // Slight wrap around bottom horn
        cubicTo(
            center.x + r * 0.62f, center.y + r * 0.86f,
            center.x + r * 0.78f, center.y + r * 0.64f,
            center.x + r * 0.78f, center.y + r * 0.54f
        )
        // Inner concave crescent bite curving back up to top horn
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

    // Tiny companion dewdrop star tucked inside the crescent
    drawCircle(
        color = color.copy(alpha = color.alpha * 0.85f),
        radius = r * 0.14f,
        center = Offset(center.x + r * 0.45f, center.y)
    )
}
