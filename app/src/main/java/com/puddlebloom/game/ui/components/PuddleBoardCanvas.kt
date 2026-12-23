package com.puddlebloom.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact Cream-Ivory Puzzle Board & 3D Glossy Jelly Tile Grid from the center panel:
 * - Warm Cream-Ivory 3D Rounded Tray resting on the sunny wildflower grass
 * - Plump 3D Glossy Jelly Tiles (Red/Droplet, Yellow/Sun, Green/Leaf, Blue/Star, Purple/Moon)
 * - Radiant white-gold connected glow border framing the player's bloomed territory while
 *   keeping every owned tile's original jelly colour!
 * - Bouncy squash-and-stretch cascade wave, water splash droplets, sparkles, and cute
 *   animated white-gloved cartoon tutorial pointer hand!
 */
@Composable
fun PuddleBoardCanvas(
    session: GameSession,
    hintedColorId: Int?,
    previewColorId: Int? = null,
    showTutorialHandOnBoard: Boolean = false,
    highContrastSymbols: Boolean = false,
    comboBannerText: String? = null,
    modifier: Modifier = Modifier
) {
    val board = session.board
    val lastMove = session.lastMoveResult
    val moveSeq = session.moveSequenceId

    val waveProgress = remember { Animatable(1f) }
    val boardBounce = remember { Animatable(1f) }

    val maxWave = remember(moveSeq) {
        (lastMove?.waveDistances?.values?.maxOrNull() ?: 1).coerceAtLeast(1)
    }

    LaunchedEffect(moveSeq) {
        if (lastMove != null && !lastMove.isNoOp) {
            waveProgress.snapTo(0f)
            if (lastMove.capturedCount >= 6) {
                launch {
                    boardBounce.animateTo(1.022f, tween(85))
                    boardBounce.animateTo(
                        1f,
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
            val totalDuration = (360 + maxWave * 54).coerceAtMost(920)
            waveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = totalDuration, easing = LinearEasing)
            )
        } else {
            waveProgress.snapTo(1f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "jellyPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val handBob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 760, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "handBob"
    )

    val hintedTiles = remember(session.bloomed, hintedColorId, board) {
        if (hintedColorId != null) {
            board.applyMove(session.bloomed, hintedColorId).newlyCaptured
        } else {
            emptySet()
        }
    }

    val previewTiles = remember(session.bloomed, previewColorId, board) {
        if (previewColorId != null) {
            board.applyMove(session.bloomed, previewColorId).newlyCaptured
        } else {
            emptySet()
        }
    }

    // Target tile for the cute cartoon gloved pointer hand during Level 1 tutorial
    val tutorialTargetTileIndex = remember(showTutorialHandOnBoard, hintedTiles, board) {
        if (showTutorialHandOnBoard && hintedTiles.isNotEmpty()) {
            hintedTiles.minByOrNull { idx -> (idx / board.size) + (idx % board.size) }
        } else {
            null
        }
    }

    val trayShape = RoundedCornerShape(26.dp)

    // Warm Cream-Ivory 3D Rounded Board Tray
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(boardBounce.value)
            .shadow(
                elevation = 18.dp,
                shape = trayShape,
                ambientColor = Color(0x661A3B08),
                spotColor = Color(0x661A3B08)
            )
            .clip(trayShape)
            .background(PuddlePalette.BoardTrayLip)
            .padding(bottom = 5.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(trayShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PuddlePalette.BoardTrayOuter,
                            PuddlePalette.BoardTrayInner
                        )
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.72f), trayShape)
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridSize = board.size
                val cellSize = size.minDimension / gridSize.toFloat()
                val gap = (cellSize * 0.095f).coerceIn(2.6f, 6.2f)
                val wProg = waveProgress.value

                val isBloomed = BooleanArray(board.totalTiles)
                for (idx in session.bloomed) isBloomed[idx] = true

                val tileWaveT = FloatArray(board.totalTiles) { idx ->
                    computeJellyWaveT(idx, lastMove?.waveDistances, maxWave, wProg)
                }
                val visiblyBloomed = BooleanArray(board.totalTiles) { idx ->
                    isBloomed[idx] && (lastMove?.waveDistances?.get(idx) == null || tileWaveT[idx] > 0.04f)
                }

                // 1. Recessed Ivory Cell Sockets + Connected Territory Radiant Glow Bed
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val baseLeft = c * cellSize + gap * 0.5f
                        val baseTop = r * cellSize + gap * 0.5f
                        val baseSide = cellSize - gap
                        val socketCr = CornerRadius(baseSide * 0.24f, baseSide * 0.24f)

                        if (visiblyBloomed[idx]) {
                            // Soft warm golden-white territory bed connecting adjacent bloomed tiles
                            val padX = if (c > 0 && visiblyBloomed[idx - 1]) 0f else gap * 0.15f
                            val padR = if (c + 1 < gridSize && visiblyBloomed[idx + 1]) 0f else gap * 0.15f
                            val padT = if (r > 0 && visiblyBloomed[idx - gridSize]) 0f else gap * 0.15f
                            val padB = if (r + 1 < gridSize && visiblyBloomed[idx + gridSize]) 0f else gap * 0.15f
                            drawRoundRect(
                                color = Color(0xFFFFFAEB).copy(alpha = 0.85f),
                                topLeft = Offset(c * cellSize + padX, r * cellSize + padT),
                                size = Size(cellSize - padX - padR, cellSize - padT - padB),
                                cornerRadius = socketCr
                            )
                        } else {
                            // Recessed caramel socket in the ivory board
                            drawRoundRect(
                                color = PuddlePalette.BoardCellSocket,
                                topLeft = Offset(baseLeft, baseTop + 1f),
                                size = Size(baseSide, baseSide),
                                cornerRadius = socketCr
                            )
                        }
                    }
                }

                // 2. Plump 3D Glossy Jelly Cushion Tiles
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val tileColor = TileColor.fromId(board.colorAt(idx))
                        val swatch = PuddlePalette.swatchFor(tileColor)
                        val waveDist = lastMove?.waveDistances?.get(idx)
                        val localT = tileWaveT[idx]
                        val bloomedNow = visiblyBloomed[idx]
                        val isHinted = idx in hintedTiles
                        val isPreviewed = idx in previewTiles

                        val baseLeft = c * cellSize + gap * 0.5f
                        val baseTop = r * cellSize + gap * 0.5f
                        val baseSide = cellSize - gap
                        val center = Offset(baseLeft + baseSide * 0.5f, baseTop + baseSide * 0.5f)

                        val scale = when {
                            waveDist != null && localT in 0.04f..0.99f -> jellyBounceScale(localT)
                            isPreviewed -> 1.06f
                            isHinted -> 1.0f + 0.04f * pulse
                            !bloomedNow -> 0.94f // Unbloomed tiles sit slightly smaller than plump bloomed tiles!
                            else -> 1.0f
                        }

                        val side = baseSide * scale
                        val left = center.x - side * 0.5f
                        val top = center.y - side * 0.5f

                        drawGlossyJellyTile(
                            tileColor = tileColor,
                            swatch = swatch,
                            left = left,
                            top = top,
                            side = side,
                            isBloomed = bloomedNow,
                            isHinted = isHinted,
                            isPreviewed = isPreviewed,
                            highContrastSymbol = highContrastSymbols,
                            pulse = pulse
                        )

                        // 3. Juicy water-splash droplets & golden sparkles on newly flooded tiles!
                        if (waveDist != null && localT in 0.05f..0.96f) {
                            val fade = (1f - localT).coerceIn(0f, 1f)
                            drawCircle(
                                color = Color.White.copy(alpha = fade * 0.78f),
                                radius = baseSide * (0.28f + localT * 0.55f),
                                center = center,
                                style = Stroke(width = (3.4f * fade).coerceAtLeast(1f))
                            )
                            for (p in 0 until 5) {
                                val ang = (p * (2.0 * PI / 5.0) + (idx % 5) * 0.45).toFloat()
                                val dist = baseSide * (0.20f + localT * 0.50f)
                                val px = center.x + cos(ang) * dist
                                val py = center.y + sin(ang) * dist - localT * 9f
                                drawCircle(
                                    color = if (p % 2 == 0) PuddlePalette.StarGoldTop.copy(alpha = fade)
                                    else Color(0xFF9EE8FF).copy(alpha = fade),
                                    radius = (4.0f * (1f - localT * 0.45f)).coerceAtLeast(1.2f),
                                    center = Offset(px, py)
                                )
                            }
                        }
                    }
                }

                // 4. Unified Glowing Golden-White Perimeter Outline around the Bloomed Territory!
                val borderStroke = (cellSize * 0.068f).coerceIn(2.4f, 4.4f)
                val borderGlow = Color(0xFFFFD54F).copy(alpha = 0.55f + 0.25f * pulse)
                val borderCore = Color.White.copy(alpha = 0.95f)

                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        if (!visiblyBloomed[idx]) continue

                        val left = c * cellSize + gap * 0.22f
                        val top = r * cellSize + gap * 0.22f
                        val right = (c + 1) * cellSize - gap * 0.22f
                        val bottom = (r + 1) * cellSize - gap * 0.22f

                        if (r == 0 || !visiblyBloomed[idx - gridSize]) {
                            drawLine(borderGlow, Offset(left, top), Offset(right, top), borderStroke * 2.2f, StrokeCap.Round)
                            drawLine(borderCore, Offset(left, top), Offset(right, top), borderStroke, StrokeCap.Round)
                        }
                        if (r == gridSize - 1 || !visiblyBloomed[idx + gridSize]) {
                            drawLine(borderGlow, Offset(left, bottom), Offset(right, bottom), borderStroke * 2.2f, StrokeCap.Round)
                            drawLine(borderCore, Offset(left, bottom), Offset(right, bottom), borderStroke, StrokeCap.Round)
                        }
                        if (c == 0 || !visiblyBloomed[idx - 1]) {
                            drawLine(borderGlow, Offset(left, top), Offset(left, bottom), borderStroke * 2.2f, StrokeCap.Round)
                            drawLine(borderCore, Offset(left, top), Offset(left, bottom), borderStroke, StrokeCap.Round)
                        }
                        if (c == gridSize - 1 || !visiblyBloomed[idx + 1]) {
                            drawLine(borderGlow, Offset(right, top), Offset(right, bottom), borderStroke * 2.2f, StrokeCap.Round)
                            drawLine(borderCore, Offset(right, top), Offset(right, bottom), borderStroke, StrokeCap.Round)
                        }
                    }
                }

                // 5. Cute Cartoon White-Gloved Tutorial Pointer Hand (Level 1 Move 0)
                if (tutorialTargetTileIndex != null) {
                    val tr = tutorialTargetTileIndex / gridSize
                    val tc = tutorialTargetTileIndex % gridSize
                    val tipX = (tc + 0.55f) * cellSize + handBob * 5f
                    val tipY = (tr + 0.62f) * cellSize + handBob * 8f
                    drawCartoonPointerHand(
                        tipPosition = Offset(tipX, tipY),
                        sizePx = (cellSize * 1.35f).coerceIn(46f, 84f)
                    )
                }
            }

            // Juicy 3D Cartoon Combo Pop-Up ("+12 MEGA BLOOM!")
            AnimatedVisibility(
                visible = comboBannerText != null,
                enter = fadeIn(tween(120)) + scaleIn(
                    initialScale = 0.65f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ),
                exit = fadeOut(tween(300)) + scaleOut(targetScale = 1.15f, animationSpec = tween(300)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                OutlinedCartoonText(
                    text = comboBannerText.orEmpty(),
                    fontSize = 26.sp,
                    fillColors = listOf(
                        PuddlePalette.StarGoldTop,
                        PuddlePalette.StarGoldMid,
                        PuddlePalette.StarGoldBottom
                    ),
                    outlineColor = PuddlePalette.PurpleOutline,
                    strokeWidthPx = 11f,
                    shadowOffsetYDp = 2.5.dp
                )
            }
        }
    }
}

private fun computeJellyWaveT(
    tileIndex: Int,
    waveDistances: Map<Int, Int>?,
    maxWave: Int,
    globalWaveProgress: Float
): Float {
    val dist = waveDistances?.get(tileIndex) ?: return 1f
    val staggerSpan = 0.56f
    val startAt = if (maxWave <= 1) 0f else ((dist - 1).toFloat() / maxWave.toFloat()) * staggerSpan
    val localDuration = (1f - staggerSpan).coerceAtLeast(0.34f)
    return ((globalWaveProgress - startAt) / localDuration).coerceIn(0f, 1f)
}

private fun jellyBounceScale(t: Float): Float {
    return when {
        t < 0.42f -> 0.80f + (t / 0.42f) * 0.40f          // 0.80 -> 1.20 plump jelly pop
        t < 0.72f -> 1.20f - ((t - 0.42f) / 0.30f) * 0.26f // 1.20 -> 0.94 squash
        else -> 0.94f + ((t - 0.72f) / 0.28f) * 0.06f      // 0.94 -> 1.00 settle
    }
}
