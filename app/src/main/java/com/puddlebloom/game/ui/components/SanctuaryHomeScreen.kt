package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.ArtisanalSansFont
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class PondTouchRipple(
    val center: Offset,
    val bornAtMs: Long
)

/**
 * Interactive Japanese Koi & Lotus Sanctuary Home Screen:
 * - Living pond diorama with 3 swimming Koi fish, swaying lily pads, and blooming water-lotuses.
 * - Tapping anywhere on the pond creates expanding concentric kintsugi water ripples & chimes!
 * - Editorial DM Serif Display title crest + tactile lacquer & kintsugi gold navigation plaques.
 */
@Composable
fun SanctuaryHomeScreen(
    progress: PlayerProgress,
    todayIso: String,
    onPlayContinue: () -> Unit,
    onPlayDaily: () -> Unit,
    onOpenSagaMap: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onPondTouchPluck: () -> Unit
) {
    val activeBiome = remember(progress.currentLevel) {
        PuddlePalette.biomeForLevel(progress.currentLevel)
    }

    val ripples = remember { mutableStateListOf<PondTouchRipple>() }
    var frameNowMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ripples.size) {
        if (ripples.isNotEmpty()) {
            while (ripples.isNotEmpty()) {
                val now = withFrameMillis { it }
                frameNowMs = now
                ripples.removeAll { now - it.bornAtMs > 1500L }
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "sanctuaryPond")
    val koiPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "koiPhase"
    )
    val swayPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "swayPhase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val now = System.currentTimeMillis()
                    frameNowMs = now
                    ripples.add(PondTouchRipple(tapOffset, frameNowMs))
                    onPondTouchPluck()
                }
            }
    ) {
        // Base living watercolor garden backdrop (warm half-bloom golden sunlight)
        RainGardenBackground(
            bloomFraction = 0.68f,
            accentColor = PuddlePalette.LotusCoral,
            biome = activeBiome
        )

        // Interactive Koi, Lily Pads, Lotus Blossoms & User-Tapped Ripples
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Three graceful Koi gliding across the sanctuary pond
            val koiConfigs = listOf(
                Triple(0f, 0.36f, PuddlePalette.LotusCoral),
                Triple(2.1f, 0.50f, PuddlePalette.KintsugiGold),
                Triple(4.3f, 0.62f, Color(0xFFF79D65))
            )
            for ((idx, cfg) in koiConfigs.withIndex()) {
                val (offset, yCenterFrac, color) = cfg
                val t = koiPhase + offset
                val rx = w * (0.32f + idx * 0.04f)
                val ry = h * 0.11f
                val cx = w * 0.5f + cos(t) * rx
                val cy = h * yCenterFrac + sin(t * 2f) * ry
                val dx = -sin(t) * rx
                val dy = 2f * cos(t * 2f) * ry
                val heading = (atan2(dy, dx) * 180f / PI.toFloat())
                drawSwimmingKoi(
                    center = Offset(cx, cy),
                    headingDeg = heading,
                    bodyLength = (size.minDimension * (0.13f - idx * 0.015f)).coerceIn(38f, 68f),
                    swimPhase = swayPhase * 3.5f + idx,
                    bodyColor = color,
                    alpha = 0.48f
                )
            }

            // 2. Floating Botanical Lily Pads & Unfurled Sanctuary Flowers
            val pads = listOf(
                Triple(Offset(w * 0.15f, h * 0.40f), 34f, TileColor.SAKURA_STAR),
                Triple(Offset(w * 0.86f, h * 0.36f), 38f, TileColor.AZURE_DROPLET),
                Triple(Offset(w * 0.18f, h * 0.64f), 28f, TileColor.MARIGOLD_SUN),
                Triple(Offset(w * 0.84f, h * 0.60f), 31f, null)
            )
            for ((i, pad) in pads.withIndex()) {
                val (pos, radDp, flowerColor) = pad
                val drift = Offset(
                    pos.x + sin(swayPhase + i * 1.4f) * 6f,
                    pos.y + cos(swayPhase * 0.8f + i) * 5f
                )
                val padRadius = radDp * density * 0.55f
                drawLilyPad(
                    center = drift,
                    radius = padRadius,
                    rotationDeg = i * 68f + sin(swayPhase + i) * 6f,
                    padColor = Color(0xFF286E58),
                    veinColor = PuddlePalette.KintsugiGold,
                    alpha = 0.72f
                )
                if (flowerColor != null) {
                    drawBloomingFlower(
                        tileColor = flowerColor,
                        swatch = PuddlePalette.swatchFor(flowerColor),
                        center = Offset(drift.x + padRadius * 0.12f, drift.y - padRadius * 0.10f),
                        maxRadius = padRadius * 0.64f,
                        unfurl = 1f,
                        swayAngleDeg = sin(swayPhase + i) * 5f
                    )
                }
            }

            // 3. Expanding concentric water ripples wherever player touches the pond
            for (rip in ripples) {
                val age = ((frameNowMs - rip.bornAtMs).coerceAtLeast(0L)) / 1500f
                if (age in 0f..1f) {
                    for (ring in 0..1) {
                        val rt = (age - ring * 0.16f).coerceIn(0f, 1f)
                        if (rt > 0f) {
                            drawCircle(
                                color = activeBiome.shoreMeniscus.copy(alpha = (1f - rt) * 0.45f),
                                radius = 12f + rt * 135f,
                                center = rip.center,
                                style = Stroke(width = (2.4f * (1f - rt)).coerceAtLeast(0.8f))
                            )
                        }
                    }
                }
            }
        }

        // Foreground UI Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Stats Ribbon + Journal/How-To Medallions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stars & Streak Porcelain Pill
                Row(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(50))
                        .clip(RoundedCornerShape(50))
                        .background(PuddlePalette.LacquerSurface)
                        .border(1.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.4f), RoundedCornerShape(50))
                        .clickable(onClick = onOpenJournal)
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "★ ${progress.totalStars}",
                        fontFamily = ArtisanalSansFont,
                        color = PuddlePalette.KintsugiGoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    if (progress.dailyStreak > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = PuddlePalette.LotusCoral,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${progress.dailyStreak}",
                                fontFamily = ArtisanalSansFont,
                                color = PuddlePalette.PorcelainCream,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    if (progress.zenPassUnlocked) {
                        Text(
                            text = "ZEN",
                            fontFamily = ArtisanalSansFont,
                            color = PuddlePalette.JadeAccent,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HomeRoundSeal(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "How to Play",
                        onClick = onOpenHowToPlay
                    )
                    HomeRoundSeal(
                        icon = Icons.Rounded.Tune,
                        contentDescription = "Journal & Settings",
                        onClick = onOpenJournal
                    )
                }
            }

            // Centerpiece: Handcrafted Lotus Crest & Editorial Calligraphy Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                // Blooming Lotus Medallion Emblem
                Box(
                    modifier = Modifier.size(86.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        drawCircle(
                            color = PuddlePalette.KintsugiGold.copy(alpha = 0.16f),
                            radius = size.minDimension * 0.48f,
                            center = c
                        )
                        drawCircle(
                            color = PuddlePalette.KintsugiGold.copy(alpha = 0.55f),
                            radius = size.minDimension * 0.46f,
                            center = c,
                            style = Stroke(width = 1.4f)
                        )
                        drawBloomingFlower(
                            tileColor = TileColor.SAKURA_STAR,
                            swatch = PuddlePalette.swatchFor(TileColor.SAKURA_STAR),
                            center = c,
                            maxRadius = size.minDimension * 0.36f,
                            unfurl = 1f,
                            swayAngleDeg = sin(swayPhase) * 4f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Puddle Bloom",
                    fontFamily = EditorialSerifFont,
                    color = PuddlePalette.PorcelainCream,
                    fontSize = 44.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 46.sp
                )

                Text(
                    text = "A Botanical Watercolor Sanctuary",
                    fontFamily = EditorialSerifFont,
                    fontStyle = FontStyle.Italic,
                    color = PuddlePalette.KintsugiGoldBright,
                    fontSize = 15.sp,
                    letterSpacing = 0.3.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Touch the pond water to ripple",
                    fontFamily = ArtisanalSansFont,
                    color = PuddlePalette.CeladonMist.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }

            // Bottom Action Plaques: Hero Continue Plaque + Daily & Saga Map Cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Primary Plaque: Enter / Continue Garden
                HeroSanctuaryButton(
                    title = if (progress.levelsCompleted == 0 && progress.currentLevel == 1) {
                        "Begin Sanctuary"
                    } else {
                        "Continue · Garden ${progress.currentLevel}"
                    },
                    subtitle = "${activeBiome.name} — ${activeBiome.subtitle}",
                    goldColor = activeBiome.kintsugiGold,
                    onClick = onPlayContinue
                )

                // Secondary Row: Daily Sanctuary & River Saga Map
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val dailyDone = progress.isDailyCompletedToday(todayIso)
                    CompanionSanctuaryCard(
                        icon = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarMonth,
                        iconTint = if (dailyDone) PuddlePalette.JadeAccent else PuddlePalette.KintsugiGoldBright,
                        title = "Daily Pond",
                        subtitle = if (dailyDone) "Bloomed · ★${progress.dailyBestStars}" else todayIso,
                        accentBorder = PuddlePalette.KintsugiGold.copy(alpha = 0.45f),
                        onClick = onPlayDaily,
                        modifier = Modifier.weight(1f)
                    )

                    CompanionSanctuaryCard(
                        icon = Icons.Rounded.Map,
                        iconTint = PuddlePalette.DewAqua,
                        title = "Saga Stream",
                        subtitle = "${progress.highestUnlockedLevel} Gardens Open",
                        accentBorder = PuddlePalette.GlassRim,
                        onClick = onOpenSagaMap,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSanctuaryButton(
    title: String,
    subtitle: String,
    goldColor: Color,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "heroScale"
    )
    val shape = RoundedCornerShape(24.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(18.dp, shape)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        PuddlePalette.KintsugiGoldBright,
                        goldColor,
                        PuddlePalette.KintsugiAmber
                    )
                )
            )
            .border(1.4.dp, Color.White.copy(alpha = 0.55f), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.LacquerDeep,
                fontSize = 22.sp,
                lineHeight = 24.sp
            )
            Text(
                text = subtitle,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.LacquerDeep.copy(alpha = 0.78f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PuddlePalette.LacquerDeep.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = PuddlePalette.LacquerDeep,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun CompanionSanctuaryCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    accentBorder: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "companionScale"
    )
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = modifier
            .scale(scale)
            .shadow(12.dp, shape)
            .clip(shape)
            .background(PuddlePalette.LacquerSurface)
            .border(1.2.dp, accentBorder, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Column {
            Text(
                text = title,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 18.sp
            )
            Text(
                text = subtitle,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.CeladonMist,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HomeRoundSeal(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(PuddlePalette.LacquerSurface)
            .border(1.dp, PuddlePalette.GlassRim, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = PuddlePalette.PorcelainCream,
            modifier = Modifier.size(19.dp)
        )
    }
}
