package com.puddlebloom.game.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.ui.theme.CartoonTitleFont
import com.puddlebloom.game.ui.theme.GameBodyFont
import com.puddlebloom.game.ui.theme.PuddlePalette

/**
 * Bright, joyful Levels & Daily Streak Screen featuring:
 * - Arched Purple Ribbon Banner ("Levels")
 * - Exact Cream "Daily Challenge — Play today's board! >" Card from the reference bottom strip
 * - Exact Cream "7 Day Streak!" Card with 3D Flame, 7 green checkmarks, and Purple/Gold Gift Box!
 * - Glossy 3D Candy Level Buttons with plump 3D Golden Stars across all 6 chapters.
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
    val maxLevel = (progress.highestUnlockedLevel + 15).coerceAtLeast(105)

    val chapters = listOf(
        Triple("Dewdrop Meadow · 6×6", 1, 5),
        Triple("Fern Creek · 7×7", 6, 15),
        Triple("Lotus Pond · 8×8", 16, 30),
        Triple("Sunbeam Garden · 8×8", 31, 60),
        Triple("Blossom Valley · 9×9", 61, 100),
        Triple("Royal Sanctuary · 9×9–10×10", 101, maxLevel)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        RainGardenBackground(
            scene = PaintedScene.GAMEPLAY_MEADOW,
            bloomFraction = 0.7f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar with Purple Back Button + Arched Ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
            ) {
                PurpleRibbonBanner(
                    title = "Levels",
                    fontSize = 28.sp,
                    modifier = Modifier.padding(horizontal = 36.dp)
                )
                CandyPurpleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    size = 44.dp,
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scrollable Cards + 3D Candy Level Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Reference Card 1: "Daily Challenge — Play today's board! >"
                item(span = { GridItemSpan(5) }) {
                    DailyChallengeStripCard(
                        todayIso = todayIso,
                        completedToday = progress.isDailyCompletedToday(todayIso),
                        onClick = onSelectDaily
                    )
                }

                // Reference Card 2: "7 Day Streak!" with Flame, 7 Green Checkmarks & Gift Box
                item(span = { GridItemSpan(5) }) {
                    SevenDayStreakStripCard(streak = progress.dailyStreak)
                }

                chapters.forEach { (title, start, end) ->
                    item(span = { GridItemSpan(5) }) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 2.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PuddlePalette.PurpleMid)
                                .border(1.5.dp, PuddlePalette.PurpleOutline, RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = title,
                                fontFamily = CartoonTitleFont,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        }
                    }

                    items(end - start + 1) { offset ->
                        val lvl = start + offset
                        val unlocked = lvl <= progress.highestUnlockedLevel
                        val stars = progress.starsPerLevel[lvl] ?: 0
                        val isCurrent = lvl == activeLevelNumber

                        CandyLevelNode(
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

/**
 * Exact Cream "Daily Challenge — Play today's board! >" banner from the bottom-left of reference.
 */
