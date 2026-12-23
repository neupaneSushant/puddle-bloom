package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.CartoonTitleFont
import com.puddlebloom.game.ui.theme.GameBodyFont
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.roundToInt

/**
 * Exact Gameplay Bottom Controls from the reference graphics:
 * 1. Cream "Hint — Try the red colour!" Card (slides in smoothly when Hint is tapped!)
 * 2. Carved Walnut Wooden Plank Palette Tray holding the 4 or 5 Glossy 3D Jelly Colour Buttons
 *    (with radiant golden-white halo around the hinted/recommended colour button!)
 * 3. Three Glossy 3D Purple Action Buttons on the grass below:
 *    - Undo (with red "1" badge when free undo is available)
 *    - Hint (with glowing yellow Lightbulb & red "1" badge when free daily hint is available)
 *    - Restart
 */
@Composable
fun PaletteDock(
    colorCount: Int,
    productiveColors: Set<Int>,
    hintedColorId: Int?,
    onboardingSuggestedColorId: Int?,
    noOpShakeColorId: Int?,
    noOpShakeTrigger: Long,
    helperMessage: String?,
    canUndo: Boolean,
    freeUndoRemaining: Int,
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Optional Cream "Hint — Try the red colour!" Card (exact match to bottom strip!)
        if (hintedColorId != null) {
            val hintedTile = TileColor.fromId(hintedColorId)
            HintSuggestionStripCard(
                colorWord = hintedTile.displayName.lowercase()
            )
        } else if (helperMessage != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PuddlePalette.CreamCardMid)
                    .border(1.5.dp, PuddlePalette.CreamCardLip, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = helperMessage,
                    fontFamily = GameBodyFont,
                    fontWeight = FontWeight.Bold,
                    color = PuddlePalette.BrownInk,
                    fontSize = 12.sp
                )
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Carved Walnut Wooden Plank Palette Tray
        val woodShape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, woodShape, ambientColor = Color(0x661C3806), spotColor = Color(0x661C3806))
                .clip(woodShape)
                .background(PuddlePalette.WoodLip)
                .padding(bottom = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(woodShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PuddlePalette.WoodTop,
                                PuddlePalette.WoodMid,
                                PuddlePalette.WoodBottom
                            )
                        )
                    )
                    .border(2.dp, PuddlePalette.WoodRimHighlight, woodShape)
            ) {
                // Subtle wood-grain horizontal lines inside the plank
                Canvas(modifier = Modifier.matchParentSize()) {
                    val grainColor = Color(0x263B1D05)
                    drawLine(
                        color = grainColor,
                        start = Offset(18f, size.height * 0.28f),
                        end = Offset(size.width - 18f, size.height * 0.28f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = grainColor,
                        start = Offset(28f, size.height * 0.72f),
                        end = Offset(size.width - 28f, size.height * 0.72f),
                        strokeWidth = 2f,
                        cap = StrokeCap.Round
                    )
                }

                // 4 or 5 Glossy 3D Jelly Colour Buttons inside the Wooden Tray
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    palette.forEach { tileColor ->
                        val isProductive = tileColor.id in productiveColors
                        val isHighlighted = hintedColorId == tileColor.id || onboardingSuggestedColorId == tileColor.id
                        val shouldShake = noOpShakeColorId == tileColor.id

                        WoodenDockJellyButton(
                            tileColor = tileColor,
                            isProductive = isProductive,
                            isHighlighted = isHighlighted,
                            highContrastSymbol = highContrastSymbols,
                            shakeTrigger = if (shouldShake) noOpShakeTrigger else 0L,
                            enabled = enabled,
                            onPressStateChanged = { pressed ->
                                onPreviewColorChanged(if (pressed && isProductive) tileColor.id else null)
                            },
                            onClick = { onColorTap(tileColor.id) },
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 68.dp)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }

        // Bottom 3 Glossy Purple Action Buttons: Undo, Hint, Restart (with Red "1" Badges!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val undoBadge = when {
                !canUndo -> null
                isPremiumAdFree -> null
                freeUndoRemaining > 0 -> "$freeUndoRemaining"
                else -> "AD"
            }
            CandyPurpleIconButton(
                icon = Icons.AutoMirrored.Rounded.Undo,
                contentDescription = "Undo",
                label = "Undo",
                badgeText = undoBadge,
                size = 52.dp,
                enabled = canUndo && enabled,
                onClick = onUndo
            )

            val hintBadge = when {
                isPremiumAdFree -> null
                isHintFree -> "1"
                else -> "AD"
            }
            CandyPurpleIconButton(
                icon = Icons.Rounded.Lightbulb,
                contentDescription = "Hint",
                label = "Hint",
                iconTint = PuddlePalette.StarGoldMid,
                badgeText = hintBadge,
                size = 52.dp,
                enabled = enabled,
                onClick = onHint
            )

            CandyPurpleIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = "Restart",
                label = "Restart",
                size = 52.dp,
                enabled = true,
                onClick = onRestart
            )
        }
    }
}

