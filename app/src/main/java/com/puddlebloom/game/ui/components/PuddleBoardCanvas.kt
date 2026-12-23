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
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.GameStatus
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Handcrafted Japanese Koi & Botanical Basin Canvas:
 * - Carved Hinoki wood / river-stone basin tray with Kintsugi gold corner inlays.
 * - True corner-aware connected liquid union geometry (flush interior seams, rounded outer
 *   shores, smooth tangent water meniscus, animated drifting caustics, and swimming Koi fish).
 * - 3D carved ceramic stones for unbloomed tiles with live touch-preview levitation.
 * - Arcing water-droplet projectile -> concentric splash shockwaves -> staggered petal-by-petal
 *   botanical flower unfurling while preserving each tile's original colour & emblem.
 */
@Composable
fun PuddleBoardCanvas(
    session: GameSession,
    biome: GardenBiome,
    hintedColorId: Int?,
    previewColorId: Int? = null,
    highContrastSymbols: Boolean = false,
    comboBannerText: String? = null,
    modifier: Modifier = Modifier
) {
    val board = session.board
    val lastMove = session.lastMoveResult
    val moveSeq = session.moveSequenceId

    val dropFlight = remember { Animatable(1f) }
    val waveProgress = remember { Animatable(1f) }
    val basinImpulse = remember { Animatable(1f) }
    val winSweep = remember { Animatable(0f) }

    val maxWave = remember(moveSeq) {
        (lastMove?.waveDistances?.values?.maxOrNull() ?: 1).coerceAtLeast(1)
    }

    LaunchedEffect(moveSeq) {
        if (lastMove != null && !lastMove.isNoOp) {
            coroutineScope {
                // Physical flying raindrop arc (140ms) into the frontier centroid
                dropFlight.snapTo(0f)
                waveProgress.snapTo(0f)
                dropFlight.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 145, easing = FastOutSlowInEasing)
                )

                // Basin tactile impulse on juicy combos
                if (lastMove.capturedCount >= 7) {
                    launch {
                        val peak = if (lastMove.capturedCount >= 14) 1.024f else 1.014f
                        basinImpulse.animateTo(peak, tween(90))
                        basinImpulse.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }

                val waveMs = (420 + maxWave * 58).coerceAtMost(980)
                waveProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = waveMs, easing = LinearEasing)
                )
            }
        } else {
            dropFlight.snapTo(1f)
            waveProgress.snapTo(1f)
        }
    }

    // Celebratory diagonal shimmer across all flowers when board hits 100%
    LaunchedEffect(session.status, moveSeq) {
        if (session.status == GameStatus.WON) {
            winSweep.snapTo(0f)
            winSweep.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
        } else {
            winSweep.snapTo(0f)
        }
    }

    val infinite = rememberInfiniteTransition(label = "pondAmbient")
    val ambientPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambientPhase"
    )
    val koiClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "koiClock"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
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

    // Compute impact target centroid of hop-1 captured tiles for projectile & splash rings
    val impactGridAnchor = remember(moveSeq, lastMove, board) {
        val waveMap = lastMove?.waveDistances
        if (waveMap.isNullOrEmpty()) {
            0.5f to 0.5f
        } else {
            val firstHop = waveMap.entries.filter { it.value == 1 }.map { it.key }
                .ifEmpty { waveMap.keys.toList() }
            var sumX = 0f
            var sumY = 0f
            for (idx in firstHop) {
                sumX += (idx % board.size) + 0.5f
                sumY += (idx / board.size) + 0.5f
            }
            (sumX / firstHop.size) / board.size.toFloat() to (sumY / firstHop.size) / board.size.toFloat()
        }
    }

    val outerFrameShape = RoundedCornerShape(30.dp)
    val innerBasinShape = RoundedCornerShape(23.dp)

    // Stepped Hinoki / Carved Stone Tray Frame
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(basinImpulse.value)
            .shadow(
                elevation = 26.dp,
                shape = outerFrameShape,
                ambientColor = Color(0xFF030B0A),
                spotColor = Color(0xFF020807)
            )
            .clip(outerFrameShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        biome.basinRimInner,
                        biome.basinRimOuter,
                        biome.basinRimInner.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        biome.kintsugiGold.copy(alpha = 0.62f),
                        Color.White.copy(alpha = 0.16f),
                        biome.kintsugiGold.copy(alpha = 0.45f)
                    )
                ),
                shape = outerFrameShape
            )
            .padding(9.dp),
        contentAlignment = Alignment.Center
    ) {
        // Recessed Pond Bed
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerBasinShape)
                .background(biome.basinBed)
                .border(
                    width = 1.2.dp,
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = innerBasinShape
                )
                .padding(7.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridSize = board.size
                val cellSize = size.minDimension / gridSize.toFloat()
                val gap = (cellSize * 0.09f).coerceIn(2.4f, 5.8f)
                val waterInset = gap * 0.34f
                val waterOuterCorner = (cellSize * 0.30f).coerceIn(8f, 19f)
                val stoneCorner = (cellSize * 0.24f).coerceIn(6f, 15f)
                val wProg = waveProgress.value
                val dProg = dropFlight.value
                val winProg = winSweep.value

                val ownedArr = BooleanArray(board.totalTiles)
                for (idx in session.bloomed) ownedArr[idx] = true

                val tileWaveT = FloatArray(board.totalTiles) { idx ->
                    computeTileWaveT(idx, lastMove?.waveDistances, maxWave, wProg)
                }
                val isWaterVisible = BooleanArray(board.totalTiles) { idx ->
                    ownedArr[idx] && (lastMove?.waveDistances?.get(idx) == null || tileWaveT[idx] > 0.04f)
                }

                // -----------------------------------------------------------------
                // LAYER 1: Seamless Connected Liquid Puddle Basin + Caustics
                // -----------------------------------------------------------------
                val cellPath = Path()
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        if (!isWaterVisible[idx]) continue

                        val nUp = r > 0 && isWaterVisible[idx - gridSize]
                        val nDown = r + 1 < gridSize && isWaterVisible[idx + gridSize]
                        val nLeft = c > 0 && isWaterVisible[idx - 1]
                        val nRight = c + 1 < gridSize && isWaterVisible[idx + 1]

                        val left = c * cellSize + if (nLeft) 0f else waterInset
                        val top = r * cellSize + if (nUp) 0f else waterInset
                        val right = (c + 1) * cellSize - if (nRight) 0f else waterInset
                        val bottom = (r + 1) * cellSize - if (nDown) 0f else waterInset

                        val rTL = if (!nUp && !nLeft) CornerRadius(waterOuterCorner) else CornerRadius.Zero
                        val rTR = if (!nUp && !nRight) CornerRadius(waterOuterCorner) else CornerRadius.Zero
                        val rBR = if (!nDown && !nRight) CornerRadius(waterOuterCorner) else CornerRadius.Zero
                        val rBL = if (!nDown && !nLeft) CornerRadius(waterOuterCorner) else CornerRadius.Zero

                        cellPath.reset()
                        cellPath.addRoundRect(
                            RoundRect(
                                rect = Rect(left, top, right, bottom),
                                topLeft = rTL,
                                topRight = rTR,
                                bottomRight = rBR,
                                bottomLeft = rBL
                            )
                        )

                        // Deep luminous pond water fill
                        val swatch = PuddlePalette.swatchForId(board.colorAt(idx))
                        drawPath(
                            path = cellPath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    biome.waterShallow,
                                    biome.waterDeep
                                ),
                                start = Offset(c * cellSize, r * cellSize),
                                end = Offset((c + 1) * cellSize, (r + 1) * cellSize)
                            )
                        )

                        // Subtle watercolor pigment reflection from the tile's own botanical hue
                        drawPath(
                            path = cellPath,
                            color = swatch.waterPoolTint.copy(alpha = 0.22f)
                        )

                        // Animated drifting water caustics
                        val causticWave = sin(ambientPhase * 2f + r * 0.9f + c * 1.1f)
                        if (causticWave > -0.2f) {
                            val cx = (c + 0.5f) * cellSize + cos(ambientPhase + r) * cellSize * 0.14f
                            val cy = (r + 0.5f) * cellSize + sin(ambientPhase + c) * cellSize * 0.14f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        biome.waterCaustic.copy(alpha = 0.24f * ((causticWave + 0.2f) / 1.2f)),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy),
                                    radius = cellSize * 0.52f
                                ),
                                radius = cellSize * 0.52f,
                                center = Offset(cx, cy)
                            )
                        }
                    }
                }

                // -----------------------------------------------------------------
                // LAYER 2: Graceful Koi Fish Gliding Beneath the Pond Surface
                // -----------------------------------------------------------------
                if (session.bloomedCount >= 4) {
                    drawPondKoiIfSafe(
                        isWaterVisible = isWaterVisible,
                        gridSize = gridSize,
                        cellSize = cellSize,
                        koiClock = koiClock,
                        ambientPhase = ambientPhase,
                        koiColor = biome.koiTint,
                        secondaryGoldKoi = session.bloomedCount >= 16,
                        goldColor = biome.kintsugiGold
                    )
                }

                // -----------------------------------------------------------------
                // LAYER 3: Continuous Curved Water Meniscus & Kintsugi Shoreline
                // -----------------------------------------------------------------
                val shoreWidth = (cellSize * 0.056f).coerceIn(2.0f, 3.6f)
                val meniscusCore = biome.shoreMeniscus.copy(alpha = 0.84f + 0.12f * pulse)
                val meniscusGlow = biome.kintsugiGold.copy(alpha = 0.30f)

                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        if (!isWaterVisible[idx]) continue

                        val nUp = r > 0 && isWaterVisible[idx - gridSize]
                        val nDown = r + 1 < gridSize && isWaterVisible[idx + gridSize]
                        val nLeft = c > 0 && isWaterVisible[idx - 1]
                        val nRight = c + 1 < gridSize && isWaterVisible[idx + 1]

                        val left = c * cellSize + if (nLeft) 0f else waterInset
                        val top = r * cellSize + if (nUp) 0f else waterInset
                        val right = (c + 1) * cellSize - if (nRight) 0f else waterInset
                        val bottom = (r + 1) * cellSize - if (nDown) 0f else waterInset
                        val rad = waterOuterCorner.coerceAtMost((right - left) * 0.48f)

                        val tlRound = !nUp && !nLeft
                        val trRound = !nUp && !nRight
                        val brRound = !nDown && !nRight
                        val blRound = !nDown && !nLeft

                        if (!nUp) {
                            val sx = left + if (tlRound) rad else 0f
                            val ex = right - if (trRound) rad else 0f
                            if (ex > sx) drawMeniscusSegment(Offset(sx, top), Offset(ex, top), meniscusGlow, meniscusCore, shoreWidth)
                        }
                        if (!nDown) {
                            val sx = left + if (blRound) rad else 0f
                            val ex = right - if (brRound) rad else 0f
                            if (ex > sx) drawMeniscusSegment(Offset(sx, bottom), Offset(ex, bottom), meniscusGlow, meniscusCore, shoreWidth)
                        }
                        if (!nLeft) {
                            val sy = top + if (tlRound) rad else 0f
                            val ey = bottom - if (blRound) rad else 0f
                            if (ey > sy) drawMeniscusSegment(Offset(left, sy), Offset(left, ey), meniscusGlow, meniscusCore, shoreWidth)
                        }
                        if (!nRight) {
                            val sy = top + if (trRound) rad else 0f
                            val ey = bottom - if (brRound) rad else 0f
                            if (ey > sy) drawMeniscusSegment(Offset(right, sy), Offset(right, ey), meniscusGlow, meniscusCore, shoreWidth)
                        }

                        // Smooth tangent corner arcs
                        val arcSize = Size(rad * 2f, rad * 2f)
                        if (tlRound) drawMeniscusArc(Offset(left, top), arcSize, 180f, meniscusGlow, meniscusCore, shoreWidth)
                        if (trRound) drawMeniscusArc(Offset(right - rad * 2f, top), arcSize, 270f, meniscusGlow, meniscusCore, shoreWidth)
                        if (brRound) drawMeniscusArc(Offset(right - rad * 2f, bottom - rad * 2f), arcSize, 0f, meniscusGlow, meniscusCore, shoreWidth)
                        if (blRound) drawMeniscusArc(Offset(left, bottom - rad * 2f), arcSize, 90f, meniscusGlow, meniscusCore, shoreWidth)
                    }
                }

                // -----------------------------------------------------------------
                // LAYER 4: 3D Ceramic Dry Stones & Unfurling Multi-Petal Flowers
                // -----------------------------------------------------------------
                val isLostNearMiss = session.status == GameStatus.LOST
                for (r in 0 until gridSize) {
                    for (c in 0 until gridSize) {
                        val idx = r * gridSize + c
                        val tileColor = TileColor.fromId(board.colorAt(idx))
                        val swatch = PuddlePalette.swatchFor(tileColor)
                        val waveDist = lastMove?.waveDistances?.get(idx)
                        val localT = tileWaveT[idx]

                        val baseLeft = c * cellSize + gap * 0.5f
                        val baseTop = r * cellSize + gap * 0.5f
                        val baseSide = cellSize - gap
                        val center = Offset(baseLeft + baseSide * 0.5f, baseTop + baseSide * 0.5f)

                        if (isWaterVisible[idx]) {
                            // Unfurl scale with springy overshoot for newly captured blossoms
                            val unfurlScale = if (waveDist != null && localT < 1f) {
                                springPetalUnfurl(localT)
                            } else {
                                1f
                            }

                            // Grand win shimmer boost sweeping diagonally across the pond
                            val diagNorm = (r + c).toFloat() / ((gridSize - 1) * 2).coerceAtLeast(1).toFloat()
                            val winWaveDelta = 1f - kotlin.math.abs(winProg * 1.4f - 0.2f - diagNorm) * 4.5f
                            val winBoost = if (session.status == GameStatus.WON && winWaveDelta > 0f) {
                                1f + 0.14f * winWaveDelta.coerceIn(0f, 1f)
                            } else {
                                1f
                            }

                            val swayDeg = sin(ambientPhase + r * 0.8f + c * 1.15f) * 3.6f
                            drawBloomingFlower(
                                tileColor = tileColor,
                                swatch = swatch,
                                center = center,
                                maxRadius = baseSide * 0.45f * winBoost,
                                unfurl = unfurlScale,
                                swayAngleDeg = swayDeg,
                                highContrastSymbol = highContrastSymbols
                            )

                            // Origin spring beacon on move 0
                            if (idx == 0 && session.dropsUsed == 0) {
                                drawCircle(
                                    color = biome.kintsugiGold.copy(alpha = 0.35f + 0.25f * pulse),
                                    radius = baseSide * (0.48f + 0.06f * pulse),
                                    center = center,
                                    style = Stroke(width = 1.6f)
                                )
                            }

                            // Expanding concentric water ripple + drifting blossom particles on fresh bloom
                            if (waveDist != null && localT in 0.04f..0.98f) {
                                val fade = (1f - localT).coerceIn(0f, 1f)
                                drawCircle(
                                    color = swatch.petalHighlight.copy(alpha = fade * 0.62f),
                                    radius = baseSide * (0.24f + localT * 0.62f),
                                    center = center,
                                    style = Stroke(width = (2.8f * fade).coerceAtLeast(0.9f))
                                )

                                // 5 curved drifting petal/pollen sparks
                                for (p in 0 until 5) {
                                    val ang = (p * (2.0 * PI / 5.0) + (idx % 7) * 0.5).toFloat()
                                    val rad = baseSide * (0.16f + localT * 0.52f)
                                    val px = center.x + cos(ang) * rad
                                    val py = center.y + sin(ang) * rad - localT * 11f
                                    drawCircle(
                                        color = if (p % 2 == 0) biome.kintsugiGold.copy(alpha = fade * 0.9f)
                                        else swatch.petalHighlight.copy(alpha = fade * 0.85f),
                                        radius = (3.4f * (1f - localT * 0.45f)).coerceAtLeast(1.1f),
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        } else {
                            // Unbloomed 3D Carved Ceramic / River-Pebble Stone
                            val isPreviewed = idx in previewTiles
                            val isHinted = idx in hintedTiles
                            val liftScale = when {
                                isPreviewed -> 1.055f
                                isHinted -> 1.02f + 0.035f * pulse
                                isLostNearMiss -> 1.0f + 0.025f * pulse
                                else -> 1f
                            }
                            val side = baseSide * liftScale
                            val left = center.x - side * 0.5f
                            val top = center.y - side * 0.5f - if (isPreviewed) 2.2f else 0f

                            drawCeramicStoneTile(
                                left = left,
                                top = top,
                                side = side,
                                corner = stoneCorner * liftScale,
                                swatch = swatch,
                                tileColor = tileColor,
                                isHinted = isHinted,
                                isPreviewed = isPreviewed,
                                isNearMissHighlight = isLostNearMiss,
                                highContrastSymbol = highContrastSymbols,
                                goldAccent = biome.kintsugiGold,
                                pulse = pulse
                            )
                        }
                    }
                }

                // -----------------------------------------------------------------
                // LAYER 5: Physical Flying Raindrop Projectile & Impact Shockwaves
                // -----------------------------------------------------------------
                if (lastMove != null && !lastMove.isNoOp) {
                    val targetPos = Offset(
                        impactGridAnchor.first * size.width,
                        impactGridAnchor.second * size.height
                    )
                    if (dProg < 0.99f) {
                        val startPos = Offset(size.width * 0.5f, size.height * 1.05f)
                        val arcHeight = size.height * 0.16f * sin(dProg * PI.toFloat())
                        val curX = startPos.x + (targetPos.x - startPos.x) * dProg
                        val curY = startPos.y + (targetPos.y - startPos.y) * dProg - arcHeight
                        val dropColor = PuddlePalette.swatchForId(lastMove.colorId).petalHighlight

                        // Subtle droplet wake
                        for (trail in 1..3) {
                            val tp = (dProg - trail * 0.06f).coerceIn(0f, 1f)
                            val tx = startPos.x + (targetPos.x - startPos.x) * tp
                            val ty = startPos.y + (targetPos.y - startPos.y) * tp - size.height * 0.16f * sin(tp * PI.toFloat())
                            drawCircle(
                                color = dropColor.copy(alpha = 0.35f / trail),
                                radius = (6f - trail * 1.3f).coerceAtLeast(1.8f),
                                center = Offset(tx, ty)
                            )
                        }

                        // Glistening projectile raindrop
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, dropColor, PuddlePalette.swatchForId(lastMove.colorId).petalMain),
                                center = Offset(curX - 2f, curY - 2f),
                                radius = 12f
                            ),
                            radius = 9.5f,
                            center = Offset(curX, curY)
                        )
                    } else if (wProg < 0.55f) {
                        // Concentric impact shockwaves radiating from the landing point
                        val splashT = (wProg / 0.55f).coerceIn(0f, 1f)
                        for (ring in 0..1) {
                            val rt = (splashT - ring * 0.18f).coerceIn(0f, 1f)
                            if (rt > 0f) {
                                drawCircle(
                                    color = biome.shoreMeniscus.copy(alpha = (1f - rt) * 0.52f),
                                    radius = cellSize * (0.3f + rt * 1.85f),
                                    center = targetPos,
                                    style = Stroke(width = (2.6f * (1f - rt)).coerceAtLeast(0.8f))
                                )
                            }
                        }
                    }
                }
            }

            // Kintsugi Gold Corner Bracket Inlays inside the wooden/stone tray
            Canvas(modifier = Modifier.fillMaxSize()) {
                val m = 3f
                val arm = 14f
                val gold = biome.kintsugiGold.copy(alpha = 0.42f)
                val sw = 1.6f
                // Top-left
                drawLine(gold, Offset(m, m), Offset(m + arm, m), sw, StrokeCap.Round)
                drawLine(gold, Offset(m, m), Offset(m, m + arm), sw, StrokeCap.Round)
                // Top-right
                drawLine(gold, Offset(size.width - m, m), Offset(size.width - m - arm, m), sw, StrokeCap.Round)
                drawLine(gold, Offset(size.width - m, m), Offset(size.width - m, m + arm), sw, StrokeCap.Round)
                // Bottom-left
                drawLine(gold, Offset(m, size.height - m), Offset(m + arm, size.height - m), sw, StrokeCap.Round)
                drawLine(gold, Offset(m, size.height - m), Offset(m, size.height - m - arm), sw, StrokeCap.Round)
                // Bottom-right
                drawLine(gold, Offset(size.width - m, size.height - m), Offset(size.width - m - arm, size.height - m), sw, StrokeCap.Round)
                drawLine(gold, Offset(size.width - m, size.height - m), Offset(size.width - m, size.height - m - arm), sw, StrokeCap.Round)
            }
        }

        // Calligraphic lacquer combo seal when player triggers a big chain bloom
        AnimatedVisibility(
            visible = comboBannerText != null,
            enter = fadeIn(tween(140)) + scaleIn(
                initialScale = 0.75f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = fadeOut(tween(340)) + scaleOut(targetScale = 1.08f, animationSpec = tween(340)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(12.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PuddlePalette.LacquerDeep.copy(alpha = 0.94f),
                                PuddlePalette.LacquerElevated.copy(alpha = 0.94f)
                            )
                        )
                    )
                    .border(1.4.dp, biome.kintsugiGold, RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = comboBannerText.orEmpty(),
                    fontFamily = EditorialSerifFont,
                    fontStyle = FontStyle.Italic,
                    color = PuddlePalette.KintsugiGoldBright,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    letterSpacing = 0.4.sp
                )
            }
        }
    }
}

