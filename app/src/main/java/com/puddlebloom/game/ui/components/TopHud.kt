package com.puddlebloom.game.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cottage
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.ui.theme.ArtisanalSansFont
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette

@Composable
fun TopHud(
    session: GameSession,
    biome: GardenBiome,
    dailyStreak: Int,
    onNavigateHome: () -> Unit,
    onOpenSagaMap: () -> Unit,
    onToggleDailyMode: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowDrops = session.dropsLeft <= 2 && session.bloomPercent < 100
    val infinite = rememberInfiniteTransition(label = "dewdropTension")
    val tensionScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isLowDrops) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 580, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tensionScale"
    )

    val dewTint by animateColorAsState(
        targetValue = when {
            session.dropsLeft <= 1 && session.bloomPercent < 100 -> PuddlePalette.VermilionSeal
            session.dropsLeft == 2 && session.bloomPercent < 100 -> PuddlePalette.KintsugiGold
            else -> PuddlePalette.DewAqua
        },
        animationSpec = tween(280),
        label = "dewTint"
    )

    val animatedBloom by animateFloatAsState(
        targetValue = session.bloomFraction.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bloomBar"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Row 1: Sanctuary Home Seal + Editorial Chapter Plaque + Daily & Settings Seals
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                CeramicIconMedallion(
                    icon = Icons.Rounded.Cottage,
                    contentDescription = "Sanctuary Home",
                    tint = PuddlePalette.PorcelainCream,
                    goldRim = biome.kintsugiGold.copy(alpha = 0.45f),
                    onClick = onNavigateHome
                )

                // Editorial Level & Biome Plaque (opens Saga River Map)
                Row(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(PuddlePalette.LacquerSurface)
                        .border(1.1.dp, biome.kintsugiGold.copy(alpha = 0.42f), RoundedCornerShape(50))
                        .clickable(onClick = onOpenSagaMap)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = "Saga Map",
                        tint = biome.kintsugiGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Column {
                        Text(
                            text = if (session.mode == GameMode.DAILY) {
                                "Daily Sanctuary"
                            } else {
                                "Garden ${session.levelNumber}"
                            },
                            fontFamily = EditorialSerifFont,
                            color = PuddlePalette.PorcelainCream,
                            fontSize = 16.sp,
                            lineHeight = 18.sp,
                            maxLines = 1
                        )
                        Text(
                            text = if (session.mode == GameMode.DAILY) {
                                session.level.dailyDateIso ?: "Worldwide Pond"
                            } else {
                                "${biome.subtitle} · ${session.board.size}×${session.board.size}"
                            },
                            fontFamily = EditorialSerifFont,
                            fontStyle = FontStyle.Italic,
                            color = PuddlePalette.CeladonMist,
                            fontSize = 11.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val inDaily = session.mode == GameMode.DAILY
                Row(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (inDaily) biome.kintsugiGold.copy(alpha = 0.24f)
                            else PuddlePalette.LacquerSurface
                        )
                        .border(
                            width = 1.1.dp,
                            color = if (inDaily) biome.kintsugiGold else PuddlePalette.GlassRim,
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onToggleDailyMode)
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Daily Challenge",
                        tint = if (inDaily || dailyStreak > 0) biome.kintsugiGold else PuddlePalette.CeladonMist,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (dailyStreak > 0) "$dailyStreak" else "Daily",
                        fontFamily = ArtisanalSansFont,
                        color = if (inDaily) biome.kintsugiGold else PuddlePalette.PorcelainCream,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                CeramicIconMedallion(
                    icon = Icons.Rounded.Tune,
                    contentDescription = "Journal & Settings",
                    tint = PuddlePalette.PorcelainCream,
                    goldRim = PuddlePalette.GlassRim,
                    onClick = onOpenSettings
                )
            }
        }

        // Row 2: Handcrafted Crystal Dewdrop Vessel + Bamboo Dewdrop Stem Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            PuddlePalette.LacquerSurface,
                            PuddlePalette.LacquerElevated.copy(alpha = 0.88f)
                        )
                    )
                )
                .border(1.1.dp, biome.kintsugiGold.copy(alpha = 0.34f), RoundedCornerShape(22.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Custom Canvas 3D Crystal Teardrop Vessel + Serif Numeral
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.scale(tensionScale)
            ) {
                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val fillRatio = (session.dropsLeft.toFloat() / session.dropLimit.coerceAtLeast(1).toFloat())
                        .coerceIn(0f, 1f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.54f
                        val r = size.minDimension * 0.36f

                        // Outer gold halo
                        drawCircle(
                            color = dewTint.copy(alpha = 0.16f),
                            radius = size.minDimension * 0.48f,
                            center = Offset(cx, cy - 2f)
                        )

                        // Sculpted 3D teardrop contour
                        val dropPath = Path().apply {
                            moveTo(cx, cy - r * 1.22f)
                            cubicTo(cx + r * 0.88f, cy - r * 0.2f, cx + r * 1.0f, cy + r * 0.45f, cx + r * 0.78f, cy + r * 0.82f)
                            cubicTo(cx + r * 0.52f, cy + r * 1.18f, cx - r * 0.52f, cy + r * 1.18f, cx - r * 0.78f, cy + r * 0.82f)
                            cubicTo(cx - r * 1.0f, cy + r * 0.45f, cx - r * 0.88f, cy - r * 0.2f, cx, cy - r * 1.22f)
                            close()
                        }
                        drawPath(
                            path = dropPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.75f + 0.2f * fillRatio),
                                    dewTint,
                                    biome.waterDeep
                                ),
                                startY = cy - r * 1.2f,
                                endY = cy + r * 1.15f
                            )
                        )
                        drawPath(
                            path = dropPath,
                            color = Color.White.copy(alpha = 0.55f),
                            style = Stroke(width = 1.2f)
                        )
                        // Specular glass highlight crescent
                        drawCircle(
                            color = Color.White.copy(alpha = 0.78f),
                            radius = r * 0.20f,
                            center = Offset(cx - r * 0.28f, cy + r * 0.18f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column {
                    Text(
                        text = "${session.dropsLeft}",
                        fontFamily = EditorialSerifFont,
                        color = if (isLowDrops) dewTint else PuddlePalette.PorcelainCream,
                        fontSize = 27.sp,
                        lineHeight = 27.sp
                    )
                    Text(
                        text = if (session.dropsLeft == 1) "DEWDROP" else "DEWDROPS",
                        fontFamily = ArtisanalSansFont,
                        color = PuddlePalette.CeladonMist,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    )
                }
            }

            // Right: Editorial Bloom Gauge + Kintsugi Par Seal + Hanging Dewdrop Bamboo Branch
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${session.bloomPercent}% Bloomed",
                        fontFamily = EditorialSerifFont,
                        color = PuddlePalette.PorcelainCream,
                        fontSize = 15.sp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${session.dropsUsed} spent",
                            fontFamily = ArtisanalSansFont,
                            color = PuddlePalette.CeladonMist,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(biome.kintsugiGold.copy(alpha = 0.18f))
                                .border(1.dp, biome.kintsugiGold.copy(alpha = 0.6f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "PAR ${session.par}",
                                fontFamily = ArtisanalSansFont,
                                color = PuddlePalette.KintsugiGoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }

                // Liquid Watercolor Gauge with Gold Meniscus Tip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(PuddlePalette.LacquerDeep)
                        .border(0.8.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedBloom.coerceAtLeast(0.04f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        biome.waterShallow,
                                        PuddlePalette.JadeAccent,
                                        biome.kintsugiGold
                                    )
                                )
                            )
                    )
                }

                // Botanical Stem with Glistening Hanging Teardrop Dewdrops
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(11.dp)
                ) {
                    val totalSlots = (session.dropsUsed + session.dropsLeft).coerceIn(1, 20)
                    // Subtle curved bamboo twig across top
                    val stemPath = Path().apply {
                        moveTo(2f, 2.5f)
                        quadraticTo(size.width * 0.5f, 0.5f, size.width - 2f, 2.8f)
                    }
                    drawPath(
                        path = stemPath,
                        color = biome.kintsugiGold.copy(alpha = 0.34f),
                        style = Stroke(width = 1.2f, cap = StrokeCap.Round)
                    )

                    val slotW = size.width / totalSlots.toFloat()
                    val r = (slotW * 0.24f).coerceIn(2.2f, 4.0f)
                    for (i in 0 until totalSlots) {
                        val remaining = i < session.dropsLeft
                        val cx = slotW * (i + 0.5f)
                        val cy = 6.8f
                        if (remaining) {
                            val miniDrop = Path().apply {
                                moveTo(cx, cy - r * 1.15f)
                                quadraticTo(cx + r, cy + r * 0.3f, cx, cy + r)
                                quadraticTo(cx - r, cy + r * 0.3f, cx, cy - r * 1.15f)
                                close()
                            }
                            drawPath(miniDrop, color = dewTint.copy(alpha = 0.94f))
                            drawCircle(
                                color = Color.White.copy(alpha = 0.75f),
                                radius = r * 0.28f,
                                center = Offset(cx - r * 0.22f, cy + r * 0.1f)
                            )
                        } else {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.16f),
                                radius = r * 0.58f,
                                center = Offset(cx, cy),
                                style = Stroke(width = 1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CeramicIconMedallion(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    goldRim: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(PuddlePalette.LacquerSurface)
            .border(1.1.dp, goldRim, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}