/**
 * Exact Cream "Hint — Try the red colour!" card from the bottom-right strip of the reference!
 */
@Composable
fun HintSuggestionStripCard(
    colorWord: String,
    modifier: Modifier = Modifier
) {
    CreamParchmentCard(
        cornerRadius = 20.dp,
        modifier = modifier.fillMaxWidth(0.88f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 3D Glowing Yellow Lightbulb Icon
            Canvas(modifier = Modifier.size(34.dp)) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.42f
                val r = size.minDimension * 0.34f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28)),
                        center = Offset(cx - 2f, cy - 2f),
                        radius = r * 1.2f
                    ),
                    radius = r,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFFB26A00),
                    radius = r,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.8.dp.toPx())
                )
                // Screw base
                drawRoundRect(
                    color = Color(0xFF9E9E9E),
                    topLeft = Offset(cx - r * 0.48f, cy + r * 0.85f),
                    size = Size(r * 0.96f, r * 0.58f),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }

            Column {
                Text(
                    text = "Hint",
                    fontFamily = CartoonTitleFont,
                    color = PuddlePalette.PurpleBottom,
                    fontSize = 17.sp,
                    lineHeight = 18.sp
                )
                Text(
                    text = "Try the $colorWord colour!",
                    fontFamily = GameBodyFont,
                    fontWeight = FontWeight.Bold,
                    color = PuddlePalette.BrownInk,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun WoodenDockJellyButton(
    tileColor: TileColor,
    isProductive: Boolean,
    isHighlighted: Boolean,
    highContrastSymbol: Boolean,
    shakeTrigger: Long,
    enabled: Boolean,
    onPressStateChanged: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swatch = PuddlePalette.swatchFor(tileColor)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    LaunchedEffect(pressed) {
        onPressStateChanged(pressed)
    }

    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "dockJellySquash"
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

    val infinite = rememberInfiniteTransition(label = "dockGlow")
    val glowPulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(pressScale * if (isHighlighted) (1.03f + 0.04f * glowPulse) else 1f)
            .alpha(if (isProductive || isHighlighted) 1f else 0.72f)
            .semantics {
                contentDescription = "${tileColor.displayName} ${tileColor.symbolName}"
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Radiant golden-white outer aura ring when active/hinted (matching reference Red tile!)
            if (isHighlighted) {
                val expand = size.minDimension * 0.11f
                val cr = CornerRadius(size.minDimension * 0.30f, size.minDimension * 0.30f)
                drawRoundRect(
                    color = Color(0xFFFFE57F).copy(alpha = 0.65f + 0.30f * glowPulse),
                    topLeft = Offset(-expand, -expand),
                    size = Size(size.width + expand * 2f, size.height + expand * 2f),
                    cornerRadius = cr
                )
            }

            drawGlossyJellyTile(
                tileColor = tileColor,
                swatch = swatch,
                left = 0f,
                top = 0f,
                side = size.minDimension,
                isBloomed = isHighlighted,
                isHinted = isHighlighted,
                highContrastSymbol = highContrastSymbol,
                pulse = glowPulse
            )
        }
    }
}