private fun DrawScope.drawCeramicStoneTile(
    left: Float,
    top: Float,
    side: Float,
    corner: Float,
    swatch: PuddlePalette.TileSwatch,
    tileColor: TileColor,
    isHinted: Boolean,
    isPreviewed: Boolean,
    isNearMissHighlight: Boolean,
    highContrastSymbol: Boolean,
    goldAccent: Color,
    pulse: Float
) {
    val cr = CornerRadius(corner, corner)
    val lipOffset = (side * 0.085f).coerceIn(2.0f, 4.5f)
    val faceHeight = side - lipOffset

    // 1. Recessed socket drop shadow
    drawRoundRect(
        color = Color(0x66020807),
        topLeft = Offset(left + 1f, top + lipOffset + 1.5f),
        size = Size(side, faceHeight),
        cornerRadius = cr
    )

    // 2. Extruded 3D lower ceramic lip
    drawRoundRect(
        color = swatch.stoneLipShadow,
        topLeft = Offset(left, top + lipOffset),
        size = Size(side, faceHeight),
        cornerRadius = cr
    )

    // 3. Matte-glazed ceramic stone top face
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                swatch.stoneHighlight,
                swatch.stoneFace
            ),
            start = Offset(left, top),
            end = Offset(left + side, top + faceHeight)
        ),
        topLeft = Offset(left, top),
        size = Size(side, faceHeight),
        cornerRadius = cr
    )

    // 4. Subtle top porcelain bevel sheen
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                Color.Transparent
            ),
            startY = top,
            endY = top + faceHeight * 0.42f
        ),
        topLeft = Offset(left + side * 0.06f, top + side * 0.04f),
        size = Size(side * 0.88f, faceHeight * 0.38f),
        cornerRadius = CornerRadius(corner * 0.8f, corner * 0.8f)
    )

    // 5. Crisp ceramic rim / hint / preview / near-miss halo
    val rimColor = when {
        isHinted -> goldAccent.copy(alpha = 0.72f + 0.28f * pulse)
        isPreviewed -> PuddlePalette.DewAqua.copy(alpha = 0.90f)
        isNearMissHighlight -> PuddlePalette.VermilionSeal.copy(alpha = 0.55f + 0.35f * pulse)
        else -> swatch.stoneRim.copy(alpha = 0.58f)
    }
    val rimStroke = if (isHinted || isPreviewed || isNearMissHighlight) 2.4f else 1.1f

    drawRoundRect(
        color = rimColor,
        topLeft = Offset(left, top),
        size = Size(side, faceHeight),
        cornerRadius = cr,
        style = Stroke(width = rimStroke)
    )

    if (isHinted || isPreviewed) {
        drawRoundRect(
            color = (if (isHinted) goldAccent else PuddlePalette.DewAqua)
                .copy(alpha = 0.12f + 0.10f * pulse),
            topLeft = Offset(left, top),
            size = Size(side, faceHeight),
            cornerRadius = cr
        )
    }

    // 6. Carved botanical symbol
    drawTileSymbol(
        tileColor = tileColor,
        center = Offset(left + side * 0.5f, top + faceHeight * 0.52f),
        radius = side * if (highContrastSymbol) 0.25f else 0.22f,
        color = if (highContrastSymbol) Color.White else swatch.symbolOnStone,
        alpha = if (isHinted || isPreviewed || highContrastSymbol) 0.98f else 0.84f
    )
}

