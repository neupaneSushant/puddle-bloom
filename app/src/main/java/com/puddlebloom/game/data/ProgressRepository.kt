package com.puddlebloom.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.puddlebloom.game.engine.DailyChallenge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.puddleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "puddle_bloom_progress"
)

/**
 * Persistent player progression, lifetime botanical journal stats, and sensory preferences.
 */
data class PlayerProgress(
    val currentLevel: Int = 1,
    val highestUnlockedLevel: Int = 1,
    val starsPerLevel: Map<Int, Int> = emptyMap(),
    val dailyStreak: Int = 0,
    val bestDailyStreak: Int = 0,
    val dailyLastPlayedDate: String? = null,
    val dailyBestDate: String? = null,
    val dailyBestStars: Int = 0,
    val dailyBestDrops: Int = 0,
    val freeHintLastUsedDate: String? = null,
    val totalTilesBloomed: Int = 0,
    val soundEnabled: Boolean = true,
    val ambientRainEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val highContrastSymbols: Boolean = false,
    val zenPassUnlocked: Boolean = false,
    val hasSeenOnboarding: Boolean = false
) {
    val totalStars: Int get() = starsPerLevel.values.sum()
    val levelsCompleted: Int get() = starsPerLevel.count { it.value > 0 }
    val perfectThreeStarCount: Int get() = starsPerLevel.count { it.value == 3 }

    fun isFreeHintAvailable(todayIso: String): Boolean {
        return zenPassUnlocked || freeHintLastUsedDate != todayIso
    }

    fun isDailyCompletedToday(todayIso: String): Boolean {
        return dailyBestDate == todayIso && dailyBestStars > 0
    }
}

class ProgressRepository(private val context: Context) {

    private object Keys {
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val HIGHEST_UNLOCKED = intPreferencesKey("highest_unlocked_level")
        val STARS_MAP = stringPreferencesKey("stars_per_level")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val BEST_DAILY_STREAK = intPreferencesKey("best_daily_streak")
        val DAILY_LAST_PLAYED = stringPreferencesKey("daily_last_played_date")
        val DAILY_BEST_DATE = stringPreferencesKey("daily_best_date")
        val DAILY_BEST_STARS = intPreferencesKey("daily_best_stars")
        val DAILY_BEST_DROPS = intPreferencesKey("daily_best_drops")
        val FREE_HINT_DATE = stringPreferencesKey("free_hint_last_used_date")
        val TOTAL_TILES_BLOOMED = intPreferencesKey("total_tiles_bloomed")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val AMBIENT_RAIN_ENABLED = booleanPreferencesKey("ambient_rain_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HIGH_CONTRAST_SYMBOLS = booleanPreferencesKey("high_contrast_symbols")
        val ZEN_PASS_UNLOCKED = booleanPreferencesKey("zen_pass_unlocked")
        val HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
    }

