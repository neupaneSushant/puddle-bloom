package com.puddlebloom.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.ui.theme.PuddlePalette

private data class HomeWaterRipple(
    val center: Offset,
    val bornAtMs: Long
)

/**
 * Exact recreation of the Home Screen (left panel of the reference graphics):
 * - Painted Fairy-Tale Waterfall & Pink-Tower Castle Kingdom over a Lotus Pond
 * - Top-Left Purple Settings Gear & Top-Right Purple Calendar-Star button
 * - 3D "Puddle Bloom" Splash Logo with pink lotus crown & wooden "Flood the board, make it bloom!" plaque
 * - 4 Stacked Juicy 3D Candy Pill Buttons:
 *   1. Green  [▶ Play]
 *   2. Purple [📅 Daily Challenge] with red "!" badge
 *   3. Blue   [📊 Levels]
 *   4. Pink   [🏆 Achievements]
 */
@Composable
fun SanctuaryHomeScreen(
    progress: PlayerProgress,
    todayIso: String,
    onPlayContinue: () -> Unit,
    onPlayDaily: () -> Unit,
    onOpenLevels: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStreakCalendar: () -> Unit,
    onPondTouchPluck: () -> Unit
) {
    val ripples = remember { mutableStateListOf<HomeWaterRipple>() }
    var frameNowMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ripples.size) {
        while (ripples.isNotEmpty()) {
            val now = withFrameMillis { it }
            frameNowMs = now
            ripples.removeAll { now - it.bornAtMs > 1200L }
        }
    }

    val dailyNeedsPlay = !progress.isDailyCompletedToday(todayIso)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    frameNowMs = System.currentTimeMillis()
                    ripples.add(HomeWaterRipple(offset, frameNowMs))
                    onPondTouchPluck()
                }
            }
    ) {
        // Painted Waterfall & Castle Lotus Pond Illustration
        RainGardenBackground(
            scene = PaintedScene.HOME_KINGDOM,
            bloomFraction = 0.8f
        )

        // Interactive water ripples on pond tap
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (r in ripples) {
                val t = ((frameNowMs - r.bornAtMs).coerceAtLeast(0L)) / 1200f
                if (t in 0f..1f) {
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - t) * 0.65f),
                        radius = 14f + t * 120f,
                        center = r.center,
                        style = Stroke(width = (3f * (1f - t)).coerceAtLeast(1f))
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Corner Glossy Purple Icon Buttons (Gear left, Star-Calendar right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CandyPurpleIconButton(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    size = 48.dp,
                    onClick = onOpenSettings
                )

                CandyPurpleIconButton(
                    icon = Icons.Rounded.EventAvailable,
                    contentDescription = "Daily Streak",
                    iconTint = PuddlePalette.StarGoldMid,
                    badgeText = if (dailyNeedsPlay) "!" else null,
                    size = 48.dp,
                    onClick = onOpenStreakCalendar
                )
            }

            // Center-Upper 3D "Puddle Bloom" Splash Logo + Wooden Tagline Sign
            PuddleBloomHeroLogo(
                modifier = Modifier.widthIn(max = 380.dp)
            )

            // 4 Stacked Glossy 3D Candy Pill Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Huge Juicy Green "Play" Pill
                CandyPillButton(
                    text = "Play",
                    colorStyle = CandyButtonColor.GREEN,
                    leadingIcon = Icons.Rounded.PlayArrow,
                    height = 66.dp,
                    fontSize = 30.sp,
                    onClick = onPlayContinue,
                    modifier = Modifier.fillMaxWidth(0.92f)
                )

                // 2. Royal Purple "Daily Challenge" Pill with Red "!" Badge
                CandyPillButton(
                    text = "Daily Challenge",
                    colorStyle = CandyButtonColor.PURPLE,
                    leadingIcon = Icons.Rounded.CalendarMonth,
                    badgeText = if (dailyNeedsPlay) "!" else null,
                    height = 52.dp,
                    fontSize = 19.sp,
                    onClick = onPlayDaily,
                    modifier = Modifier.fillMaxWidth(0.84f)
                )

                // 3. Sky Blue "Levels" Pill
                CandyPillButton(
                    text = "Levels",
                    colorStyle = CandyButtonColor.BLUE,
                    leadingIcon = Icons.Rounded.BarChart,
                    height = 52.dp,
                    fontSize = 20.sp,
                    onClick = onOpenLevels,
                    modifier = Modifier.fillMaxWidth(0.84f)
                )

                // 4. Berry Pink "Achievements" Pill
                CandyPillButton(
                    text = "Achievements",
                    colorStyle = CandyButtonColor.PINK,
                    leadingIcon = Icons.Rounded.EmojiEvents,
                    height = 52.dp,
                    fontSize = 19.sp,
                    onClick = onOpenAchievements,
                    modifier = Modifier.fillMaxWidth(0.84f)
                )
            }
        }
    }
}
