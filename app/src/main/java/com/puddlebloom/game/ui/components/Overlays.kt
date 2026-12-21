package com.puddlebloom.game.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.puddlebloom.game.ads.ActiveRewardedAd
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.engine.DifficultyConfig
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.TileColor
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// -----------------------------------------------------------------------------
// Win Celebration Overlay (animated 3 stars + blossom confetti + Share + Next)
// -----------------------------------------------------------------------------

@Composable
fun WinOverlay(
    session: GameSession,
    dailyStreak: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onShare: () -> Unit
) {
    val confettiProgress = remember(session.moveSequenceId) { Animatable(0f) }
    val starScales = remember(session.moveSequenceId) { List(3) { Animatable(0f) } }

    LaunchedEffect(session.moveSequenceId) {
        confettiProgress.animateTo(1f, animationSpec = tween(1600, easing = LinearEasing))
    }

    LaunchedEffect(session.moveSequenceId) {
        for (i in 0 until 3) {
            delay(130L)
            starScales[i].animateTo(
                targetValue = if (i < session.earnedStars) 1.15f else 0.85f,
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            )
            starScales[i].animateTo(1f, animationSpec = tween(140))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB806101A)),
        contentAlignment = Alignment.Center
    ) {
        // Blossom petal confetti burst
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = confettiProgress.value
            if (t < 0.99f) {
                val colors = TileColor.entries.map { PuddlePalette.swatchFor(it).bloomedFill }
                val origin = Offset(size.width * 0.5f, size.height * 0.38f)
                for (i in 0 until 34) {
                    val angle = (i * (2.0 * PI / 34.0)) + (i % 3) * 0.15
                    val speed = 240f + (i % 7) * 65f
                    val x = origin.x + (cos(angle) * speed * t).toFloat()
                    val y = origin.y + (sin(angle) * speed * t).toFloat() + 280f * t * t
                    val alpha = (1f - t).coerceIn(0f, 1f)
                    drawCircle(
                        color = colors[i % colors.size].copy(alpha = alpha * 0.9f),
                        radius = (5.5f + (i % 4) * 2f) * (1f - t * 0.3f),
                        center = Offset(x, y)
                    )
                }
            }
        }

        // Frosted celebration card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xF5153048), Color(0xF70D1F30))
                    )
                )
                .border(1.5.dp, PuddlePalette.SunGold.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (session.mode == GameMode.DAILY) "DAILY GARDEN BLOOMED" else "LEVEL ${session.levelNumber} COMPLETE",
                color = PuddlePalette.DewCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = session.winRatingLabel,
                color = PuddlePalette.CreamWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Animated Stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 3) {
                    val earned = i < session.earnedStars
                    Icon(
                        imageVector = if (earned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = if (earned) PuddlePalette.SunGold else PuddlePalette.SubtleText,
                        modifier = Modifier
                            .size(if (i == 1) 54.dp else 44.dp)
                            .scale(starScales[i].value.coerceAtLeast(0.1f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x80081421))
                    .padding(vertical = 12.dp, horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatChip(label = "DROPS USED", value = "${session.dropsUsed}")
                StatChip(label = "PAR", value = "${session.par}", highlight = session.dropsUsed <= session.par)
                StatChip(
                    label = if (session.mode == GameMode.DAILY) "STREAK" else "BLOOMED",
                    value = if (session.mode == GameMode.DAILY) "\uD83D\uDD25 $dailyStreak" else "100%"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary CTA
            Button(
                onClick = onNextLevel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PuddlePalette.DewCyan,
                    contentColor = PuddlePalette.NightSkyTop
                )
            ) {
                Text(
                    text = if (session.mode == GameMode.DAILY) "Play Campaign" else "Next Level",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Secondary row: Share Emoji Grid + Replay
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PuddlePalette.SunGold.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = PuddlePalette.SunGold,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = PuddlePalette.SunGold, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onReplay,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PuddlePalette.GlassBorder)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = PuddlePalette.CreamWhite,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Replay", color = PuddlePalette.CreamWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Lose / Near-Miss Overlay ("96% Bloomed — So Close!" + "+3 Drops" vs Free Retry)
// -----------------------------------------------------------------------------

@Composable
fun LoseOverlay(
    session: GameSession,
    onWatchRescueAd: () -> Unit,
    onRetryFree: () -> Unit,
    onShare: () -> Unit
) {
    val unbloomedCount = session.totalTiles - session.bloomedCount
    val headline = when {
        session.bloomPercent >= 94 -> "So Close!"
        session.bloomPercent >= 80 -> "Almost There!"
        else -> "Out of Raindrops"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBD06101A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xF5192B3E), Color(0xF70D1B2A))
                    )
                )
                .border(1.5.dp, PuddlePalette.CoralAlert.copy(alpha = 0.55f), RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(PuddlePalette.CoralAlert.copy(alpha = 0.18f))
                    .border(1.5.dp, PuddlePalette.CoralAlert.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = PuddlePalette.CoralAlert,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = headline,
                color = PuddlePalette.CreamWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${session.bloomPercent}% Bloomed · Only $unbloomedCount ${if (unbloomedCount == 1) "tile" else "tiles"} left!",
                color = PuddlePalette.SunGold,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Option A: Fail rescue (+3 Drops via Rewarded Ad)
            Button(
                onClick = onWatchRescueAd,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PuddlePalette.SunGold,
                    contentColor = PuddlePalette.NightSkyTop
                )
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "+3 Drops (Watch Ad)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Option B: Always free, unlimited Retry
            Button(
                onClick = onRetryFree,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PuddlePalette.GlassSurfaceElevated,
                    contentColor = PuddlePalette.CreamWhite
                )
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retry Free",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (session.mode == GameMode.DAILY) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PuddlePalette.GlassBorder)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = PuddlePalette.MistText, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Daily Attempt", color = PuddlePalette.MistText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// Level Map Dialog (Levels 1–120 across all 6 difficulty tiers + Daily Card)
// -----------------------------------------------------------------------------

@Composable
fun LevelSelectDialog(
    progress: PlayerProgress,
    todayIso: String,
    activeLevelNumber: Int,
    activeMode: GameMode,
    onSelectLevel: (Int) -> Unit,
    onSelectDaily: () -> Unit,
    onDismiss: () -> Unit
) {
    val maxDisplayed = (progress.highestUnlockedLevel + 15).coerceAtLeast(120)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp)
                .heightIn(max = 650.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFA0E2032))
                .border(1.2.dp, PuddlePalette.GlassBorder, RoundedCornerShape(28.dp))
                .padding(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Garden Map",
                        color = PuddlePalette.CreamWhite,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "\u2B50 ${progress.totalStars} Stars Earned",
                        color = PuddlePalette.SunGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PuddlePalette.GlassSurface)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = PuddlePalette.CreamWhite)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daily Challenge Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF1A3A54), Color(0xFF2B4A59))
                        )
                    )
                    .border(1.2.dp, PuddlePalette.SunGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onSelectDaily)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = PuddlePalette.SunGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            text = "Daily Bloom · $todayIso",
                            color = PuddlePalette.CreamWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (progress.isDailyCompletedToday(todayIso)) {
                                "Completed today · Best ${progress.dailyBestDrops} drops"
                            } else {
                                "Same 8×8 board worldwide · 0 server"
                            },
                            color = PuddlePalette.MistText,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = PuddlePalette.SunGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${progress.dailyStreak}",
                        color = PuddlePalette.SunGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable level grid with tier headers
            val tiers = listOf(
                Triple("Dewdrop Meadow · 6×6 (4 Colours)", 1, 5),
                Triple("Fern Creek · 7×7 (4 Colours)", 6, 15),
                Triple("Lotus Pond · 8×8 (5 Colours)", 16, 30),
                Triple("Twilight Shower · 8×8 (5 Colours)", 31, 60),
                Triple("Monsoon Garden · 9×9 (5 Colours)", 61, 100),
                Triple("Tempest Bloom · 9×9–10×10 (5 Colours)", 101, maxDisplayed)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tiers.forEach { (title, start, end) ->
                    item(span = { GridItemSpan(5) }) {
                        Text(
                            text = title,
                            color = PuddlePalette.DewCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                        )
                    }

                    items(end - start + 1) { offset ->
                        val lvl = start + offset
                        val unlocked = lvl <= progress.highestUnlockedLevel
                        val stars = progress.starsPerLevel[lvl] ?: 0
                        val isCurrent = activeMode == GameMode.LEVEL && activeLevelNumber == lvl

                        LevelCell(
                            levelNumber = lvl,
                            stars = stars,
                            unlocked = unlocked,
                            isCurrent = isCurrent,
                            onClick = { if (unlocked) onSelectLevel(lvl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelCell(
    levelNumber: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val bg = when {
        isCurrent -> PuddlePalette.DewCyan.copy(alpha = 0.26f)
        unlocked -> PuddlePalette.GlassSurfaceElevated
        else -> Color(0x66081421)
    }
    val border = when {
        isCurrent -> PuddlePalette.DewCyan
        stars == 3 -> PuddlePalette.SunGold.copy(alpha = 0.6f)
        unlocked -> PuddlePalette.GlassBorder
        else -> Color(0x22FFFFFF)
    }

    Column(
        modifier = Modifier
            .aspectRatio(0.92f)
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!unlocked) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = "Locked",
                tint = PuddlePalette.SubtleText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$levelNumber",
                color = PuddlePalette.SubtleText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        } else {
            Text(
                text = "$levelNumber",
                color = PuddlePalette.CreamWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                for (i in 1..3) {
                    Icon(
                        imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = null,
                        tint = if (i <= stars) PuddlePalette.SunGold else Color(0x44FFFFFF),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// How-To-Play Quick Guide Dialog
// -----------------------------------------------------------------------------

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFA102436))
                .border(1.2.dp, PuddlePalette.GlassBorder, RoundedCornerShape(26.dp))
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "How to Play Puddle Bloom",
                color = PuddlePalette.CreamWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )

            RuleRow(
                badge = "1",
                title = "Start from Top-Left",
                body = "Your glowing puddle begins at the top-left tile and all matching tiles touching it up, down, left, or right."
            )
            RuleRow(
                badge = "2",
                title = "Tap a Colour to Bloom",
                body = "Every matching tile touching your puddle blooms outward in a wave. Tiles keep their original colour! Diagonals don't connect."
            )
            RuleRow(
                badge = "3",
                title = "Beat Par for 3 Stars",
                body = "Bloom 100% of the board before drops run out. Tapping a colour with no touching tiles costs 0 drops."
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PuddlePalette.DewCyan,
                    contentColor = PuddlePalette.NightSkyTop
                )
            ) {
                Text("Got It, Let's Bloom!", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun RuleRow(badge: String, title: String, body: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(PuddlePalette.DewCyan.copy(alpha = 0.2f))
                .border(1.dp, PuddlePalette.DewCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(badge, color = PuddlePalette.DewCyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = PuddlePalette.CreamWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(body, color = PuddlePalette.MistText, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

// -----------------------------------------------------------------------------
// Rewarded Ad Experience Dialog (instant offline sponsor boost; AdMob-ready)
// -----------------------------------------------------------------------------

@Composable
fun RewardedAdDialog(
    activeAd: ActiveRewardedAd,
    onRewardEarned: () -> Unit,
    onCancel: () -> Unit
) {
    val progress = remember(activeAd) { Animatable(0f) }

    LaunchedEffect(activeAd) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1600, easing = LinearEasing))
        onRewardEarned()
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFA12273A))
                .border(1.5.dp, PuddlePalette.SunGold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "REWARDED BOOST",
                color = PuddlePalette.SunGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.2.sp
            )
            Text(
                text = activeAd.placement.title,
                color = PuddlePalette.CreamWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = activeAd.placement.rewardDescription,
                color = PuddlePalette.MistText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = PuddlePalette.SunGold,
                trackColor = Color(0xFF0A1622)
            )
            Text(
                text = "Collecting raindrops…",
                color = PuddlePalette.SubtleText,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = if (highlight) PuddlePalette.SunGold else PuddlePalette.CreamWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            text = label,
            color = PuddlePalette.MistText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