    val progressFlow: Flow<PlayerProgress> = context.puddleDataStore.data.map { prefs ->
        val streak = prefs[Keys.DAILY_STREAK] ?: 0
        val bestStreak = (prefs[Keys.BEST_DAILY_STREAK] ?: 0).coerceAtLeast(streak)
        PlayerProgress(
            currentLevel = (prefs[Keys.CURRENT_LEVEL] ?: 1).coerceAtLeast(1),
            highestUnlockedLevel = (prefs[Keys.HIGHEST_UNLOCKED] ?: 1).coerceAtLeast(1),
            starsPerLevel = decodeStarsMap(prefs[Keys.STARS_MAP]),
            dailyStreak = streak,
            bestDailyStreak = bestStreak,
            dailyLastPlayedDate = prefs[Keys.DAILY_LAST_PLAYED],
            dailyBestDate = prefs[Keys.DAILY_BEST_DATE],
            dailyBestStars = prefs[Keys.DAILY_BEST_STARS] ?: 0,
            dailyBestDrops = prefs[Keys.DAILY_BEST_DROPS] ?: 0,
            freeHintLastUsedDate = prefs[Keys.FREE_HINT_DATE],
            totalTilesBloomed = prefs[Keys.TOTAL_TILES_BLOOMED] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            ambientRainEnabled = prefs[Keys.AMBIENT_RAIN_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            highContrastSymbols = prefs[Keys.HIGH_CONTRAST_SYMBOLS] ?: false,
            zenPassUnlocked = prefs[Keys.ZEN_PASS_UNLOCKED] ?: false,
            hasSeenOnboarding = prefs[Keys.HAS_SEEN_ONBOARDING] ?: false
        )
    }

    suspend fun snapshot(): PlayerProgress = progressFlow.first()

    suspend fun setCurrentLevel(level: Int) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL] = level.coerceAtLeast(1)
        }
    }

    suspend fun addBloomedTilesCount(captured: Int) {
        if (captured <= 0) return
        context.puddleDataStore.edit { prefs ->
            val cur = prefs[Keys.TOTAL_TILES_BLOOMED] ?: 0
            prefs[Keys.TOTAL_TILES_BLOOMED] = cur + captured
        }
    }

    suspend fun recordLevelWin(levelNumber: Int, starsEarned: Int) {
        context.puddleDataStore.edit { prefs ->
            val currentMap = decodeStarsMap(prefs[Keys.STARS_MAP]).toMutableMap()
            val prevStars = currentMap[levelNumber] ?: 0
            if (starsEarned > prevStars) {
                currentMap[levelNumber] = starsEarned
            }
            prefs[Keys.STARS_MAP] = encodeStarsMap(currentMap)

            val prevUnlocked = prefs[Keys.HIGHEST_UNLOCKED] ?: 1
            if (levelNumber + 1 > prevUnlocked) {
                prefs[Keys.HIGHEST_UNLOCKED] = levelNumber + 1
            }
        }
    }

    suspend fun recordDailyPlay(todayIso: String) {
        context.puddleDataStore.edit { prefs ->
            val currentStreak = prefs[Keys.DAILY_STREAK] ?: 0
            val lastPlayed = prefs[Keys.DAILY_LAST_PLAYED]
            val (newStreak, newDate) = DailyChallenge.recordDailyPlay(
                currentStreak = currentStreak,
                lastPlayedDateIso = lastPlayed,
                todayIso = todayIso
            )
            prefs[Keys.DAILY_STREAK] = newStreak
            prefs[Keys.DAILY_LAST_PLAYED] = newDate
            val prevBest = prefs[Keys.BEST_DAILY_STREAK] ?: 0
            if (newStreak > prevBest) {
                prefs[Keys.BEST_DAILY_STREAK] = newStreak
            }
        }
    }

    suspend fun recordDailyWin(todayIso: String, starsEarned: Int, dropsUsed: Int) {
        context.puddleDataStore.edit { prefs ->
            val existingDate = prefs[Keys.DAILY_BEST_DATE]
            val existingStars = if (existingDate == todayIso) (prefs[Keys.DAILY_BEST_STARS] ?: 0) else 0
            val existingDrops = if (existingDate == todayIso) (prefs[Keys.DAILY_BEST_DROPS] ?: Int.MAX_VALUE) else Int.MAX_VALUE

            if (existingDate != todayIso || starsEarned > existingStars || (starsEarned == existingStars && dropsUsed < existingDrops)) {
                prefs[Keys.DAILY_BEST_DATE] = todayIso
                prefs[Keys.DAILY_BEST_STARS] = starsEarned
                prefs[Keys.DAILY_BEST_DROPS] = dropsUsed
            }
        }
    }

    suspend fun consumeDailyFreeHint(todayIso: String) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.FREE_HINT_DATE] = todayIso
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setAmbientRainEnabled(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.AMBIENT_RAIN_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setHighContrastSymbols(enabled: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.HIGH_CONTRAST_SYMBOLS] = enabled
        }
    }

    suspend fun setZenPassUnlocked(unlocked: Boolean) {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.ZEN_PASS_UNLOCKED] = unlocked
        }
    }

    suspend fun markOnboardingSeen() {
        context.puddleDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEN_ONBOARDING] = true
        }
    }

    companion object {
        private fun encodeStarsMap(map: Map<Int, Int>): String {
            return map.entries
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value}" }
        }

        private fun decodeStarsMap(raw: String?): Map<Int, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            val out = LinkedHashMap<Int, Int>()
            for (part in raw.split(",")) {
                val kv = part.split(":")
                if (kv.size == 2) {
                    val lvl = kv[0].toIntOrNull()
                    val stars = kv[1].toIntOrNull()
                    if (lvl != null && stars != null && stars in 1..3) {
                        out[lvl] = stars
                    }
                }
            }
            return out
        }
    }
}
