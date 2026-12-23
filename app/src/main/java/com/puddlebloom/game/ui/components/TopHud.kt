package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.ui.theme.CartoonTitleFont
import com.puddlebloom.game.ui.theme.GameBodyFont
import com.puddlebloom.game.ui.theme.PuddlePalette

/**
 * Exact Gameplay Top HUD from the center panel of the reference graphics:
 * - Floating top-left Royal-Purple Pill Badge: "Level 12" (or "Daily")
 * - Cream-Parchment 3D Card divided in half:
 *   - Left:  "Drops" + Glossy 3D Blue Raindrop + bold "8"
 *   - Right: "Stars" + 3 Plump Glossy 3D Golden Stars (live star target!)
 * - Top-right Glossy 3D Purple Circle Pause ("||") Button
 */
@Composable
fun TopHud(
    session: GameSession,
    onOpenLevels: () -> Unit,
    onOpenPauseMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowDrops = session.dropsLeft <= 2 && session.bloomPercent < 100
    val infinite = rememberInfiniteTransition(label = "lowDropsPulse")
    val dropPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowDrops) 1.12f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dropPulse"
    )

    // Live projected stars based on drops used vs par
    val projectedStars = when {
        session.dropsUsed <= session.par -> 3
        session.dropsUsed == session.par + 1 -> 2
        else -> 1
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Cream HUD Card with overlapping top-left Purple "Level X" Pill
        Box(
            modifier = Modifier.weight(1f)
        ) {
            CreamParchmentCard(
                cornerRadius = 22.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 11.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Half: Drops + Glossy Blue Water Droplet + Count
                    Column(
                        modifier = Modifier.weight(0.95f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Drops",
                            fontFamily = GameBodyFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = PuddlePalette.BrownInk,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(dropPulse)
                        ) {
                            // 3D Glossy Blue Raindrop Icon
                            Canvas(modifier = Modifier.size(28.dp)) {
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.54f
                                val r = size.minDimension * 0.42f
                                val p = Path().apply {
                                    moveTo(cx, cy - r * 1.12f)
                                    cubicTo(cx + r * 0.78f, cy - r * 0.18f, cx + r * 0.92f, cy + r * 0.40f, cx + r * 0.72f, cy + r * 0.74f)
                                    cubicTo(cx + r * 0.48f, cy + r * 1.08f, cx - r * 0.48f, cy + r * 1.08f, cx - r * 0.72f, cy + r * 0.74f)
                                    cubicTo(cx - r * 0.92f, cy + r * 0.40f, cx - r * 0.78f, cy - r * 0.18f, cx, cy - r * 1.12f)
                                    close()
                                }
                                drawPath(
                                    path = p,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF8BE0FF), Color(0xFF249BFF), Color(0xFF0E63C9))
                                    )
                                )
                                drawPath(
                                    path = p,
                                    color = Color(0xFF09428A),
                                    style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round)
                                )
                                val glint = Path().apply {
                                    moveTo(cx - r * 0.30f, cy + r * 0.08f)
                                    quadraticTo(cx - r * 0.48f, cy + r * 0.42f, cx - r * 0.22f, cy + r * 0.66f)
                                }
                                drawPath(
                                    path = glint,
                                    color = Color.White.copy(alpha = 0.78f),
                                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${session.dropsLeft}",
                                fontFamily = CartoonTitleFont,
                                color = if (isLowDrops) PuddlePalette.BadgeRedBottom else PuddlePalette.PlumInk,
                                fontSize = 30.sp,
                                lineHeight = 30.sp
                            )
                        }
                    }

                    // Center Vertical Caramel Divider
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(PuddlePalette.CreamDivider)
                    )

                    // Right Half: Stars + 3 Plump 3D Golden Stars + Par hint
                    Column(
                        modifier = Modifier.weight(1.25f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Stars  (Par ${session.par})",
                            fontFamily = GameBodyFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = PuddlePalette.BrownInk,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Canvas(
                            modifier = Modifier
                                .width(108.dp)
                                .height(30.dp)
                        ) {
                            val r = size.height * 0.46f
                            val xs = listOf(size.width * 0.17f, size.width * 0.50f, size.width * 0.83f)
                            for (i in 0..2) {
                                drawGlossy3DStar(
                                    center = Offset(xs[i], size.height * 0.52f),
                                    radius = r,
                                    earned = i < projectedStars
                                )
                            }
                        }
                    }
                }
            }

            // Floating Overlapping Top-Left Royal-Purple "Level X" Pill Badge
            Box(
                modifier = Modifier
                    .offset(x = 12.dp, y = 0.dp)
                    .shadow(4.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PuddlePalette.PurpleTop, PuddlePalette.PurpleBottom)
                        )
                    )
                    .border(1.6.dp, PuddlePalette.PurpleOutline, RoundedCornerShape(50))
                    .clickable(onClick = onOpenLevels)
                    .padding(horizontal = 14.dp, vertical = 3.dp)
            ) {
                OutlinedCartoonText(
                    text = if (session.mode == GameMode.DAILY) {
                        "Daily · ${session.bloomPercent}%"
                    } else {
                        "Level ${session.levelNumber} · ${session.bloomPercent}%"
                    },
                    fontSize = 14.sp,
                    outlineColor = PuddlePalette.PurpleOutline,
                    strokeWidthPx = 5.5f,
                    shadowOffsetYDp = 1.dp
                )
            }
        }

        // Top-Right Glossy Purple Circle Pause Button ("||")
        CandyPurpleIconButton(
            icon = Icons.Rounded.Pause,
            contentDescription = "Pause & Menu",
            size = 50.dp,
            onClick = onOpenPauseMenu,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