private fun DrawScope.drawPondKoiIfSafe(
    isWaterVisible: BooleanArray,
    gridSize: Int,
    cellSize: Float,
    koiClock: Float,
    ambientPhase: Float,
    koiColor: Color,
    secondaryGoldKoi: Boolean,
    goldColor: Color
) {
    // Find an interior water tile (ideally surrounded by water) as a calm pond anchor
    var bestIdx = -1
    var bestNeighbors = -1
    var secondIdx = -1

    for (r in 0 until gridSize) {
        for (c in 0 until gridSize) {
            val idx = r * gridSize + c
            if (!isWaterVisible[idx]) continue
            var n = 0
            if (r > 0 && isWaterVisible[idx - gridSize]) n++
            if (r + 1 < gridSize && isWaterVisible[idx + gridSize]) n++
            if (c > 0 && isWaterVisible[idx - 1]) n++
            if (c + 1 < gridSize && isWaterVisible[idx + 1]) n++
            if (n > bestNeighbors) {
                secondIdx = bestIdx
                bestNeighbors = n
                bestIdx = idx
            } else if (n >= 2 && secondIdx == -1) {
                secondIdx = idx
            }
        }
    }

    if (bestIdx >= 0 && bestNeighbors >= 2) {
        val anchorR = bestIdx / gridSize
        val anchorC = bestIdx % gridSize
        val baseCx = (anchorC + 0.5f) * cellSize
        val baseCy = (anchorR + 0.5f) * cellSize
        val orbitR = cellSize * if (bestNeighbors == 4) 0.55f else 0.28f

        val x = baseCx + cos(koiClock) * orbitR
        val y = baseCy + sin(koiClock * 2f) * orbitR * 0.65f
        val dx = -sin(koiClock) * orbitR
        val dy = 2f * cos(koiClock * 2f) * orbitR * 0.65f
        val checkCol = (x / cellSize).toInt().coerceIn(0, gridSize - 1)
        val checkRow = (y / cellSize).toInt().coerceIn(0, gridSize - 1)

        if (isWaterVisible[checkRow * gridSize + checkCol]) {
            val heading = (atan2(dy, dx) * 180f / PI.toFloat())
            drawSwimmingKoi(
                center = Offset(x, y),
                headingDeg = heading,
                bodyLength = cellSize * 0.68f,
                swimPhase = ambientPhase * 4f,
                bodyColor = koiColor,
                alpha = 0.46f
            )
        }
    }

    if (secondaryGoldKoi && secondIdx >= 0 && secondIdx != bestIdx) {
        val anchorR = secondIdx / gridSize
        val anchorC = secondIdx % gridSize
        val baseCx = (anchorC + 0.5f) * cellSize
        val baseCy = (anchorR + 0.5f) * cellSize
        val orbitR = cellSize * 0.28f

        val phase2 = koiClock + 2.4f
        val x = baseCx + sin(phase2) * orbitR
        val y = baseCy + cos(phase2) * orbitR
        val dx = cos(phase2) * orbitR
        val dy = -sin(phase2) * orbitR
        val checkCol = (x / cellSize).toInt().coerceIn(0, gridSize - 1)
        val checkRow = (y / cellSize).toInt().coerceIn(0, gridSize - 1)

        if (isWaterVisible[checkRow * gridSize + checkCol]) {
            val heading = (atan2(dy, dx) * 180f / PI.toFloat())
            drawSwimmingKoi(
                center = Offset(x, y),
                headingDeg = heading,
                bodyLength = cellSize * 0.52f,
                swimPhase = ambientPhase * 4.5f + 1.2f,
                bodyColor = goldColor,
                alpha = 0.40f
            )
        }
    }
}

