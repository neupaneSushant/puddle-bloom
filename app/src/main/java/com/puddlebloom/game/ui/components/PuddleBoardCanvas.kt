package com.puddlebloom.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The viral visual centerpiece of Puddle Bloom:
 * - Unbloomed tiles appear as velvety dormant rain pebbles with crisp botanical symbols.
 * - Bloomed tiles KEEP THEIR ORIGINAL COLOUR and transform into luminous glossy dewdrop glass,
 *   connected by soft organic bridges and ringed by a unified cream-gold water shoreline perimeter.
 * - Newly captured tiles pop outward in a staggered BFS ripple wave with expanding water rings
 *   and floating blossom sparkles.
 */
@Composable
fun PuddleBoardCanvas(
    session: GameSession,
    hintedColorId: Int?,
    comboBannerText: String?,
    modifier: Modifier = Modifier
) {
    val board = session.board
    val lastMove = session.lastMoveResult
    val moveSeq = session.moveSequenceId

    // Drive wave animation 0f -> 1f on every productive move
    val waveProgress = remember { Animatable(1f) }
    val maxWave = remember(moveSeq) {
        (lastMove?.waveDistances?.values?.maxOrNull() ?: 1).coerceAtLeast(1)
    }

    LaunchedEffect(moveSeq) {
        if (lastMove != null && !lastMove.isNoOp) {
            waveProgress.snapTo(0f)
            val totalDuration = (340 + maxWave * 52).coerceAtMost(900)
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = totalDuration, easing = LinearEasing)
            )
        } else {
            waveProgress.snapTo(1f)
        }
    }

    // Gentle living shimmer for hint highlights and water surface breathing
    val infinite = rememberInfiniteTransition(label = "boardPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Tiles that would be captured if player taps the currently hinted colour
    val hintedTiles = remember(session.bloomed, hintedColorId, board) {
        if (hintedColorId != null) {
            board.applyMove(session.bloomed, hintedColorId).newlyCaptured
        } else {
            emptySet()
        }
    }

    val containerShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .shadow(
                elevation = 22.dp,
                shape = containerShape,
                ambientColor = Color(0xFF040A12),
                spotColor = Color(0xFF02070E)
            )
            .clip(containerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xEE0D1F30),
                        Color(0xF5091522)
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x66A8E4FF),
                        Color(0x22FFFFFF),
                        Color(0x55FFD275)
                    )
                ),
                shape = containerShape
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val gridSize = board.size
            val cellSize = size.minDimension / gridSize.toFloat()
            val gap = (cellSize * 0.085f).coerceIn(2.2f, 5.5f)
            val tileCorner = (cellSize * 0.23f).coerceIn(6f, 15f)
            val wProg = waveProgress.value

            // Fast O(1) lookup for bloomed tiles
            val isBloomed = BooleanArray(board.totalTiles)
            for (idx in session.bloomed) {
                isBloomed[idx] = true
            }

            // 1. Subtle luminous bridges connecting orthogonally adjacent bloomed tiles
            //    so the bloomed region reads effortlessly as one living puddle oasis.
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val idx = r * gridSize + c
                    if (!isBloomed[idx]) continue
                    val tileT = computeTileWaveT(idx, lastMove?.waveDistances, maxWave, wProg)
                    if (tileT < 0.25f) continue

                    val x = c * cellSize
                    val y = r * cellSize
                    val swatch = PuddlePalette.swatchForId(board.colorAt(idx))

                    // Bridge right
                    if (c + 1 < gridSize && isBloomed[idx + 1]) {
                        val rightT = computeTileWaveT(idx + 1, lastMove?.waveDistances, maxWave, wProg)
                        if (rightT >= 0.25f) {
                            val rightSwatch = PuddlePalette.swatchForId(board.colorAt(idx + 1))
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        swatch.bloomedFill.copy(alpha = 0.72f),
                                        rightSwatch.bloomedFill.copy(alpha = 0.72f)
                                    ),
                                    startX = x + cellSize - gap * 1.5f,
                                    endX = x + cellSize + gap * 1.5f
                                ),
                                topLeft = Offset(x + cellSize - gap * 1.4f, y + gap * 1.4f),
                                size = Size(gap * 2.8f, cellSize - gap * 2.8f)
                            )
                        }
                    }

                    // Bridge down
                    if (r + 1 < gridSize && isBloomed[idx + gridSize]) {
                        val downT = computeTileWaveT(idx + gridSize, lastMove?.waveDistances, maxWave, wProg)
                        if (downT >= 0.25f) {
                            val downSwatch = PuddlePalette.swatchForId(board.colorAt(idx + gridSize))
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        swatch.bloomedFill.copy(alpha = 0.72f),
                                        downSwatch.bloomedFill.copy(alpha = 0.72f)
                                    ),
                                    startY = y + cellSize - gap * 1.5f,
                                    endY = y + cellSize + gap * 1.5f
                                ),
                                topLeft = Offset(x + gap * 1.4f, y + cellSize - gap * 1.4f),
                                size = Size(cellSize - gap * 2.8f, gap * 2.8f)
                            )
                        }
                    }
                }
            }

            // 2. Render every tile (unbloomed pebble vs. luminous bloomed dewdrop keeping its original colour)
            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val idx = r * gridSize + c
                    val tileColor = TileColor.fromId(board.colorAt(idx))
                    val swatch = PuddlePalette.swatchFor(tileColor)
                    val owned = isBloomed[idx]
                    val waveDist = lastMove?.waveDistances?.get(idx)
                    val tileT = computeTileWaveT(idx, lastMove?.waveDistances, maxWave, wProg)
                    val effectivelyBloomed = owned && (waveDist == null || tileT > 0.05f)

                    val baseLeft = c * cellSize + gap * 0.5f
                    val baseTop = r * cellSize + gap * 0.5f
                    val baseSide = cellSize - gap
                    val center = Offset(baseLeft + baseSide * 0.5f, baseTop + baseSide * 0.5f)

                    // Elastic pop scale when freshly blooming
                    val scale = if (waveDist != null && tileT in 0.05f..0.999f) {
                        elasticPopScale(tileT)
                    } else {
                        1f
                    }
                    val side = baseSide * scale
                    val left = center.x - side * 0.5f
                    val top = center.y - side * 0.5f

                    if (effectivelyBloomed) {
                        drawBloomedTile(
                            left = left,
                            top = top,
                            side = side,
                            corner = tileCorner * scale,
                            swatch = swatch,
                            tileColor = tileColor,
                            isOrigin = idx == 0 && session.dropsUsed == 0
                        )
                    } else {
                        drawUnbloomedTile(
                            left = left,
                            top = top,
                            side = side,
                            corner = tileCorner,
                            swatch = swatch,
                            tileColor = tileColor,
                            isHinted = idx in hintedTiles,
                            pulse = pulse
                        )
                    }

                    // 3. Expanding water ripple ring + floating blossom sparkles during fresh bloom wave
                    if (waveDist != null && tileT in 0.05f..0.98f) {
                        val rippleAlpha = (1f - tileT) * 0.65f
                        drawCircle(
                            color = swatch.bloomedHighlight.copy(alpha = rippleAlpha),
                            radius = baseSide * (0.28f + tileT * 0.55f),
                            center = center,
                            style = Stroke(width = (3.2f * (1f - tileT)).coerceAtLeast(1f))
                        )

                        // 4 tiny floating sparkle petals bursting outward
                        for (p in 0 until 4) {
                            val angle = (p * PI * 0.5 + (idx % 5) * 0.45).toFloat()
                            val dist = baseSide * (0.18f + tileT * 0.46f)
                            val px = center.x + cos(angle) * dist
                            val py = center.y + sin(angle) * dist - tileT * 8f
                            drawCircle(
                                color = Color.White.copy(alpha = (1f - tileT) * 0.85f),
                                radius = (3.2f * (1f - tileT * 0.5f)).coerceAtLeast(1.2f),
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }

            // 4. Unified glowing shoreline border drawn ONLY on outer perimeter edges of the bloomed territory
            val shoreStroke = (cellSize * 0.068f).coerceIn(2.4f, 4.2f)
            val shoreColor = Color(0xFFF6FCFF).copy(alpha = 0.88f + 0.10f * pulse)
            val shoreGlow = PuddlePalette.DewCyan.copy(alpha = 0.28f)

            for (r in 0 until gridSize) {
                for (c in 0 until gridSize) {
                    val idx = r * gridSize + c
                    if (!isBloomed[idx]) continue
                    if (computeTileWaveT(idx, lastMove?.waveDistances, maxWave, wProg) < 0.2f) continue

                    val left = c * cellSize + gap * 0.35f
                    val top = r * cellSize + gap * 0.35f
                    val right = (c + 1) * cellSize - gap * 0.35f
                    val bottom = (r + 1) * cellSize - gap * 0.35f

                    val topExposed = r == 0 || !isBloomed[idx - gridSize]
                    val bottomExposed = r == gridSize - 1 || !isBloomed[idx + gridSize]
                    val leftExposed = c == 0 || !isBloomed[idx - 1]
                    val rightExposed = c == gridSize - 1 || !isBloomed[idx + 1]

                    if (topExposed) {
                        drawShoreEdge(Offset(left, top), Offset(right, top), shoreGlow, shoreColor, shoreStroke)
                    }
                    if (bottomExposed) {
                        drawShoreEdge(Offset(left, bottom), Offset(right, bottom), shoreGlow, shoreColor, shoreStroke)
                    }
                    if (leftExposed) {
                        drawShoreEdge(Offset(left, top), Offset(left, bottom), shoreGlow, shoreColor, shoreStroke)
                    }
                    if (rightExposed) {
                        drawShoreEdge(Offset(right, top), Offset(right, bottom), shoreGlow, shoreColor, shoreStroke)
                    }
                }
            }
        }

        // Juicy floating combo pop-up when player lands a big chain bloom!
        AnimatedVisibility(
            visible = comboBannerText != null,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.72f, animationSpec = tween(220)),
            exit = fadeOut(tween(380)) + scaleOut(targetScale = 1.15f, animationSpec = tween(380)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xE6132E47),
                                Color(0xE6224663)
                            )
                        )
                    )
                    .border(1.2.dp, PuddlePalette.SunGold.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = comboBannerText.orEmpty(),
                    color = PuddlePalette.SunGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

private fun DrawScope.drawBloomedTile(
    left: Float,
    top: Float,
    side: Float,
    corner: Float,
    swatch: PuddlePalette.TileSwatch,
    tileColor: TileColor,
    isOrigin: Boolean
) {
    val cr = CornerRadius(corner, corner)
    val tileSize = Size(side, side)

    // Rich glossy jewel gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                swatch.bloomedHighlight,
                swatch.bloomedFill,
                swatch.bloomedDeep
            ),
            start = Offset(left, top),
            end = Offset(left + side, top + side)
        ),
        topLeft = Offset(left, top),
        size = tileSize,
        cornerRadius = cr
    )

    // Upper-left dewdrop specular sheen
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.42f),
                Color.Transparent
            ),
            startY = top + side * 0.04f,
            endY = top + side * 0.48f
        ),
        topLeft = Offset(left + side * 0.08f, top + side * 0.06f),
        size = Size(side * 0.84f, side * 0.40f),
        cornerRadius = CornerRadius(corner * 0.7f, corner * 0.7f)
    )

    // Crisp luminous botanical symbol (always visible for colour-blind players)
    drawTileSymbol(
        tileColor = tileColor,
        center = Offset(left + side * 0.5f, top + side * 0.52f),
        radius = side * 0.255f,
        color = swatch.symbolOnBloomed,
        alpha = 0.96f
    )

    // Subtle start-tile golden dewdrop beacon on move 0
    if (isOrigin) {
        drawCircle(
            color = PuddlePalette.SunGold,
            radius = (side * 0.085f).coerceAtLeast(3f),
            center = Offset(left + side * 0.18f, top + side * 0.18f)
        )
    }
}

