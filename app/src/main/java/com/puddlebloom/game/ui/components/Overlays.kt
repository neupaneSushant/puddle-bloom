package com.puddlebloom.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.puddlebloom.game.ads.ActiveRewardedAd
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.ArtisanalSansFont
import com.puddlebloom.game.ui.theme.EditorialSerifFont
import com.puddlebloom.game.ui.theme.GardenBiome
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// -----------------------------------------------------------------------------
// Victory Botanical Postcard Overlay (delayed unfurl + golden lotus stars)
// -----------------------------------------------------------------------------

@Composable
fun WinOverlay(
    session: GameSession,
    biome: GardenBiome,
    dailyStreak: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onSharePostcard: () -> Unit
) {
    // Pause 360ms so the player watches the 100% Grand Bloom Finale ripple across their pond first!
    var cardVisible by remember(session.moveSequenceId) { mutableStateOf(false) }
    val petalBurst = remember(session.moveSequenceId) { Animatable(0f) }
    val lotusScales = remember(session.moveSequenceId) { List(3) { Animatable(0f) } }

    LaunchedEffect(session.moveSequenceId) {
        delay(360L)
        cardVisible = true
        petalBurst.animateTo(1f, animationSpec = tween(2200, easing = LinearEasing))
    }

    LaunchedEffect(cardVisible) {
        if (cardVisible) {
            for (i in 0 until 3) {
                delay(140L)
                lotusScales[i].animateTo(
                    targetValue = if (i < session.earnedStars) 1f else 0.78f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
        }
    }

    val poeticTitle = when (session.earnedStars) {
        3 -> "Sublime Perfection"
        2 -> "Radiant Bloom"
        else -> "Serene Garden"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9E05100F)),
        contentAlignment = Alignment.Center
    ) {
        // Curved falling blossom petals & kintsugi gold dust
        if (cardVisible) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = petalBurst.value
                if (t < 0.99f) {
                    val paletteColors = TileColor.entries.map { PuddlePalette.swatchFor(it).petalHighlight }
                    val origin = Offset(size.width * 0.5f, size.height * 0.36f)
                    for (i in 0 until 36) {
                        val angle = (i * (2.0 * PI / 36.0)) + (i % 4) * 0.14
                        val speed = 220f + (i % 7) * 70f
                        val px = origin.x + (cos(angle) * speed * t).toFloat() + sin(t * 5f + i) * 18f
                        val py = origin.y + (sin(angle) * speed * t).toFloat() + 310f * t * t
                        val alpha = (1f - t).coerceIn(0f, 1f)
                        val r = (7.5f + (i % 3) * 2.5f) * (1f - t * 0.25f)
                        rotate(degrees = i * 32f + t * 220f, pivot = Offset(px, py)) {
                            val pPath = Path().apply {
                                moveTo(px, py - r)
                                quadraticTo(px + r * 0.8f, py, px, py + r)
                                quadraticTo(px - r * 0.8f, py, px, py - r)
                                close()
                            }
                            drawPath(
                                path = pPath,
                                color = paletteColors[i % paletteColors.size].copy(alpha = alpha * 0.92f)
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = cardVisible,
            enter = fadeIn(tween(260)) + scaleIn(
                initialScale = 0.86f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 430.dp)
                    .padding(horizontal = 24.dp)
                    .shadow(28.dp, RoundedCornerShape(30.dp))
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PuddlePalette.LacquerElevated,
                                PuddlePalette.LacquerDeep
                            )
                        )
                    )
                    .border(1.5.dp, biome.kintsugiGold.copy(alpha = 0.72f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (session.mode == GameMode.DAILY) {
                        "DAILY SANCTUARY · ${session.level.dailyDateIso ?: ""}"
                    } else {
                        "GARDEN ${session.levelNumber} · ${biome.name.uppercase()}"
                    },
                    fontFamily = ArtisanalSansFont,
                    color = biome.kintsugiGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = poeticTitle,
                    fontFamily = EditorialSerifFont,
                    color = PuddlePalette.PorcelainCream,
                    fontSize = 32.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Custom Canvas Golden Lotus Star Medallions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until 3) {
                        val earned = i < session.earnedStars
                        val medallionSize = if (i == 1) 58.dp else 46.dp
                        GoldenLotusStarMedallion(
                            earned = earned,
                            goldColor = biome.kintsugiGold,
                            modifier = Modifier
                                .size(medallionSize)
                                .scale(lotusScales[i].value.coerceAtLeast(0.01f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Artisanal Lacquer Stats Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x78061211))
                        .border(1.dp, PuddlePalette.GlassRim, RoundedCornerShape(20.dp))
                        .padding(vertical = 13.dp, horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PostcardStatColumn(label = "DEWDROPS", value = "${session.dropsUsed}")
                    PostcardStatColumn(
                        label = "PAR SEAL",
                        value = "${session.par}",
                        highlightGold = session.dropsUsed <= session.par
                    )
                    PostcardStatColumn(
                        label = if (session.mode == GameMode.DAILY) "STREAK" else "BLOOMED",
                        value = if (session.mode == GameMode.DAILY) "${dailyStreak}d" else "100%"
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Primary Gold Plaque: Next Garden
                ArtisanalGoldPlaqueButton(
                    label = if (session.mode == GameMode.DAILY) "Continue Saga" else "Next Garden",
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    goldColor = biome.kintsugiGold,
                    onClick = onNextLevel
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Row: Share Botanical Postcard (PNG + Emoji) & Replay
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArtisanalLacquerButton(
                        label = "Postcard",
                        leadingIcon = Icons.Rounded.Share,
                        tint = PuddlePalette.KintsugiGoldBright,
                        borderColor = biome.kintsugiGold.copy(alpha = 0.5f),
                        onClick = onSharePostcard,
                        modifier = Modifier.weight(1f)
                    )
                    ArtisanalLacquerButton(
                        label = "Replay",
                        leadingIcon = Icons.Rounded.Refresh,
                        tint = PuddlePalette.PorcelainCream,
                        borderColor = PuddlePalette.GlassRim,
                        onClick = onReplay,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun GoldenLotusStarMedallion(
    earned: Boolean,
    goldColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width * 0.5f, size.height * 0.5f)
        val r = size.minDimension * 0.46f

        if (earned) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(goldColor.copy(alpha = 0.36f), Color.Transparent),
                    center = c,
                    radius = r * 1.2f
                ),
                radius = r * 1.2f,
                center = c
            )
            // 8-petal gilded lotus star
            for (i in 0 until 8) {
                val len = if (i % 2 == 0) r else r * 0.78f
                rotate(degrees = i * 45f, pivot = c) {
                    val p = Path().apply {
                        moveTo(c.x, c.y)
                        cubicTo(c.x - r * 0.26f, c.y - len * 0.42f, c.x - r * 0.20f, c.y - len * 0.86f, c.x, c.y - len)
                        cubicTo(c.x + r * 0.20f, c.y - len * 0.86f, c.x + r * 0.26f, c.y - len * 0.42f, c.x, c.y)
                        close()
                    }
                    drawPath(
                        path = p,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White, PuddlePalette.KintsugiGoldBright, PuddlePalette.KintsugiAmber),
                            startY = c.y - len,
                            endY = c.y
                        )
                    )
                }
            }
            drawCircle(color = Color.White, radius = r * 0.18f, center = c)
        } else {
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = r * 0.72f,
                center = c,
                style = Stroke(width = 1.6f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = r * 0.22f,
                center = c
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Near-Miss / Out-of-Dewdrops Overlay ("So Close · 96% Bloomed!")
// -----------------------------------------------------------------------------

@Composable
fun LoseOverlay(
    session: GameSession,
    biome: GardenBiome,
    isPremiumAdFree: Boolean,
    onRescueDrops: () -> Unit,
    onRetryFree: () -> Unit,
    onShare: () -> Unit
) {
    val dryStones = session.totalTiles - session.bloomedCount
    val headline = when {
        session.bloomPercent >= 93 -> "So Close…"
        session.bloomPercent >= 80 -> "Nearly Bloomed"
        else -> "Dewdrops Spent"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA605100F)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp)
                .shadow(26.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PuddlePalette.LacquerElevated, PuddlePalette.LacquerDeep)
                    )
                )
                .border(1.4.dp, PuddlePalette.VermilionSeal.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "GARDEN ${if (session.mode == GameMode.DAILY) "DAILY" else session.levelNumber}",
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.LotusCoral,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = headline,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${session.bloomPercent}% Bloomed · Only $dryStones ${if (dryStones == 1) "stone" else "stones"} left dry",
                fontFamily = EditorialSerifFont,
                fontStyle = FontStyle.Italic,
                color = PuddlePalette.KintsugiGoldBright,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Option A: Raincloud Blessing (+3 Dewdrops)
            ArtisanalGoldPlaqueButton(
                label = if (isPremiumAdFree) "+3 Dewdrops (Zen Blessing)" else "+3 Dewdrops (Raincloud Boost)",
                leadingIcon = if (isPremiumAdFree) Icons.Rounded.AutoAwesome else Icons.Rounded.PlayArrow,
                goldColor = biome.kintsugiGold,
                onClick = onRescueDrops
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Option B: Instant Free Retry (No lives, no energy, ever)
            ArtisanalLacquerButton(
                label = "Retry Garden Free",
                leadingIcon = Icons.Rounded.Refresh,
                tint = PuddlePalette.PorcelainCream,
                borderColor = PuddlePalette.GlassRim,
                onClick = onRetryFree,
                modifier = Modifier.fillMaxWidth()
            )

            if (session.mode == GameMode.DAILY) {
                Spacer(modifier = Modifier.height(10.dp))
                ArtisanalLacquerButton(
                    label = "Share Daily Postcard",
                    leadingIcon = Icons.Rounded.Share,
                    tint = PuddlePalette.CeladonMist,
                    borderColor = PuddlePalette.GlassRim,
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Garden Journal, Sensory Settings & Zen Pass (Play Store Premium Edition)
// -----------------------------------------------------------------------------

@Composable
fun GardenJournalDialog(
    progress: PlayerProgress,
    onToggleSound: () -> Unit,
    onToggleAmbientRain: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleHighContrast: () -> Unit,
    onToggleZenPass: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .shadow(28.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(PuddlePalette.LacquerDeep)
                .border(1.4.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sanctuary Journal",
                        fontFamily = EditorialSerifFont,
                        color = PuddlePalette.PorcelainCream,
                        fontSize = 26.sp
                    )
                    Text(
                        text = "Botanical Chronicle & Sensory Craft",
                        fontFamily = EditorialSerifFont,
                        fontStyle = FontStyle.Italic,
                        color = PuddlePalette.CeladonMist,
                        fontSize = 13.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PuddlePalette.LacquerElevated)
                        .border(1.dp, PuddlePalette.GlassRim, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PuddlePalette.PorcelainCream)
                }
            }

            // 4-Stat Botanical Chronicle Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PuddlePalette.LacquerElevated)
                    .border(1.dp, PuddlePalette.GlassRim, RoundedCornerShape(20.dp))
                    .padding(vertical = 14.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PostcardStatColumn(label = "SOLVED", value = "${progress.levelsCompleted}")
                PostcardStatColumn(label = "3★ PERFECT", value = "${progress.perfectThreeStarCount}", highlightGold = true)
                PostcardStatColumn(label = "BEST STREAK", value = "${progress.bestDailyStreak}d")
                PostcardStatColumn(label = "FLOWERS", value = "${progress.totalTilesBloomed}")
            }

            // Sensory Switches
            JournalToggleRow(
                title = "Water-Harp & Marimba Chimes",
                subtitle = "Acoustic pentatonic notes as flowers bloom",
                checked = progress.soundEnabled,
                onClick = onToggleSound
            )
            JournalToggleRow(
                title = "Courtyard Rain Soundscape",
                subtitle = "Soft gentle rain on bamboo leaves",
                checked = progress.ambientRainEnabled,
                onClick = onToggleAmbientRain
            )
            JournalToggleRow(
                title = "Tactile Stone Haptics",
                subtitle = "Subtle vibration ripples on bloom waves",
                checked = progress.hapticsEnabled,
                onClick = onToggleHaptics
            )
            JournalToggleRow(
                title = "High-Contrast Accessibility",
                subtitle = "Crisp pure-white colour-blind emblems",
                checked = progress.highContrastSymbols,
                onClick = onToggleHighContrast
            )

            // Zen Pass (Ad-Free Supporter / Play Store Premium Edition Toggle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF213D36),
                                Color(0xFF2C4532)
                            )
                        )
                    )
                    .border(1.2.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleZenPass)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = PuddlePalette.KintsugiGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Zen Sanctuary Edition (Ad-Free)",
                            fontFamily = EditorialSerifFont,
                            color = PuddlePalette.KintsugiGoldBright,
                            fontSize = 17.sp
                        )
                    }
                    Text(
                        text = if (progress.zenPassUnlocked) "ACTIVE" else "ENABLE",
                        fontFamily = ArtisanalSansFont,
                        color = if (progress.zenPassUnlocked) PuddlePalette.JadeAccent else PuddlePalette.PorcelainCream,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp
                    )
                }
                Text(
                    text = "Instant ad-free Undos, Compass Hints, and Raincloud Blessings for pure uninterrupted Zen play.",
                    fontFamily = ArtisanalSansFont,
                    color = PuddlePalette.CeladonMist,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            ArtisanalLacquerButton(
                label = "How to Play Guide",
                leadingIcon = Icons.AutoMirrored.Rounded.HelpOutline,
                tint = PuddlePalette.PorcelainCream,
                borderColor = PuddlePalette.GlassRim,
                onClick = onOpenHowToPlay,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun JournalToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PuddlePalette.LacquerElevated.copy(alpha = 0.72f))
            .border(1.dp, PuddlePalette.GlassRim, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.CeladonMist,
                fontSize = 11.sp
            )
        }

        // Custom Ceramic Sliding Pill Switch
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (checked) PuddlePalette.JadeAccent.copy(alpha = 0.35f)
                    else PuddlePalette.LacquerDeep
                )
                .border(
                    1.dp,
                    if (checked) PuddlePalette.JadeAccent else PuddlePalette.GlassRim,
                    RoundedCornerShape(50)
                )
                .padding(3.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(
                        if (checked) PuddlePalette.KintsugiGoldBright else PuddlePalette.MossMuted
                    )
            )
        }
    }
}

