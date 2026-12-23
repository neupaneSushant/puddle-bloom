package com.puddlebloom.game.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameStatus
import com.puddlebloom.game.ui.components.AchievementsDialog
import com.puddlebloom.game.ui.components.DailyStreakDialog
import com.puddlebloom.game.ui.components.HowToPlayDialog
import com.puddlebloom.game.ui.components.LoseOverlay
import com.puddlebloom.game.ui.components.PaintedScene
import com.puddlebloom.game.ui.components.PaletteDock
import com.puddlebloom.game.ui.components.PauseAndSettingsDialog
import com.puddlebloom.game.ui.components.PuddleBoardCanvas
import com.puddlebloom.game.ui.components.RainGardenBackground
import com.puddlebloom.game.ui.components.RewardedAdDialog
import com.puddlebloom.game.ui.components.SagaMapScreen
import com.puddlebloom.game.ui.components.SanctuaryHomeScreen
import com.puddlebloom.game.ui.components.TopHud
import com.puddlebloom.game.ui.components.WinOverlay

@Composable
fun PuddleBloomScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onAppForegroundChanged(false)
        }
    }

    BackHandler(enabled = state.currentScreen != AppScreen.SANCTUARY_HOME) {
        viewModel.navigateToHome()
    }

    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { cue ->
            when (cue) {
                HapticCue.TAP_BLOOM -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticCue.BIG_COMBO, HapticCue.WIN -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticCue.NO_OP, HapticCue.LOSE -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.shareEvents.collect { payload ->
            val sendIntent = if (payload.imageUri != null) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, payload.imageUri)
                    putExtra(Intent.EXTRA_TEXT, payload.text)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, payload.text)
                }
            }
            val chooser = Intent.createChooser(sendIntent, "Share Puddle Bloom Result")
            context.startActivity(chooser)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.currentScreen,
            transitionSpec = {
                (fadeIn(tween(300)) + scaleIn(initialScale = 0.96f, animationSpec = tween(300)))
                    .togetherWith(fadeOut(tween(220)))
            },
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                AppScreen.SANCTUARY_HOME -> {
                    SanctuaryHomeScreen(
                        progress = state.progress,
                        todayIso = state.todayIso,
                        onPlayContinue = viewModel::continueCampaignFromHome,
                        onPlayDaily = viewModel::loadDailyChallenge,
                        onOpenLevels = viewModel::navigateToLevels,
                        onOpenAchievements = viewModel::openAchievements,
                        onOpenSettings = viewModel::openSettings,
                        onOpenStreakCalendar = viewModel::openStreakCalendar,
                        onPondTouchPluck = viewModel::onSanctuaryPondPluck
                    )
                }

                AppScreen.SAGA_MAP -> {
                    SagaMapScreen(
                        progress = state.progress,
                        todayIso = state.todayIso,
                        activeLevelNumber = state.progress.currentLevel,
                        onSelectLevel = viewModel::loadCampaignLevel,
                        onSelectDaily = viewModel::loadDailyChallenge,
                        onBack = viewModel::navigateToHome
                    )
                }

                AppScreen.GAMEPLAY -> {
                    val session = state.session

                    Box(modifier = Modifier.fillMaxSize()) {
                        RainGardenBackground(
                            scene = PaintedScene.GAMEPLAY_MEADOW,
                            bloomFraction = session?.bloomFraction ?: 0.5f
                        )

                        if (session != null && !state.isLoading) {
                            val productiveColors = remember(session.bloomed, session.board) {
                                session.board.productiveColors(session.bloomed)
                            }

                            val isFirstMoveTutorial = remember(
                                state.progress.hasSeenOnboarding,
                                session.mode,
                                session.levelNumber,
                                session.dropsUsed
                            ) {
                                !state.progress.hasSeenOnboarding &&
                                    session.mode == GameMode.LEVEL &&
                                    session.levelNumber == 1 &&
                                    session.dropsUsed == 0
                            }

                            val onboardingColor = remember(isFirstMoveTutorial, session.level) {
                                if (isFirstMoveTutorial) session.level.optimalMoves.firstOrNull() else null
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                TopHud(
                                    session = session,
                                    onOpenLevels = viewModel::navigateToLevels,
                                    onOpenPauseMenu = viewModel::openSettings,
                                    modifier = Modifier.widthIn(max = 500.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PuddleBoardCanvas(
                                        session = session,
                                        hintedColorId = state.hintedColorId ?: onboardingColor,
                                        previewColorId = state.previewColorId,
                                        showTutorialHandOnBoard = isFirstMoveTutorial || state.hintedColorId != null,
                                        highContrastSymbols = state.progress.highContrastSymbols,
                                        comboBannerText = state.comboBannerText,
                                        modifier = Modifier.widthIn(max = 450.dp)
                                    )
                                }

                                PaletteDock(
                                    colorCount = session.board.colorCount,
                                    productiveColors = productiveColors,
                                    hintedColorId = state.hintedColorId,
                                    onboardingSuggestedColorId = onboardingColor,
                                    noOpShakeColorId = state.noOpShakeColorId,
                                    noOpShakeTrigger = state.noOpShakeTrigger,
                                    helperMessage = state.helperMessage,
                                    canUndo = session.canUndo,
                                    freeUndoRemaining = session.freeUndoRemaining,
                                    isHintFree = state.progress.isFreeHintAvailable(state.todayIso),
                                    isPremiumAdFree = state.progress.zenPassUnlocked,
                                    highContrastSymbols = state.progress.highContrastSymbols,
                                    enabled = session.status == GameStatus.PLAYING,
                                    onPreviewColorChanged = viewModel::onPreviewColorChanged,
                                    onColorTap = viewModel::onColorTapped,
                                    onUndo = viewModel::onUndoClicked,
                                    onHint = viewModel::onHintClicked,
                                    onRestart = viewModel::onRestartClicked,
                                    modifier = Modifier.widthIn(max = 500.dp)
                                )

                                Spacer(modifier = Modifier.height(2.dp))
                            }

                            if (session.status == GameStatus.WON) {
                                WinOverlay(
                                    session = session,
                                    onNextLevel = viewModel::onNextAfterWin,
                                    onSharePostcard = viewModel::onShareResult
                                )
                            }

                            if (session.status == GameStatus.LOST) {
                                LoseOverlay(
                                    session = session,
                                    isPremiumAdFree = state.progress.zenPassUnlocked,
                                    onRescueDrops = viewModel::onRescueDropsClicked,
                                    onRetryFree = viewModel::onRestartClicked,
                                    onNavigateHome = viewModel::navigateToHome
                                )
                            }
                        }
                    }
                }
            }
        }

        // Modals
        if (state.showSettings) {
            PauseAndSettingsDialog(
                progress = state.progress,
                showNavigationButtons = state.currentScreen == AppScreen.GAMEPLAY,
                onToggleAmbientMusic = viewModel::toggleAmbientRain,
                onToggleSoundFx = viewModel::toggleSound,
                onOpenHowToPlay = viewModel::openHowToPlay,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleHighContrast = viewModel::toggleHighContrast,
                onToggleZenPass = viewModel::toggleZenPass,
                onNavigateHome = viewModel::navigateToHome,
                onDismiss = viewModel::closeSettings
            )
        }

        if (state.showAchievements) {
            AchievementsDialog(
                progress = state.progress,
                onDismiss = viewModel::closeAchievements
            )
        }

        if (state.showStreakCalendar) {
            DailyStreakDialog(
                progress = state.progress,
                todayIso = state.todayIso,
                onPlayDaily = viewModel::loadDailyChallenge,
                onDismiss = viewModel::closeStreakCalendar
            )
        }

        if (state.showHowToPlay) {
            HowToPlayDialog(onDismiss = viewModel::closeHowToPlay)
        }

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