private fun DrawScope.drawUnbloomedTile(
    left: Float,
    top: Float,
    side: Float,
    corner: Float,
    swatch: PuddlePalette.TileSwatch,
    tileColor: TileColor,
    isHinted: Boolean,
    pulse: Float
) {
    val cr = CornerRadius(corner, corner)
    val tileSize = Size(side, side)

    // Velvety dormant rain-pebble fill
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                swatch.unbloomedFill.copy(alpha = 0.95f),
                swatch.unbloomedFill.copy(alpha = 0.75f)
            ),
            startY = top,
            endY = top + side
        ),
        topLeft = Offset(left, top),
        size = tileSize,
        cornerRadius = cr
    )

    // Subtle coloured rim so the unbloomed colour reads cleanly at a glance
    drawRoundRect(
        color = if (isHinted) {
            PuddlePalette.SunGold.copy(alpha = 0.65f + 0.35f * pulse)
        } else {
            swatch.unbloomedRim.copy(alpha = 0.65f)
        },
        topLeft = Offset(left, top),
        size = tileSize,
        cornerRadius = cr,
        style = Stroke(width = if (isHinted) 2.8f else 1.2f)
    )

    // Soft golden inner glow when highlighted by Hint
    if (isHinted) {
        drawRoundRect(
            color = PuddlePalette.SunGold.copy(alpha = 0.14f + 0.12f * pulse),
            topLeft = Offset(left, top),
            size = tileSize,
            cornerRadius = cr
        )
    }

    // Readable dormant symbol
    drawTileSymbol(
        tileColor = tileColor,
        center = Offset(left + side * 0.5f, top + side * 0.52f),
        radius = side * 0.22f,
        color = swatch.symbolOnUnbloomed,
        alpha = if (isHinted) 0.95f else 0.78f
    )
}

