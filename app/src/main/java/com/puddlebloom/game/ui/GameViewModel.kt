package com.puddlebloom.game.ui

import android.app.Application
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

enum class HapticCue {
    TAP_BLOOM,
    BIG_COMBO,
    NO_OP,
    WIN,
    LOSE
}

data class GameUiState(
    val session: GameSession? = null,
    val progress: PlayerProgress = PlayerProgress(),
    val todayIso: String = DailyChallenge.todayIso(),
    val isLoading: Boolean = true,
    val hintedColorId: Int? = null,
    val noOpShakeColorId: Int? = null,
    val noOpShakeTrigger: Long = 0L,
    val helperMessage: String? = null,
    val comboBannerText: String? = null,
    val accentColor: Color = PuddlePalette.DewCyan,
    val showLevelSelect: Boolean = false,
    val showHowToPlay: Boolean = false,
    val activeRewardedAd: ActiveRewardedAd? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)
    private val soundEngine = BloomSoundEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _haptics = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val haptics: SharedFlow<HapticCue> = _haptics.asSharedFlow()

    private val _shareEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val shareEvents: SharedFlow<String> = _shareEvents.asSharedFlow()

    private var helperClearJob: Job? = null
    private var comboClearJob: Job? = null
    private var recordedDailyPlayToday = false

    init {
        viewModelScope.launch {
            repository.progressFlow.collect { progress ->
                soundEngine.enabled = progress.soundEnabled
                _uiState.update { it.copy(progress = progress) }
            }
        }

        viewModelScope.launch {
            val initial = repository.snapshot()
            soundEngine.enabled = initial.soundEnabled
            loadCampaignLevel(initial.currentLevel)
        }
    }

    fun loadCampaignLevel(levelNumber: Int) {
        val lvl = levelNumber.coerceAtLeast(1)
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    hintedColorId = null,
                    helperMessage = null,
                    comboBannerText = null,
                    showLevelSelect = false
                )
            }
            val generated = withContext(Dispatchers.Default) {
                LevelGenerator.generateCampaignLevel(lvl)
            }
            val session = GameSession.create(generated, GameMode.LEVEL)
            repository.setCurrentLevel(lvl)
            _uiState.update {
                it.copy(
                    session = session,
                    isLoading = false,
                    accentColor = PuddlePalette.swatchForId(generated.board.colorAt(0)).bloomedFill,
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
                    isLoading = true,
                    hintedColorId = null,
                    helperMessage = null,
                    comboBannerText = null,
                    showLevelSelect = false,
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
                    accentColor = PuddlePalette.swatchForId(generated.board.colorAt(0)).bloomedFill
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

    fun onColorTapped(colorId: Int) {
        val current = _uiState.value.session ?: return
        if (current.status != GameStatus.PLAYING) return

        val (updated, move) = current.tapColor(colorId)

        if (move.isNoOp) {
            soundEngine.playNoOpTap()
            emitHaptic(HapticCue.NO_OP)
            _uiState.update {
                it.copy(
                    noOpShakeColorId = colorId,
                    noOpShakeTrigger = it.noOpShakeTrigger + 1L
                )
            }
            showTemporaryHelper("No touching tiles · 0 drops used")
            return
        }

        val maxWave = move.waveDistances.values.maxOrNull() ?: 1
        soundEngine.playBloomWave(move.capturedCount, maxWave)

        val comboText = when {
            move.capturedCount >= 16 -> "+${move.capturedCount} MONSOON BLOOM!"
            move.capturedCount >= 10 -> "+${move.capturedCount} MEGA BLOOM!"
            move.capturedCount >= 6 -> "+${move.capturedCount} BLOOM!"
            else -> null
        }

        if (comboText != null) {
            emitHaptic(HapticCue.BIG_COMBO)
            showTemporaryCombo(comboText)
        } else {
            emitHaptic(HapticCue.TAP_BLOOM)
        }

        val tappedAccent = PuddlePalette.swatchForId(colorId).bloomedFill
        _uiState.update {
            it.copy(
                session = updated,
                hintedColorId = null,
                accentColor = tappedAccent
            )
        }

        // Daily streak tracks consecutive days PLAYED (not just won)
        if (updated.mode == GameMode.DAILY && !recordedDailyPlayToday) {
            recordedDailyPlayToday = true
            val dateIso = updated.level.dailyDateIso ?: DailyChallenge.todayIso()
            viewModelScope.launch {
                repository.recordDailyPlay(dateIso)
            }
        }

        // Handle Win / Lose outcomes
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
        val current = _uiState.value.session ?: return
        if (!current.canUndo) return

        if (current.isUndoFree) {
            performUndo(viaRewardedAd = false)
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

        // If hint is already shown for this state, just replay chime gently
        if (state.hintedColorId != null) {
            soundEngine.playHint()
            return
        }

        val today = DailyChallenge.todayIso()
        if (state.progress.isFreeHintAvailable(today)) {
            viewModelScope.launch {
                repository.consumeDailyFreeHint(today)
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
                comboBannerText = null,
                helperMessage = null,
                accentColor = PuddlePalette.swatchForId(restarted.board.colorAt(0)).bloomedFill
            )
        }
    }

    fun onWatchFailRescueAd() {
        val current = _uiState.value.session ?: return
        if (current.status != GameStatus.LOST) return
        _uiState.update {
            it.copy(activeRewardedAd = ActiveRewardedAd(RewardedAdPlacement.FAIL_RESCUE_DROPS))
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
            RewardedAdPlacement.FAIL_RESCUE_DROPS -> {
                val current = _uiState.value.session ?: return
                val rescued = current.applyFailRescue()
                soundEngine.playHint()
                _uiState.update { it.copy(session = rescued) }
                showTemporaryHelper("+3 Raindrops added! Finish the bloom!")
            }
        }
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
        val text = DailyChallenge.formatShareText(
            session = current,
            dailyStreak = state.progress.dailyStreak
        )
        _shareEvents.tryEmit(text)
    }

    fun toggleSound() {
        val next = !_uiState.value.progress.soundEnabled
        soundEngine.enabled = next
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun openLevelSelect() {
        _uiState.update { it.copy(showLevelSelect = true, todayIso = DailyChallenge.todayIso()) }
    }

    fun closeLevelSelect() {
        _uiState.update { it.copy(showLevelSelect = false) }
    }

    fun openHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = true) }
    }

    fun closeHowToPlay() {
        _uiState.update { it.copy(showHowToPlay = false) }
        viewModelScope.launch {
            repository.markOnboardingSeen()
        }
    }

    private fun performUndo(viaRewardedAd: Boolean) {
        val current = _uiState.value.session ?: return
        val undone = current.undo(viaRewardedAd = viaRewardedAd)
        soundEngine.playUndo()
        _uiState.update {
            it.copy(
                session = undone,
                hintedColorId = null
            )
        }
        showTemporaryHelper("Move undone · +1 drop refunded")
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
            delay(2100L)
            _uiState.update { it.copy(helperMessage = null) }
        }
    }

    private fun showTemporaryCombo(banner: String) {
        comboClearJob?.cancel()
        _uiState.update { it.copy(comboBannerText = banner) }
        comboClearJob = viewModelScope.launch {
            delay(1300L)
            _uiState.update { it.copy(comboBannerText = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