@Composable
fun DailyChallengeStripCard(
    todayIso: String,
    completedToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CreamParchmentCard(
        cornerRadius = 22.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cute 3D Pink-Topped Calendar Icon matching reference
                Canvas(modifier = Modifier.size(44.dp)) {
                    val w = size.width
                    val h = size.height
                    val cr = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                    // Calendar white body
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(2f, 6f),
                        size = Size(w - 4f, h - 8f),
                        cornerRadius = cr
                    )
                    // Pink top header bar
                    drawRoundRect(
                        color = Color(0xFFFF6699),
                        topLeft = Offset(2f, 6f),
                        size = Size(w - 4f, h * 0.34f),
                        cornerRadius = cr
                    )
                    drawRoundRect(
                        color = PuddlePalette.BrownInk,
                        topLeft = Offset(2f, 6f),
                        size = Size(w - 4f, h - 8f),
                        cornerRadius = cr,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Calendar rings
                    drawCircle(color = PuddlePalette.BrownInk, radius = 3.dp.toPx(), center = Offset(w * 0.30f, 6f))
                    drawCircle(color = PuddlePalette.BrownInk, radius = 3.dp.toPx(), center = Offset(w * 0.70f, 6f))
                    // Little dots grid
                    for (r in 0..1) {
                        for (c in 0..2) {
                            drawCircle(
                                color = if (r == 1 && c == 1) Color(0xFFFF4D6D) else Color(0xFFB59B84),
                                radius = 2.4.dp.toPx(),
                                center = Offset(w * (0.28f + c * 0.22f), h * (0.56f + r * 0.19f))
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = "Daily Challenge",
                        fontFamily = CartoonTitleFont,
                        color = PuddlePalette.PurpleBottom,
                        fontSize = 19.sp
                    )
                    Text(
                        text = if (completedToday) "Completed today ($todayIso)!" else "Play today's board!",
                        fontFamily = GameBodyFont,
                        fontWeight = FontWeight.SemiBold,
                        color = PuddlePalette.BrownInk,
                        fontSize = 12.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = PuddlePalette.CreamCardLip,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Exact Cream "7 Day Streak!" card from the bottom-center of the reference graphics:
 * - Cute 3D Orange-Gold Flame on the left
 * - "7 Day Streak!" headline (or current streak toward 7-day gift!)
 * - 7 green circular checkmark badges
 * - Cute Purple & Gold Ribbon Gift Box on the right!
 */
@Composable
fun SevenDayStreakStripCard(
    streak: Int,
    modifier: Modifier = Modifier
) {
    val activeChecks = if (streak <= 0) 0 else ((streak - 1) % 7) + 1
    val title = if (streak >= 7) "$streak Day Streak!" else "7 Day Streak! ($streak/7)"

    CreamParchmentCard(
        cornerRadius = 22.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 3D Cartoon Flame Icon
            Canvas(modifier = Modifier.size(38.dp)) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.55f
                val r = size.minDimension * 0.44f
                val outerFlame = Path().apply {
                    moveTo(cx, cy - r * 1.15f)
                    cubicTo(cx + r * 0.85f, cy - r * 0.25f, cx + r * 0.95f, cy + r * 0.55f, cx, cy + r * 0.95f)
                    cubicTo(cx - r * 0.95f, cy + r * 0.55f, cx - r * 0.85f, cy - r * 0.25f, cx, cy - r * 1.15f)
                    close()
                }
                drawPath(
                    path = outerFlame,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFB703), Color(0xFFFB5607))
                    )
                )
                drawPath(outerFlame, color = Color(0xFF9E2A04), style = Stroke(width = 2.dp.toPx()))

                val innerFlame = Path().apply {
                    moveTo(cx, cy - r * 0.45f)
                    cubicTo(cx + r * 0.45f, cy + r * 0.1f, cx + r * 0.45f, cy + r * 0.65f, cx, cy + r * 0.85f)
                    cubicTo(cx - r * 0.45f, cy + r * 0.65f, cx - r * 0.45f, cy + r * 0.1f, cx, cy - r * 0.45f)
                    close()
                }
                drawPath(innerFlame, color = Color(0xFFFFEA61))
            }

            // Middle: Title + 7 Green Checkmark Circles
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = CartoonTitleFont,
                    color = PuddlePalette.PlumInk,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (day in 1..7) {
                        val checked = day <= activeChecks
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (checked) PuddlePalette.GreenBtnMid else Color(0xFFDCC09B)
                                )
                                .border(
                                    1.4.dp,
                                    if (checked) PuddlePalette.GreenBtnOutline else Color(0xFFB5946B),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Right: Cute Purple & Gold Ribbon Gift Box
            Canvas(modifier = Modifier.size(40.dp)) {
                val w = size.width
                val h = size.height
                // Box base
                drawRoundRect(
                    color = PuddlePalette.PurpleMid,
                    topLeft = Offset(w * 0.14f, h * 0.36f),
                    size = Size(w * 0.72f, h * 0.56f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = PuddlePalette.PurpleOutline,
                    topLeft = Offset(w * 0.14f, h * 0.36f),
                    size = Size(w * 0.72f, h * 0.56f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )
                // Lid
                drawRoundRect(
                    color = PuddlePalette.PurpleTop,
                    topLeft = Offset(w * 0.09f, h * 0.22f),
                    size = Size(w * 0.82f, h * 0.18f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )
                drawRoundRect(
                    color = PuddlePalette.PurpleOutline,
                    topLeft = Offset(w * 0.09f, h * 0.22f),
                    size = Size(w * 0.82f, h * 0.18f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx())
                )
                // Golden vertical & bow ribbon
                drawRect(
                    color = PuddlePalette.StarGoldMid,
                    topLeft = Offset(w * 0.43f, h * 0.22f),
                    size = Size(w * 0.14f, h * 0.70f)
                )
                drawCircle(
                    color = PuddlePalette.StarGoldMid,
                    radius = w * 0.13f,
                    center = Offset(w * 0.38f, h * 0.15f)
                )
                drawCircle(
                    color = PuddlePalette.StarGoldMid,
                    radius = w * 0.13f,
                    center = Offset(w * 0.62f, h * 0.15f)
                )
            }
        }
    }
}

@Composable
private fun CandyLevelNode(
    levelNumber: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val (topC, botC, lipC) = when {
        !unlocked -> Triple(Color(0xFFE3C8A4), Color(0xFFCBA97E), Color(0xFFA38056))
        isCurrent -> Triple(PuddlePalette.GreenBtnTop, PuddlePalette.GreenBtnBottom, PuddlePalette.GreenBtnLip)
        stars == 3 -> Triple(PuddlePalette.BlueBtnTop, PuddlePalette.BlueBtnBottom, PuddlePalette.BlueBtnLip)
        else -> Triple(PuddlePalette.PurpleTop, PuddlePalette.PurpleBottom, PuddlePalette.PurpleLip)
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.90f)
            .shadow(if (unlocked) 6.dp else 2.dp, shape)
            .clip(shape)
            .background(lipC)
            .clickable(enabled = unlocked, onClick = onClick)
            .padding(bottom = 3.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(Brush.verticalGradient(colors = listOf(topC, botC)))
                .border(1.4.dp, Color.White.copy(alpha = 0.45f), shape)
                .padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = PuddlePalette.MutedBrownInk,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "$levelNumber",
                    fontFamily = CartoonTitleFont,
                    color = PuddlePalette.MutedBrownInk,
                    fontSize = 12.sp
                )
            } else {
                OutlinedCartoonText(
                    text = "$levelNumber",
                    fontSize = 19.sp,
                    outlineColor = lipC,
                    strokeWidthPx = 6f,
                    shadowOffsetYDp = 1.dp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    val r = size.height * 0.45f
                    val centers = listOf(
                        Offset(size.width * 0.22f, size.height * 0.55f),
                        Offset(size.width * 0.50f, size.height * 0.45f),
                        Offset(size.width * 0.78f, size.height * 0.55f)
                    )
                    for (i in 0..2) {
                        drawGlossy3DStar(centers[i], r, earned = i < stars)
                    }
                }
            }
        }
    }
}
