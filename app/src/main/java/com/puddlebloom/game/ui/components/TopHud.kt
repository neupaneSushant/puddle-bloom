package com.puddlebloom.game.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.ui.theme.PuddlePalette

@Composable
fun TopHud(
    session: GameSession,
    dailyStreak: Int,
    soundEnabled: Boolean,
    onOpenLevels: () -> Unit,
    onToggleDailyMode: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowDrops = session.dropsLeft <= 2 && session.bloomPercent < 100
    val infinite = rememberInfiniteTransition(label = "hudPulse")
    val lowDropScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowDrops) 1.09f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lowDropScale"
    )

    val dropColor by animateColorAsState(
        targetValue = when {
            session.dropsLeft <= 1 && session.bloomPercent < 100 -> PuddlePalette.CoralAlert
            session.dropsLeft == 2 && session.bloomPercent < 100 -> PuddlePalette.SunGold
            else -> PuddlePalette.DewCyan
        },
        animationSpec = tween(250),
        label = "dropColor"
    )

    val animatedBloom by animateFloatAsState(
        targetValue = session.bloomFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "bloomBar"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Row 1: Mode / Level selector + Utility icon buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Level Map / Mode pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(PuddlePalette.GlassSurface)
                    .border(1.dp, PuddlePalette.GlassBorder, RoundedCornerShape(50))
                    .clickable(onClick = onOpenLevels)
                    .padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Levels",
                    tint = PuddlePalette.DewCyan,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (session.mode == GameMode.DAILY) {
                            "DAILY BLOOM"
                        } else {
                            "LEVEL ${session.levelNumber}"
                        },
                        color = PuddlePalette.CreamWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1
                    )
                    Text(
                        text = if (session.mode == GameMode.DAILY) {
                            session.level.dailyDateIso ?: "Today"
                        } else {
                            "${session.level.config.tierName} · ${session.board.size}×${session.board.size}"
                        },
                        color = PuddlePalette.MistText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Right utility icons: Daily toggle (with streak), Sound, Help
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Daily Challenge quick toggle chip
                val inDaily = session.mode == GameMode.DAILY
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (inDaily) PuddlePalette.SunGold.copy(alpha = 0.22f)
                            else PuddlePalette.GlassSurface
                        )
                        .border(
                            width = 1.dp,
                            color = if (inDaily) PuddlePalette.SunGold else PuddlePalette.GlassBorder,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onToggleDailyMode)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (dailyStreak > 0) Icons.Rounded.LocalFireDepartment else Icons.Rounded.CalendarMonth,
                        contentDescription = "Daily Challenge",
                        tint = if (inDaily || dailyStreak > 0) PuddlePalette.SunGold else PuddlePalette.MistText,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (dailyStreak > 0) "$dailyStreak" else "Daily",
                        color = if (inDaily) PuddlePalette.SunGold else PuddlePalette.CreamWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                HudIconCircle(
                    icon = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = "Toggle sound",
                    tint = if (soundEnabled) PuddlePalette.CreamWhite else PuddlePalette.SubtleText,
                    onClick = onToggleSound
                )

                HudIconCircle(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = "How to play",
                    tint = PuddlePalette.MistText,
                    onClick = onOpenHelp
                )
            }
        }

        // Row 2: Raindrop Meter + Bloom Progress Glass Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(PuddlePalette.GlassSurface)
                .border(1.dp, PuddlePalette.GlassBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Big Raindrop Counter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.scale(lowDropScale)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(dropColor.copy(alpha = 0.18f))
                        .border(1.5.dp, dropColor.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = "Raindrops left",
                        tint = dropColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(9.dp))
                Column {
                    Text(
                        text = "${session.dropsLeft}",
                        color = if (isLowDrops) dropColor else PuddlePalette.CreamWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 24.sp
                    )
                    Text(
                        text = if (session.dropsLeft == 1) "DROP LEFT" else "DROPS LEFT",
                        color = PuddlePalette.MistText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    )
                }
            }

            // Right: Bloom % bar + Par / Used stats
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${session.bloomPercent}% Bloomed",
                        color = PuddlePalette.CreamWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Used ${session.dropsUsed}",
                            color = PuddlePalette.MistText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PuddlePalette.SunGold.copy(alpha = 0.16f))
                                .border(1.dp, PuddlePalette.SunGold.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "PAR ${session.par}",
                                color = PuddlePalette.SunGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }

                // Liquid bloom progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(9.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF0A1724))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedBloom.coerceAtLeast(0.03f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        PuddlePalette.DewCyan,
                                        PuddlePalette.MintGlow,
                                        PuddlePalette.SunGold
                                    )
                                )
                            )
                    )
                }

                // Visual raindrop dots row (shows remaining vs spent at a glance)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                ) {
                    val totalSlots = (session.dropsUsed + session.dropsLeft).coerceAtLeast(1)
                    val dotSpacing = size.width / totalSlots.toFloat()
                    val dotRadius = (dotSpacing * 0.26f).coerceIn(2.2f, 3.6f)
                    for (i in 0 until totalSlots) {
                        val remaining = i < session.dropsLeft
                        val cx = dotSpacing * (i + 0.5f)
                        val cy = size.height * 0.5f
                        drawCircle(
                            color = if (remaining) dropColor.copy(alpha = 0.92f) else Color(0x337EA6C4),
                            radius = dotRadius,
                            center = androidx.compose.ui.geometry.Offset(cx, cy)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudIconCircle(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(PuddlePalette.GlassSurface)
            .border(1.dp, PuddlePalette.GlassBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}
