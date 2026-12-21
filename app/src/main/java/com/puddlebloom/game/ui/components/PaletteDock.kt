package com.puddlebloom.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.roundToInt

/**
 * Tactile bottom dock containing:
 * - Subtle helper toast (e.g. when tapping a colour with 0 touching tiles -> 0 drops spent)
 * - 4 or 5 chunky glossy botanical pebble colour buttons (the entire control scheme!)
 * - Clean Undo (1 free per level, then Ad), Hint (1 free/day, then Ad), and Restart (always free) bar
 */
@Composable
fun PaletteDock(
    colorCount: Int,
    productiveColors: Set<Int>,
    hintedColorId: Int?,
    noOpShakeColorId: Int?,
    noOpShakeTrigger: Long,
    helperMessage: String?,
    canUndo: Boolean,
    isUndoFree: Boolean,
    isHintFree: Boolean,
    enabled: Boolean,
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Soft micro-feedback pill (keeps fixed tiny slot so board never jumps!)
        Box(
            modifier = Modifier.height(22.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = helperMessage != null,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(300))
            ) {
                Text(
                    text = helperMessage.orEmpty(),
                    color = PuddlePalette.MistText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp
                )
            }
        }

        // Tactile colour pebble row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            palette.forEach { tileColor ->
                val isProductive = tileColor.id in productiveColors
                val isHinted = hintedColorId == tileColor.id
                val shouldShake = noOpShakeColorId == tileColor.id

                ColorPebbleButton(
                    tileColor = tileColor,
                    isProductive = isProductive,
                    isHinted = isHinted,
                    shakeTrigger = if (shouldShake) noOpShakeTrigger else 0L,
                    enabled = enabled,
                    onClick = { onColorTap(tileColor.id) },
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 74.dp)
                        .aspectRatio(0.95f)
                )
            }
        }

        // Action pills: Undo, Hint, Restart
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ActionPillButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                label = "Undo",
                badgeText = if (isUndoFree) "1 FREE" else "AD",
                badgeIsAd = !isUndoFree,
                enabled = canUndo && enabled,
                onClick = onUndo,
                modifier = Modifier.weight(1f)
            )

            ActionPillButton(
                icon = Icons.Rounded.Lightbulb,
                label = "Hint",
                badgeText = if (isHintFree) "FREE" else "AD",
                badgeIsAd = !isHintFree,
                enabled = enabled,
                highlightGold = hintedColorId != null,
                onClick = onHint,
                modifier = Modifier.weight(1f)
            )

            ActionPillButton(
                icon = Icons.Rounded.Refresh,
                label = "Restart",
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
private fun ColorPebbleButton(
    tileColor: TileColor,
    isProductive: Boolean,
    isHinted: Boolean,
    shakeTrigger: Long,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatch = PuddlePalette.swatchFor(tileColor)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.89f else 1f,
        animationSpec = tween(durationMillis = 90),
        label = "pebblePress"
    )

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0L) {
            shakeOffset.snapTo(0f)
            val keyframes = listOf(-10f, 10f, -7f, 6f, -3f, 0f)
            for (target in keyframes) {
                shakeOffset.animateTo(target, animationSpec = tween(38))
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "hintHalo")
    val hintPulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = if (isHinted) 1.07f else 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hintScale"
    )

    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(pressScale * if (isHinted) hintPulse else 1f)
            .alpha(if (isProductive || isHinted) 1f else 0.62f)
            .shadow(
                elevation = if (isHinted) 16.dp else 10.dp,
                shape = shape,
                ambientColor = swatch.bloomedFill,
                spotColor = if (isHinted) PuddlePalette.SunGold else swatch.bloomedDeep
            )
            .clip(shape)
            .border(
                width = if (isHinted) 2.6.dp else 1.4.dp,
                color = if (isHinted) PuddlePalette.SunGold else Color.White.copy(alpha = 0.36f),
                shape = shape
            )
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
            val cr = CornerRadius(size.minDimension * 0.30f, size.minDimension * 0.30f)

            // Glossy 3D pebble gradient
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        swatch.bloomedHighlight,
                        swatch.bloomedFill,
                        swatch.bloomedDeep
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = cr
            )

            // Top specular dewdrop sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.48f),
                        Color.Transparent
                    ),
                    startY = size.height * 0.05f,
                    endY = size.height * 0.48f
                ),
                topLeft = Offset(size.width * 0.10f, size.height * 0.06f),
                size = Size(size.width * 0.80f, size.height * 0.40f),
                cornerRadius = CornerRadius(size.minDimension * 0.22f, size.minDimension * 0.22f)
            )

            // Crisp botanical vector symbol
            drawTileSymbol(
                tileColor = tileColor,
                center = Offset(size.width * 0.5f, size.height * 0.53f),
                radius = size.minDimension * 0.24f,
                color = swatch.symbolOnBloomed,
                alpha = 0.98f
            )
        }

        if (isHinted) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PuddlePalette.SunGold)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "BEST",
                    color = PuddlePalette.NightSkyTop,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    icon: ImageVector,
    label: String,
    badgeText: String,
    badgeIsAd: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor = when {
        highlightGold -> PuddlePalette.SunGold
        enabled -> PuddlePalette.GlassBorder
        else -> Color(0x22FFFFFF)
    }

    Row(
        modifier = modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(PuddlePalette.GlassSurface)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlightGold) PuddlePalette.SunGold else PuddlePalette.CreamWhite,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(6.dp))
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = label,
                color = PuddlePalette.CreamWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 13.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (badgeIsAd) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = PuddlePalette.SunGold,
                        modifier = Modifier.size(10.dp)
                    )
                }
                Text(
                    text = badgeText,
                    color = if (badgeIsAd) PuddlePalette.SunGold else PuddlePalette.MintGlow,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    lineHeight = 10.sp
                )
            }
        }
    }
}