private fun DrawScope.drawMeniscusSegment(
    start: Offset,
    end: Offset,
    glow: Color,
    core: Color,
    width: Float
) {
    drawLine(
        color = glow,
        start = start,
        end = end,
        strokeWidth = width * 2.4f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = core,
        start = start,
        end = end,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawMeniscusArc(
    topLeft: Offset,
    size: Size,
    startAngle: Float,
    glow: Color,
    core: Color,
    width: Float
) {
    drawArc(
        color = glow,
        startAngle = startAngle,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = topLeft,
        size = size,
        style = Stroke(width = width * 2.4f, cap = StrokeCap.Round)
    )
    drawArc(
        color = core,
        startAngle = startAngle,
        sweepAngle = 90f,
        useCenter = false,
        topLeft = topLeft,
        size = size,
        style = Stroke(width = width, cap = StrokeCap.Round)
    )
}

private fun computeTileWaveT(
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

private fun springPetalUnfurl(t: Float): Float {
    return when {
        t < 0.48f -> {
            val p = t / 0.48f
            0.15f + p * 1.03f // 0.15 -> 1.18 bloom overshoot
        }
        t < 0.78f -> {
            val p = (t - 0.48f) / 0.30f
            1.18f - p * 0.22f // 1.18 -> 0.96 settle
        }
        else -> {
            val p = (t - 0.78f) / 0.22f
            0.96f + p * 0.04f // 0.96 -> 1.00 rest
        }
    }
}
