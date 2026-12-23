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
import com.puddlebloom.game.ui.components.GardenJournalDialog
import com.puddlebloom.game.ui.components.HowToPlayDialog
import com.puddlebloom.game.ui.components.LoseOverlay
import com.puddlebloom.game.ui.components.PaletteDock
import com.puddlebloom.game.ui.components.PuddleBoardCanvas
import com.puddlebloom.game.ui.components.RainGardenBackground
import com.puddlebloom.game.ui.components.RewardedAdDialog
import com.puddlebloom.game.ui.components.SagaMapScreen
import com.puddlebloom.game.ui.components.SanctuaryHomeScreen
import com.puddlebloom.game.ui.components.TopHud
import com.puddlebloom.game.ui.components.WinOverlay
import com.puddlebloom.game.ui.theme.PuddlePalette

@Composable
fun PuddleBloomScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause ambient rain loop cleanly whenever app enters background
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

    // Back navigation returns naturally from Gameplay or Saga Map to the Sanctuary Home courtyard
    BackHandler(enabled = state.currentScreen != AppScreen.SANCTUARY_HOME) {
        viewModel.navigateToHome()
    }

    // Tactile haptics
    LaunchedEffect(viewModel) {
        viewModel.haptics.collect { cue ->
            when (cue) {
                HapticCue.TAP_BLOOM -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                HapticCue.BIG_COMBO, HapticCue.WIN -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                HapticCue.NO_OP, HapticCue.LOSE -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    // Native Android Share Sheet with High-Res Botanical Postcard PNG + Emoji Grid caption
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
            val chooser = Intent.createChooser(sendIntent, "Share Botanical Postcard")
            context.startActivity(chooser)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Choreographed cross-fade & subtle scale transitions between Sanctuary, Saga Map, and Gameplay
        AnimatedContent(
            targetState = state.currentScreen,
            transitionSpec = {
                (fadeIn(tween(380)) + scaleIn(initialScale = 0.97f, animationSpec = tween(380)))
                    .togetherWith(fadeOut(tween(260)))
            },
            label = "screenChoreography"
        ) { screen ->
            when (screen) {
                AppScreen.SANCTUARY_HOME -> {
                    SanctuaryHomeScreen(
                        progress = state.progress,
                        todayIso = state.todayIso,
                        onPlayContinue = viewModel::continueCampaignFromHome,
                        onPlayDaily = viewModel::loadDailyChallenge,
                        onOpenSagaMap = viewModel::navigateToSagaMap,
                        onOpenJournal = viewModel::openJournal,
                        onOpenHowToPlay = viewModel::openHowToPlay,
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
                    val biome = remember(session?.levelNumber, session?.mode) {
                        if (session != null) {
                            PuddlePalette.biomeForLevel(session.levelNumber, session.mode)
                        } else {
                            PuddlePalette.biomes[0]
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        RainGardenBackground(
                            bloomFraction = session?.bloomFraction ?: 0f,
                            accentColor = state.accentColor,
                            biome = biome
                        )

                        if (session != null && !state.isLoading) {
                            val captureCountsByColor = remember(session.bloomed, session.board) {
                                (0 until session.board.colorCount).associateWith { c ->
                                    session.board.applyMove(session.bloomed, c).capturedCount
                                }
                            }
                            val productiveColors = remember(captureCountsByColor) {
                                captureCountsByColor.filterValues { it > 0 }.keys
                            }

                            // Non-intrusive guided ripple on Level 1 Move 0 for brand-new players
                            val onboardingSuggestedColor = remember(
                                state.progress.hasSeenOnboarding,
                                session.mode,
                                session.levelNumber,
                                session.dropsUsed
                            ) {
                                if (
                                    !state.progress.hasSeenOnboarding &&
                                    session.mode == GameMode.LEVEL &&
                                    session.levelNumber == 1 &&
                                    session.dropsUsed == 0
                                ) {
                                    session.level.optimalMoves.firstOrNull()
                                } else {
                                    null
                                }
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
                                TopHud(
                                    session = session,
                                    biome = biome,
                                    dailyStreak = state.progress.dailyStreak,
                                    onNavigateHome = viewModel::navigateToHome,
                                    onOpenSagaMap = viewModel::navigateToSagaMap,
                                    onToggleDailyMode = viewModel::toggleDailyMode,
                                    onOpenSettings = viewModel::openJournal,
                                    modifier = Modifier.widthIn(max = 520.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PuddleBoardCanvas(
                                        session = session,
                                        biome = biome,
                                        hintedColorId = state.hintedColorId ?: onboardingSuggestedColor,
                                        previewColorId = state.previewColorId,
                                        highContrastSymbols = state.progress.highContrastSymbols,
                                        comboBannerText = state.comboBannerText,
                                        modifier = Modifier.widthIn(max = 460.dp)
                                    )
                                }

                                PaletteDock(
                                    colorCount = session.board.colorCount,
                                    productiveColors = productiveColors,
                                    captureCountsByColor = captureCountsByColor,
                                    hintedColorId = state.hintedColorId,
                                    onboardingSuggestedColorId = onboardingSuggestedColor,
                                    noOpShakeColorId = state.noOpShakeColorId,
                                    noOpShakeTrigger = state.noOpShakeTrigger,
                                    helperMessage = state.helperMessage,
                                    canUndo = session.canUndo,
                                    isUndoFree = session.isUndoFree,
                                    isHintFree = state.progress.isFreeHintAvailable(state.todayIso),
                                    isPremiumAdFree = state.progress.zenPassUnlocked,
                                    highContrastSymbols = state.progress.highContrastSymbols,
                                    enabled = session.status == GameStatus.PLAYING,
                                    onPreviewColorChanged = viewModel::onPreviewColorChanged,
                                    onColorTap = viewModel::onColorTapped,
                                    onUndo = viewModel::onUndoClicked,
                                    onHint = viewModel::onHintClicked,
                                    onRestart = viewModel::onRestartClicked,
                                    modifier = Modifier.widthIn(max = 520.dp)
                                )

                                Spacer(modifier = Modifier.height(2.dp))
                            }

                            if (session.status == GameStatus.WON) {
                                WinOverlay(
                                    session = session,
                                    biome = biome,
                                    dailyStreak = state.progress.dailyStreak,
                                    onNextLevel = viewModel::onNextAfterWin,
                                    onReplay = viewModel::onRestartClicked,
                                    onSharePostcard = viewModel::onShareResult
                                )
                            }

                            if (session.status == GameStatus.LOST) {
                                LoseOverlay(
                                    session = session,
                                    biome = biome,
                                    isPremiumAdFree = state.progress.zenPassUnlocked,
                                    onRescueDrops = viewModel::onRescueDropsClicked,
                                    onRetryFree = viewModel::onRestartClicked,
                                    onShare = viewModel::onShareResult
                                )
                            }
                        }
                    }
                }
            }
        }

        // Global Modals: Sanctuary Journal, How to Play, and Raincloud Blessing
        if (state.showJournal) {
            GardenJournalDialog(
                progress = state.progress,
                onToggleSound = viewModel::toggleSound,
                onToggleAmbientRain = viewModel::toggleAmbientRain,
                onToggleHaptics = viewModel::toggleHaptics,
                onToggleHighContrast = viewModel::toggleHighContrast,
                onToggleZenPass = viewModel::toggleZenPass,
                onOpenHowToPlay = viewModel::openHowToPlay,
                onDismiss = viewModel::closeJournal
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
