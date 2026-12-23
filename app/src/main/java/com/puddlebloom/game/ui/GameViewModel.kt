package com.puddlebloom.game.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.puddlebloom.game.ads.ActiveRewardedAd
import com.puddlebloom.game.ads.RewardedAdPlacement
import com.puddlebloom.game.audio.BloomSoundEngine
import com.puddlebloom.game.data.PlayerProgress
import com.puddlebloom.game.data.ProgressRepository
import com.puddlebloom.game.engine.DailyChallenge
import com.puddlebloom.game.engine.FloodSolver
import com.puddlebloom.game.engine.GameMode
import com.puddlebloom.game.engine.GameSession
import com.puddlebloom.game.engine.GameStatus
import com.puddlebloom.game.engine.LevelGenerator
import com.puddlebloom.game.ui.theme.PuddlePalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    SANCTUARY_HOME,
    SAGA_MAP,
    GAMEPLAY
}

enum class HapticCue {
    TAP_BLOOM,
    BIG_COMBO,
    NO_OP,
    WIN,
    LOSE
}

data class SharePayload(
    val text: String,
    val imageUri: Uri?
)

data class GameUiState(
    val currentScreen: AppScreen = AppScreen.SANCTUARY_HOME,
    val session: GameSession? = null,
    val progress: PlayerProgress = PlayerProgress(),
    val todayIso: String = DailyChallenge.todayIso(),
    val isLoading: Boolean = true,
    val hintedColorId: Int? = null,
    val previewColorId: Int? = null,
    val noOpShakeColorId: Int? = null,
    val noOpShakeTrigger: Long = 0L,
    val helperMessage: String? = null,
    val comboBannerText: String? = null,
    val accentColor: Color = PuddlePalette.DewAqua,
    val showJournal: Boolean = false,
    val showHowToPlay: Boolean = false,
    val activeRewardedAd: ActiveRewardedAd? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ProgressRepository(appContext)
    private val soundEngine = BloomSoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _haptics = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val haptics: SharedFlow<HapticCue> = _haptics.asSharedFlow()

    private val _shareEvents = MutableSharedFlow<SharePayload>(extraBufferCapacity = 4)
    val shareEvents: SharedFlow<SharePayload> = _shareEvents.asSharedFlow()

    private var helperClearJob: Job? = null
    private var comboClearJob: Job? = null
    private var recordedDailyPlayToday = false
    private var isForeground = false

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { progress ->
                soundEngine.enabled = progress.soundEnabled
                soundEngine.updateAmbientRainState(progress.ambientRainEnabled, isForeground)
                _uiState.update { it.copy(progress = progress) }
            }
        }

        // Pre-warm the player's current garden in background so hitting "Begin/Continue" is instantaneous
        viewModelScope.launch {
            val initial = repository.snapshot()
            soundEngine.enabled = initial.soundEnabled
            prepareCampaignLevel(initial.currentLevel, switchToGameplay = false)
        }
    }

    fun onAppForegroundChanged(foreground: Boolean) {
        isForeground = foreground
        soundEngine.updateAmbientRainState(_uiState.value.progress.ambientRainEnabled, foreground)
    }

    fun onSanctuaryPondPluck() {
        soundEngine.playPondTouchPluck()
        emitHaptic(HapticCue.TAP_BLOOM)
    }

    fun navigateToHome() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.SANCTUARY_HOME,
                previewColorId = null,
                todayIso = DailyChallenge.todayIso()
            )
        }
    }

    fun navigateToSagaMap() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.SAGA_MAP,
                previewColorId = null,
                todayIso = DailyChallenge.todayIso()
            )
        }
    }

    fun continueCampaignFromHome() {
        val cur = _uiState.value.session
        val targetLvl = _uiState.value.progress.currentLevel
        if (cur != null && cur.mode == GameMode.LEVEL && cur.levelNumber == targetLvl) {
            _uiState.update { it.copy(currentScreen = AppScreen.GAMEPLAY) }
        } else {
            loadCampaignLevel(targetLvl)
        }
    }

    fun loadCampaignLevel(levelNumber: Int) {
        prepareCampaignLevel(levelNumber.coerceAtLeast(1), switchToGameplay = true)
    }

    private fun prepareCampaignLevel(levelNumber: Int, switchToGameplay: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentScreen = if (switchToGameplay) AppScreen.GAMEPLAY else it.currentScreen,
                    isLoading = true,
                    hintedColorId = null,
                    previewColorId = null,
                    helperMessage = null,
                    comboBannerText = null
                )
            }
            val generated = withContext(Dispatchers.Default) {
                LevelGenerator.generateCampaignLevel(levelNumber)
            }
            val session = GameSession.create(generated, GameMode.LEVEL)
            repository.setCurrentLevel(levelNumber)
            _uiState.update {
                it.copy(
                    session = session,
                    isLoading = false,
                    accentColor = PuddlePalette.swatchForId(generated.board.colorAt(0)).petalMain,
                    todayIso = DailyChallenge.todayIso()
                )
            }
        }
    }

    fun loadDailyChallenge() {
        val today = DailyChallenge.todayIso()
        recordedDailyPlayToday = false
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.GAMEPLAY,
                    isLoading = true,
                    hintedColorId = null,
                    previewColorId = null,
                    helperMessage = null,
                    comboBannerText = null,
                    todayIso = today
                )
            }
            val generated = withContext(Dispatchers.Default) {
                LevelGenerator.generateDailyLevel(today)
            }
            val session = GameSession.create(generated, GameMode.DAILY)
            _uiState.update {
                it.copy(
                    session = session,
                    isLoading = false,
                    accentColor = PuddlePalette.swatchForId(generated.board.colorAt(0)).petalMain
                )
            }
        }
    }

    fun toggleDailyMode() {
        val current = _uiState.value.session
        if (current?.mode == GameMode.DAILY) {
            loadCampaignLevel(_uiState.value.progress.currentLevel)
        } else {
            loadDailyChallenge()
        }
    }

    fun onPreviewColorChanged(colorId: Int?) {
        _uiState.update { it.copy(previewColorId = colorId) }
    }

    fun onColorTapped(colorId: Int) {
        val current = _uiState.value.session ?: return
        if (current.status != GameStatus.PLAYING) return

        val (updated, move) = current.tapColor(colorId)

        if (move.isNoOp) {
            soundEngine.playNoOpTap()
            emitHaptic(HapticCue.NO_OP)
            _uiState.update {
                it.copy(
                    previewColorId = null,
                    noOpShakeColorId = colorId,
                    noOpShakeTrigger = it.noOpShakeTrigger + 1L
                )
            }
            showTemporaryHelper("No touching stones · 0 dewdrops spent")
            return
        }

        // Mark first-move guided ripple complete once player blooms on Level 1
        if (!_uiState.value.progress.hasSeenOnboarding) {
            viewModelScope.launch { repository.markOnboardingSeen() }
        }

        viewModelScope.launch {
            repository.addBloomedTilesCount(move.capturedCount)
        }

        val maxWave = move.waveDistances.values.maxOrNull() ?: 1
        soundEngine.playBloomWave(move.capturedCount, maxWave)

        val comboText = when {
            move.capturedCount >= 16 -> "+${move.capturedCount} Monsoon Bloom"
            move.capturedCount >= 10 -> "+${move.capturedCount} Cascade Bloom"
            move.capturedCount >= 6 -> "+${move.capturedCount} Lush Bloom"
            else -> null
        }

        if (comboText != null) {
            emitHaptic(HapticCue.BIG_COMBO)
            showTemporaryCombo(comboText)
        } else {
            emitHaptic(HapticCue.TAP_BLOOM)
        }

        val tappedAccent = PuddlePalette.swatchForId(colorId).petalMain
        _uiState.update {
            it.copy(
                session = updated,
                hintedColorId = null,
                previewColorId = null,
                accentColor = tappedAccent
            )
        }

        if (updated.mode == GameMode.DAILY && !recordedDailyPlayToday) {
            recordedDailyPlayToday = true
            val dateIso = updated.level.dailyDateIso ?: DailyChallenge.todayIso()
            viewModelScope.launch {
                repository.recordDailyPlay(dateIso)
            }
        }

        when (updated.status) {
            GameStatus.WON -> {
                soundEngine.playWinFanfare(updated.earnedStars)
                emitHaptic(HapticCue.WIN)
                viewModelScope.launch {
                    if (updated.mode == GameMode.LEVEL) {
                        repository.recordLevelWin(updated.levelNumber, updated.earnedStars)
                    } else {
                        val dateIso = updated.level.dailyDateIso ?: DailyChallenge.todayIso()
                        repository.recordDailyPlay(dateIso)
                        repository.recordDailyWin(dateIso, updated.earnedStars, updated.dropsUsed)
                    }
                }
            }
            GameStatus.LOST -> {
                soundEngine.playOutOfDrops()
                emitHaptic(HapticCue.LOSE)
            }
            GameStatus.PLAYING -> Unit
        }
    }

    fun onUndoClicked() {
        val state = _uiState.value
        val current = state.session ?: return
        if (!current.canUndo) return

        if (current.isUndoFree || state.progress.zenPassUnlocked) {
            performUndo(viaRewardedAd = state.progress.zenPassUnlocked && !current.isUndoFree)
        } else {
            _uiState.update {
                it.copy(activeRewardedAd = ActiveRewardedAd(RewardedAdPlacement.EXTRA_UNDO))
            }
        }
    }

    fun onHintClicked() {
        val state = _uiState.value
        val current = state.session ?: return
        if (current.status != GameStatus.PLAYING) return

        if (state.hintedColorId != null) {
            soundEngine.playHint()
            return
        }

        val today = DailyChallenge.todayIso()
        if (state.progress.isFreeHintAvailable(today)) {
            if (!state.progress.zenPassUnlocked) {
                viewModelScope.launch {
                    repository.consumeDailyFreeHint(today)
                }
            }
            revealOptimalHint(current)
        } else {
            _uiState.update {
                it.copy(activeRewardedAd = ActiveRewardedAd(RewardedAdPlacement.EXTRA_HINT))
            }
        }
    }

    fun onRestartClicked() {
        val current = _uiState.value.session ?: return
        val restarted = current.restart()
        soundEngine.playUndo()
        _uiState.update {
            it.copy(
                session = restarted,
                hintedColorId = null,
                previewColorId = null,
                comboBannerText = null,
                helperMessage = null,
                accentColor = PuddlePalette.swatchForId(restarted.board.colorAt(0)).petalMain
            )
        }
    }

    fun onRescueDropsClicked() {
        val state = _uiState.value
        val current = state.session ?: return
        if (current.status != GameStatus.LOST) return

        if (state.progress.zenPassUnlocked) {
            applyRescueNow()
        } else {
            _uiState.update {
                it.copy(activeRewardedAd = ActiveRewardedAd(RewardedAdPlacement.FAIL_RESCUE_DROPS))
            }
        }
    }

    fun onRewardedAdCompleted() {
        val ad = _uiState.value.activeRewardedAd ?: return
        _uiState.update { it.copy(activeRewardedAd = null) }

        when (ad.placement) {
            RewardedAdPlacement.EXTRA_UNDO -> performUndo(viaRewardedAd = true)
            RewardedAdPlacement.EXTRA_HINT -> {
                val current = _uiState.value.session ?: return
                revealOptimalHint(current)
            }
            RewardedAdPlacement.FAIL_RESCUE_DROPS -> applyRescueNow()
        }
    }

    private fun applyRescueNow() {
        val current = _uiState.value.session ?: return
        val rescued = current.applyFailRescue()
        soundEngine.playHint()
        _uiState.update { it.copy(session = rescued) }
        showTemporaryHelper("+3 Dewdrops gathered · Complete the garden")
    }

    fun onRewardedAdCancelled() {
        _uiState.update { it.copy(activeRewardedAd = null) }
    }

    fun onNextAfterWin() {
        val current = _uiState.value.session ?: return
        if (current.mode == GameMode.DAILY) {
            loadCampaignLevel(_uiState.value.progress.currentLevel)
        } else {
            loadCampaignLevel(current.levelNumber + 1)
        }
    }

    fun onShareResult() {
        val state = _uiState.value
        val current = state.session ?: return
        val biome = PuddlePalette.biomeForLevel(current.levelNumber, current.mode)
        viewModelScope.launch {
            val text = DailyChallenge.formatShareText(
                session = current,
                dailyStreak = state.progress.dailyStreak
            )
            val uri = withContext(Dispatchers.Default) {
                PostcardExporter.renderSharePostcardUri(
                    context = appContext,
                    session = current,
                    biome = biome,
                    dailyStreak = state.progress.dailyStreak
                )
            }
            _shareEvents.tryEmit(SharePayload(text = text, imageUri = uri))
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.progress.soundEnabled
        soundEngine.enabled = next
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleAmbientRain() {
        val next = !_uiState.value.progress.ambientRainEnabled
        soundEngine.updateAmbientRainState(next, isForeground)
        viewModelScope.launch { repository.setAmbientRainEnabled(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.progress.hapticsEnabled
        viewModelScope.launch { repository.setHapticsEnabled(next) }
    }

    fun toggleHighContrast() {
        val next = !_uiState.value.progress.highContrastSymbols
        viewModelScope.launch { repository.setHighContrastSymbols(next) }
    }

    fun toggleZenPass() {
        val next = !_uiState.value.progress.zenPassUnlocked
        if (next) soundEngine.playHint()
        viewModelScope.launch { repository.setZenPassUnlocked(next) }
    }

    fun openJournal() {
        _uiState.update { it.copy(showJournal = true, todayIso = DailyChallenge.todayIso()) }
    }

    fun closeJournal() {
        _uiState.update { it.copy(showJournal = false) }
    }

    fun openHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = true, showJournal = false) }
    }

    fun closeHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = false) }
        viewModelScope.launch { repository.markOnboardingSeen() }
    }

    private fun performUndo(viaRewardedAd: Boolean) {
        val current = _uiState.value.session ?: return
        val undone = current.undo(viaRewardedAd = viaRewardedAd)
        soundEngine.playUndo()
        _uiState.update {
            it.copy(
                session = undone,
                hintedColorId = null,
                previewColorId = null
            )
        }
        showTemporaryHelper("Dewdrop condensed · +1 drop restored")
    }

    private fun revealOptimalHint(session: GameSession) {
        viewModelScope.launch {
            val bestColor = withContext(Dispatchers.Default) {
                FloodSolver.bestNextColor(session.board, session.bloomed)
            }
            if (bestColor != null) {
                soundEngine.playHint()
                _uiState.update { it.copy(hintedColorId = bestColor) }
            }
        }
    }

    private fun emitHaptic(cue: HapticCue) {
        if (_uiState.value.progress.hapticsEnabled) {
            _haptics.tryEmit(cue)
        }
    }

    private fun showTemporaryHelper(message: String) {
        helperClearJob?.cancel()
        _uiState.update { it.copy(helperMessage = message) }
        helperClearJob = viewModelScope.launch {
            delay(2200L)
            _uiState.update { it.copy(helperMessage = null) }
        }
    }

    private fun showTemporaryCombo(banner: String) {
        comboClearJob?.cancel()
        _uiState.update { it.copy(comboBannerText = banner) }
        comboClearJob = viewModelScope.launch {
            delay(1450L)
            _uiState.update { it.copy(comboBannerText = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
