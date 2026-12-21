package com.puddlebloom.game.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puddlebloom.game.engine.GameStatus
import com.puddlebloom.game.ui.components.HowToPlayDialog
import com.puddlebloom.game.ui.components.LevelSelectDialog
import com.puddlebloom.game.ui.components.LoseOverlay
import com.puddlebloom.game.ui.components.PaletteDock
import com.puddlebloom.game.ui.components.PuddleBoardCanvas
import com.puddlebloom.game.ui.components.RainGardenBackground
import com.puddlebloom.game.ui.components.RewardedAdDialog
import com.puddlebloom.game.ui.components.TopHud
import com.puddlebloom.game.ui.components.WinOverlay
import com.puddlebloom.game.ui.theme.PuddlePalette

@Composable
fun PuddleBloomScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    // Crisp tactile haptics on flood waves & milestones
    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { cue ->
            when (cue) {
                HapticCue.TAP_BLOOM -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticCue.BIG_COMBO, HapticCue.WIN -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticCue.NO_OP, HapticCue.LOSE -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    // Native Android share sheet for Daily / Level emoji grid summaries
    LaunchedEffect(viewModel) {
        viewModel.shareEvents.collect { shareText ->
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            val chooser = Intent.createChooser(sendIntent, "Share Puddle Bloom Result")
            context.startActivity(chooser)
        }
    }

    val session = state.session

    Box(modifier = Modifier.fillMaxSize()) {
        // Living rain-garden backdrop that brightens into golden-hour bloom
        RainGardenBackground(
            bloomFraction = session?.bloomFraction ?: 0f,
            accentColor = state.accentColor
        )

        if (session == null || state.isLoading) {
            CircularProgressIndicator(
                color = PuddlePalette.DewCyan,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            val productiveColors = remember(session.bloomed, session.board) {
                session.board.productiveColors(session.bloomed)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top HUD
                TopHud(
                    session = session,
                    dailyStreak = state.progress.dailyStreak,
                    soundEnabled = state.progress.soundEnabled,
                    onOpenLevels = viewModel::openLevelSelect,
                    onToggleDailyMode = viewModel::toggleDailyMode,
                    onToggleSound = viewModel::toggleSound,
                    onOpenHelp = viewModel::openHowToPlay,
                    modifier = Modifier.widthIn(max = 520.dp)
                )

                // Centered interactive Dewdrop Glass Board
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PuddleBoardCanvas(
                        session = session,
                        hintedColorId = state.hintedColorId,
                        comboBannerText = state.comboBannerText,
                        modifier = Modifier.widthIn(max = 460.dp)
                    )
                }

                // Bottom Tactile Colour Palette + Undo / Hint / Restart
                PaletteDock(
                    colorCount = session.board.colorCount,
                    productiveColors = productiveColors,
                    hintedColorId = state.hintedColorId,
                    noOpShakeColorId = state.noOpShakeColorId,
                    noOpShakeTrigger = state.noOpShakeTrigger,
                    helperMessage = state.helperMessage,
                    canUndo = session.canUndo,
                    isUndoFree = session.isUndoFree,
                    isHintFree = state.progress.isFreeHintAvailable(state.todayIso),
                    enabled = session.status == GameStatus.PLAYING,
                    onColorTap = viewModel::onColorTapped,
                    onUndo = viewModel::onUndoClicked,
                    onHint = viewModel::onHintClicked,
                    onRestart = viewModel::onRestartClicked,
                    modifier = Modifier.widthIn(max = 520.dp)
                )

                Spacer(modifier = Modifier.height(2.dp))
            }

            // Win Celebration Overlay
            if (session.status == GameStatus.WON) {
                WinOverlay(
                    session = session,
                    dailyStreak = state.progress.dailyStreak,
                    onNextLevel = viewModel::onNextAfterWin,
                    onReplay = viewModel::onRestartClicked,
                    onShare = viewModel::onShareResult
                )
            }

            // Lose / Near-Miss Rescue Overlay
            if (session.status == GameStatus.LOST) {
                LoseOverlay(
                    session = session,
                    onWatchRescueAd = viewModel::onWatchFailRescueAd,
                    onRetryFree = viewModel::onRestartClicked,
                    onShare = viewModel::onShareResult
                )
            }
        }

        // Level Select Map Dialog
        if (state.showLevelSelect && session != null) {
            LevelSelectDialog(
                progress = state.progress,
                todayIso = state.todayIso,
                activeLevelNumber = session.levelNumber,
                activeMode = session.mode,
                onSelectLevel = viewModel::loadCampaignLevel,
                onSelectDaily = viewModel::loadDailyChallenge,
                onDismiss = viewModel::closeLevelSelect
            )
        }

        // How-To-Play Quick Guide
        if (state.showHowToPlay) {
            HowToPlayDialog(onDismiss = viewModel::closeHowToPlay)
        }

        // Rewarded Ad Modal (Extra Undo / Extra Hint / +3 Drops Fail Rescue)
        val activeAd = state.activeRewardedAd
        if (activeAd != null) {
            RewardedAdDialog(
                activeAd = activeAd,
                onRewardEarned = viewModel::onRewardedAdCompleted,
                onCancel = viewModel::onRewardedAdCancelled
            )
        }
    }
}