private fun DrawScope.drawShoreEdge(
    start: Offset,
    end: Offset,
    glowColor: Color,
    coreColor: Color,
    strokeWidth: Float
) {
    drawLine(
        color = glowColor,
        start = start,
        end = end,
        strokeWidth = strokeWidth * 2.2f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = coreColor,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

/**
 * Computes individual tile animation progress [0..1] staggered by BFS wave distance.
 */
private fun computeTileWaveT(
    tileIndex: Int,
    waveDistances: Map<Int, Int>?,
    maxWave: Int,
    globalWaveProgress: Float
): Float {
    val dist = waveDistances?.get(tileIndex) ?: return 1f
    val staggerSpan = 0.58f
    val startAt = if (maxWave <= 1) 0f else ((dist - 1).toFloat() / maxWave.toFloat()) * staggerSpan
    val localDuration = (1f - staggerSpan).coerceAtLeast(0.32f)
    return ((globalWaveProgress - startAt) / localDuration).coerceIn(0f, 1f)
}

private fun elasticPopScale(t: Float): Float {
    return when {
        t < 0.45f -> 0.78f + (t / 0.45f) * 0.34f   // 0.78 -> 1.12
        t < 0.75f -> 1.12f - ((t - 0.45f) / 0.30f) * 0.15f // 1.12 -> 0.97
        else -> 0.97f + ((t - 0.75f) / 0.25f) * 0.03f // 0.97 -> 1.00
    }
}