// -----------------------------------------------------------------------------
// How-To-Play Artisanal Guide Dialog
// -----------------------------------------------------------------------------

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(PuddlePalette.LacquerDeep)
                .border(1.4.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "The Art of Puddle Bloom",
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 24.sp
            )

            ArtisanalRuleItem(
                numeral = "I",
                title = "The Origin Spring",
                body = "Your pond begins at the top-left lotus and every matching stone connected up, down, left, or right."
            )
            ArtisanalRuleItem(
                numeral = "II",
                title = "One Stone, One Wave",
                body = "Tap a glazed stone below (or hold to preview). Every touching stone of that colour floods in one chained wave and blooms into its flower—keeping its original hue. Diagonals never connect."
            )
            ArtisanalRuleItem(
                numeral = "III",
                title = "Master the Par Seal",
                body = "Bloom 100% of the basin within Par dewdrops for 3 Golden Lotuses. Tapping a colour with zero touching stones costs 0 dewdrops."
            )

            Spacer(modifier = Modifier.height(4.dp))

            ArtisanalGoldPlaqueButton(
                label = "Enter the Garden",
                goldColor = PuddlePalette.KintsugiGold,
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun ArtisanalRuleItem(numeral: String, title: String, body: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(PuddlePalette.KintsugiGold.copy(alpha = 0.16f))
                .border(1.dp, PuddlePalette.KintsugiGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numeral,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.KintsugiGoldBright,
                fontSize = 13.sp
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 16.sp
            )
            Text(
                text = body,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.CeladonMist,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Raincloud Blessing / Rewarded Boost Modal (when Zen Pass is off)
// -----------------------------------------------------------------------------

@Composable
fun RewardedAdDialog(
    activeAd: ActiveRewardedAd,
    onRewardEarned: () -> Unit,
    onCancel: () -> Unit
) {
    val progress = remember(activeAd) { Animatable(0f) }

    LaunchedEffect(activeAd) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing))
        onRewardEarned()
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(PuddlePalette.LacquerDeep)
                .border(1.4.dp, PuddlePalette.KintsugiGold.copy(alpha = 0.7f), RoundedCornerShape(26.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SANCTUARY BLESSING",
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.KintsugiGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Text(
                text = activeAd.placement.title,
                fontFamily = EditorialSerifFont,
                color = PuddlePalette.PorcelainCream,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = activeAd.placement.rewardDescription,
                fontFamily = ArtisanalSansFont,
                color = PuddlePalette.CeladonMist,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            // Custom Liquid Gold Gauge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(PuddlePalette.LacquerElevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0.04f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PuddlePalette.JadeAccent, PuddlePalette.KintsugiGoldBright)
                            )
                        )
                )
            }

            Text(
                text = "Gathering morning dew…",
                fontFamily = EditorialSerifFont,
                fontStyle = FontStyle.Italic,
                color = PuddlePalette.MossMuted,
                fontSize = 13.sp
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Shared Artisanal Seal Buttons & Stat Columns (Zero Generic Material Widgets)
// -----------------------------------------------------------------------------

@Composable
private fun ArtisanalGoldPlaqueButton(
    label: String,
    goldColor: Color,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "goldPlaqueScale"
    )
    val shape = RoundedCornerShape(18.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .scale(scale)
            .shadow(14.dp, shape)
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
            .border(1.2.dp, Color.White.copy(alpha = 0.5f), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = PuddlePalette.LacquerDeep,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = label,
            fontFamily = EditorialSerifFont,
            color = PuddlePalette.LacquerDeep,
            fontSize = 19.sp
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = PuddlePalette.LacquerDeep,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ArtisanalLacquerButton(
    label: String,
    leadingIcon: ImageVector,
    tint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "lacquerScale"
    )
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .height(48.dp)
            .scale(scale)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(PuddlePalette.LacquerElevated)
            .border(1.1.dp, borderColor, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = label,
            fontFamily = ArtisanalSansFont,
            color = tint,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PostcardStatColumn(
    label: String,
    value: String,
    highlightGold: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = EditorialSerifFont,
            color = if (highlightGold) PuddlePalette.KintsugiGoldBright else PuddlePalette.PorcelainCream,
            fontSize = 22.sp
        )
        Text(
            text = label,
            fontFamily = ArtisanalSansFont,
            color = PuddlePalette.CeladonMist,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}
