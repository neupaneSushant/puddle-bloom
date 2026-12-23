package com.puddlebloom.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.ArtisanalSansFont
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Handcrafted Glazed Porcelain Palette Dock:
 * - Physical 3D glazed ceramic stones with realistic vertical press travel, spring rebound,
 *   orbiting golden firefly hint aura, and live touch-hold frontier preview!
 * - Optional gentle Level-1 first-move ripple whisper ("Tap glowing stone to bloom touching tiles").
 * - Artisanal lacquer Undo, Compass Hint, and Reset Basin seals (supporting ad-free Zen Pass).
 */
@Composable
fun PaletteDock(
    colorCount: Int,
    productiveColors: Set<Int>,
    captureCountsByColor: Map<Int, Int>,
    hintedColorId: Int?,
    onboardingSuggestedColorId: Int?,
    noOpShakeColorId: Int?,
    noOpShakeTrigger: Long,
    helperMessage: String?,
    canUndo: Boolean,
    isUndoFree: Boolean,
    isHintFree: Boolean,
    isPremiumAdFree: Boolean,
    highContrastSymbols: Boolean,
    enabled: Boolean,
    onPreviewColorChanged: (Int?) -> Unit,
    onColorTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(colorCount) { TileColor.paletteFor(colorCount) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Poetic whisper / live micro-feedback slot (fixed height so layout never shifts)
        Box(
            modifier = Modifier.height(22.dp),
            contentAlignment = Alignment.Center
        ) {
            val activeWhisper = helperMessage
                ?: if (onboardingSuggestedColorId != null) {
                    val c = TileColor.fromId(onboardingSuggestedColorId)
                    "Tap ${c.displayName} (${c.symbolName}) to flood touching stones"
                } else null

            androidx.compose.animation.AnimatedVisibility(
                visible = activeWhisper != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(300))
            ) {
                Text(
                    text = activeWhisper.orEmpty(),
                    fontFamily = EditorialSerifFont,
                    fontStyle = FontStyle.Italic,
                    color = PuddlePalette.KintsugiGoldBright,
                    fontSize = 13.sp,
                    letterSpacing = 0.2.sp
                )
            }
        }

        // Row of 3D Glazed Porcelain River Stones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach { tileColor ->
                val isProductive = tileColor.id in productiveColors
                val isHinted = hintedColorId == tileColor.id || onboardingSuggestedColorId == tileColor.id
                val shouldShake = noOpShakeColorId == tileColor.id
                val captureGain = captureCountsByColor[tileColor.id] ?: 0

                GlazedPorcelainStoneButton(
                    tileColor = tileColor,
                    isProductive = isProductive,
                    captureGain = captureGain,
                    isHinted = isHinted,
                    isSolverHint = hintedColorId == tileColor.id,
                    highContrastSymbol = highContrastSymbols,
                    shakeTrigger = if (shouldShake) noOpShakeTrigger else 0L,
                    enabled = enabled,
                    onPressStateChanged = { pressed ->
                        onPreviewColorChanged(if (pressed && isProductive) tileColor.id else null)
                    },
                    onClick = { onColorTap(tileColor.id) },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 76.dp)
                        .aspectRatio(0.92f)
                )
            }
        }

        // Tactile Lacquer Tool Bar: Undo, Compass, Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val undoIsAd = !isUndoFree && !isPremiumAdFree
            LacquerToolButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                label = "Undo",
                badgeText = when {
                    isPremiumAdFree -> "ZEN"
                    isUndoFree -> "1 FREE"
                    else -> "BOOST"
                },
                badgeIsAd = undoIsAd,
                enabled = canUndo && enabled,
                onClick = onUndo,
                modifier = Modifier.weight(1f)
            )

            val hintIsAd = !isHintFree && !isPremiumAdFree
            LacquerToolButton(
                icon = Icons.Rounded.Explore,
                label = "Compass",
                badgeText = when {
                    isPremiumAdFree -> "ZEN"
                    isHintFree -> "DAILY"
                    else -> "BOOST"
                },
                badgeIsAd = hintIsAd,
                enabled = enabled,
                highlightGold = hintedColorId != null,
                onClick = onHint,
                modifier = Modifier.weight(1f)
            )

            LacquerToolButton(
                icon = Icons.Rounded.Refresh,
                label = "Reset",
                badgeText = "FREE",
                badgeIsAd = false,
                enabled = true,
                onClick = onRestart,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GlazedPorcelainStoneButton(
    tileColor: TileColor,
    isProductive: Boolean,
    captureGain: Int,
    isHinted: Boolean,
    isSolverHint: Boolean,
    highContrastSymbol: Boolean,
    shakeTrigger: Long,
    enabled: Boolean,
    onPressStateChanged: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatch = PuddlePalette.swatchFor(tileColor)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    LaunchedEffect(pressed) {
        onPressStateChanged(pressed)
    }

    // Physical spring press travel (depresses downward like a real ceramic mahjong/Azul stone)
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "stoneDepression"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0L) {
            shakeOffset.snapTo(0f)
            for (target in listOf(-9f, 9f, -6f, 5f, -2f, 0f)) {
                shakeOffset.animateTo(target, animationSpec = tween(36))
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "fireflyOrbit")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.98f,
        targetValue = if (isHinted) 1.05f else 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintBreathe"
    )

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    x = shakeOffset.value.roundToInt(),
                    y = (pressProgress * 6f).roundToInt()
                )
            }
            .scale((1f - pressProgress * 0.04f) * if (isHinted) breathe else 1f)
            .alpha(if (isProductive || isHinted) 1f else 0.56f)
            .semantics {
                contentDescription = "${tileColor.displayName} ${tileColor.symbolName}"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 3D base lip height shrinks as you physically press the stone down!
            val maxLip = h * 0.11f
            val activeLip = maxLip * (1f - pressProgress * 0.72f)
            val faceH = h - maxLip
            val corner = size.minDimension * 0.32f
            val cr = CornerRadius(corner, corner)

            // 1. Soft table contact shadow
            drawRoundRect(
                color = Color(0x70020908),
                topLeft = Offset(2f, activeLip + 3f),
                size = Size(w - 4f, faceH),
                cornerRadius = cr
            )

            // 2. Sculpted 3D lower porcelain pedestal lip
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(swatch.petalDeep, swatch.stoneLipShadow, swatch.petalDeep)
                ),
                topLeft = Offset(0f, activeLip),
                size = Size(w, faceH),
                cornerRadius = cr
            )

            // 3. Glossy glazed porcelain top dome
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        swatch.petalHighlight,
                        swatch.petalMain,
                        swatch.petalDeep
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, faceH)
                ),
                topLeft = Offset(0f, 0f),
                size = Size(w, faceH),
                cornerRadius = cr
            )

            // 4. Curved glass glaze specular reflection arc
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.52f),
                        Color.Transparent
                    ),
                    startY = faceH * 0.05f,
                    endY = faceH * 0.46f
                ),
                topLeft = Offset(w * 0.10f, faceH * 0.06f),
                size = Size(w * 0.80f, faceH * 0.38f),
                cornerRadius = CornerRadius(corner * 0.75f, corner * 0.75f)
            )

            // 5. Fine porcelain rim & golden hint halo
            drawRoundRect(
                color = if (isHinted) PuddlePalette.KintsugiGoldBright else Color.White.copy(alpha = 0.38f),
                topLeft = Offset(0f, 0f),
                size = Size(w, faceH),
                cornerRadius = cr,
                style = Stroke(width = if (isHinted) 2.6f else 1.3f)
            )

            // 6. Subtle watermark blossom silhouette + crisp colour-blind emblem
            val faceCenter = Offset(w * 0.5f, faceH * 0.53f)
            drawCircle(
                color = swatch.petalDeep.copy(alpha = 0.28f),
                radius = size.minDimension * 0.29f,
                center = faceCenter
            )
            drawTileSymbol(
                tileColor = tileColor,
                center = faceCenter,
                radius = size.minDimension * if (highContrastSymbol) 0.25f else 0.23f,
                color = if (highContrastSymbol) Color.White else swatch.symbolOnBloom,
                alpha = 0.98f
            )

            // 7. Orbiting golden firefly spark when Hinted or Guided
            if (isHinted) {
                val fx = w * 0.5f + cos(orbitAngle) * (w * 0.44f)
                val fy = faceH * 0.5f + sin(orbitAngle) * (faceH * 0.44f)
                drawCircle(
                    color = PuddlePalette.KintsugiGoldBright.copy(alpha = 0.45f),
                    radius = 7f,
                    center = Offset(fx, fy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = Offset(fx, fy)
                )
            }
        }

        // Floating "+N" tile-gain preview pill while pressing or when Compass Hint is active
        if ((pressed && captureGain > 0) || (isSolverHint && captureGain > 0)) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSolverHint) PuddlePalette.KintsugiGold else PuddlePalette.LacquerDeep
                    )
                    .border(
                        1.dp,
                        PuddlePalette.KintsugiGoldBright,
                        RoundedCornerShape(50)
                    )
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "+$captureGain",
                    fontFamily = ArtisanalSansFont,
                    color = if (isSolverHint) PuddlePalette.LacquerDeep else PuddlePalette.KintsugiGoldBright,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun LacquerToolButton(
    icon: ImageVector,
    label: String,
    badgeText: String,
    badgeIsAd: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "toolPress"
    )

    val borderColor = when {
        highlightGold -> PuddlePalette.KintsugiGold
        enabled -> PuddlePalette.KintsugiGold.copy(alpha = 0.30f)
        else -> Color(0x1FFFFFFF)
    }

    Row(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .alpha(if (enabled) 1f else 0.42f)
            .shadow(if (enabled) 8.dp else 0.dp, shape)
            .clip(shape)
            .background(PuddlePalette.LacquerSurface)
            .border(1.1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlightGold) PuddlePalette.KintsugiGoldBright else PuddlePalette.PorcelainCream,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(7.dp))
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = label,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 14.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (badgeIsAd) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = PuddlePalette.KintsugiGold,
                        modifier = Modifier.size(10.dp)
                    )
                }
                Text(
                    text = badgeText,
                    fontFamily = ArtisanalSansFont,
                    color = if (badgeIsAd) PuddlePalette.KintsugiGold else PuddlePalette.JadeAccent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    lineHeight = 10.sp
                )
            }
        }
    }
}
