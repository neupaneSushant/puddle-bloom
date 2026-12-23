package com.puddlebloom.game.ui.components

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.puddlebloom.game.ads.ActiveRewardedAd
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.ui.theme.CartoonTitleFont
import com.puddlebloom.game.ui.theme.GameBodyFont
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// -----------------------------------------------------------------------------
// 1. "Level Complete!" Popup (Exact match to Top-Right Panel of Reference!)
// -----------------------------------------------------------------------------

@Composable
fun WinOverlay(
    session: GameSession,
    onNextLevel: () -> Unit,
    onSharePostcard: () -> Unit
) {
    val starScales = remember(session.moveSequenceId) { List(3) { Animatable(0f) } }
    val confetti = remember(session.moveSequenceId) { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "winSunburst")
    val rayRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rayRotation"
    )

    LaunchedEffect(session.moveSequenceId) {
        confetti.animateTo(1f, animationSpec = tween(2400, easing = LinearEasing))
    }

    LaunchedEffect(session.moveSequenceId) {
        for (i in 0..2) {
            delay(130L)
            starScales[i].animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xD9392769),
                        Color(0xE6284F30)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Rotating Golden Sunburst Rays + Floating Pink Petals + Side Flower Garlands
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.43f)

            // Warm golden radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF39E).copy(alpha = 0.55f),
                        Color(0xFFFFC93C).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.72f
                ),
                radius = size.minDimension * 0.72f,
                center = center
            )

            // Rotating sunbeams
            rotate(degrees = rayRotation, pivot = center) {
                for (i in 0 until 12) {
                    rotate(degrees = i * 30f, pivot = center) {
                        val ray = Path().apply {
                            moveTo(center.x, center.y)
                            lineTo(center.x - 42f, center.y - size.minDimension * 0.75f)
                            lineTo(center.x + 42f, center.y - size.minDimension * 0.75f)
                            close()
                        }
                        drawPath(
                            path = ray,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x38FFF59D)),
                                startY = center.y - size.minDimension * 0.75f,
                                endY = center.y
                            )
                        )
                    }
                }
            }

            // Blooming pink flower bushes flanking left & right of card
            drawCartoonPinkLotus(Offset(size.width * 0.08f, size.height * 0.52f), 28.dp.toPx())
            drawCartoonPinkLotus(Offset(size.width * 0.10f, size.height * 0.60f), 22.dp.toPx())
            drawCartoonPinkLotus(Offset(size.width * 0.92f, size.height * 0.52f), 28.dp.toPx())
            drawCartoonPinkLotus(Offset(size.width * 0.90f, size.height * 0.60f), 22.dp.toPx())

            // Floating pink petals
            val t = confetti.value
            if (t < 0.99f) {
                for (i in 0 until 26) {
                    val ang = (i * (2.0 * PI / 26.0))
                    val spd = 200f + (i % 6) * 65f
                    val px = center.x + (cos(ang) * spd * t).toFloat()
                    val py = center.y + (sin(ang) * spd * t).toFloat() + 240f * t * t
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFFF85B3).copy(alpha = 1f - t)
                        else PuddlePalette.StarGoldTop.copy(alpha = 1f - t),
                        radius = 7f * (1f - t * 0.3f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Arched Royal-Purple Ribbon Banner: "Level Complete!"
            PurpleRibbonBanner(
                title = "Level Complete!",
                fontSize = 27.sp
            )

            // 3 Huge Plump Glossy 3D Golden Stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.offset(y = (-4).dp)
            ) {
                for (i in 0..2) {
                    val earned = i < session.earnedStars
                    val sSize = if (i == 1) 78.dp else 64.dp
                    Canvas(
                        modifier = Modifier
                            .size(sSize)
                            .scale(starScales[i].value.coerceAtLeast(0.01f))
                    ) {
                        drawGlossy3DStar(
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.minDimension * 0.45f,
                            earned = earned
                        )
                    }
                }
            }

            // Cream Parchment Card: "100% Bloomed!", "Drops Used: 6 (Par: 6)", Next Level & Share
            CreamParchmentCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "100% Bloomed!",
                        fontFamily = CartoonTitleFont,
                        color = PuddlePalette.PlumInk,
                        fontSize = 27.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Drops Used: ${session.dropsUsed}  (Par: ${session.par})",
                        fontFamily = GameBodyFont,
                        fontWeight = FontWeight.ExtraBold,
                        color = PuddlePalette.BrownInk,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CandyPillButton(
                            text = "Next Level",
                            colorStyle = CandyButtonColor.PURPLE,
                            height = 52.dp,
                            fontSize = 19.sp,
                            onClick = onNextLevel,
                            modifier = Modifier.weight(1.1f)
                        )

                        CandyPillButton(
                            text = "Share",
                            colorStyle = CandyButtonColor.GREEN,
                            leadingIcon = Icons.Rounded.Share,
                            height = 52.dp,
                            fontSize = 19.sp,
                            onClick = onSharePostcard,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 2. "Out of Drops!" Popup (Exact match to Bottom-Right Panel of Reference!)
// -----------------------------------------------------------------------------

@Composable
fun LoseOverlay(
    session: GameSession,
    isPremiumAdFree: Boolean,
    onRescueDrops: () -> Unit,
    onRetryFree: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "rainyDusk")
    val rainFall by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainFall"
    )
    val mascotBob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBob"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xEB3B2C6E),
                        Color(0xF0564787),
                        Color(0xF23C5944)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Rainy Purple Dusk Hills + Animated Falling Rain Streaks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Rolling twilight meadow hills at bottom
            val hillBack = Path().apply {
                moveTo(0f, h * 0.68f)
                quadraticTo(w * 0.35f, h * 0.58f, w * 0.75f, h * 0.66f)
                quadraticTo(w * 0.90f, h * 0.69f, w, h * 0.64f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hillBack, color = Color(0x66496E52))

            val hillFront = Path().apply {
                moveTo(0f, h * 0.74f)
                quadraticTo(w * 0.50f, h * 0.65f, w, h * 0.75f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hillFront, color = Color(0x88355E3C))

            // Falling dusk rain streaks
            for (i in 0 until 26) {
                val x = ((i * 41 + 9) % 100) / 100f * w
                val y = (((i * 29) % 100) / 100f + rainFall) % 1f * h
                drawLine(
                    color = Color(0x55CFE8FF),
                    start = Offset(x + 8f, y - 34f),
                    end = Offset(x, y),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Arched Royal-Purple Ribbon Banner: "Out of Drops!"
            PurpleRibbonBanner(
                title = "Out of Drops!",
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Center Misty Card + Sad Blue Raindrop Mascot perched on the left!
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CreamParchmentCard(
                    cornerRadius = 26.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 32.dp, end = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 46.dp, end = 16.dp, top = 20.dp, bottom = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${session.bloomPercent}% Bloomed",
                            fontFamily = CartoonTitleFont,
                            color = PuddlePalette.PlumInk,
                            fontSize = 26.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Drops Used: ${session.dropsUsed}  (Par: ${session.par})",
                            fontFamily = GameBodyFont,
                            fontWeight = FontWeight.ExtraBold,
                            color = PuddlePalette.BrownInk,
                            fontSize = 14.sp
                        )
                    }
                }

                // Adorable 3D Glossy Sad Blue Raindrop Mascot on the left edge!
                Canvas(
                    modifier = Modifier
                        .size(96.dp)
                        .align(Alignment.CenterStart)
                        .offset(x = 2.dp, y = mascotBob.dp)
                ) {
                    drawSadRaindropMascot(
                        center = Offset(size.width * 0.5f, size.height * 0.52f),
                        radius = size.minDimension * 0.42f
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom 3 Candy Pill Buttons: Blue [+3 Drops / Watch Ad], Green [Retry], Purple [Home]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CandyPillButton(
                    text = "+3 Drops",
                    subtitle = if (isPremiumAdFree) "Zen Free" else "Watch Ad",
                    colorStyle = CandyButtonColor.BLUE,
                    leadingIcon = if (isPremiumAdFree) Icons.Rounded.AutoAwesome else Icons.Rounded.OndemandVideo,
                    height = 54.dp,
                    fontSize = 16.sp,
                    onClick = onRescueDrops,
                    modifier = Modifier.weight(1.25f)
                )

                CandyPillButton(
                    text = "Retry",
                    colorStyle = CandyButtonColor.GREEN,
                    height = 54.dp,
                    fontSize = 19.sp,
                    onClick = onRetryFree,
                    modifier = Modifier.weight(0.95f)
                )

                CandyPillButton(
                    text = "Home",
                    colorStyle = CandyButtonColor.PURPLE,
                    height = 54.dp,
                    fontSize = 19.sp,
                    onClick = onNavigateHome,
                    modifier = Modifier.weight(0.95f)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. Settings & Pause Modal (featuring the exact Cream [🎵] [🔊] [ℹ️] Bar!)
// -----------------------------------------------------------------------------

@Composable
fun PauseAndSettingsDialog(
    progress: PlayerProgress,
    showNavigationButtons: Boolean,
    onToggleAmbientMusic: () -> Unit,
    onToggleSoundFx: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleHighContrast: () -> Unit,
    onToggleZenPass: () -> Unit,
    onNavigateHome: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PurpleRibbonBanner(
                title = if (showNavigationButtons) "Paused" else "Settings",
                fontSize = 26.sp
            )

            // Exact Bottom-Right Strip Cream Audio & Info Bar: [🎵] [🔊] [ℹ️]
            CreamParchmentCard(
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CandyPurpleIconButton(
                            icon = if (progress.ambientRainEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Rain Ambience",
                            size = 54.dp,
                            onClick = onToggleAmbientMusic
                        )
                        CandyPurpleIconButton(
                            icon = if (progress.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = "Sound FX",
                            size = 54.dp,
                            onClick = onToggleSoundFx
                        )
                        CandyPurpleIconButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = "How to Play",
                            size = 54.dp,
                            onClick = onOpenHowToPlay
                        )
                    }

                    // Extra Quality & Play Store Zen Pass Options
                    SettingsPillToggle(
                        label = "Vibration Haptics",
                        checked = progress.hapticsEnabled,
                        onClick = onToggleHaptics
                    )
                    SettingsPillToggle(
                        label = "High-Contrast Symbols",
                        checked = progress.highContrastSymbols,
                        onClick = onToggleHighContrast
                    )
                    SettingsPillToggle(
                        label = "Ad-Free Zen Pass",
                        checked = progress.zenPassUnlocked,
                        onClick = onToggleZenPass
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (showNavigationButtons) {
                            CandyPillButton(
                                text = "Home",
                                colorStyle = CandyButtonColor.PURPLE,
                                height = 48.dp,
                                fontSize = 18.sp,
                                onClick = {
                                    onDismiss()
                                    onNavigateHome()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        CandyPillButton(
                            text = if (showNavigationButtons) "Resume" else "Done",
                            colorStyle = CandyButtonColor.GREEN,
                            height = 48.dp,
                            fontSize = 18.sp,
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPillToggle(
    label: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x55D9B382))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = GameBodyFont,
            fontWeight = FontWeight.Bold,
            color = PuddlePalette.BrownInk,
            fontSize = 13.sp
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (checked) PuddlePalette.GreenBtnMid else Color(0xFFC4A074))
                .border(1.4.dp, if (checked) PuddlePalette.GreenBtnOutline else PuddlePalette.BrownInk, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (checked) "ON" else "OFF",
                fontFamily = CartoonTitleFont,
                color = Color.White,
                fontSize = 12.sp
            )
        }
    }
}

// -----------------------------------------------------------------------------
// 4. Achievements Modal (opened from Pink "Achievements" Home Pill!)
// -----------------------------------------------------------------------------

@Composable
fun AchievementsDialog(
    progress: PlayerProgress,
    onDismiss: () -> Unit
) {
    val milestones = listOf(
        Triple("First Puddle!", "Complete your very first board", progress.levelsCompleted >= 1),
        Triple("Meadow Explorer", "Complete 10 levels (${progress.levelsCompleted}/10)", progress.levelsCompleted >= 10),
        Triple("Par Perfectionist", "Earn 5 Three-Star ratings (${progress.perfectThreeStarCount}/5)", progress.perfectThreeStarCount >= 5),
        Triple("7-Day Rain Streak", "Play Daily Challenge 7 days (${progress.bestDailyStreak}/7)", progress.bestDailyStreak >= 7),
        Triple("Master Gardener", "Flood 500 jelly tiles (${progress.totalTilesBloomed}/500)", progress.totalTilesBloomed >= 500),
        Triple("Lotus Royalty", "Earn 50 Golden Stars (${progress.totalStars}/50)", progress.totalStars >= 50)
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PurpleRibbonBanner(title = "Achievements", fontSize = 27.sp)

            CreamParchmentCard(
                cornerRadius = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    milestones.forEach { (title, desc, unlocked) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (unlocked) Color(0x5598F56F) else Color(0x45D9B382))
                                .border(
                                    1.5.dp,
                                    if (unlocked) PuddlePalette.GreenBtnMid else PuddlePalette.CreamCardBorder,
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (unlocked) PuddlePalette.StarGoldMid else Color(0xFFC9A67B)
                                    )
                                    .border(1.5.dp, PuddlePalette.BrownInk, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (unlocked) PuddlePalette.BrownInk else Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontFamily = CartoonTitleFont,
                                    color = PuddlePalette.PlumInk,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = desc,
                                    fontFamily = GameBodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PuddlePalette.BrownInk,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    CandyPillButton(
                        text = "Awesome!",
                        colorStyle = CandyButtonColor.GREEN,
                        height = 50.dp,
                        fontSize = 20.sp,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 5. Daily Streak Calendar Modal (opened from Top-Right Calendar-Star Button!)
// -----------------------------------------------------------------------------

@Composable
fun DailyStreakDialog(
    progress: PlayerProgress,
    todayIso: String,
    onPlayDaily: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PurpleRibbonBanner(title = "Daily Challenge", fontSize = 25.sp)

            SevenDayStreakStripCard(streak = progress.dailyStreak)

            DailyChallengeStripCard(
                todayIso = todayIso,
                completedToday = progress.isDailyCompletedToday(todayIso),
                onClick = onPlayDaily
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CandyPillButton(
                    text = "Close",
                    colorStyle = CandyButtonColor.PURPLE,
                    height = 50.dp,
                    fontSize = 18.sp,
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.8f)
                )
                CandyPillButton(
                    text = "Play Daily",
                    colorStyle = CandyButtonColor.GREEN,
                    height = 50.dp,
                    fontSize = 18.sp,
                    onClick = {
                        onDismiss()
                        onPlayDaily()
                    },
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 6. How-To-Play & Rewarded Boost Modals
// -----------------------------------------------------------------------------

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PurpleRibbonBanner(title = "How to Play", fontSize = 26.sp)

            CreamParchmentCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RuleStep("1", "Start Top-Left", "Your glowing territory begins at the top-left tile and all matching tiles touching it.")
                    RuleStep("2", "Tap One Colour", "Tap any colour in the wooden tray! Every touching tile of that colour joins your territory in one wave. Diagonals don't connect.")
                    RuleStep("3", "Beat Par for 3 Stars", "Bloom 100% of the board before drops run out. Useless taps cost 0 drops!")

                    CandyPillButton(
                        text = "Let's Bloom!",
                        colorStyle = CandyButtonColor.GREEN,
                        height = 50.dp,
                        fontSize = 20.sp,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RuleStep(num: String, title: String, desc: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(PuddlePalette.PurpleMid)
                .border(1.5.dp, PuddlePalette.PurpleOutline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(num, fontFamily = CartoonTitleFont, color = Color.White, fontSize = 15.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = CartoonTitleFont, color = PuddlePalette.PlumInk, fontSize = 17.sp)
            Text(desc, fontFamily = GameBodyFont, fontWeight = FontWeight.SemiBold, color = PuddlePalette.BrownInk, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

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
        CreamParchmentCard(cornerRadius = 24.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = activeAd.placement.title,
                    fontFamily = CartoonTitleFont,
                    color = PuddlePalette.PurpleBottom,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = activeAd.placement.rewardDescription,
                    fontFamily = GameBodyFont,
                    fontWeight = FontWeight.SemiBold,
                    color = PuddlePalette.BrownInk,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFDCC09B))
                        .border(1.5.dp, PuddlePalette.BrownInk, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(PuddlePalette.GreenBtnTop, PuddlePalette.GreenBtnMid)
                                )
                            )
                    )
                }
            }
        }
    }
}
