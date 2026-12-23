package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.ArtisanalSansFont
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed interface SagaRowItem {
    data class ChapterBanner(val biome: GardenBiome, val rangeText: String) : SagaRowItem
    data class RiverNode(val levelNumber: Int, val biome: GardenBiome) : SagaRowItem
}

/**
 * Full-screen Winding Botanical Koi-Stream Saga Map:
 * - Replaces flat level-grid popups with an organic meandering river winding through all 6 chapters.
 * - Stepping-stone islands sit along sinusoidal river bends, adorned with blooming golden lotuses
 *   for 3-star gardens and pulsing ripple rings on the active frontier stone.
 */
@Composable
fun SagaMapScreen(
    progress: PlayerProgress,
    todayIso: String,
    activeLevelNumber: Int,
    onSelectLevel: (Int) -> Unit,
    onSelectDaily: () -> Unit,
    onBack: () -> Unit
) {
    val maxLevel = (progress.highestUnlockedLevel + 18).coerceAtLeast(110)

    val items = remember(maxLevel) {
        val list = ArrayList<SagaRowItem>(maxLevel + 8)
        val chapters = listOf(
            Triple(PuddlePalette.biomes[0], 1, 5),
            Triple(PuddlePalette.biomes[1], 6, 15),
            Triple(PuddlePalette.biomes[2], 16, 30),
            Triple(PuddlePalette.biomes[3], 31, 60),
            Triple(PuddlePalette.biomes[4], 61, 100),
            Triple(PuddlePalette.biomes[5], 101, maxLevel)
        )
        for ((biome, start, end) in chapters) {
            if (start <= end) {
                val spec = when (biome.id) {
                    0 -> "Gardens 1–5 · 6×6 · 4 Colours"
                    1 -> "Gardens 6–15 · 7×7 · 4 Colours"
                    2 -> "Gardens 16–30 · 8×8 · 5 Colours"
                    3 -> "Gardens 31–60 · 8×8 · 5 Colours"
                    4 -> "Gardens 61–100 · 9×9 · 5 Colours"
                    else -> "Gardens 101+ · 9×9–10×10 · Master"
                }
                list.add(SagaRowItem.ChapterBanner(biome, spec))
                for (lvl in start..end) {
                    list.add(SagaRowItem.RiverNode(lvl, biome))
                }
            }
        }
        list
    }

    val targetIndex = remember(activeLevelNumber, items) {
        items.indexOfFirst { it is SagaRowItem.RiverNode && it.levelNumber == activeLevelNumber }
            .coerceAtLeast(0)
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (targetIndex - 2).coerceAtLeast(0)
    )

    LaunchedEffect(targetIndex) {
        if (targetIndex > 2) {
            listState.scrollToItem((targetIndex - 2).coerceAtLeast(0))
        }
    }

    val infinite = rememberInfiniteTransition(label = "sagaStream")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "nodePulse"
    )
    val riverFlow by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "riverFlow"
    )

    val currentBiome = remember(activeLevelNumber) {
        PuddlePalette.biomeForLevel(activeLevelNumber)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        RainGardenBackground(
            bloomFraction = 0.55f,
            accentColor = currentBiome.waterShallow,
            biome = currentBiome
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar + Daily Sanctuary Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .background(PuddlePalette.LacquerSurface)
                                .border(1.dp, PuddlePalette.GlassRim, CircleShape)
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = PuddlePalette.PorcelainCream,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Saga Stream",
                                fontFamily = EditorialSerifFont,
                                color = PuddlePalette.PorcelainCream,
                                fontSize = 26.sp,
                                lineHeight = 28.sp
                            )
                            Text(
                                text = "${progress.levelsCompleted} Gardens Bloomed · ★ ${progress.totalStars} Stars",
                                fontFamily = ArtisanalSansFont,
                                color = PuddlePalette.KintsugiGoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Compact Daily Sanctuary Seal
                    Row(
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(PuddlePalette.LacquerSurface)
                            .border(1.1.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .clickable(onClick = onSelectDaily)
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Daily Pond",
                            tint = PuddlePalette.KintsugiGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Daily",
                            fontFamily = ArtisanalSansFont,
                            color = PuddlePalette.PorcelainCream,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (progress.dailyStreak > 0) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = PuddlePalette.LotusCoral,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${progress.dailyStreak}",
                                fontFamily = ArtisanalSansFont,
                                color = PuddlePalette.KintsugiGoldBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Winding River Path
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 64.dp, top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(
                    count = items.size,
                    key = { idx ->
                        when (val item = items[idx]) {
                            is SagaRowItem.ChapterBanner -> "chapter-${item.biome.id}"
                            is SagaRowItem.RiverNode -> "level-${item.levelNumber}"
                        }
                    }
                ) { idx ->
                    when (val item = items[idx]) {
                        is SagaRowItem.ChapterBanner -> {
                            ChapterGatewayCard(
                                biome = item.biome,
                                rangeText = item.rangeText
                            )
                        }
                        is SagaRowItem.RiverNode -> {
                            val lvl = item.levelNumber
                            val unlocked = lvl <= progress.highestUnlockedLevel
                            val stars = progress.starsPerLevel[lvl] ?: 0
                            val isFrontier = lvl == progress.highestUnlockedLevel
                            val isCurrent = lvl == activeLevelNumber

                            WindingRiverSteppingStone(
                                levelNumber = lvl,
                                biome = item.biome,
                                stars = stars,
                                unlocked = unlocked,
                                isFrontier = isFrontier,
                                isCurrent = isCurrent,
                                pulse = pulse,
                                riverFlow = riverFlow,
                                onClick = { if (unlocked) onSelectLevel(lvl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterGatewayCard(
    biome: GardenBiome,
    rangeText: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        biome.skyMid.copy(alpha = 0.94f),
                        biome.bloomMid.copy(alpha = 0.92f)
                    )
                )
            )
            .border(1.2.dp, biome.kintsugiGold.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column {
            Text(
                text = rangeText.uppercase(),
                fontFamily = ArtisanalSansFont,
                color = biome.kintsugiGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Text(
                text = biome.name,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 24.sp
            )
            Text(
                text = biome.subtitle,
                fontFamily = EditorialSerifFont,
                fontStyle = FontStyle.Italic,
                color = PuddlePalette.CeladonMist,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun WindingRiverSteppingStone(
    levelNumber: Int,
    biome: GardenBiome,
    stars: Int,
    unlocked: Boolean,
    isFrontier: Boolean,
    isCurrent: Boolean,
    pulse: Float,
    riverFlow: Float,
    onClick: () -> Unit
) {
    // Sinusoidal river bend coordinates for current, previous, and next nodes
    val curBend = sin(levelNumber * 0.82f)
    val prevBend = sin((levelNumber - 1) * 0.82f)
    val nextBend = sin((levelNumber + 1) * 0.82f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .height(94.dp),
        contentAlignment = Alignment.Center
    ) {
        // Continuous flowing river segment behind the stepping stone
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val amp = size.width * 0.27f
            val topX = cx + ((prevBend + curBend) * 0.5f) * amp
            val midX = cx + curBend * amp
            val botX = cx + ((curBend + nextBend) * 0.5f) * amp

            val streamPath = Path().apply {
                moveTo(topX, 0f)
                quadraticTo(midX, size.height * 0.5f, botX, size.height)
            }

            // Wide watercolor river bed
            drawPath(
                path = streamPath,
                color = if (unlocked) biome.waterShallow.copy(alpha = 0.48f) else Color(0x28102422),
                style = Stroke(width = 40f, cap = StrokeCap.Round)
            )
            // Golden/foam riverbank shimmer
            if (unlocked) {
                drawPath(
                    path = streamPath,
                    color = biome.shoreMeniscus.copy(alpha = 0.26f),
                    style = Stroke(width = 44f, cap = StrokeCap.Round)
                )
                // Animated flowing water current droplet along the bend
                val t = riverFlow
                val oneMinusT = 1f - t
                val flowX = oneMinusT * oneMinusT * topX + 2f * oneMinusT * t * midX + t * t * botX
                val flowY = size.height * t
                drawCircle(
                    color = biome.shoreMeniscus.copy(alpha = 0.45f),
                    radius = 3.5f,
                    center = Offset(flowX, flowY)
                )
            }
        }

        // Stepping-stone island offset along the river bend
        val xOffsetDp = (curBend * 92f).roundToInt()

        Row(
            modifier = Modifier
                .offset { IntOffset((xOffsetDp * 2.6f).roundToInt(), 0) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clickable(enabled = unlocked, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    val r = size.minDimension * 0.41f

                    // Expanding golden ripple beacon on active / frontier stone
                    if (isFrontier || isCurrent) {
                        drawCircle(
                            color = biome.kintsugiGold.copy(alpha = 0.30f + 0.25f * pulse),
                            radius = r * (1.12f + 0.16f * pulse),
                            center = center,
                            style = Stroke(width = 2.2f)
                        )
                    }

                    // 3-star perfected garden gets a delicate lotus halo behind the stone
                    if (stars == 3) {
                        val flowerColor = TileColor.fromId(levelNumber % 5)
                        drawBloomingFlower(
                            tileColor = flowerColor,
                            swatch = PuddlePalette.swatchFor(flowerColor),
                            center = center,
                            maxRadius = r * 1.18f,
                            unfurl = 1f,
                            swayAngleDeg = levelNumber * 15f
                        )
                    }

                    // Drop shadow
                    drawCircle(
                        color = Color(0x66020807),
                        radius = r,
                        center = Offset(center.x, center.y + 3.5f)
                    )

                    // Sculpted stepping stone body
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = when {
                                isCurrent -> listOf(PuddlePalette.KintsugiGoldBright, biome.kintsugiGold)
                                unlocked -> listOf(PuddlePalette.LacquerElevated, PuddlePalette.LacquerDeep)
                                else -> listOf(Color(0xFF1A2B2A), Color(0xFF101C1B))
                            }
                        ),
                        radius = r,
                        center = center
                    )

                    drawCircle(
                        color = when {
                            isCurrent -> Color.White
                            stars == 3 -> biome.kintsugiGold
                            unlocked -> biome.shoreMeniscus.copy(alpha = 0.5f)
                            else -> Color.White.copy(alpha = 0.12f)
                        },
                        radius = r,
                        center = center,
                        style = Stroke(width = if (isCurrent || stars == 3) 2.2f else 1.2f)
                    )
                }

                if (!unlocked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = PuddlePalette.MossMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$levelNumber",
                            fontFamily = ArtisanalSansFont,
                            color = PuddlePalette.MossMuted.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$levelNumber",
                            fontFamily = EditorialSerifFont,
                            color = if (isCurrent) PuddlePalette.LacquerDeep else PuddlePalette.PorcelainCream,
                            fontSize = 20.sp,
                            lineHeight = 21.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                            for (s in 1..3) {
                                Text(
                                    text = if (s <= stars) "★" else "☆",
                                    color = when {
                                        isCurrent && s <= stars -> PuddlePalette.LacquerDeep
                                        isCurrent -> PuddlePalette.LacquerDeep.copy(alpha = 0.35f)
                                        s <= stars -> PuddlePalette.KintsugiGoldBright
                                        else -> Color.White.copy(alpha = 0.25f)
                                    },
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
